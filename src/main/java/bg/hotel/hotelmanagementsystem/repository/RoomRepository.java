package bg.hotel.hotelmanagementsystem.repository;

import bg.hotel.hotelmanagementsystem.db.Database;
import bg.hotel.hotelmanagementsystem.model.Room;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomRepository {

    public List<Room> findAll() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT id, number, type, price, capacity FROM rooms";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(map(rs));
            }
        }
        return rooms;
    }

    public List<Room> findByType(String type) throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT id, number, type, price, capacity FROM rooms WHERE type = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rooms.add(map(rs));
                }
            }
        }
        return rooms;
    }
    public void insert(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (number, type, price, capacity) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getNumber());
            ps.setString(2, room.getType());
            ps.setDouble(3, room.getPrice());
            ps.setInt(4, room.getCapacity());
            ps.executeUpdate();
        }
    }

    public void update(Room room) throws SQLException {
        String sql = "UPDATE rooms SET number = ?, type = ?, price = ?, capacity = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getNumber());
            ps.setString(2, room.getType());
            ps.setDouble(3, room.getPrice());
            ps.setInt(4, room.getCapacity());
            ps.setInt(5, room.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM rooms WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    private Room map(ResultSet rs) throws SQLException {
        return new Room(
                rs.getInt("id"),
                rs.getString("number"),
                rs.getString("type"),
                rs.getDouble("price"),
                rs.getInt("capacity"));
    }
}
