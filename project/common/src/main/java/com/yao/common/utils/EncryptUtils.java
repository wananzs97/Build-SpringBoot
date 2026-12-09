package com.yao.common.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class EncryptUtils {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    public static String encrypt(String password) {
        return ENCODER.encode(password);
    }

    public static boolean matches(String password, String hash) {
        return ENCODER.matches(password, hash);
    }
}