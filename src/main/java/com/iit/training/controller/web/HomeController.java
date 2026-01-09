package com.iit.training.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    @GetMapping("/home")
    public String userHome() {
        return "home";
    }
    
    @GetMapping("/about")
    public String about() {
        return "about";
    }
    
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
    
    // SUPPRIMEZ cette méthode car elle entre en conflit avec AdminController
    // @GetMapping("/admin/dashboard")
    // public String adminDashboard() {
    //     return "admin/dashboard";
    // }
}