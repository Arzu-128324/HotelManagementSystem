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
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return "Room{" + "number=" + number + ", type=" + type + '}';
    }
}