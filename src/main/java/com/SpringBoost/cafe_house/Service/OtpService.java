package com.SpringBoost.cafe_house.Service;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class OtpService {
    
    private static final int OTP_LENGTH = 6;
    private static final long OTP_VALIDITY_MINUTES = 5; // 5 minutes for OTP validity
    private static final SecureRandom random = new SecureRandom();
    
    public String generateOtp() {
        int otp = 100000 + random.nextInt(900000); // Generates 6-digit OTP
        return String.valueOf(otp);
    }
    
    public Date calculateExpiryTime() {
        long currentTimeMillis = System.currentTimeMillis();
        long expiryTimeMillis = currentTimeMillis + TimeUnit.MINUTES.toMillis(OTP_VALIDITY_MINUTES);
        return new Date(expiryTimeMillis);
    }
    
    public boolean isOtpExpired(Date expiryTime) {
        return expiryTime == null || new Date().after(expiryTime);
    }
}