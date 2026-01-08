package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Model.UserBean;
import com.SpringBoost.cafe_house.Repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {
    
    @Autowired
    private UserRepository userRepository;
    
    // Show Profile Page - ALWAYS FETCH FRESH DATA
    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        UserBean loggedUser = (UserBean) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        // ✅ ALWAYS get FRESH data from database
        UserBean currentUser = userRepository.findById(loggedUser.getId());
        
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // ✅ Update session with fresh data
        session.setAttribute("loggedUser", currentUser);
        model.addAttribute("user", currentUser);
        
        return "profile";
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute UserBean user, 
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        UserBean loggedUser = (UserBean) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        try {
            // Make sure we're updating the correct user
            user.setId(loggedUser.getId());
            
            // ✅ DEBUG: Check what we're receiving
            System.out.println("🔍 DEBUG - Received user data:");
            System.out.println("ID: " + user.getId());
            System.out.println("Name: " + user.getName());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Password: " + (user.getPassword() != null ? "Length: " + user.getPassword().length() : "NULL"));
            System.out.println("Gender: " + user.getGender());
            System.out.println("Role: " + user.getRole());
            
            // ✅ VALIDATION: Check if password is provided
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMsg", "Password cannot be empty! Please enter a new password.");
                return "redirect:/profile";
            }
            
            // ✅ VALIDATION: Check password length
            if (user.getPassword().length() < 8) {
                redirectAttributes.addFlashAttribute("errorMsg", "Password must be at least 8 characters long!");
                return "redirect:/profile";
            }
            
            // ✅ Get the existing user to preserve important fields
            UserBean existingUser = userRepository.findById(loggedUser.getId());
            if (existingUser != null) {
                // Preserve fields that shouldn't be changed from profile edit
                user.setStaffId(existingUser.getStaffId());
                user.setRole(existingUser.getRole());
                user.setCreatedAt(existingUser.getCreatedAt());
                user.setIsDelete(existingUser.getIsDelete());
            }
            
            // ✅ Update in database
            int result = userRepository.update(user);
            System.out.println("✅ Update result: " + result + " rows affected");
            
            // ✅ Verify the update worked by fetching the user again
            UserBean updatedUser = userRepository.findById(loggedUser.getId());
            System.out.println("🔍 VERIFICATION - Updated user password in DB: " + 
                (updatedUser.getPassword() != null ? "Length: " + updatedUser.getPassword().length() : "NULL"));
            
            // ✅ Update session with FRESH data from database
            session.setAttribute("loggedUser", updatedUser);
            
            redirectAttributes.addFlashAttribute("successMsg", "Profile updated successfully!");
            System.out.println("✅ Profile updated for user: " + updatedUser.getName());
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating profile: " + e.getMessage());
            System.out.println("❌ Error updating profile: " + e.getMessage());
            e.printStackTrace();
        }
        
        return "redirect:/profile";
    }
}