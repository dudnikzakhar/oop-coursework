package ua.opnu.labwork2.event.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.category.model.Category;
import ua.opnu.labwork2.category.persistence.CategoryRepository;
import ua.opnu.labwork2.event.dto.EventCreateRequestDTO;
import ua.opnu.labwork2.event.dto.EventMapper;
import ua.opnu.labwork2.event.dto.EventResponse;
import ua.opnu.labwork2.event.dto.EventUpdateRequestDTO;
import ua.opnu.labwork2.event.model.Event;
import ua.opnu.labwork2.event.persistence.EventRepository;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.organizer.model.Organizer;
import ua.opnu.labwork2.organizer.persistence.OrganizerRepository;
import ua.opnu.labwork2.participant.dto.ParticipantMapper;
import ua.opnu.labwork2.participant.dto.ParticipantResponse;
import ua.opnu.labwork2.participant.persistence.ParticipantRepository;
import ua.opnu.labwork2.registration.dto.RegistrationMapper;
import ua.opnu.labwork2.registration.dto.RegistrationResponse;
import ua.opnu.labwork2.registration.persistence.RegistrationRepository;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;
    private final CategoryRepository categoryRepository;
    private final RegistrationRepository registrationRepository;
    private final EventMapper eventMapper;
    private final ParticipantMapper participantMapper;
    private final RegistrationMapper registrationMapper;
    private final OrganizerRepository organizerRepository;

    @Autowired
    public EventService(EventRepository eventRepository, ParticipantRepository participantRepository,
                        CategoryRepository categoryRepository, RegistrationRepository registrationRepository, EventMapper eventMapper,
                        ParticipantMapper participantMapper, RegistrationMapper registrationMapper, OrganizerRepository organizerRepository) {
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
        this.categoryRepository = categoryRepository;
        this.registrationRepository = registrationRepository;
        this.eventMapper = eventMapper;
        this.participantMapper = participantMapper;
        this.registrationMapper = registrationMapper;
        this.organizerRepository = organizerRepository;
    }

    public EventResponse addEvent(EventCreateRequestDTO eventCreateRequestDTO) {
        Event event = eventMapper.toEntity(eventCreateRequestDTO);
        Organizer organizer = organizerRepository.findById(eventCreateRequestDTO.getOrganizerId())
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + eventCreateRequestDTO.getOrganizerId()));

        event.setOrganizer(organizer);

        Event savedEvent = eventRepository.save(event);
        return eventMapper.toResponse(savedEvent);
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream().map(eventMapper::toResponse).toList();
    }

    public Optional<EventResponse> getEventById(Long id) {
        return eventRepository.findById(id).map(eventMapper::toResponse);
    }

    public EventResponse updateEvent(EventUpdateRequestDTO eventUpdateRequestDTO, Long id) {
        eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        Event newEvent = eventMapper.toEntity(eventUpdateRequestDTO);
        newEvent.setId(id);

        Organizer organizer = organizerRepository.findById(eventUpdateRequestDTO.getOrganizerId())
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + eventUpdateRequestDTO.getOrganizerId()));
        newEvent.setOrganizer(organizer);

        Event savedEvent = eventRepository.save(newEvent);
        return eventMapper.toResponse(savedEvent);
    }

    public EventResponse deleteEvent(Long id) {
        Event temp = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (registrationRepository.existsByEvent_Id(id)) {
            throw new ConflictOperationException("Cannot delete event because it has active registrations");
        }
        eventRepository.delete(temp);
        return eventMapper.toResponse(temp);
    }

    public List<ParticipantResponse> getParticipantsByEventId(Long id) {
        eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return participantRepository.findByRegistrations_Event_Id(id).stream().map(participantMapper::toResponse).toList();
    }

    public List<EventResponse> getEventsByCategoryId(Long id) {
        return eventRepository.findByCategories_Id(id).stream().map(eventMapper::toResponse).toList();
    }

    public List<RegistrationResponse> getRegistrationsByEventId(Long id) {
        eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return registrationRepository.findByEvent_Id(id).stream().map(registrationMapper::toResponse).toList();
    }

    public EventResponse addCategoryToEvent(Long eventId, Long categoryId) {
        Event existingEvent = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        existingEvent.getCategories().add(existingCategory);
        existingCategory.getEvents().add(existingEvent);
        Event savedEvent = eventRepository.save(existingEvent);
        return eventMapper.toResponse(savedEvent);
    }

    public EventResponse removeCategoryFromEvent(Long eventId, Long categoryId) {
        Event existingEvent = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        existingEvent.getCategories().remove(existingCategory);
        existingCategory.getEvents().remove(existingEvent);
        Event savedEvent = eventRepository.save(existingEvent);
        return eventMapper.toResponse(savedEvent);
    }
}