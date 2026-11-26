package com.fitai.fitai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class PageController {

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        model.addAttribute("username", principal.getName());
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

    private String soon(Model model, String title, String activePage) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("activePage", activePage);
        return "soon";
    }

    @GetMapping("/exercises")
    public String exercises(Model model) {
        return soon(model,"Exercises","exercises");
    }

    @GetMapping("/workout-plans")
    public String workoutPlans(Model model) {
        return soon(model,"Workout plans","workout-plans");
    }

    @GetMapping("/tools")
    public String tools(Model model) {
        return soon(model, "Tools", "tools");
    }

    @GetMapping("/features")
    public String features(Model model) {
        return soon(model, "Features", "features");
    }
}