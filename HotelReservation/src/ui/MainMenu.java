package ui;

import api.HotelResource;
import model.Customer;
import model.IRoom;
import model.Reservation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainMenu {
    private static final HotelResource hotelResource = HotelResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            try {
                System.out.println("\nWelcome to the Hotel Reservation Application");
                System.out.println("------------------------------------------------");
                System.out.println("1. Find and reserve a room");
                System.out.println("2. See my reservations");
                System.out.println("3. Create an account");
                System.out.println("4. Admin");
                System.out.println("5. Exit");
                System.out.print("Select an option: ");

                int selection = Integer.parseInt(scanner.nextLine());

                switch (selection) {
                    case 1 -> findAndReserveRoom();
                    case 2 -> seeMyReservations();
                    case 3 -> createAccount();
                    case 4 -> {
                        // ✅ FIXED: corrected method name to match your AdminMenu
                        AdminMenu.startAdminMenu();
                    }
                    case 5 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void findAndReserveRoom() {
        try {
            System.out.print("Enter Check-In Date (MM/dd/yyyy): ");
            Date checkIn = new SimpleDateFormat("MM/dd/yyyy").parse(scanner.nextLine());
            System.out.print("Enter Check-Out Date (MM/dd/yyyy): ");
            Date checkOut = new SimpleDateFormat("MM/dd/yyyy").parse(scanner.nextLine());

            Collection<IRoom> availableRooms = hotelResource.findARoom(checkIn, checkOut);

            if (availableRooms.isEmpty()) {
                System.out.println("No rooms available for the selected dates.");

                Calendar calIn = Calendar.getInstance();
                calIn.setTime(checkIn);
                calIn.add(Calendar.DATE, 7);

                Calendar calOut = Calendar.getInstance();
                calOut.setTime(checkOut);
                calOut.add(Calendar.DATE, 7);

                Date newCheckIn = calIn.getTime();
                Date newCheckOut = calOut.getTime();

                System.out.println("Searching for alternative dates (+7 days)...");
                Collection<IRoom> recommendedRooms = hotelResource.findARoom(newCheckIn, newCheckOut);

                if (!recommendedRooms.isEmpty()) {
                    System.out.println("Available Rooms for:");
                    System.out.println("Check-In: " + newCheckIn);
                    System.out.println("Check-Out: " + newCheckOut);
                    for (IRoom room : recommendedRooms) {
                        System.out.println(room);
                    }
                } else {
                    System.out.println("No rooms available even for alternative dates.");
                }
                return;
            }

            for (IRoom room : availableRooms) {
                System.out.println(room);
            }

            System.out.print("Would you like to book a room? (y/n): ");
            if (!scanner.nextLine().equalsIgnoreCase("y")) return;

            System.out.print("Do you have an account with us? (y/n): ");
            if (!scanner.nextLine().equalsIgnoreCase("y")) {
                System.out.println("Please create an account first.");
                return;
            }

            System.out.print("Enter Email (format: name@domain.com): ");
            String email = scanner.nextLine();
            Customer customer = hotelResource.getCustomer(email);
            if (customer == null) {
                System.out.println("Customer not found. Please create an account first.");
                return;
            }

            System.out.print("Enter room number you wish to reserve: ");
            String roomNumber = scanner.nextLine();
            IRoom room = hotelResource.getRoom(roomNumber);

            if (room == null) {
                System.out.println("Room not found.");
                return;
            }

            Reservation reservation = hotelResource.bookARoom(email, room, checkIn, checkOut);

            if (reservation != null) {
                System.out.println("Reservation confirmed:");
                System.out.println(reservation);
            } else {
                System.out.println("Room already booked for the given dates. Please try different dates.");
            }
        } catch (ParseException e) {
            System.out.println("Invalid date format. Please use MM/dd/yyyy.");
        }
    }

    private static void seeMyReservations() {
        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);
        if (reservations == null || reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
            }
        }
    }

    private static void createAccount() {
        System.out.print("Enter Email (name@domain.com): ");
        String email = scanner.nextLine();
        System.out.print("Enter First Name: ");
        String firstName = scanner.nextLine();
        System.out.print("Enter Last Name: ");
        String lastName = scanner.nextLine();

        try {
            hotelResource.createACustomer(email, firstName, lastName);
            System.out.println("Account created successfully!");
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
    }
}
