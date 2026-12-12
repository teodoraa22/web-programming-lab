package mk.ukim.finki.wp.lab.service.impl;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;

    @Override
    @Transactional
    public Registration register(String workshopTitle, String participantName, String participantEmail,
                                 int numberOfSeats, String username) {
        if (workshopTitle == null || workshopTitle.isEmpty() || participantName == null || participantName.isEmpty()
                || participantEmail == null || participantEmail.isEmpty()
                || numberOfSeats < 1) {
            throw new IllegalArgumentException("Invalid input parameters");
        }

        Workshop workshop = workshopRepository.findByTitle(workshopTitle)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        if (registrationRepository.existsByUsernameAndWorkshop_Id(username, workshop.getId())) {
            throw new IllegalArgumentException("Already registered for this workshop");
        }

        if (numberOfSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        workshop.setCapacity(workshop.getCapacity() - numberOfSeats);

        Registration registration = new Registration(workshop, participantName, participantEmail, numberOfSeats, username);
        return registrationRepository.save(registration);
    }

    @Override
    public List<Registration> listAll() {
        return registrationRepository.findAll();
    }

    @Override
    public List<Registration> findAllByUsername(String username) {
        return registrationRepository.findAllByUsername(username);
    }

    @Override
    @Transactional
    public void cancel(Long registrationId, String username) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));

        if (registration.getUsername() == null || !registration.getUsername().equals(username)) {
            throw new AccessDeniedException("You can cancel only your own registrations");
        }

        Workshop workshop = registration.getWorkshop();
        workshop.setCapacity(workshop.getCapacity() + registration.getNumberOfSeats());
        workshopRepository.save(workshop);
        registrationRepository.delete(registration);
    }

    @Override
    public List<Registration> findAllByWorkshopId(Long workshopId) {
        return registrationRepository.findAllByWorkshop_Id(workshopId);
    }
}
