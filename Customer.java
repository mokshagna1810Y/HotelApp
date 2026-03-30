

import java.io.Serializable;

public class Customer implements Serializable {
    private int customerId;
    private String name;
    private String contact;
    private int roomNumber;
    private int daysStayed;

    public Customer(int customerId, String name, String contact, int roomNumber, int daysStayed) {
        this.customerId = customerId;
        this.name = name;
        this.contact = contact;
        this.roomNumber = roomNumber;
        this.daysStayed = daysStayed;
    }

    public int getCustomerId()  { return customerId; }
    public String getName()     { return name; }
    public String getContact()  { return contact; }
    public int getRoomNumber()  { return roomNumber; }
    public int getDaysStayed()  { return daysStayed; }

    @Override
    public String toString() {
        return customerId + " | " + name + " | " + contact + " | Room " + roomNumber;
    }
}