public class StaffAuth {

    private static final String STAFF_USERNAME = "staff";
    private static final String STAFF_PASSWORD = "1234";

    public static boolean authenticate(String username, String password) {

        if (username == null || password == null) {
            System.out.println("LOGIN REJECTED: Missing credentials.");
            return false;
        }

        if (STAFF_USERNAME.equals(username)
                && STAFF_PASSWORD.equals(password)) {

            return true;
        }

        System.out.println("LOGIN REJECTED: Incorrect username or password.");
        return false;
    }
}