package ua.opnu.labwork2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.dto.CategoryCountDTO;
import ua.opnu.labwork2.event.persistence.EventRepository;
import ua.opnu.labwork2.participant.persistence.ParticipantRepository;
import ua.opnu.labwork2.category.persistence.CategoryRepository;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public AnalyticsController(EventRepository eventRepository, ParticipantRepository participantRepository, CategoryRepository categoryRepository) {
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/events/count")
    public ResponseEntity<Long> getEventsCount() {
        return ResponseEntity.ok(eventRepository.count());
    }

    @GetMapping("/participants/count")
    public ResponseEntity<Long> getParticipantsCount() {
        return ResponseEntity.ok(participantRepository.count());
    }

    @GetMapping("/events/upcoming")
    public ResponseEntity<Long> getUpcomingEventsCount() {
        return ResponseEntity.ok(eventRepository.countByDateAfter(LocalDate.now()));
    }

    @GetMapping("/events/past")
    public ResponseEntity<Long> getPastEventsCount() {
        return ResponseEntity.ok(eventRepository.countByDateBefore(LocalDate.now()));
    }

    @GetMapping("/events/by-category")
    public ResponseEntity<List<CategoryCountDTO>> getEventsByCategory() {
        return ResponseEntity.ok(categoryRepository.countEventsByCategory());
    }
}