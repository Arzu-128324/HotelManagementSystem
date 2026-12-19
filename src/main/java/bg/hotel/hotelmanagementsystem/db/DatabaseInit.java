package bg.hotel.hotelmanagementsystem.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
                        + "('Иван', 'Петров', '0888111222', 'ivan@petrov.com'), "
                        + "('Мария', 'Георгиева', '0899333444', 'maria@georgieva.com'), "
                        + "('Георги', 'Димитров', '0877555666', 'georgi@dimitrov.com')");

                st.executeUpdate("INSERT INTO reservations (room_id, guest_id, check_in, check_out) VALUES "
                        + "(1, 1, '2026-12-20', '2026-12-23'), "
                        + "(3, 2, '2026-12-22', '2026-12-27')");

                st.executeUpdate("INSERT OR IGNORE INTO payments "
                        + "(transaction_id, card_number, description, currency, receipt_number) VALUES "
                        + "('TX001', '1234', 'Нощувка стая 101', 'EUR', 'R-5001'), "
                        + "('TX002', '5678', 'Нощувка стая 203', 'BGN', 'R-5002'), "
                        + "('TX003', '4321', 'Закуска и вечеря', 'EUR', 'R-5003'), "
                        + "('TX004', '8765', 'Късно напускане', 'BGN', 'R-5004')");
            }

   
            renameEmail(conn, "ivan@example.com", "ivan@petrov.com");
            renameEmail(conn, "maria@example.com", "maria@georgieva.com");
            renameEmail(conn, "georgi@example.com", "georgi@dimitrov.com");
            renameEmail(conn, "elena@example.com", "elena@stoqnova.com");
            renameEmail(conn, "nikolay@example.com", "nikolay@ivanov.com");
            renameEmail(conn, "desi@example.com", "desi@koleva.com");


            addGuestIfMissing(conn, "Елена", "Стоянова", "0888777666", "elena@stoqnova.com");
            addGuestIfMissing(conn, "Николай", "Иванов", "0899123123", "nikolay@ivanov.com");
            addGuestIfMissing(conn, "Десислава", "Колева", "0877456456", "desi@koleva.com");

            addGuestIfMissing(conn, "Петър", "Андреев", "0888000111", "petar@andreev.com");
            addGuestIfMissing(conn, "Анна", "Маринова", "0899000222", "anna@marinova.com");
            addGuestIfMissing(conn, "Стефан", "Тодоров", "0877000333", "stefan@todorov.com");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

 
    private static void renameEmail(Connection conn, String oldEmail, String newEmail)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE guests SET email = ? WHERE email = ?")) {
            ps.setString(1, newEmail);
            ps.setString(2, oldEmail);
            ps.executeUpdate();
        }
    }


    private static void addGuestIfMissing(Connection conn, String firstName,
            String lastName, String phone, String email) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT COUNT(*) FROM guests WHERE email = ?")) {
            check.setString(1, email);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }
        try (PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO guests (first_name, last_name, phone, email) VALUES (?, ?, ?, ?)")) {
            ins.setString(1, firstName);
            ins.setString(2, lastName);
            ins.setString(3, phone);
            ins.setString(4, email);
            ins.executeUpdate();
        }
    }
}