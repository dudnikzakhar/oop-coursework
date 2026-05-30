package ua.opnu.labwork2.organizer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.event.dto.EventMapper;
import ua.opnu.labwork2.event.dto.EventResponse;
import ua.opnu.labwork2.event.persistence.EventRepository;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.organizer.dto.OrganizerCreateRequestDTO;
import ua.opnu.labwork2.organizer.dto.OrganizerMapper;
import ua.opnu.labwork2.organizer.dto.OrganizerResponse;
import ua.opnu.labwork2.organizer.dto.OrganizerUpdateRequestDTO;
import ua.opnu.labwork2.organizer.model.Organizer;
import ua.opnu.labwork2.organizer.persistence.OrganizerRepository;

import java.util.List;
import java.util.Optional;

@Service
public class OrganizerService {
    private final OrganizerRepository organizerRepository;
    private final EventRepository eventRepository;
    private final OrganizerMapper organizerMapper;
    private final EventMapper eventMapper;

    @Autowired
    public OrganizerService(OrganizerRepository organizerRepository, EventRepository eventRepository,
                            OrganizerMapper organizerMapper,
                            EventMapper eventMapper) {
        this.organizerRepository = organizerRepository;
        this.eventRepository = eventRepository;
        this.organizerMapper = organizerMapper;
        this.eventMapper = eventMapper;
    }

    public OrganizerResponse addOrganizer(OrganizerCreateRequestDTO dto) {
        if (organizerRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Organizer with email " + dto.getEmail() + " already exists");
        }
        Organizer organizer = organizerMapper.toEntity(dto);
        return organizerMapper.toResponse(organizerRepository.save(organizer));
    }

    public List<OrganizerResponse> getAllOrganizers() {
        return organizerRepository.findAll().stream().map(organizerMapper::toResponse).toList();
    }

    public Optional<OrganizerResponse> getOrganizerById(Long id) {
        return organizerRepository.findById(id).map(organizerMapper::toResponse);
    }

    public OrganizerResponse updateOrganization(OrganizerUpdateRequestDTO organizerUpdateRequestDTO, Long id) {
        organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + id));

        Organizer organizerToUpdate = organizerMapper.toEntity(organizerUpdateRequestDTO);
        organizerToUpdate.setId(id);
        Organizer savedOrganizer = organizerRepository.save(organizerToUpdate);
        return organizerMapper.toResponse(savedOrganizer);
    }

    public OrganizerResponse deleteOrganizer(Long id) {
        Organizer temp = organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        if (eventRepository.existsByOrganizer_Id(id)) {
            throw new ConflictOperationException("Cannot delete organizer because they have active events");
        }
        organizerRepository.delete(temp);
        return organizerMapper.toResponse(temp);
    }

    public List<EventResponse> getEventsByOrgId(Long id) {
        organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + id));

        return eventRepository.findByOrganizer_Id(id).stream().map(eventMapper::toResponse).toList();
    }
}