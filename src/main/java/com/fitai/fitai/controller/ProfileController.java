package com.fitai.fitai.controller;

import com.fitai.fitai.dto.OnboardingRequest;
import com.fitai.fitai.dto.ProfileResponse;
import com.fitai.fitai.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

   private final ProfileService profileService;

   @GetMapping
   public ProfileResponse get(Principal principal) {
      return profileService.getProfile(principal.getName());
   }

   @PutMapping
   public ProfileResponse update(Principal principal, @Valid @RequestBody OnboardingRequest request) {
      return profileService.updateProfile(principal.getName(), request);
   }
}