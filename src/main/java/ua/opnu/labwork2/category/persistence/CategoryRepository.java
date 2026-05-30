package ua.opnu.labwork2.category.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.category.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}