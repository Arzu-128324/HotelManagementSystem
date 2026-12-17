/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bg.hotel.hotelmanagementsystem.repository;

import bg.hotel.hotelmanagementsystem.db.Database;
import bg.hotel.hotelmanagementsystem.model.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepository {

    public void add(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (transaction_id, card_number, description, currency, receipt_number) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payment.getTransactionId());
            ps.setString(2, payment.getCardNumber());
            ps.setString(3, payment.getDescription());
            ps.setString(4, payment.getCurrency());
            ps.setString(5, payment.getReceiptNumber());
            ps.executeUpdate();
        }
    }

    public List<Payment> findAll() throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT transaction_id, card_number, description, currency, receipt_number FROM payments";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                payments.add(mapRow(rs));
            }
        }
        return payments;
    }

    public Payment findByTransactionId(String transactionId) throws SQLException {
        String sql = "SELECT transaction_id, card_number, description, currency, receipt_number "
                + "FROM payments WHERE transaction_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void update(Payment payment) throws SQLException {
        String sql = "UPDATE payments SET card_number = ?, description = ?, currency = ?, receipt_number = ? "
                + "WHERE transaction_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payment.getCardNumber());
            ps.setString(2, payment.getDescription());
            ps.setString(3, payment.getCurrency());
            ps.setString(4, payment.getReceiptNumber());
            ps.setString(5, payment.getTransactionId());
            ps.executeUpdate();
        }
    }

    public void delete(String transactionId) throws SQLException {
        String sql = "DELETE FROM payments WHERE transaction_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transactionId);
            ps.executeUpdate();
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getString("transaction_id"),
                rs.getString("card_number"),
                rs.getString("description"),
                rs.getString("currency"),
                rs.getString("receipt_number"));
    }
}
