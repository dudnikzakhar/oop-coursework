package ua.opnu.labwork2.category.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.category.dto.CategoryCreateRequestDTO;
import ua.opnu.labwork2.category.dto.CategoryMapper;
import ua.opnu.labwork2.category.dto.CategoryResponse;
import ua.opnu.labwork2.category.dto.CategoryUpdateRequestDTO;
import ua.opnu.labwork2.category.model.Category;
import ua.opnu.labwork2.category.persistence.CategoryRepository;
import ua.opnu.labwork2.event.persistence.EventRepository;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final EventRepository eventRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper,
                           EventRepository eventRepository) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.eventRepository = eventRepository;
    }

    public CategoryResponse addCategory(CategoryCreateRequestDTO categoryCreateRequestDTO) {
        Category category = categoryMapper.toEntity(categoryCreateRequestDTO);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(savedCategory);
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream().map(categoryMapper::toResponse).toList();
    }

    public Optional<CategoryResponse> getCategoryById(Long id) {
        return categoryRepository.findById(id).map(categoryMapper::toResponse);
    }

    public CategoryResponse updateCategory(CategoryUpdateRequestDTO categoryUpdateRequestDTO, Long id) {
        categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        Category categoryToUpdate = categoryMapper.toEntity(categoryUpdateRequestDTO);
        categoryToUpdate.setId(id);
        Category savedCategory = categoryRepository.save(categoryToUpdate);
        return categoryMapper.toResponse(savedCategory);
    }

    public CategoryResponse deleteCategory(Long id) {
        Category temp = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (eventRepository.existsByCategories_Id(id)) {
            throw new ConflictOperationException("Cannot delete category because it is assigned to events");
        }
        categoryRepository.delete(temp);
        return categoryMapper.toResponse(temp);
    }
}