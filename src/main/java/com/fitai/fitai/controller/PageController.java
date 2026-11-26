package com.fitai.fitai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@Controller
public class PageController {

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }
        return "home";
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
        return soon(principal, model, "Exercises", "exercises");
    }

    @GetMapping("/workout-plans")
    public String workoutPlans(Principal principal, Model model) {
        return soon(principal, model, "Workout plans", "workout-plans");
    }

    @GetMapping("/tools")
    public String tools(Principal principal, Model model) {
        return soon(principal, model, "Tools", "tools");
    }

    @GetMapping("/features")
    public String features(Principal principal, Model model) {
        return soon(principal, model, "Features", "features");
    }

    private String soon(Principal principal, Model model, String title, String activePage) {
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }
        model.addAttribute("pageTitle", title);
        model.addAttribute("activePage", activePage);
        return "soon";
    }
    @ModelAttribute("username")
    public String username(Principal principal){
        if (principal!=null){
            return principal.getName();
        }else{
            return null;
        }
    }
}