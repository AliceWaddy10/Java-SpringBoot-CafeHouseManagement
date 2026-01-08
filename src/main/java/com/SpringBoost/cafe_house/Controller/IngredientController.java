package com.SpringBoost.cafe_house.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.SpringBoost.cafe_house.Model.IngredientBean;
import com.SpringBoost.cafe_house.Repository.IngredientRepository;

@Controller
@RequestMapping("/ingredient")
public class IngredientController {

    @Autowired
    private IngredientRepository ingRepo;

    @GetMapping("/ing-add")
    public ModelAndView showIngredient(IngredientBean obj) {
        return new ModelAndView("ingredient/ingredient-add", "ingObj", obj);
    }

    @PostMapping("/ing-add")
    public String processIngre(@ModelAttribute("ingObj") IngredientBean obj,
                               RedirectAttributes ra) {
        int i = ingRepo.saveIngredient(obj);
        ra.addFlashAttribute(i != 0 ? "msg" : "errorMsg",
                i != 0 ? "Ingredient created." : "Failed to create ingredient.");
        return "redirect:/ingredient/ing-list";
    }

    /** UPDATED: supports case-insensitive DB search with query param ?q= */
    @GetMapping("/ing-list")
    public String listOfIng(@RequestParam(value = "q", required = false) String q, Model m) {
        String query = (q == null) ? "" : q.trim();

        List<IngredientBean> list = query.isEmpty()
                ? ingRepo.getList()
                : ingRepo.getListByNameContainsIgnoreCase(query);

        m.addAttribute("ingObj", list);
        m.addAttribute("q", query); // keep user's typed text in the input
        return "ingredient/ingredient-list";
    }

    @GetMapping("/ing-edit")
    public String getById(@RequestParam("id") Integer ingId, Model m, RedirectAttributes ra) {
        IngredientBean obj = ingRepo.getById(ingId);
        if (obj == null) {
            ra.addFlashAttribute("errorMsg", "Ingredient not found!");
            return "redirect:/ingredient/ing-list";
        }
        m.addAttribute("ingObj", obj);
        return "ingredient/ingredient-edit";
    }

    @PostMapping("/ing-update")
    public String updateIng(@ModelAttribute("ingObj") IngredientBean obj, RedirectAttributes ra) {
        int i = ingRepo.updateIngredient(obj);
        ra.addFlashAttribute(i != 0 ? "msg" : "errorMsg",
                i != 0 ? "Ingredient updated." : "Failed to update ingredient.");
        return "redirect:/ingredient/ing-list";
    }

    @PostMapping("/ing-delete")
    public String deleteIng(@RequestParam("id") Integer ingId, RedirectAttributes ra) {
        int i = ingRepo.deleteIng(ingId);
        ra.addFlashAttribute(i > 0 ? "msg" : "errorMsg",
            i > 0 ? "Ingredient moved to Recently Deleted." : "Record not found.");
        return "redirect:/ingredient/ing-list";
    }
}
