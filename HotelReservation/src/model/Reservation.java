package model;

import java.util.Date;

public class Reservation {
    private Customer customer;
    private IRoom room;
    private Date checkInDate;
    private Date checkOutDate;

    public Reservation(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public IRoom getRoom() {
        return room;
    }

    public Date getCheckInDate() {
        return checkInDate;
    }

    public Date getCheckOutDate() {
        return checkOutDate;
    }

    @Override
    public String toString() {
        return "Reservation: " + customer.getFirstName() + " " + customer.getLastName() +
               " | Room: " + room.getRoomNumber() +
               " | Check-in: " + checkInDate +
               " | Check-out: " + checkOutDate;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Reservation)) return false;
        Reservation r = (Reservation) obj;
        return room.equals(r.room) && checkInDate.equals(r.checkInDate);
    }

    @Override
    public int hashCode() {
        return room.hashCode() + checkInDate.hashCode();
    }
}
