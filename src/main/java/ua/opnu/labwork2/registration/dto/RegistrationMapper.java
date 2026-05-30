package ua.opnu.labwork2.registration.dto;

import org.mapstruct.Mapper;
import ua.opnu.labwork2.GlobalMapperConfig;
import ua.opnu.labwork2.registration.model.Registration;

@Mapper(config = GlobalMapperConfig.class)
public interface RegistrationMapper {
    Registration toEntity(RegistrationCreateRequestDTO dto);
    Registration toEntity(RegistrationUpdateRequestDTO dto);
    Registration toEntity(RegistrationStatusUpdateRequestDTO dto);
    RegistrationResponse toResponse(Registration registration);
}
