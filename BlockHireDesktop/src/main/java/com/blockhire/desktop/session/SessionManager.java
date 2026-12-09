package com.blockhire.desktop.session;

import com.blockhire.desktop.model.AuthResponse;

/** Holds the logged-in user for the lifetime of the app. No persistence
 *  across restarts — a fresh login is required each time the app starts,
 *  which is fine for a desktop prototype with no "remember me" requirement. */
public class SessionManager {

    private static AuthResponse currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(AuthResponse user) {
        currentUser = user;
    }

    public static AuthResponse getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
    }
}