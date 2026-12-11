package bg.hotel.hotelmanagementsystem.model;

public class Room {
    private int id;
    private String number;
    private String type;
    private double price;
    private int capacity;

    public Room(int id, String number, String type, double price, int capacity) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.price = price;
        this.capacity = capacity;
    }
}