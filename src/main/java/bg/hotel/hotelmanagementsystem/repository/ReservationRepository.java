
package bg.hotel.hotelmanagementsystem.repository;

import bg.hotel.hotelmanagementsystem.model.Reservation;
import bg.hotel.hotelmanagementsystem.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ReservationRepository {

    public void addReservation(Reservation reservation)
            throws SQLException {

        validateDates(reservation);

        String sql = "INSERT INTO reservations "
                + "(room_id, guest_id, check_in, check_out) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservation.getRoomId());
            pstmt.setInt(2, reservation.getGuestId());
            pstmt.setString(3, reservation.getCheckIn());
            pstmt.setString(4, reservation.getCheckOut());

            pstmt.executeUpdate();
        }
    }

    public List<Reservation> getAllReservations()
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = "SELECT id, room_id, guest_id, check_in, check_out "
                + "FROM reservations";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Reservation reservation = new Reservation();

                reservation.setId(rs.getInt("id"));
                reservation.setRoomId(rs.getInt("room_id"));
                reservation.setGuestId(rs.getInt("guest_id"));
                reservation.setCheckIn(rs.getString("check_in"));
                reservation.setCheckOut(rs.getString("check_out"));

                reservations.add(reservation);
            }
        }

        return reservations;
    }

    public void updateReservation(Reservation reservation)
            throws SQLException {

        validateDates(reservation);

        String sql = "UPDATE reservations SET "
                + "room_id = ?, guest_id = ?, "
                + "check_in = ?, check_out = ? "
                + "WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservation.getRoomId());
            pstmt.setInt(2, reservation.getGuestId());
            pstmt.setString(3, reservation.getCheckIn());
            pstmt.setString(4, reservation.getCheckOut());
            pstmt.setInt(5, reservation.getId());

            pstmt.executeUpdate();
        }
    }

    public void deleteReservation(int id)
            throws SQLException {

        String sql = "DELETE FROM reservations WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public List<Reservation> searchReservations(String guestName)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = "SELECT r.id, r.room_id, r.guest_id, "
                + "r.check_in, r.check_out "
                + "FROM reservations r "
                + "JOIN guests g ON r.guest_id = g.id "
                + "WHERE g.first_name LIKE ? "
                + "OR g.last_name LIKE ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String search = "%" + guestName + "%";

            pstmt.setString(1, search);
            pstmt.setString(2, search);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    Reservation reservation = new Reservation();

                    reservation.setId(rs.getInt("id"));
                    reservation.setRoomId(rs.getInt("room_id"));
                    reservation.setGuestId(rs.getInt("guest_id"));
                    reservation.setCheckIn(rs.getString("check_in"));
                    reservation.setCheckOut(rs.getString("check_out"));

                    reservations.add(reservation);
                }
            }
        }

        return reservations;
    }

    private void validateDates(Reservation reservation)
            throws SQLException {

        try {
            LocalDate checkIn = LocalDate.parse(
                    reservation.getCheckIn()
            );

            LocalDate checkOut = LocalDate.parse(
                    reservation.getCheckOut()
            );

            if (!checkOut.isAfter(checkIn)) {
                throw new SQLException(
                        "Датата на напускане трябва да е след датата на настаняване."
                );
            }

        } catch (DateTimeParseException | NullPointerException e) {
            throw new SQLException(
                    "Използвай формат ГГГГ-ММ-ДД, например 2026-12-20."
            );
        }
    }
}
