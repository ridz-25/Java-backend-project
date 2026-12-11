
package src.service;

import java.util.List;
import java.util.Optional;

import src.dao.CategoryDAO;
import src.dao.impl.CategoryDAOImpl;
import src.model.Category;
import src.util.ValidationUtil;

public class CategoryService {

    private final CategoryDAO categoryDAO;

    public CategoryService() {
        this.categoryDAO = new CategoryDAOImpl();
    }

    // Check duplicate category name
    private boolean isDuplicateCategory(String name) {

        for (Category category : categoryDAO.getAllCategories()) {

            if (category.getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }

        return false;
    }

    // Add new category
    public Category addCategory(String name, String description) {

        if (ValidationUtil.isEmpty(name)) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty.");
        }

        if (ValidationUtil.isEmpty(description)) {
            throw new IllegalArgumentException(
                    "Category description cannot be empty.");
        }

        if (isDuplicateCategory(name)) {
            throw new IllegalArgumentException(
                    "Category already exists.");
        }

        Category category = new Category(
                0,
                name.trim(),
                description.trim()
        );

        if (!categoryDAO.saveCategory(category)) {
            throw new RuntimeException("Could not save category.");
        }

        // Retrieve the saved category with its database-generated ID
        for (Category savedCategory : categoryDAO.getAllCategories()) {

            if (savedCategory.getName().equalsIgnoreCase(name.trim())) {
                return savedCategory;
            }
        }

        throw new RuntimeException(
                "Category saved but could not be retrieved.");
    }

    // Find category using ID
    public Category getCategoryById(int categoryId) {

        Optional<Category> category =
                categoryDAO.getCategoryById(categoryId);

        return category.orElse(null);
    }

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    // Update category
    public boolean updateCategory(
            int categoryId,
            String name,
            String description) {

        Category category = getCategoryById(categoryId);

        if (category == null ||
            ValidationUtil.isEmpty(name) ||
            ValidationUtil.isEmpty(description)) {

            return false;
        }

        for (Category existing : categoryDAO.getAllCategories()) {

            if (existing.getCategoryId() != categoryId &&
                existing.getName().equalsIgnoreCase(name.trim())) {

                return false;
            }
        }

        category.updateCategoryName(
                name.trim(),
                description.trim()
        );

        return categoryDAO.updateCategory(category);
    }

    // Delete category
    public boolean deleteCategory(int categoryId) {

        Category category = getCategoryById(categoryId);

        if (category == null) {
            return false;
        }

        return categoryDAO.deleteCategory(categoryId);
    }
}
