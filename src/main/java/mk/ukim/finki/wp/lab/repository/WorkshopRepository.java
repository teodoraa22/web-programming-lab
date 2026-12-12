package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    Optional<Workshop> findByTitle(String title);
    List<Workshop> findAllByInstructor_Id(Long instructorId);

    @Query("select w from Workshop w join w.ratings r group by w having avg(r) >= :minRating")
    List<Workshop> findAllByAvgRatingGreaterThan(@Param("minRating") Double minRating);
    List<Workshop> findAllByInstructor_Username(String username);
}