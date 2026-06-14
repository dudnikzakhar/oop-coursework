package ua.opnu.labwork2.event.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.opnu.labwork2.GlobalMapperConfig;
import ua.opnu.labwork2.event.model.Event;

@Mapper(config = GlobalMapperConfig.class)
public interface EventMapper {
    Event toEntity(EventCreateRequestDTO dto);
    Event toEntity(EventUpdateRequestDTO dto);
    @Mapping(source = "organizer.id", target = "organizerId")
    EventResponse toResponse(Event event);
}
