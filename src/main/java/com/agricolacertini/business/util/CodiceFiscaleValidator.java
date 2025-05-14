package com.agricolacertini.business.util;

public class CodiceFiscaleValidator {

    public static boolean isValid(String cf) {
        String regex = "^[A-Z]{6}[0-9]{2}[A-EHLMPRST][0-9]{2}[A-Z][0-9]{3}[A-Z]$";
        return cf != null && cf.matches(regex);
    }
}

