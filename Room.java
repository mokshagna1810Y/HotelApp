

import java.io.Serializable;

public class Room implements Serializable {
    private int roomNumber;
    private String roomType;
    private double pricePerDay;
    private boolean isAvailable;
    private String guestName;

    public Room(int roomNumber, String roomType, double pricePerDay) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerDay = pricePerDay;
        this.isAvailable = true;
        this.guestName = "";
    }

    // Getters
    public int getRoomNumber()     { return roomNumber; }
    public String getRoomType()    { return roomType; }
    public double getPricePerDay() { return pricePerDay; }
    public boolean isAvailable()   { return isAvailable; }
    public String getGuestName()   { return guestName; }

    // Setters
    public void setAvailable(boolean available) { this.isAvailable = available; }
    public void setGuestName(String guestName)  { this.guestName = guestName; }

    public String getStatus() { return isAvailable ? "Available" : "Occupied"; }

    @Override
    public String toString() {
        return "Room " + roomNumber + " | " + roomType + " | ₹" + pricePerDay + "/day | " + getStatus();
    }
}