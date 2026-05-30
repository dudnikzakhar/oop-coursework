package ua.opnu.labwork2.participant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.event.dto.EventMapper;
import ua.opnu.labwork2.event.dto.EventResponse;
import ua.opnu.labwork2.event.persistence.EventRepository;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.participant.dto.ParticipantCreateRequestDTO;
import ua.opnu.labwork2.participant.dto.ParticipantMapper;
import ua.opnu.labwork2.participant.dto.ParticipantResponse;
import ua.opnu.labwork2.participant.dto.ParticipantUpdateRequestDTO;
import ua.opnu.labwork2.participant.model.Participant;
import ua.opnu.labwork2.participant.persistence.ParticipantRepository;
import ua.opnu.labwork2.registration.persistence.RegistrationRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ParticipantService {

    private final ParticipantRepository participantRepository;
    private final EventRepository eventRepository;
    private final ParticipantMapper participantMapper;
    private final EventMapper eventMapper;
    private final RegistrationRepository registrationRepository;

    @Autowired
    public ParticipantService(ParticipantRepository participantRepository, EventRepository eventRepository,
                              ParticipantMapper participantMapper, EventMapper eventMapper,
                              RegistrationRepository registrationRepository) {
        this.participantRepository = participantRepository;
        this.eventRepository = eventRepository;
        this.participantMapper = participantMapper;
        this.eventMapper = eventMapper;
        this.registrationRepository = registrationRepository;
    }

    public ParticipantResponse addParticipant(ParticipantCreateRequestDTO dto) {
        if (participantRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Participant with email " + dto.getEmail() + " already exists");
        }
        Participant participant = participantMapper.toEntity(dto);
        return participantMapper.toResponse(participantRepository.save(participant));
    }

    public List<ParticipantResponse> getAllParticipants() {
        return participantRepository.findAll().stream().map(participantMapper::toResponse).toList();
    }

    public Optional<ParticipantResponse> getParticipantById(Long id) {
        return participantRepository.findById(id).map(participantMapper::toResponse);
    }

    public ParticipantResponse updateParticipant(ParticipantUpdateRequestDTO participantUpdateRequestDTO, Long id) {
        participantRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + id));

        Participant participantToUpdate = participantMapper.toEntity(participantUpdateRequestDTO);
        participantToUpdate.setId(id);
        Participant savedParticipant = participantRepository.save(participantToUpdate);
        return participantMapper.toResponse(savedParticipant);
    }

    public ParticipantResponse deleteParticipant(Long id) {
        Participant temp = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found"));

        if (registrationRepository.existsByParticipant_Id(id)) {
            throw new ConflictOperationException("Cannot delete participant because they are registered for events");
        }
        participantRepository.delete(temp);
        return participantMapper.toResponse(temp);
    }

    public List<EventResponse> getEventsByParticipantId(Long id) {
        participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + id));

        return eventRepository.findByRegistrations_Participant_Id(id).stream().map(eventMapper::toResponse).toList();
    }
}