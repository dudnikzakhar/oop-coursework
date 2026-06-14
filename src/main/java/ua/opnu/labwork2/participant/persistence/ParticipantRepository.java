package ua.opnu.labwork2.participant.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.participant.model.Participant;

import java.util.List;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    List<Participant> findByRegistrations_Event_Id(Long id);
    boolean existsByEmail(String email);

    @org.springframework.data.jpa.repository.Query("SELECT p FROM Participant p WHERE LOWER(p.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    java.util.List<ua.opnu.labwork2.participant.model.Participant> searchParticipants(@org.springframework.data.repository.query.Param("query") String query);
}