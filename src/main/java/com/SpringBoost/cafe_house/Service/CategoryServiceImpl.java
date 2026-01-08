package com.SpringBoost.cafe_house.Service;

import com.SpringBoost.cafe_house.Model.CategoryBean;
import com.SpringBoost.cafe_house.Repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public List<CategoryBean> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public CategoryBean getCategoryById(int id) {
        return categoryRepository.findById(id);
    }

    @Override
    public CategoryBean saveCategory(CategoryBean category) {
        // Ensure is_delete is set to false for new categories
        if (category.getId() == 0) {
            category.setDelete(false);
        }
        return categoryRepository.save(category);
    }

    @Override
    public void deleteCategory(int id) {
        categoryRepository.deleteById(id);
    }

    @Override
    public boolean isCategoryNameUnique(String name) {
        return !categoryRepository.existsByName(name);
    }

    @Override
    public boolean isCategoryNameUnique(String name, int id) {
        return !categoryRepository.existsByNameAndIdNot(name, id);
    }
    
   //new 
    @Override
    public List<CategoryBean> getDeletedCategories() {
        return categoryRepository.getDeletedCategories();
    }

    @Override
    public int restoreCategory(int id) {
        return categoryRepository.restoreCategory(id);
    }
}

