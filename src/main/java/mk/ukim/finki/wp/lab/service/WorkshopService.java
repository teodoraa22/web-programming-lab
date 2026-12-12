package mk.ukim.finki.wp.lab.service;

import mk.ukim.finki.wp.lab.model.Workshop;

import java.util.List;
import java.util.Optional;

public interface WorkshopService {
    List<Workshop> listAll();
    List<Workshop> search(String text, Double maxPrice);
    Optional<Workshop> findById(Long id);
    List<Workshop> findAllByInstructor(Long instructorId);
    Workshop create(String title, String category, Double price, Integer capacity, Long instructorId);
    Workshop update(Long id, String title, String category, Double price, Integer capacity, Long instructorId);
    void deleteById(Long id);
    Workshop addRating(Long workshopId, Double rating);
    List<Workshop> findAllByRatingGreaterThan(Double rating);
    boolean canEdit(Long workshopId, String remoteUser, boolean admin);
    List<Workshop> findAllByInstructorUsername(String username);
}
