package service;

import model.Customer;
import model.IRoom;
import model.Reservation;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ReservationService handles all room reservations and availability checks.
 * Implements conflict validation, +7 day recommendations, and null safety.
 */
public class ReservationService {

    private static final ReservationService INSTANCE = new ReservationService();

    private final Map<String, IRoom> rooms = new HashMap<>();
    private final Set<Reservation> reservations = new HashSet<>();

    private ReservationService() {}

    public static ReservationService getInstance() {
        return INSTANCE;
    }

    // Add room to inventory
    public void addRoom(IRoom room) {
        rooms.put(room.getRoomNumber(), room);
    }

    // Get all rooms
    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }

    // Get room by number
    public IRoom getARoom(String roomId) {
        return rooms.get(roomId);
    }

    // Reserve a room for a customer
    public Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        // Validate nulls
        if (checkInDate == null || checkOutDate == null) {
            System.out.println("❌ Check-in and check-out dates cannot be null.");
            return null;
        }

        // Validate that checkout is after checkin
        if (!checkOutDate.after(checkInDate)) {
            System.out.println("❌ Check-out date must be after check-in date.");
            return null;
        }

        // Check for conflicts
        for (Reservation existing : reservations) {
            if (existing.getRoom().equals(room)) {
                Date existingIn = existing.getCheckInDate();
                Date existingOut = existing.getCheckOutDate();

                // Skip incomplete or invalid reservations
                if (existingIn == null || existingOut == null) continue;

                boolean overlap = checkInDate.before(existingOut) && checkOutDate.after(existingIn);
                if (overlap) {
                    System.out.println("⚠️ Room already booked for the given dates.");
                    return null;
                }
            }
        }

        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);
        reservations.add(reservation);
        return reservation;
    }

    // Find available rooms in the given date range (with null checks)
    public Collection<IRoom> findRooms(Date checkIn, Date checkOut) {
        List<IRoom> availableRooms = new ArrayList<>();

        for (IRoom room : rooms.values()) {
            boolean isAvailable = true;

            for (Reservation reservation : reservations) {
                if (reservation.getRoom().equals(room)) {
                    Date existingIn = reservation.getCheckInDate();
                    Date existingOut = reservation.getCheckOutDate();

                    // Skip invalid or incomplete reservations
                    if (existingIn == null || existingOut == null || checkIn == null || checkOut == null) {
                        continue;
                    }

                    boolean overlap = checkIn.before(existingOut) && checkOut.after(existingIn);
                    if (overlap) {
                        isAvailable = false;
                        break;
                    }
                }
            }

            if (isAvailable) {
                availableRooms.add(room);
            }
        }

        return availableRooms;
    }

    // Get all reservations for a specific customer
    public Collection<Reservation> getCustomersReservations(Customer customer) {
        return reservations.stream()
                .filter(r -> r.getCustomer().equals(customer))
                .collect(Collectors.toList());
    }

    // Return all reservations (admin use)
    public Collection<Reservation> getAllReservations() {
        return reservations;
    }

    // Print all reservations (admin menu)
    public void printAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            reservations.forEach(System.out::println);
        }
    }

    // Utility method to add days to a Date
    public Date addDays(Date date, int days) {
        if (date == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days);
        return cal.getTime();
    }

    // Search recommended rooms +7 days if none available
    public Collection<IRoom> findRecommendedRooms(Date checkIn, Date checkOut) {
        Collection<IRoom> available = findRooms(checkIn, checkOut);
        if (available.isEmpty()) {
            System.out.println("No rooms available for selected dates. Searching for alternative dates (+7 days)...");
            Date newCheckIn = addDays(checkIn, 7);
            Date newCheckOut = addDays(checkOut, 7);
            available = findRooms(newCheckIn, newCheckOut);
            if (!available.isEmpty()) {
                System.out.println("Recommended Dates: Check-In: " + newCheckIn + ", Check-Out: " + newCheckOut);
            }
        }
        return available;
    }
}
