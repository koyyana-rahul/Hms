package com.hms.controller;

import com.hms.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/debug")
@RequiredArgsConstructor
public class TestController {
    private final TestService testService;

    @GetMapping("/create-patient")
    public String createTestPatient() {
        return testService.createTestPatient();
    }
    
    @GetMapping("/auth-info")
    public String getAuthInfo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            return "Username: " + auth.getName() + 
                   ", Authorities: " + auth.getAuthorities() + 
                   ", Authenticated: " + auth.isAuthenticated() +
                   ", Principal: " + auth.getPrincipal().getClass().getSimpleName();
        }
        return "No authentication found";
    }
    
    @GetMapping("/test-dashboard")
    public String testDashboardAccess() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return "ERROR: No authentication - you need to login first";
        }
        
        String username = auth.getName();
        var authorities = auth.getAuthorities();
        
        StringBuilder result = new StringBuilder();
        result.append("Dashboard Access Test:\n");
        result.append("Username: ").append(username).append("\n");
        result.append("Authorities: ").append(authorities).append("\n");
        
        // Check if user has any required role for dashboard
        boolean hasValidRole = authorities.stream()
            .anyMatch(authority -> 
                authority.getAuthority().equals("ROLE_ADMIN") ||
                authority.getAuthority().equals("ROLE_DOCTOR") ||
                authority.getAuthority().equals("ROLE_RECEPTIONIST") ||
                authority.getAuthority().equals("ROLE_NURSE") ||
                authority.getAuthority().equals("ROLE_PATIENT")
            );
            
        result.append("Has valid dashboard role: ").append(hasValidRole).append("\n");
        
        if (!hasValidRole) {
            result.append("ERROR: User does not have required role for dashboard access\n");
            result.append("Required roles: ROLE_ADMIN, ROLE_DOCTOR, ROLE_RECEPTIONIST, ROLE_NURSE, ROLE_PATIENT\n");
        }
        
        return result.toString();
    }
    
    @GetMapping("/users")
    public String getAllUsers() {
        return testService.getAllUsersAsString();
    }
}
