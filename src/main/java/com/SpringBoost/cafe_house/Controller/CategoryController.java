package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Model.CategoryBean;
import com.SpringBoost.cafe_house.Model.MenuBean;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import com.SpringBoost.cafe_house.Service.CategoryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/categories")
public class CategoryController {
    @Autowired
    private MenuRepo menurepo;
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping
    public String listCategoriess(Model model) {
        List<CategoryBean> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("category", new CategoryBean()); // For the form
        return "categories/list";
    }
    
    // Display all categories
    @GetMapping("/showcat")
    public String listCategories(Model model) {
        List<CategoryBean> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("category", new CategoryBean()); // For the form
        return "categories/list";
    }

    // Show form for adding new category
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("category", new CategoryBean());
        return "categories/add";
    }

    // Handle form submission for adding new category
    @PostMapping("/add")
    public String addCategory(@ModelAttribute CategoryBean category, 
                             RedirectAttributes redirectAttributes) {
        try {
            // Check if category name is unique
            if (!categoryService.isCategoryNameUnique(category.getName())) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Category name already exists!");
                return "redirect:/categories/add";
            }
            
            category.setDelete(false); // Ensure new categories are not deleted
            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Category added successfully!");
            return "redirect:/categories";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error adding category: " + e.getMessage());
            return "redirect:/categories/add";
        }
    }

    // Handle form submission from list page
    @PostMapping("/save")
    public String saveCategory(@ModelAttribute CategoryBean category, 
                              RedirectAttributes redirectAttributes) {
        try {
            // For new categories, check if name is unique
            if (category.getId() == 0 && !categoryService.isCategoryNameUnique(category.getName())) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Category name already exists!");
                return "redirect:/categories";
            }
            
            // For existing categories, check if name is unique excluding current category
            if (category.getId() != 0 && !categoryService.isCategoryNameUnique(category.getName(), category.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Category name already exists!");
                return "redirect:/categories";
            }
            
            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Category saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error saving category: " + e.getMessage());
        }
        return "redirect:/categories";
    }

    // Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") int id, Model model, RedirectAttributes redirectAttributes) {
        CategoryBean category = categoryService.getCategoryById(id);
        if (category != null) {
            model.addAttribute("category", category);
            return "categories/edit";
        }
        redirectAttributes.addFlashAttribute("errorMessage", "Category not found!");
        return "redirect:/categories";
    }

    // Handle update - MODIFIED to return JSON response
    @PostMapping("/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateCategory(@ModelAttribute CategoryBean category) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Check if category name is unique excluding current category
            if (!categoryService.isCategoryNameUnique(category.getName(), category.getId())) {
                response.put("success", false);
                response.put("message", "Category name already exists! Please use a unique name.");
                return ResponseEntity.badRequest().body(response);
            }
            
            categoryService.saveCategory(category);
            response.put("success", true);
            response.put("message", "Category updated successfully!");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error updating category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // NEW: Check category name uniqueness endpoint for AJAX
    @GetMapping("/check-unique")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkCategoryUnique(
            @RequestParam String name, 
            @RequestParam(required = false) Integer id) {
        
        Map<String, Object> response = new HashMap<>();
        boolean isUnique;
        
        if (id != null && id > 0) {
            isUnique = categoryService.isCategoryNameUnique(name, id);
        } else {
            isUnique = categoryService.isCategoryNameUnique(name);
        }
        
        response.put("unique", isUnique);
        response.put("message", isUnique ? "Name is available" : "Category name already exists");
        
        return ResponseEntity.ok(response);
    }

    // Delete category (soft delete)
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable("id") int id, 
                               RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Category deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error deleting category: " + e.getMessage());
        }
        return "redirect:/categories";
    }
    
    @GetMapping("/category/{id}/menu")
    public String viewMenusByCategory(@PathVariable("id") int categoryId, Model model) {
        List<MenuBean> menuList = menurepo.getMenusByCategory(categoryId);
        model.addAttribute("menuList", menuList);
        model.addAttribute("categoryId", categoryId); // MUST pass this
        return "menu-list";
    }
}