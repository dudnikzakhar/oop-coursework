package ua.opnu.labwork2.category.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.category.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT new ua.opnu.labwork2.dto.CategoryCountDTO(c.name, COUNT(e)) FROM Category c LEFT JOIN c.events e GROUP BY c.name")
    java.util.List<ua.opnu.labwork2.dto.CategoryCountDTO> countEventsByCategory();
}