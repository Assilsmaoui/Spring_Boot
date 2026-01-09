package com.iit.training.controller.web;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.iit.training.repository.CoursRepository;
import com.iit.training.repository.EtudiantRepository;
import com.iit.training.repository.FormateurRepository;
import com.iit.training.repository.GroupeRepository;
import com.iit.training.service.AnalyticsService;
import com.iit.training.service.DashboardService;

@Controller
@RequestMapping("/admin")
public class AdminController {
//injection de depandance 
    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private FormateurRepository formateurRepository;

    @Autowired
    private CoursRepository coursRepository;

    @Autowired
    private GroupeRepository groupeRepository;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping({"", "/", "/dashboard"})
    public String adminDashboard(Model model) {
        model.addAttribute("title", "Tableau de Bord Administrateur");
        model.addAttribute("etudiantsCount", etudiantRepository.count());
        model.addAttribute("formateursCount", formateurRepository.count());
        model.addAttribute("coursCount", coursRepository.count());
        model.addAttribute("groupesCount", groupeRepository.count());

        model.addAttribute("totalUsers", dashboardService.getTotalUsers());
        model.addAttribute("totalOrders", dashboardService.getTotalOrders());
        model.addAttribute("ordersByStatus", dashboardService.getOrdersByStatus());

        model.addAttribute("activePage", "index");

        model.addAttribute("inscriptionsByStatus", dashboardService.getOrdersByStatus());
        model.addAttribute("inscriptionsLastDays", dashboardService.getOrdersLastDays(14));
        model.addAttribute("successRateByCourse", analyticsService.getTauxReussiteParCours(10.0));
        model.addAttribute("coursList", coursRepository.findAll());

        return "admin/layout";
    }

    @GetMapping("/index")
    public String analytics(Model model) {
       
        return "admin/layout";
    }

    @GetMapping("/settings")
    public String adminSettings(Model model) {
        model.addAttribute("title", "Paramètres Administrateur");
        model.addAttribute("activePage", "settings");
        return "admin/layout";
    }

    @GetMapping("/profile")
    public String adminProfile(Model model, Authentication authentication) {
        model.addAttribute("title", "Profil");

        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
            List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
            model.addAttribute("roles", roles);
        }

        model.addAttribute("activePage", "profile");
        return "admin/layout";
    }
}