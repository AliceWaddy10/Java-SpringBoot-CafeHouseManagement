package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForgotPasswordBean {
    private String email;
    private String otpCode;
    private String newPassword;
    private String confirmPassword;
    private String token;
}