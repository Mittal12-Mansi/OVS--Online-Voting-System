package com.example.votingbackend.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class OtpService {
    private Map<String, OtpData> otpStore = new HashMap<>();

    public String generateOtp(String username) {
        String otp = String.valueOf((int)(100000 + Math.random() * 900000));
        otpStore.put(username, new OtpData(otp, System.currentTimeMillis() + 5 * 60 * 1000));
        return otp;
    }

    public boolean verifyOtp(String username, String otp) {
        OtpData data = otpStore.get(username);
        if (data == null || System.currentTimeMillis() > data.expiry) {
            otpStore.remove(username);
            return false;
        }
        boolean valid = data.code.equals(otp);
        if (valid) otpStore.remove(username);
        return valid;
    }

    private static class OtpData {
        String code;
        long expiry;
        OtpData(String code, long expiry) { this.code = code; this.expiry = expiry; }
    }
}
