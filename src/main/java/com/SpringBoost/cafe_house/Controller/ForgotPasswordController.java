package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Model.ForgotPasswordBean;
import com.SpringBoost.cafe_house.Service.PasswordResetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ForgotPasswordController {

    @Autowired
    private PasswordResetService passwordResetService;

    // Show forgot password page
    @GetMapping("/forgot-password")
    public String showForgotPasswordPage(Model model) {
        model.addAttribute("forgotPassword", new ForgotPasswordBean());
        return "forgot-password";
    }

    // Process forgot password request and send OTP
    @PostMapping("/forgot-password")
    public String processForgotPassword(@ModelAttribute ForgotPasswordBean forgotPassword, 
                                      Model model, 
                                      RedirectAttributes redirectAttributes) {
        String email = forgotPassword.getEmail();
        
        if (email == null || email.trim().isEmpty()) {
            model.addAttribute("errorMsg", "Please enter your email address.");
            model.addAttribute("forgotPassword", new ForgotPasswordBean());
            return "forgot-password";
        }
        
        boolean otpSent = passwordResetService.sendOtp(email);
        
        if (otpSent) {
            redirectAttributes.addFlashAttribute("successMsg", "OTP has been sent to your email address.");
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/verify-otp";
        } else {
            model.addAttribute("errorMsg", "Email not found or error sending OTP. Please try again.");
            model.addAttribute("forgotPassword", new ForgotPasswordBean());
            return "forgot-password";
        }
    }

    // Show OTP verification page
    @GetMapping("/verify-otp")
    public String showVerifyOtpPage(@ModelAttribute("email") String email, Model model) {
        if (email == null || email.isEmpty()) {
            return "redirect:/forgot-password";
        }
        ForgotPasswordBean forgotPassword = new ForgotPasswordBean();
        forgotPassword.setEmail(email);
        model.addAttribute("forgotPassword", forgotPassword);
        return "verify-otp";
    }

    // Verify OTP
    @PostMapping("/verify-otp")
    public String verifyOtp(@ModelAttribute ForgotPasswordBean forgotPassword,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        String email = forgotPassword.getEmail();
        String otpCode = forgotPassword.getOtpCode();
        
        if (email == null || email.isEmpty()) {
            return "redirect:/forgot-password";
        }
        
        if (otpCode == null || otpCode.length() != 6) {
            model.addAttribute("errorMsg", "Please enter a valid 6-digit OTP code.");
            model.addAttribute("email", email);
            model.addAttribute("forgotPassword", forgotPassword);
            return "verify-otp";
        }
        
        boolean isValidOtp = passwordResetService.verifyOtp(email, otpCode);
        
        if (isValidOtp) {
            redirectAttributes.addFlashAttribute("email", email);
            redirectAttributes.addFlashAttribute("successMsg", "OTP verified successfully. You can now reset your password.");
            return "redirect:/reset-password";
        } else {
            model.addAttribute("errorMsg", "Invalid or expired OTP. Please try again.");
            model.addAttribute("email", email);
            model.addAttribute("forgotPassword", forgotPassword);
            return "verify-otp";
        }
    }

    // Resend OTP
    @PostMapping("/resend-otp")
    public String resendOtp(@RequestParam String email, RedirectAttributes redirectAttributes) {
        if (email == null || email.isEmpty()) {
            return "redirect:/forgot-password";
        }
        
        boolean otpSent = passwordResetService.resendOtp(email);
        
        if (otpSent) {
            redirectAttributes.addFlashAttribute("successMsg", "New OTP has been sent to your email.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to resend OTP. Please try again.");
        }
        redirectAttributes.addFlashAttribute("email", email);
        return "redirect:/verify-otp";
    }

    // Show reset password page
    @GetMapping("/reset-password")
    public String showResetPasswordPage(@ModelAttribute("email") String email, Model model) {
        if (email == null || email.isEmpty()) {
            return "redirect:/forgot-password";
        }
        ForgotPasswordBean forgotPassword = new ForgotPasswordBean();
        forgotPassword.setEmail(email);
        model.addAttribute("forgotPassword", forgotPassword);
        return "reset-password";
    }

    // Process password reset - UPDATED TO INCLUDE EMAIL IN REDIRECT
    @PostMapping("/reset-password")
    public String processResetPassword(@ModelAttribute ForgotPasswordBean forgotPassword,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        String email = forgotPassword.getEmail();
        String newPassword = forgotPassword.getNewPassword();
        String confirmPassword = forgotPassword.getConfirmPassword();
        
        if (email == null || email.isEmpty()) {
            return "redirect:/forgot-password";
        }
        
        // Validate passwords match
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorMsg", "Passwords do not match.");
            model.addAttribute("email", email);
            model.addAttribute("forgotPassword", forgotPassword);
            return "reset-password";
        }
        
        // Validate password length
        if (newPassword.length() < 8) {
            model.addAttribute("errorMsg", "Password must be at least 8 characters long.");
            model.addAttribute("email", email);
            model.addAttribute("forgotPassword", forgotPassword);
            return "reset-password";
        }
        
        boolean passwordReset = passwordResetService.resetPassword(email, newPassword);
        
        if (passwordReset) {
            // UPDATED: Redirect to login with both resetSuccess and email parameters
            return "redirect:/login?resetSuccess=true&email=" + email;
        } else {
            model.addAttribute("errorMsg", "Failed to reset password. Please try again.");
            model.addAttribute("email", email);
            model.addAttribute("forgotPassword", forgotPassword);
            return "reset-password";
        }
    }
}