package com.SpringBoost.cafe_house.Service;

import com.SpringBoost.cafe_house.Model.CategoryBean;
import java.util.List;

public interface CategoryService {
    List<CategoryBean> getAllCategories();
    CategoryBean getCategoryById(int id);
    CategoryBean saveCategory(CategoryBean category); // Make sure this matches exactly
    void deleteCategory(int id);
    boolean isCategoryNameUnique(String name);
    boolean isCategoryNameUnique(String name, int id);
	//new
    List<CategoryBean> getDeletedCategories(); // fetch deleted categories

    int restoreCategory(int id);   
}
