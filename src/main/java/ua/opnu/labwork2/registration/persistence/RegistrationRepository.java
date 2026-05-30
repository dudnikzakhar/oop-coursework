package ua.opnu.labwork2.registration.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.registration.model.Registration;

import java.util.List;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByEvent_Id(Long id);
    boolean existsByParticipant_IdAndEvent_Id(Long participantId, Long eventId);
    boolean existsByEvent_Id(Long eventId);
    boolean existsByParticipant_Id(Long participantId);
}