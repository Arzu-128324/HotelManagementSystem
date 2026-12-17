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
                        + "('201', 'Двойна', 130.0, 2), "
                        + "('202', 'Семейна', 180.0, 4), "
                        + "('301', 'Апартамент', 250.0, 3)");

                st.executeUpdate("INSERT INTO guests (first_name, last_name, phone, email) VALUES "
                        + "('Иван', 'Петров', '0888111222', 'ivan@example.com'), "
                        + "('Мария', 'Георгиева', '0899333444', 'maria@example.com'), "
                        + "('Георги', 'Димитров', '0877555666', 'georgi@example.com')");

                st.executeUpdate("INSERT INTO reservations (room_id, guest_id, check_in, check_out) VALUES "
                        + "(1, 1, '2026-12-20', '2026-12-23'), "
                        + "(3, 2, '2026-12-22', '2026-12-27')");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
