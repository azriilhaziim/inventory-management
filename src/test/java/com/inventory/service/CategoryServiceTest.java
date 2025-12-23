package com.inventory.service.impl;

import com.inventory.dto.CategoryDTO;
import com.inventory.entity.Category;
import com.inventory.exception.BadRequestException;
import com.inventory.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void createCategory() {
        CategoryDTO categoryDTO = new CategoryDTO(null, "Stationary", "Alat tulis");
        Category category = new Category(1L, "Stationary", "Alat tulis");
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);

        assertNotNull(createdCategory);
        assertEquals(1L, createdCategory.getId());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void getCategoryById() {
        Category category = new Category(1L, "Stationary", "Alat tulis");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        CategoryDTO foundCategory = categoryService.getCategoryById(1L);

        assertNotNull(foundCategory);
        assertEquals("Stationary", foundCategory.getName());
    }

    @Test
    void getCategoryById_NotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> categoryService.getCategoryById(1L));
    }

    @Test
    void getAllCategories() {
        Category category = new Category(1L, "Stationary", "Alat tulis");
        when(categoryRepository.findAll()).thenReturn(Collections.singletonList(category));

        List<CategoryDTO> categories = categoryService.getAllCategories();

        assertNotNull(categories);
        assertEquals(1, categories.size());
        assertEquals("Stationary", categories.get(0).getName());
    }

    @Test
    void updateCategory() {
        Category existingCategory = new Category(1L, "Stationary", "Alat tulis");
        CategoryDTO updatedDTO = new CategoryDTO(1L, "Updated Stationary", "Updated alat tulis");
        Category updatedCategory = new Category(1L, "Updated Stationary", "Updated alat tulis");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(updatedCategory);

        CategoryDTO result = categoryService.updateCategory(1L, updatedDTO);

        assertNotNull(result);
        assertEquals("Updated Stationary", result.getName());
    }

    @Test
    void deleteCategory() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        doNothing().when(categoryRepository).deleteById(1L);

        assertDoesNotThrow(() -> categoryService.deleteCategory(1L));
        verify(categoryRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteCategory_NotFound() {
        when(categoryRepository.existsById(1L)).thenReturn(false);
        assertThrows(BadRequestException.class, () -> categoryService.deleteCategory(1L));
    }
}