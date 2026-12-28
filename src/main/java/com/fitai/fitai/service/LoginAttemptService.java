package com.fitai.fitai.service;

import com.fitai.fitai.exception.TooManyRequestsException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

   private static final int FAILURES_PER_LOCK = 5;
   private static final List<Duration> LOCK_STEPS = List.of(
           Duration.ofMinutes(1),
           Duration.ofMinutes(5),
           Duration.ofMinutes(15),
           Duration.ofMinutes(60));
   private static final Duration RESET_AFTER = Duration.ofHours(24);
   private static final int CLEANUP_THRESHOLD = 10_000;

   private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

   public void checkNotBlocked(String username) {
      Attempt attempt = attempts.get(username);
      Instant now = Instant.now();
      if (attempt == null || attempt.lockedUntil == null || now.isAfter(attempt.lockedUntil)) {
         return;
      }
      long seconds = Duration.between(now, attempt.lockedUntil).getSeconds();
      long minutes = Math.max(1, (seconds + 59) / 60);
      throw new TooManyRequestsException(
              "Too many failed login attempts. Try again in " + minutes + " min.");
   }

   public void loginFailed(String username) {
      attempts.compute(username, (key, existing) -> {
         Instant now = Instant.now();
         Attempt attempt = (existing == null || existing.isStale(now)) ? new Attempt() : existing;
         attempt.failures++;
         attempt.lastFailure = now;
         if (attempt.failures % FAILURES_PER_LOCK == 0) {
            attempt.lockedUntil = now.plus(lockDuration(attempt.failures));
         }
         return attempt;
      });
      cleanup();
   }

   public void loginSucceeded(String username) {
      attempts.remove(username);
   }

   private Duration lockDuration(int failures) {
      int level = failures / FAILURES_PER_LOCK;
      return LOCK_STEPS.get(Math.min(level, LOCK_STEPS.size()) - 1);
   }

   private void cleanup() {
      if (attempts.size() < CLEANUP_THRESHOLD) {
         return;
      }
      Instant now = Instant.now();
      attempts.values().removeIf(a -> a.isStale(now));
   }

   private static class Attempt {
      int failures;
      Instant lastFailure;
      Instant lockedUntil;

      boolean isStale(Instant now) {
         return now.isAfter(lastFailure.plus(RESET_AFTER));
      }
   }
}