package com.SpringBoost.cafe_house.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendOtpEmail(String toEmail, String otpCode) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        String subject = "Cafe House - Password Reset OTP";
        
        String htmlContent = getOtpEmailTemplate().replace("{{OTP_CODE}}", otpCode);

        try {
            helper.setFrom(fromEmail, "Cafe House Support");
        } catch (UnsupportedEncodingException e) {
            helper.setFrom(fromEmail);
        }
        
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }

    private String getOtpEmailTemplate() {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { 
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; 
                        background-color: #faf6f1; 
                        margin: 0; 
                        padding: 20px; 
                        color: #333;
                    }
                    .container { 
                        max-width: 600px; 
                        margin: 0 auto; 
                        background: white; 
                        padding: 0; 
                        border-radius: 15px;
                        box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
                        overflow: hidden;
                    }
                    .header { 
                        background: linear-gradient(135deg, #8B4513 0%, #6D4C41 100%); 
                        color: white; 
                        padding: 30px 20px; 
                        text-align: center; 
                        border-radius: 15px 15px 0 0;
                    }
                    .header h1 { 
                        margin: 0; 
                        font-size: 28px; 
                        font-weight: 700;
                    }
                    .content { 
                        padding: 30px; 
                    }
                    .otp-code { 
                        background: linear-gradient(135deg, #8B4513, #D2691E); 
                        color: white; 
                        padding: 20px; 
                        text-align: center; 
                        border-radius: 8px; 
                        font-weight: 700;
                        font-size: 32px;
                        margin: 20px 0;
                        letter-spacing: 8px;
                        box-shadow: 0 4px 15px rgba(139, 69, 19, 0.3);
                    }
                    .footer { 
                        text-align: center; 
                        margin-top: 30px; 
                        color: #666; 
                        font-size: 14px;
                        padding: 20px;
                        background-color: #f8f9fa;
                        border-radius: 0 0 15px 15px;
                    }
                    .info-box {
                        background: #f8f9fa;
                        border-left: 4px solid #8B4513;
                        padding: 15px;
                        margin: 20px 0;
                        border-radius: 4px;
                    }
                    h2 {
                        color: #8B4513;
                        margin-bottom: 20px;
                    }
                    p {
                        line-height: 1.6;
                        margin-bottom: 15px;
                    }
                    .warning {
                        color: #d9534f;
                        font-weight: 600;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>☕ Cafe House</h1>
                    </div>
                    <div class="content">
                        <h2>Password Reset OTP</h2>
                        <p>Hello,</p>
                        <p>You recently requested to reset your password for your Cafe House account. Use the OTP code below to verify your identity:</p>
                        
                        <div class="otp-code">
                            {{OTP_CODE}}
                        </div>
                        
                        <div class="info-box">
                            <p><strong>Important:</strong> This OTP code is only valid for the next <strong>5 minutes</strong>.</p>
                            <p>Do not share this code with anyone for security reasons.</p>
                        </div>
                        
                        <p>If you did not request a password reset, please ignore this email or contact support if you have concerns.</p>
                        
                        <p class="warning">For security reasons, please do not share this OTP with anyone.</p>
                    </div>
                    <div class="footer">
                        <p>&copy; 2025 Cafe House. All rights reserved.</p>
                        <p>This is an automated message, please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
            """;
    }
}