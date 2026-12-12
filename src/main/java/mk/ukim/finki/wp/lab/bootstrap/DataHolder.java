package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository,
                      WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {
        if (instructorRepository.count() == 0) {
            instructorRepository.save(new Instructor("Ana", "Petrovska", "ana.petrovska@example.com", "Art & Crafts", "ana.petrovska"));
            instructorRepository.save(new Instructor("Marko", "Trajkovski", "marko.trajkovski@example.com", "Cooking & Drinks", "marko.trajkovski"));
            instructorRepository.save(new Instructor("Elena", "Stojanova", "elena.stojanova@example.com", "Photography", "elena.stojanova"));
        }

        if (workshopRepository.count() == 0) {
            List<Instructor> instructors = instructorRepository.findAll(Sort.by("id"));

            workshopRepository.save(new Workshop("Paint and Wine", "Art", 1200, 15, instructors.get(0)));
            workshopRepository.save(new Workshop("Cookie Decoration", "Cooking", 800, 12, instructors.get(1)));
            workshopRepository.save(new Workshop("Candle Making", "Crafts", 1500, 8, instructors.get(0)));
            workshopRepository.save(new Workshop("Cocktail Making", "Drinks", 1300, 10, instructors.get(1)));
            workshopRepository.save(new Workshop("Sushi Rolling", "Cooking", 1600, 2, instructors.get(1)));
            workshopRepository.save(new Workshop("Latte Art", "Drinks", 1000, 0, instructors.get(1)));
            workshopRepository.save(new Workshop("Flower Arrangement", "Crafts", 1100, 6, instructors.get(0)));
            workshopRepository.save(new Workshop("Portrait Photography", "Photography", 2000, 9, instructors.get(2)));
            workshopRepository.save(new Workshop("Pottery for Beginners", "Crafts", 900, 5, instructors.get(0)));
            workshopRepository.save(new Workshop("Woodworking Basics", "Crafts", 500, 4, instructors.get(2)));
        }
    }
}