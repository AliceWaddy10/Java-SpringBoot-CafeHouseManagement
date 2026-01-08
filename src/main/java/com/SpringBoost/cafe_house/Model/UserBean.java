package com.SpringBoost.cafe_house.Model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserBean {

    private int id;

    @NotBlank(message = "Please enter user name")
    private String name;

    @NotBlank(message = "Please enter email")
    @Email(message = "Please enter a valid email")
    private String email;

    @NotBlank(message = "Please enter password")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Please select gender")
    private String gender;

    private Integer role;
    private String staffId;
    private Date createdAt;
    private int isDelete;
    
    // Add OTP fields for password reset
    private String otpCode;
    private Date otpExpiry;
}