package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/my-registrations")
public class MyRegistrationsController {
    private final RegistrationService registrationService;

    public MyRegistrationsController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String getMyRegistrations(@RequestParam(required = false) String errorMessage,
                                     HttpServletRequest request,
                                     Model model) {
        model.addAttribute("registrations", registrationService.findAllByUsername(request.getRemoteUser()));
        model.addAttribute("errorMessage", errorMessage);
        return "myRegistrations";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpServletRequest request) {
        try {
            registrationService.cancel(id, request.getRemoteUser());
        } catch (IllegalArgumentException e) {
            String message = URLEncoder.encode(String.valueOf(e.getMessage()), StandardCharsets.UTF_8);
            return "redirect:/my-registrations?errorMessage=" + message;
        }
        return "redirect:/my-registrations";
    }
}