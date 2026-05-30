package ua.opnu.labwork2.organizer.dto;

import org.mapstruct.Mapper;
import ua.opnu.labwork2.GlobalMapperConfig;
import ua.opnu.labwork2.organizer.model.Organizer;

@Mapper(config = GlobalMapperConfig.class)
public interface OrganizerMapper {
    Organizer toEntity(OrganizerCreateRequestDTO dto);
    Organizer toEntity(OrganizerUpdateRequestDTO dto);
    OrganizerResponse toResponse(Organizer organizer);
}