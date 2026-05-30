package ua.opnu.labwork2.category.dto;

import org.mapstruct.Mapper;
import ua.opnu.labwork2.GlobalMapperConfig;
import ua.opnu.labwork2.category.model.Category;

@Mapper(config = GlobalMapperConfig.class)
public interface CategoryMapper {

    Category toEntity(CategoryCreateRequestDTO dto);

    Category toEntity(CategoryUpdateRequestDTO dto);

    CategoryResponse toResponse(Category category);
}