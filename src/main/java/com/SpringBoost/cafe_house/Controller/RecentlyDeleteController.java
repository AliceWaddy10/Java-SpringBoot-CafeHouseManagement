package com.SpringBoost.cafe_house.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.GetMapping;

import com.SpringBoost.cafe_house.Repository.IngredientRepository;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import com.SpringBoost.cafe_house.Repository.TableRepository;
import com.SpringBoost.cafe_house.Repository.UserRepository;
import com.SpringBoost.cafe_house.Service.CategoryService;

@Controller
public class RecentlyDeleteController {

    @Autowired private TableRepository tableRepo;
    @Autowired private MenuRepo menuRepo;
    @Autowired private CategoryService categoryService;
    @Autowired private UserRepository userRepository;
    @Autowired private IngredientRepository ingredientRepository;
    // Page showing all recently deleted items
    @GetMapping("/admin/recentlyDelete") // use dash consistently
    public String recentlyDeletedPage(Model model) {
        model.addAttribute("deletedTables", tableRepo.findDeleted());
        model.addAttribute("deletedMenus", menuRepo.getDeletedMenus());
        model.addAttribute("deletedCategories", categoryService.getDeletedCategories());
        model.addAttribute("deletedUsers", userRepository.getDeletedUsers());
        model.addAttribute("deletedIngredients", ingredientRepository.findDeleted());
        return "recentlyDelete"; // Thymeleaf template
    }
 // Recall Menu -> go to menu page
    @PostMapping("/admin/menu/recall/{id}")
    public String recallMenu(@PathVariable int id) {
        menuRepo.restoreMenu(id);
        return "redirect:/admin/menus"; // adjust if your menu page URL is different
    }

    // Recall Table -> go back to deleted tables page
    @PostMapping("/admin/table/recall/{id}")
    public String recallTable(@PathVariable int id) {
        tableRepo.recallTable(id);
        return "redirect:/tables/list"; // active table list page
    }

    // Recall Category -> go back to category list
    @PostMapping("/admin/category/recall/{id}")
    public String recallCategory(@PathVariable int id) {
        categoryService.restoreCategory(id);
        return "redirect:/categories"; // adjust URL if different
    }

    // Recall User -> go back to user list
    @PostMapping("/admin/user/recall/{id}")
    public String recallUser(@PathVariable int id) {
        userRepository.restoreUser(id);
        return "redirect:/user/list"; // adjust URL if different
    }
    @PostMapping("/admin/ingredient/recall/{id}")
    public String recallIngredient(@PathVariable("id") int id, RedirectAttributes ra) {
        int rows = ingredientRepository.restore(id);
        ra.addFlashAttribute(rows > 0 ? "msg" : "errorMsg",
                rows > 0 ? "Ingredient restored." : "Nothing to restore.");
        return "redirect:/ingredient/ing-list";
    }
}
