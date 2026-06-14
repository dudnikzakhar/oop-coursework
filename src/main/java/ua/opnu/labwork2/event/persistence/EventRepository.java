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

    long countByDateAfter(java.time.LocalDate date);
    long countByDateBefore(java.time.LocalDate date);

    @org.springframework.data.jpa.repository.Query("SELECT e FROM Event e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    java.util.List<ua.opnu.labwork2.event.model.Event> searchBasic(@org.springframework.data.repository.query.Param("query") String query);

    @org.springframework.data.jpa.repository.Query("SELECT e FROM Event e WHERE (LOWER(e.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', :query, '%'))) AND e.date = :date AND LOWER(e.location) LIKE LOWER(CONCAT('%', :location, '%'))")
    java.util.List<ua.opnu.labwork2.event.model.Event> searchAdvanced(@org.springframework.data.repository.query.Param("query") String query, @org.springframework.data.repository.query.Param("date") java.time.LocalDate date, @org.springframework.data.repository.query.Param("location") String location);
}
