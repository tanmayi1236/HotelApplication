package ui;

import api.AdminResource;
import model.Customer;
import model.IRoom;
import model.Room;
import model.RoomType;

import java.util.*;

public class AdminMenu {
    private static final AdminResource adminResource = AdminResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void startAdminMenu() {
        String choice;
        do {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. See all Customers");
            System.out.println("2. See all Rooms");
            System.out.println("3. See all Reservations");
            System.out.println("4. Add a Room");
            System.out.println("5. Back to Main Menu");
            System.out.print("Select an option: ");
            choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    seeAllCustomers();
                    break;
                case "2":
                    seeAllRooms();
                    break;
                case "3":
                    adminResource.displayAllReservations();
                    break;
                case "4":
                    addRoom();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        } while (!choice.equals("5"));
    }

    private static void seeAllCustomers() {
        Collection<Customer> customers = adminResource.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            for (Customer c : customers) {
                System.out.println(c);
            }
        }
    }

    private static void seeAllRooms() {
        Collection<IRoom> rooms = adminResource.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
        } else {
            for (IRoom room : rooms) {
                System.out.println(room);
            }
        }
    }

    private static void addRoom() {
        List<IRoom> newRooms = new ArrayList<>();

        while (true) {
            System.out.print("Enter Room Number: ");
            String roomNumber = scanner.nextLine();

            System.out.print("Enter Price per Night: ");
            double price = Double.parseDouble(scanner.nextLine());

            System.out.print("Enter Room Type (1 for SINGLE, 2 for DOUBLE): ");
            int roomTypeChoice = Integer.parseInt(scanner.nextLine());
            RoomType roomType = roomTypeChoice == 1 ? RoomType.SINGLE : RoomType.DOUBLE;

            Room room = new Room(roomNumber, price, roomType);
            newRooms.add(room);

            System.out.print("Add another room? (y/n): ");
            String another = scanner.nextLine();
            if (!another.equalsIgnoreCase("y")) break;
        }

        adminResource.addRoom(newRooms);
        System.out.println("Rooms added successfully!");
    }
}
