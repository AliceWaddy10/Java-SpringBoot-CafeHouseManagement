package com.SpringBoost.cafe_house.Service;

import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.SpringBoost.cafe_house.Model.UserBean;
import com.SpringBoost.cafe_house.Repository.UserRepository;

@Service
public class PasswordResetService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private OtpService otpService;
    
    public boolean sendOtp(String email) {
        try {
            UserBean user = userRepository.findByEmail(email);
            if (user == null) {
                return false; // User not found
            }
            
            // Generate OTP
            String otp = otpService.generateOtp();
            Date expiryTime = otpService.calculateExpiryTime();
            
            // Save OTP to database
            int updateResult = userRepository.updateOtp(email, otp, expiryTime);
            if (updateResult == 0) {
                return false; // Failed to update OTP
            }
            
            // Send OTP via email
            emailService.sendOtpEmail(email, otp);
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean verifyOtp(String email, String otp) {
        if (email == null || otp == null || otp.length() != 6) {
            return false;
        }
        return userRepository.verifyOtp(email, otp);
    }
    
    public boolean resetPassword(String email, String newPassword) {
        try {
            // Update password
            int result = userRepository.updatePassword(email, newPassword);
            if (result > 0) {
                // Clear OTP after successful password reset
                userRepository.clearOtp(email);
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean resendOtp(String email) {
        return sendOtp(email);
    }
}