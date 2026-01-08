package com.SpringBoost.cafe_house.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.SpringBoost.cafe_house.Repository.CategoryRepository;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import com.SpringBoost.cafe_house.Repository.TableRepository;

@Controller
	@RequestMapping("/staffsystem")
	public class StaffContrller {

	    @Autowired
	    private CategoryRepository categoryRepo;

	    @Autowired
	    private MenuRepo menuRepo;
	    @Autowired
	    private TableRepository tableRepo;

	    @GetMapping
	    public String staffSystem(Model model) {
	    	model.addAttribute("tables", tableRepo.findAll());
	        model.addAttribute("categories", categoryRepo.getAllCategories());
	        model.addAttribute("menuItems", menuRepo.getAllMenus());
	        return "cafe-user"; // your HTML file name
	    }
	    
	    
	    
	    
	}


