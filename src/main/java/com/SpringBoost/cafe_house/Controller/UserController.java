package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Model.UserBean;
import com.SpringBoost.cafe_house.Repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // --- ROLE-BASED USER LIST ---
    @GetMapping("/list")
    public String listUsers(HttpSession session, Model model) {
        UserBean loggedUser = (UserBean) session.getAttribute("loggedUser");
        if (loggedUser == null) {
            return "redirect:/login";
        }

        List<UserBean> users;
        
        // Role-based data filtering
        if (loggedUser.getRole() == 1) { // Super Admin - sees ALL users
            users = userRepository.findAllByOrderByCreatedAtDesc();
            model.addAttribute("users", users);
            return "user_list"; // Full management template
        } else if (loggedUser.getRole() == 3) { // Admin - sees only non-super-admin users
            users = userRepository.findByRoleNot(1); // Exclude super admins (role 1)
            model.addAttribute("users", users);
            return "normal_user_list"; // View-only template
        } else { // Cashier or other roles - no access
            return "redirect:/access-denied";
        }
    }

    // Show Add Form (standalone page; optional if you only use the modal)
    @GetMapping("/add")
    public String addUserForm(Model model) {
        model.addAttribute("user", new UserBean());
        return "user_form";
    }

    // Save New User (used by the modal posting to /user/save)
    @PostMapping("/save")
    public String saveUser(@ModelAttribute UserBean user) {
        // createdAt / updatedAt safety
        if (user.getCreatedAt() == null) user.setCreatedAt(new java.util.Date());

        // (Optional) simple server-side validation
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword("Cafe123"); // temporary fallback if you really want to allow empty
        }

        userRepository.save(user);
        return "redirect:/user/list";
    }

    // Show Edit Form
    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable int id, Model model) {
        UserBean user = userRepository.findById(id);
        model.addAttribute("user", user);
        return "user_form";
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute UserBean user, 
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        
        System.out.println("🔄 UPDATE USER - Received data:");
        System.out.println("ID: " + user.getId());
        System.out.println("Name: " + user.getName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Role: " + user.getRole());
        System.out.println("Gender: " + user.getGender());
        
        try {
            // Get existing user to preserve password and other fields
            UserBean existingUser = userRepository.findById(user.getId());
            if (existingUser != null) {
                // Preserve the password - don't overwrite it with null
                if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                    user.setPassword(existingUser.getPassword());
                }
                // Preserve created date
                if (user.getCreatedAt() == null) {
                    user.setCreatedAt(existingUser.getCreatedAt());
                }
                // Preserve staff ID (should not change)
                user.setStaffId(existingUser.getStaffId());
            }
            
            // Update the user
            int result = userRepository.update(user);
            System.out.println("✅ UPDATE SUCCESS - Rows affected: " + result);
            
            redirectAttributes.addFlashAttribute("successMsg", "User updated successfully!");
            
        } catch (Exception e) {
            System.out.println("❌ UPDATE ERROR: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating user: " + e.getMessage());
        }
        
        return "redirect:/user/list";
    }
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable int id, 
                           RedirectAttributes redirectAttributes) {
        
        // ✅ ADD THIS: Check if user is Super Admin before deletion
        UserBean userToDelete = userRepository.findById(id);
        if (userToDelete != null && userToDelete.getRole() == 1) {
            System.out.println("❌ BLOCKED: Cannot delete Super Admin!");
            redirectAttributes.addFlashAttribute("errorMsg", 
                "Super Admin accounts cannot be deleted!");
            return "redirect:/user/list";
        }
        
        try {
            userRepository.delete(id);
            redirectAttributes.addFlashAttribute("successMsg", "User deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error deleting user: " + e.getMessage());
        }
        
        return "redirect:/user/list";
    }
}