package com.iit.training.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Controller
public class DebugController {

    @GetMapping("/debug/login")
    @ResponseBody
    public String debugLogin() {
        return "DEBUG: Login page accessible";
    }
    
    @PostMapping("/debug/test-login")
    @ResponseBody
    public Map<String, String> testLogin(
            @RequestParam String username,
            @RequestParam String password,
            HttpServletRequest request) {
        
        Map<String, String> response = new HashMap<>();
        response.put("username", username);
        response.put("password", password);
        response.put("sessionId", request.getSession().getId());
        
        // Vérifier l'authentification
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            response.put("authenticated", "true");
            response.put("principal", auth.getPrincipal().toString());
        } else {
            response.put("authenticated", "false");
        }
        
        return response;
    }
    
    @GetMapping("/debug/check-auth")
    @ResponseBody
    public String checkAuth(Principal principal) {
        if (principal != null) {
            return "Authentifié en tant que: " + principal.getName();
        } else {
            return "Non authentifié";
        }
    }
    
    @GetMapping("/debug/headers")
    @ResponseBody
    public Map<String, String> debugHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.put(headerName, request.getHeader(headerName));
        }
        return headers;
    }
}