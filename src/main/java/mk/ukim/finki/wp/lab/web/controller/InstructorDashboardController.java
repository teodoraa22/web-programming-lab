package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/my-workshops")
public class InstructorDashboardController {
    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    public InstructorDashboardController(WorkshopService workshopService,
                                         RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @Getter
    @AllArgsConstructor
    public static class WorkshopStats {
        private Workshop workshop;
        private int registrationsCount;
        private int reservedSeats;
    }

    @GetMapping
    public String getMyWorkshops(@RequestParam(required = false) String errorMessage,
                                 HttpServletRequest request,
                                 Model model) {
        List<WorkshopStats> stats = workshopService.findAllByInstructorUsername(request.getRemoteUser())
                .stream()
                .map(w -> {
                    List<Registration> registrations = registrationService.findAllByWorkshopId(w.getId());
                    int reserved = registrations.stream().mapToInt(Registration::getNumberOfSeats).sum();
                    return new WorkshopStats(w, registrations.size(), reserved);
                })
                .toList();

        model.addAttribute("stats", stats);
        model.addAttribute("errorMessage", errorMessage);
        return "myWorkshops";
    }

    @GetMapping("/{id}/participants")
    public String getParticipants(@PathVariable Long id, HttpServletRequest request, Model model) {
        Optional<Workshop> workshop = workshopService.findById(id);
        if (workshop.isEmpty()) {
            return "redirect:/my-workshops?errorMessage=WorkshopNotFound";
        }

        if (!workshopService.canEdit(id, request.getRemoteUser(), false)) {
            throw new AccessDeniedException("You can see participants only for your own workshops");
        }

        model.addAttribute("workshop", workshop.get());
        model.addAttribute("registrations", registrationService.findAllByWorkshopId(id));
        return "workshopParticipants";
    }
}