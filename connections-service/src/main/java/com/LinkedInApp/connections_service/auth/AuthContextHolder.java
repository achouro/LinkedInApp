package com.LinkedInApp.connections_service.auth;

public class AuthContextHolder {

    private static final ThreadLocal<Long> currentUserId= new ThreadLocal<>();

    public static Long getCurrentUserId(){
        return currentUserId.get();
    }

    static void setCurrentUserId(String userId){
        currentUserId.set(Long.valueOf(userId));
    }

    static void clear(){
        currentUserId.remove();
    }

}
