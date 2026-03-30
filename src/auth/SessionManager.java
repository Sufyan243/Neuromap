package auth;

public class SessionManager {
    private static User currentUser = null;
    private static boolean isGuest = false;

    public static void login(User user) {
        currentUser = user;
        isGuest = false;
    }

    public static void loginAsGuest() {
        currentUser = new User(-1, "Guest", "");  
        isGuest = true;
    }

    public static void logout() {
        currentUser = null;
        isGuest = false;
    }

    public static boolean isLoggedIn() {
        return currentUser != null && !isGuest;
    }

    public static boolean isGuest() {
    return currentUser == null || "guest".equalsIgnoreCase(currentUser.getUsername());
}


    public static User getCurrentUser() {
        return currentUser;
    }
}
