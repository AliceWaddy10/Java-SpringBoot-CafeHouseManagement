package com.SpringBoost.cafe_house.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.SpringBoost.cafe_house.Model.SupplierBean;
import com.SpringBoost.cafe_house.Repository.SupplierRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/supplier")
public class SupplierController {

    @Autowired
    private SupplierRepository supRepo;

    /* Standalone add page (keep if you still use it from elsewhere) */
    @GetMapping("/sup-add")
    public ModelAndView supForm(SupplierBean obj) {
        return new ModelAndView("supplier/supplier-add", "supObj", obj);
    }

    /* Create (post from modal OR standalone page) */
    @PostMapping("/sup-add")
    public String postForm(
            @Valid @ModelAttribute("supObj") SupplierBean obj,
            BindingResult result,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            ra.addFlashAttribute("errorMsg", "Please fix validation errors and try again.");
            // If you want to surface field errors on the list page too, also flash the bean:
            ra.addFlashAttribute("supObj", obj);
            return "redirect:/supplier/sup-list";
        }

        try {
            int i = supRepo.saveSupplier(obj);
            if (i > 0) {
                ra.addFlashAttribute("successMsg", "Supplier added successfully!");
            } else {
                ra.addFlashAttribute("errorMsg", "Failed to add supplier. Please try again.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Failed to add supplier. Please try again.");
        }
        return "redirect:/supplier/sup-list";
    }

    /* List + optional search */
    @GetMapping("/sup-list")
    public String supList(@RequestParam(value = "search", required = false) String search, Model m) {
        List<SupplierBean> list = (search != null && !search.trim().isEmpty())
                ? supRepo.searchSuppliers(search.trim())
                : supRepo.getAllSupplier();
        m.addAttribute("supObj", list);
        m.addAttribute("searchTerm", search);
        return "supplier/supplier-list";
    }

    /* Edit page (if used directly) */
    @GetMapping("/sup-edit")
    public String getByIdSup(@RequestParam("id") Integer supId, Model m, RedirectAttributes ra) {
        try {
            SupplierBean obj = supRepo.getById(supId);
            m.addAttribute("supObj", obj);
            return "supplier/supplier-edit";
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Supplier not found!");
            return "redirect:/supplier/sup-list";
        }
    }

    /* Update (post from modal OR standalone) */
    @PostMapping("/sup-update")
    public String updateSup(
            @Valid @ModelAttribute("supObj") SupplierBean obj,
            BindingResult result,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            ra.addFlashAttribute("errorMsg", "Please fix validation errors and try again.");
            ra.addFlashAttribute("supObj", obj);
            return "redirect:/supplier/sup-list";
        }

        try {
            int i = supRepo.updateSupplier(obj);
            if (i > 0) {
                ra.addFlashAttribute("successMsg", "Supplier updated successfully!");
            } else {
                ra.addFlashAttribute("errorMsg", "Failed to update supplier. Please try again.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Failed to update supplier. Please try again.");
        }
        return "redirect:/supplier/sup-list";
    }

    /* Delete */
    @GetMapping("/sup-delete")
    public ModelAndView deletSup(@RequestParam("id") Integer supId, RedirectAttributes ra) {
        try {
            int i = supRepo.deleteSupplier(supId);
            ra.addFlashAttribute("msg", i > 0 ? "Deleted successfully." : "Record not found.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Failed to delete supplier.");
        }
        return new ModelAndView("redirect:/supplier/sup-list");
    }
}
