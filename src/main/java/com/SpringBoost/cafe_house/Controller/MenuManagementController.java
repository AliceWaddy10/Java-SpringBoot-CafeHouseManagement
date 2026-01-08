package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Model.MenuBean;
import com.SpringBoost.cafe_house.Model.MenuHasIngredientBean;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import com.SpringBoost.cafe_house.Repository.IngredientRepository;
import com.SpringBoost.cafe_house.Repository.MenuHasIngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/menus")
public class MenuManagementController {

    @Autowired
    private MenuRepo menuRepo;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private MenuHasIngredientRepository menuHasIngredientRepository;

    @GetMapping
    public String listAllMenus(Model model) {
        List<MenuBean> menus = menuRepo.getAllMenus();
        model.addAttribute("menus", menus);
        return "menu-management";
    }

    // Show add menu form with ingredients
    @GetMapping("/add")
    public String showAddMenuForm(Model model) {
        MenuBean menu = new MenuBean();
        model.addAttribute("menu", menu);
        model.addAttribute("allIngredients", ingredientRepository.getList());
        model.addAttribute("categories", menuRepo.getAllCategories());
        return "menu-add";
    }

    @PostMapping("/add")
    public String addMenu(@ModelAttribute MenuBean menu,
                         @RequestParam(value = "ingredientIds", required = false) List<Integer> ingredientIds,
                         @RequestParam("photos") MultipartFile file,
                         RedirectAttributes redirectAttributes) {
        try {
            // Handle file upload
            if (!file.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                // Save file and set photo path
                menu.setPhoto("/uploads/" + fileName);
            }

            // DON'T set is_delete here - let the repository handle it
            // menu.setIs_delete(false); // Remove this line

            // Save the menu and get the generated ID
            Integer generatedMenuId = menuRepo.saveMenu(menu);
            
            // Debug: Print the generated ID
            System.out.println("=== DEBUG: Generated Menu ID: " + generatedMenuId);
            System.out.println("=== DEBUG: Ingredient IDs to add: " + ingredientIds);

            // Save menu-ingredient relationships
            if (ingredientIds != null && !ingredientIds.isEmpty()) {
                for (Integer ingredientId : ingredientIds) {
                    if (ingredientId != null) {
                        MenuHasIngredientBean menuIngredient = new MenuHasIngredientBean();
                        menuIngredient.setMenuId(generatedMenuId);
                        menuIngredient.setIngredientId(ingredientId);
                        menuHasIngredientRepository.save(menuIngredient);
                        
                        // Debug: Print each relationship
                        System.out.println("=== DEBUG: Saving relationship - Menu: " + generatedMenuId + " -> Ingredient: " + ingredientId);
                    }
                }
            }

            redirectAttributes.addFlashAttribute("successMsg", "Menu added successfully!");
            return "redirect:/admin/menus";

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error adding menu: " + e.getMessage());
            return "redirect:/admin/menus/add";
        }
    }

 // Show edit menu form
    @GetMapping("/edit/{id}")
    public String showEditMenuForm(@PathVariable Integer id, Model model) {
        MenuBean menu = menuRepo.getById(id);
        List<MenuHasIngredientBean> currentIngredients = menuHasIngredientRepository.findByMenuId(id);
        
        model.addAttribute("menu", menu);
        model.addAttribute("allIngredients", ingredientRepository.getList());
        model.addAttribute("currentIngredients", currentIngredients);
        model.addAttribute("categories", menuRepo.getAllCategories());
        
        return "menu-edit";
    }

    // Update menu with ingredients
    @PostMapping("/update/{id}")
    public String updateMenu(@PathVariable Integer id,
                            @ModelAttribute MenuBean menu,
                            @RequestParam(value = "ingredientIds", required = false) List<Integer> ingredientIds,
                            @RequestParam(value = "photos", required = false) MultipartFile file,
                            RedirectAttributes redirectAttributes) {
        try {
            menu.setId(id);
            
            // Handle file upload if new file provided
            if (file != null && !file.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                // Save file and set photo path
                menu.setPhoto("/uploads/" + fileName);
            } else {
                // Keep existing photo if no new file uploaded
                MenuBean existingMenu = menuRepo.getById(id);
                menu.setPhoto(existingMenu.getPhoto());
            }

            // Update menu
            menuRepo.updateMenu(menu);

            // Update ingredients - first remove existing, then add new
            menuHasIngredientRepository.deleteByMenuId(id);
            
            if (ingredientIds != null) {
                for (Integer ingredientId : ingredientIds) {
                    if (ingredientId != null) {
                        MenuHasIngredientBean menuIngredient = new MenuHasIngredientBean();
                        menuIngredient.setMenuId(id);
                        menuIngredient.setIngredientId(ingredientId);
                        menuHasIngredientRepository.save(menuIngredient);
                    }
                }
            }

            redirectAttributes.addFlashAttribute("successMsg", "Menu updated successfully!");
            return "redirect:/admin/menus";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating menu: " + e.getMessage());
            return "redirect:/admin/menus/edit/" + id;
        }
    }

    // Delete menu
    @PostMapping("/delete/{id}")
    public String deleteMenu(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            // First delete menu-ingredient relationships
            menuHasIngredientRepository.deleteByMenuId(id);
            // Then delete the menu (soft delete)
            menuRepo.deleteMenu(id);
            
            redirectAttributes.addFlashAttribute("successMsg", "Menu deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error deleting menu: " + e.getMessage());
        }
        return "redirect:/admin/menus";
    }
}