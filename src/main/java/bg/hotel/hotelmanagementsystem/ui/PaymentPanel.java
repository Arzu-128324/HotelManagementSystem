/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.model.Payment;
import bg.hotel.hotelmanagementsystem.repository.PaymentRepository;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PaymentPanel extends JPanel {

    private final PaymentRepository repo = new PaymentRepository();
    private final JTextField txtTransactionId = new JTextField();
    private final JTextField txtCardNumber = new JTextField();
    private final JTextField txtDescription = new JTextField();
    private final JTextField txtCurrency = new JTextField();
    private final JTextField txtReceiptNumber = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Транзакция", "Карта", "Описание", "Валута", "Бележка"}, 0);
    private final JTable table = new JTable(model);

    public PaymentPanel() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("Транзакция:"));
        form.add(txtTransactionId);
        form.add(new JLabel("Карта (4 цифри):"));
        form.add(txtCardNumber);
        form.add(new JLabel("Описание:"));
        form.add(txtDescription);
        form.add(new JLabel("Валута:"));
        form.add(txtCurrency);
        form.add(new JLabel("Бележка:"));
        form.add(txtReceiptNumber);

        JButton btnAdd = new JButton("Добави");
        JButton btnUpdate = new JButton("Редактирай");
        JButton btnDelete = new JButton("Изтрий");
        JPanel buttons = new JPanel();
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            try {
                repo.add(readForm());
                loadPayments();
            } catch (SQLException ex) {
                showError(ex);
            }
        });
        btnUpdate.addActionListener(e -> {
            try {
                repo.update(readForm());
                loadPayments();
            } catch (SQLException ex) {
                showError(ex);
            }
        });
        btnDelete.addActionListener(e -> {
            try {
                repo.delete(txtTransactionId.getText().trim());
                loadPayments();
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtTransactionId.setText(String.valueOf(model.getValueAt(row, 0)));
                txtCardNumber.setText(String.valueOf(model.getValueAt(row, 1)));
                txtDescription.setText(String.valueOf(model.getValueAt(row, 2)));
                txtCurrency.setText(String.valueOf(model.getValueAt(row, 3)));
                txtReceiptNumber.setText(String.valueOf(model.getValueAt(row, 4)));
            }
        });

        loadPayments();
    }

    private Payment readForm() {
        return new Payment(
                txtTransactionId.getText().trim(),
                txtCardNumber.getText().trim(),
                txtDescription.getText().trim(),
                txtCurrency.getText().trim(),
                txtReceiptNumber.getText().trim());
    }

    private void loadPayments() {
        model.setRowCount(0);
        try {
            List<Payment> list = repo.findAll();
            for (Payment p : list) {
                model.addRow(new Object[]{p.getTransactionId(), p.getCardNumber(),
                    p.getDescription(), p.getCurrency(), p.getReceiptNumber()});
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Грешка: " + ex.getMessage());
    }
}
