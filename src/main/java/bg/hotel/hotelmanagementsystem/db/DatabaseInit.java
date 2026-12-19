package bg.hotel.hotelmanagementsystem.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseInit {

    public static void init() {
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement()) {

            st.execute("CREATE TABLE IF NOT EXISTS rooms ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "number TEXT NOT NULL UNIQUE, "
                    + "type TEXT NOT NULL, "
                    + "price REAL NOT NULL, "
                    + "capacity INTEGER NOT NULL)");

            st.execute("CREATE TABLE IF NOT EXISTS guests ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "first_name TEXT NOT NULL, "
                    + "last_name TEXT NOT NULL, "
                    + "phone TEXT, "
                    + "email TEXT)");

            st.execute("CREATE TABLE IF NOT EXISTS reservations ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "room_id INTEGER NOT NULL, "
                    + "guest_id INTEGER NOT NULL, "
                    + "check_in TEXT NOT NULL, "
                    + "check_out TEXT NOT NULL, "
                    + "FOREIGN KEY (room_id) REFERENCES rooms(id), "
                    + "FOREIGN KEY (guest_id) REFERENCES guests(id))");

            st.execute("CREATE TABLE IF NOT EXISTS payments ("
                    + "transaction_id TEXT PRIMARY KEY, "
                    + "card_number TEXT, "
                    + "description TEXT, "
                    + "currency TEXT, "
                    + "receipt_number TEXT)");

            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM rooms");
            boolean empty = rs.getInt(1) == 0;
            rs.close();

            if (empty) {
                st.executeUpdate("INSERT INTO rooms (number, type, price, capacity) VALUES "
                        + "('101', 'Единична', 80.0, 1), "
                        + "('102', 'Двойна', 120.0, 2), "
                        + "('201', 'Тройна', 150.0, 3), "
                        + "('202', 'Семейна', 180.0, 4), "
                        + "('301', 'Апартамент', 250.0, 3)");

                st.executeUpdate("INSERT INTO guests (first_name, last_name, phone, email) VALUES "
                        + "('Иван', 'Петров', '0888111222', 'ivan@petrov.com'), "
                        + "('Мария', 'Георгиева', '0899333444', 'maria@georgieva.com'), "
                        + "('Георги', 'Димитров', '0877555666', 'georgi@dimitrov.com'), "
                        + "('Елена', 'Стоянова', '0888777666', 'elena@stoqnova.com'), "
                        + "('Николай', 'Иванов', '0899123123', 'nikolay@ivanov.com'), "
                        + "('Десислава', 'Колева', '0877456456', 'desi@koleva.com'), "
                        + "('Петър', 'Андреев', '0888000111', 'petar@andreev.com'), "
                        + "('Анна', 'Маринова', '0899000222', 'anna@marinova.com'), "
                        + "('Стефан', 'Тодоров', '0877000333', 'stefan@todorov.com')");

                st.executeUpdate("INSERT INTO reservations (room_id, guest_id, check_in, check_out) VALUES "
                        + "(1, 1, '2026-12-18', '2027-01-05'), "
                        + "(2, 2, '2026-12-19', '2027-01-03'), "
                        + "(2, 3, '2026-12-19', '2027-01-03'), "
                        + "(3, 4, '2026-12-17', '2027-01-02'), "
                        + "(3, 5, '2026-12-17', '2027-01-02'), "
                        + "(3, 6, '2026-12-17', '2027-01-02'), "
                        + "(4, 7, '2026-12-20', '2027-01-04'), "
                        + "(4, 8, '2026-12-20', '2027-01-04'), "
                        + "(5, 9, '2026-12-21', '2027-01-06')");

                st.executeUpdate("INSERT INTO payments (transaction_id, card_number, description, currency, receipt_number) VALUES "
                        + "('TX-1001', '**** **** **** 1234', 'Нощувка, стая 101', 'EUR', 'R-0001'), "
                        + "('TX-1002', '**** **** **** 5678', 'Нощувка, стая 102', 'EUR', 'R-0002'), "
                        + "('TX-1003', '**** **** **** 9012', 'Нощувка, стая 201', 'EUR', 'R-0003'), "
                        + "('TX-1004', '**** **** **** 3456', 'Нощувка, стая 202', 'EUR', 'R-0004')");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}