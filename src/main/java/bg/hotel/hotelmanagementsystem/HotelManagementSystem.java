package bg.hotel.hotelmanagementsystem;

import bg.hotel.hotelmanagementsystem.db.DatabaseInit;

public class HotelManagementSystem {

    public static void main(String[] args) {
        DatabaseInit.init();
        System.out.println("Базата е готова!");
    }
}