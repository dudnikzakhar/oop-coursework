package ua.opnu.labwork2.registration.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.event.model.Event;
import ua.opnu.labwork2.event.persistence.EventRepository;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.participant.model.Participant;
import ua.opnu.labwork2.participant.persistence.ParticipantRepository;
import ua.opnu.labwork2.registration.dto.RegistrationCreateRequestDTO;
import ua.opnu.labwork2.registration.dto.RegistrationMapper;
import ua.opnu.labwork2.registration.dto.RegistrationResponse;
import ua.opnu.labwork2.registration.dto.RegistrationStatusUpdateRequestDTO;
import ua.opnu.labwork2.registration.model.Registration;
import ua.opnu.labwork2.registration.persistence.RegistrationRepository;

import java.util.List;
import java.util.Optional;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final ParticipantRepository participantRepository;
    private final EventRepository eventRepository;
    private final RegistrationMapper registrationMapper;

    @Autowired
    public RegistrationService(RegistrationRepository registrationRepository,
                               RegistrationMapper registrationMapper, ParticipantRepository participantRepository,
                               EventRepository eventRepository) {
        this.registrationRepository = registrationRepository;
        this.registrationMapper = registrationMapper;
        this.participantRepository = participantRepository;
        this.eventRepository = eventRepository;
    }

    public RegistrationResponse addRegistration(RegistrationCreateRequestDTO registrationCreateRequestDTO) {
        Long participantId = registrationCreateRequestDTO.getParticipantId();
        Long eventId = registrationCreateRequestDTO.getEventId();

        if (registrationRepository.existsByParticipant_IdAndEvent_Id(participantId, eventId)) {
            throw new DuplicateResourceException("Participant is already registered for this event");
        }

        Registration registration = registrationMapper.toEntity(registrationCreateRequestDTO);

        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + participantId));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        registration.setParticipant(participant);
        registration.setEvent(event);
        Registration savedRegistration = registrationRepository.save(registration);
        return registrationMapper.toResponse(savedRegistration);
    }

    public List<RegistrationResponse> getAllRegistrations() {
        return registrationRepository.findAll().stream().map(registrationMapper::toResponse).toList();
    }

    public Optional<RegistrationResponse> getRegistrationById(Long id) {
        return registrationRepository.findById(id).map(registrationMapper::toResponse);
    }

    public RegistrationResponse updateRegistrationStatus(RegistrationStatusUpdateRequestDTO statusDTO, Long id) {
        Registration existingRegistration = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        existingRegistration.setStatus(statusDTO.getStatus());
        Registration savedRegistration = registrationRepository.save(existingRegistration);
        return registrationMapper.toResponse(savedRegistration);
    }

    public RegistrationResponse deleteRegistration(Long id) {
        Registration temp = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        registrationRepository.delete(temp);
        return registrationMapper.toResponse(temp);
    }
}