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

    public boolean hasReservations(int roomId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE room_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int freePlaces(int roomId, String checkIn, String checkOut) throws SQLException {
        String sql = "SELECT capacity - (SELECT COUNT(*) FROM reservations "
                + "WHERE room_id = ? AND check_in < ? AND check_out > ?) "
                + "FROM rooms WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setString(2, checkOut);
            ps.setString(3, checkIn);
            ps.setInt(4, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<String> findGuestsInRoom(int roomId, String today) throws SQLException {
        List<String> guests = new ArrayList<>();
        String sql = "SELECT g.first_name, g.last_name, r.check_in, r.check_out "
                + "FROM reservations r JOIN guests g ON g.id = r.guest_id "
                + "WHERE r.room_id = ? ORDER BY r.check_in";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String in = rs.getString("check_in");
                    String out = rs.getString("check_out");
                    String status;
                    if (out.compareTo(today) <= 0) {
                        status = "приключила";
                    } else if (in.compareTo(today) > 0) {
                        status = "предстои";
                    } else {
                        status = "в момента";
                    }
                    guests.add(rs.getString("first_name") + " " + rs.getString("last_name")
                            + "  (" + in + " до " + out + ") - " + status);
                }
            }
        }
        return guests;
    }

    public int countCurrentGuests(int roomId, String today) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations "
                + "WHERE room_id = ? AND check_in <= ? AND check_out > ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setString(2, today);
            ps.setString(3, today);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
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