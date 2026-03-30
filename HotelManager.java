

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

public class HotelManager {

    private ArrayList<Room> rooms;
    private ArrayList<Customer> customers;
    private HashMap<Integer, Customer> roomToCustomer; // roomNumber -> Customer
    private int customerIdCounter = 1001;

    public HotelManager() {
        rooms = new ArrayList<>();
        customers = new ArrayList<>();
        roomToCustomer = new HashMap<>();
        seedData();
    }

    // Seed some default rooms
    private void seedData() {
        rooms.add(new Room(101, "Single",  1200.0));
        rooms.add(new Room(102, "Single",  1200.0));
        rooms.add(new Room(201, "Double",  2200.0));
        rooms.add(new Room(202, "Double",  2200.0));
        rooms.add(new Room(301, "Deluxe",  3500.0));
        rooms.add(new Room(401, "Suite",   5500.0));
    }

    // ── Room operations ──────────────────────────────────────

    public boolean addRoom(int number, String type, double price) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == number) return false; // duplicate
        }
        rooms.add(new Room(number, type, price));
        return true;
    }

    public ArrayList<Room> getAllRooms() {
        return rooms;
    }

    public ArrayList<Room> getAvailableRooms() {
        ArrayList<Room> avail = new ArrayList<>();
        for (Room r : rooms) {
            if (r.isAvailable()) avail.add(r);
        }
        return avail;
    }

    public Room findRoom(int number) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == number) return r;
        }
        return null;
    }

    // ── Booking operations ────────────────────────────────────

    public String bookRoom(int roomNumber, String guestName, String contact, int days) {
        Room room = findRoom(roomNumber);
        if (room == null)            return "Room " + roomNumber + " not found.";
        if (!room.isAvailable())     return "Room " + roomNumber + " is already occupied by " + room.getGuestName() + ".";
        if (guestName.isBlank())     return "Guest name cannot be empty.";
        if (days <= 0)               return "Days must be at least 1.";

        room.setAvailable(false);
        room.setGuestName(guestName);

        Customer c = new Customer(customerIdCounter++, guestName, contact, roomNumber, days);
        customers.add(c);
        roomToCustomer.put(roomNumber, c);

        double total = room.getPricePerDay() * days;
        return "Booking Confirmed!\nCustomer ID: " + c.getCustomerId()
             + "\nRoom: " + roomNumber + " | " + room.getRoomType()
             + "\nDays: " + days + " | Total: ₹" + String.format("%.2f", total);
    }

    public String checkoutRoom(int roomNumber) {
        Room room = findRoom(roomNumber);
        if (room == null)        return "Room " + roomNumber + " not found.";
        if (room.isAvailable())  return "Room " + roomNumber + " is not currently booked.";

        Customer c = roomToCustomer.get(roomNumber);
        double total = (c != null) ? room.getPricePerDay() * c.getDaysStayed() : 0;

        room.setAvailable(true);
        room.setGuestName("");

        if (c != null) {
            // remove using iterator to avoid ConcurrentModificationException
            Iterator<Customer> it = customers.iterator();
            while (it.hasNext()) {
                if (it.next().getCustomerId() == c.getCustomerId()) {
                    it.remove();
                    break;
                }
            }
            roomToCustomer.remove(roomNumber);
        }

        return "Checkout Successful!\nRoom " + roomNumber + " is now available."
             + (c != null ? "\nGuest: " + c.getName() + "\nTotal Bill: ₹" + String.format("%.2f", total) : "");
    }

    // ── Customer operations ───────────────────────────────────

    public ArrayList<Customer> getAllCustomers() {
        return customers;
    }

    // ── Sorting helpers ───────────────────────────────────────

    public ArrayList<Room> getRoomsSortedByPrice() {
        ArrayList<Room> sorted = new ArrayList<>(rooms);
        Collections.sort(sorted, Comparator.comparingDouble(Room::getPricePerDay));
        return sorted;
    }

    public ArrayList<Room> getRoomsSortedByNumber() {
        ArrayList<Room> sorted = new ArrayList<>(rooms);
        Collections.sort(sorted, Comparator.comparingInt(Room::getRoomNumber));
        return sorted;
    }

    // ── Summary stats ─────────────────────────────────────────

    public int totalRooms()     { return rooms.size(); }
    public int availableRooms() { return (int) rooms.stream().filter(Room::isAvailable).count(); }
    public int occupiedRooms()  { return totalRooms() - availableRooms(); }
}