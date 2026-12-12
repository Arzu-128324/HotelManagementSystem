package bg.hotel.hotelmanagementsystem.repository;

import bg.hotel.hotelmanagementsystem.db.Database;
import bg.hotel.hotelmanagementsystem.model.Guest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GuestRepository {

    public List<Guest> getAll() {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT id, first_name, last_name, phone, email FROM guests";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                guests.add(new Guest(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getString("email")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return guests;
    }
}