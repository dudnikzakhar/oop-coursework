package ua.opnu.labwork2.participant.dto;

import org.mapstruct.Mapper;
import ua.opnu.labwork2.GlobalMapperConfig;
import ua.opnu.labwork2.participant.model.Participant;

@Mapper(config = GlobalMapperConfig.class)
public interface ParticipantMapper {

    Participant toEntity(ParticipantCreateRequestDTO dto);

    Participant toEntity(ParticipantUpdateRequestDTO dto);

    ParticipantResponse toResponse(Participant participant);
}