package com.fitai.fitai.controller;

import com.fitai.fitai.service.OnboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class PageController {

   private final OnboardingService onboardingService;

   @ModelAttribute("username")
   public String username(Principal principal) {
      return principal != null ? principal.getName() : null;
   }

   @GetMapping("/")
   public String root() {
      return "redirect:/home";
   }

   @GetMapping("/home")
   public String home(Principal principal) {
      if (principal != null && !onboardingService.isOnboardingCompleted(principal.getName())) {
         return "redirect:/onboarding";
      }
      return "home";
   }

   @GetMapping("/onboarding")
   public String onboarding() {
      return "onboarding";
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
   public String exercises(Model model) {
      return soon(model, "Exercises", "exercises");
   }

   @GetMapping("/workout-plans")
   public String workoutPlans(Model model) {
      return soon(model, "Workout plans", "workout-plans");
   }

   @GetMapping("/tools")
   public String tools(Model model) {
      return soon(model, "Tools", "tools");
   }

   @GetMapping("/features")
   public String features(Model model) {
      return soon(model, "Features", "features");
   }

   private String soon(Model model, String title, String activePage) {
      model.addAttribute("pageTitle", title);
      model.addAttribute("activePage", activePage);
      return "soon";
   }
}