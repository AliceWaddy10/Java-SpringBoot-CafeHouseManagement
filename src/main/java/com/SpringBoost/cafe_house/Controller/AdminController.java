package com.SpringBoost.cafe_house.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.SpringBoost.cafe_house.Repository.IngredientRepository;
import com.SpringBoost.cafe_house.Repository.UserRepository;
import com.SpringBoost.cafe_house.Repository.PaymentRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserRepository userRepository;
    @Autowired private IngredientRepository ingredientRepository;
    @Autowired private PaymentRepository paymentRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userRepository.getTotalUsers());
        // Optional if you show these elsewhere:
        // model.addAttribute("activeUsers", userRepository.getActiveUsers());
         model.addAttribute("outOfStock", ingredientRepository.countOutOfStock());

        // Display name for header (if you use it)
        model.addAttribute("username", "Admin1");

        // NEW: total revenue
        Double todayRevenue = paymentRepository.getTotalForToday();
        model.addAttribute("todayRevenue", todayRevenue);


        return "admindashboard";
    }
}