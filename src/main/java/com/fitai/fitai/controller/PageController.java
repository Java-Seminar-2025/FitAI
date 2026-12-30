package com.fitai.fitai.controller;

import com.fitai.fitai.service.OnboardingService;
import com.fitai.fitai.service.ProfileService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.fitai.fitai.model.Exercise;
import com.fitai.fitai.repository.ExerciseRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class PageController {

   // "dozvola" za otvaranje onboarding stranice kad je profil već popunjen
   private static final String EDIT_FLAG = "editProfile";

   private final ExerciseRepository exerciseRepository;
   private final OnboardingService onboardingService;
   private final ProfileService profileService;

   @ModelAttribute("username")
   public String username(Principal principal) {
      return principal != null ? principal.getName() : null;
   }

   @GetMapping("/")
   public String root() {
      return "redirect:/home";
   }

   @GetMapping("/home")
   public String home(Principal principal, Model model, HttpSession session) {
      session.removeAttribute(EDIT_FLAG);

      if (!onboardingService.isOnboardingCompleted(principal.getName())) {
         return "redirect:/onboarding";
      }

      model.addAttribute("profile", profileService.getProfile(principal.getName()));

      List<Exercise> exercises = new ArrayList<>(exerciseRepository.findAll());
      Collections.shuffle(exercises);

      model.addAttribute(
              "popularExercises",
              exercises.stream().limit(3).toList()
      );

      return "home";
   }

   @GetMapping("/onboarding")
   public String onboarding(Principal principal, Model model, HttpSession session) {
      boolean completed = onboardingService.isOnboardingCompleted(principal.getName());
      boolean editing = session.getAttribute(EDIT_FLAG) != null;
      if (completed && !editing) {
         return "redirect:/home";
      }
      model.addAttribute("editMode", completed);
      return "onboarding";
   }

   @GetMapping("/profile")
   public String profile(Principal principal, Model model, HttpSession session) {
      session.removeAttribute(EDIT_FLAG);
      if (!onboardingService.isOnboardingCompleted(principal.getName())) {
         return "redirect:/onboarding";
      }
      model.addAttribute("profile", profileService.getProfile(principal.getName()));
      return "profile";
   }

   @GetMapping("/profile/edit")
   public String editProfile(HttpSession session) {
      session.setAttribute(EDIT_FLAG, true);
      return "redirect:/onboarding";
   }

   @GetMapping("/login")
   public String login() {
      return "login";
   }

   @GetMapping("/register")
   public String register() {
      return "register";
   }

   @GetMapping("/exercises")
   public String exercises(Principal principal, Model model) {
      if (principal != null) {
         model.addAttribute("username", principal.getName());
      }
      return "exercises";
   }

   @GetMapping("/workout-plans")
   public String workoutPlans(Principal principal, Model model) {
      model.addAttribute("username", principal.getName());
      model.addAttribute("activePage", "workout-plans");
      model.addAttribute("pageTitle", "Workout plans");
      return "workout-plans";
   }

   @GetMapping("/tools")
   public String tools(Model model) {
      return soon(model, "Tools", "tools");
   }

   @GetMapping("/workouts")
   public String workouts(Model model) {
      return soon(model, "Workouts", "workouts");
   }

   private String soon(Model model, String title, String activePage) {
      model.addAttribute("pageTitle", title);
      model.addAttribute("activePage", activePage);
      return "soon";
   }
}