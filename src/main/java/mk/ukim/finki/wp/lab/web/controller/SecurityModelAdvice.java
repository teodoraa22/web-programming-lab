package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SecurityModelAdvice {

    @ModelAttribute("currentUsername")
    public String currentUsername(HttpServletRequest request) {
        return request.getRemoteUser();     // null за ненајавен корисник
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(HttpServletRequest request) {
        return request.isUserInRole("ADMIN");
    }

    @ModelAttribute("isInstructor")
    public boolean isInstructor(HttpServletRequest request) {
        return request.isUserInRole("INSTRUCTOR");
    }

    @ModelAttribute("isUser")
    public boolean isUser(HttpServletRequest request) {
        return request.isUserInRole("USER");
    }

    @ModelAttribute("currentRole")
    public String currentRole(HttpServletRequest request) {
        if (request.isUserInRole("ADMIN")) return "ADMIN";
        if (request.isUserInRole("INSTRUCTOR")) return "INSTRUCTOR";
        if (request.isUserInRole("USER")) return "USER";
        return null;
    }
}