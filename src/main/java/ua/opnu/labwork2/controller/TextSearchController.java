package ua.opnu.labwork2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.event.dto.EventMapper;
import ua.opnu.labwork2.event.dto.EventResponse;
import ua.opnu.labwork2.event.persistence.EventRepository;
import ua.opnu.labwork2.participant.dto.ParticipantMapper;
import ua.opnu.labwork2.participant.dto.ParticipantResponse;
import ua.opnu.labwork2.participant.persistence.ParticipantRepository;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/search")
public class TextSearchController {

    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;
    private final EventMapper eventMapper;
    private final ParticipantMapper participantMapper;

    @Autowired
    public TextSearchController(EventRepository eventRepository, ParticipantRepository participantRepository, EventMapper eventMapper, ParticipantMapper participantMapper) {
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
        this.eventMapper = eventMapper;
        this.participantMapper = participantMapper;
    }

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> searchEvents(@RequestParam String query) {
        List<EventResponse> results = eventRepository.searchBasic(query)
                .stream().map(eventMapper::toResponse).toList();
        return ResponseEntity.ok(results);
    }

    @GetMapping("/events/advanced")
    public ResponseEntity<List<EventResponse>> searchEventsAdvanced(
            @RequestParam String query,
            @RequestParam LocalDate date,
            @RequestParam String location) {

        List<EventResponse> results = eventRepository.searchAdvanced(query, date, location)
                .stream().map(eventMapper::toResponse).toList();
        return ResponseEntity.ok(results);
    }

    @GetMapping("/participants")
    public ResponseEntity<List<ParticipantResponse>> searchParticipants(@RequestParam String query) {
        List<ParticipantResponse> results = participantRepository.searchParticipants(query)
                .stream().map(participantMapper::toResponse).toList();
        return ResponseEntity.ok(results);
    }
}