package com.facevault.events.util;

import java.util.Locale;

public class EmailNormalizer {
    // So that "A@x.com" and "a@x.com" are the same account
    public static String normalize(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
