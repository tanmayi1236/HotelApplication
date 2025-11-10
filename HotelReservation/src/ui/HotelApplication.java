package ui;

public class HotelApplication {
    public static void main(String[] args) {
        System.out.println("Welcome to the Hotel Reservation Application");
        System.out.println("------------------------------------------------");

        // ✅ FIXED: use main method of MainMenu instead of nonexistent startMainMenu()
        MainMenu.main(args);
    }
}
