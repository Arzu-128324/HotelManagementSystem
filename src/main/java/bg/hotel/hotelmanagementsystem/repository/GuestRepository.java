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
        public boolean insert(Guest guest) {
        String sql = "INSERT INTO guests (first_name, last_name, phone, email) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getPhone());
            ps.setString(4, guest.getEmail());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
            public List<Guest> findByName(String text) {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT id, first_name, last_name, phone, email "
                   + "FROM guests WHERE first_name LIKE ? OR last_name LIKE ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + text + "%");
            ps.setString(2, "%" + text + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    guests.add(new Guest(
                            rs.getInt("id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("phone"),
                            rs.getString("email")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return guests;
    }
            
                public boolean update(Guest guest) {
        String sql = "UPDATE guests SET first_name = ?, last_name = ?, phone = ?, email = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getPhone());
            ps.setString(4, guest.getEmail());
            ps.setInt(5, guest.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
        
         public boolean delete(int id) {
        String sql = "DELETE FROM guests WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }   
        
        
}