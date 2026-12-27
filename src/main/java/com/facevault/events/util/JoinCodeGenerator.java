package com.facevault.events.util;

import java.security.SecureRandom;

public class JoinCodeGenerator {
    private static final String CHARACTER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateJoinCode(){
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 6; i++) {
            int index = RANDOM.nextInt(CHARACTER.length());
            code.append(CHARACTER.charAt(index));
        }
        return code.toString();
    }
}
