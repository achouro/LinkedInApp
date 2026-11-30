package com.LinkedInApp.user_service.util;


import static org.springframework.security.crypto.bcrypt.BCrypt.*;

public class BCrypt {

    public static String hash(String s){
        return hashpw(s, gensalt());
    }

    public static boolean match(String passwordText, String passwordHashed){
        return checkpw(passwordText, passwordHashed);
    }
}
