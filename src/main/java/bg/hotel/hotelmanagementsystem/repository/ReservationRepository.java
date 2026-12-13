
package bg.hotel.hotelmanagementsystem.repository;

import bg.hotel.hotelmanagementsystem.model.Reservation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationRepository {

    private final String URL = "jdbc:sqlite:hotel.db";

    public void addReservation(Reservation reservation) throws SQLException {

        String sql = "INSERT INTO reservations "
                + "(reservation_id, guest_name, room_number, check_in, check_out, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reservation.getReservationId());
            pstmt.setString(2, reservation.getGuestName());
            pstmt.setString(3, reservation.getRoomNumber());
            pstmt.setString(4, reservation.getCheckIn());
            pstmt.setString(5, reservation.getCheckOut());
            pstmt.setString(6, reservation.getStatus());

            pstmt.executeUpdate();
        }
    }

    public List<Reservation> getAllReservations() throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = "SELECT * FROM reservations";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Reservation reservation = new Reservation();

                reservation.setReservationId(rs.getString("reservation_id"));
                reservation.setGuestName(rs.getString("guest_name"));
                reservation.setRoomNumber(rs.getString("room_number"));
                reservation.setCheckIn(rs.getString("check_in"));
                reservation.setCheckOut(rs.getString("check_out"));
                reservation.setStatus(rs.getString("status"));

                reservations.add(reservation);
            }
        }

        return reservations;
    }

    public void updateReservation(Reservation reservation) throws SQLException {

        String sql = "UPDATE reservations SET "
                + "guest_name = ?, room_number = ?, check_in = ?, "
                + "check_out = ?, status = ? "
                + "WHERE reservation_id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reservation.getGuestName());
            pstmt.setString(2, reservation.getRoomNumber());
            pstmt.setString(3, reservation.getCheckIn());
            pstmt.setString(4, reservation.getCheckOut());
            pstmt.setString(5, reservation.getStatus());
            pstmt.setString(6, reservation.getReservationId());

            pstmt.executeUpdate();
        }
    }

    public void deleteReservation(String reservationId) throws SQLException {

        String sql = "DELETE FROM reservations WHERE reservation_id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reservationId);
            pstmt.executeUpdate();
        }
    }

    public List<Reservation> searchReservations(String guestName)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = "SELECT * FROM reservations WHERE guest_name LIKE ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + guestName + "%");

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    Reservation reservation = new Reservation();

                    reservation.setReservationId(rs.getString("reservation_id"));
                    reservation.setGuestName(rs.getString("guest_name"));
                    reservation.setRoomNumber(rs.getString("room_number"));
                    reservation.setCheckIn(rs.getString("check_in"));
                    reservation.setCheckOut(rs.getString("check_out"));
                    reservation.setStatus(rs.getString("status"));

                    reservations.add(reservation);
                }
            }
        }

        return reservations;
    }
}
