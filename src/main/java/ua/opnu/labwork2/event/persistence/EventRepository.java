package ua.opnu.labwork2.event.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.event.model.Event;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOrganizer_Id(Long id);

    List<Event> findByRegistrations_Participant_Id(Long id);

    List<Event> findByCategories_Id(Long id);

    boolean existsByOrganizer_Id(Long organizerId);
    boolean existsByCategories_Id(Long categoryId);
}
