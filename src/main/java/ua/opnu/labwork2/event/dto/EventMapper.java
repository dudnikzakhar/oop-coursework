package ua.opnu.labwork2.event.dto;

import org.mapstruct.Mapper;
import ua.opnu.labwork2.GlobalMapperConfig;
import ua.opnu.labwork2.event.model.Event;

@Mapper(config = GlobalMapperConfig.class)
public interface EventMapper {
    Event toEntity(EventCreateRequestDTO dto);
    Event toEntity(EventUpdateRequestDTO dto);
    EventResponse toResponse(Event event);
}
