/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bg.hotel.hotelmanagementsystem.ui;

import bg.hotel.hotelmanagementsystem.model.Payment;
import bg.hotel.hotelmanagementsystem.repository.PaymentRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;

public class PaymentPanel extends JPanel {

    private static final Color NAVY = new Color(31, 58, 95);
    private static final Color BACKGROUND = new Color(245, 242, 235);

    private JTable table;
    private DefaultTableModel tableModel;

    private final PaymentRepository repository = new PaymentRepository();

    public PaymentPanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND);

        JLabel title = new JLabel("Управление на плащания");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setOpaque(true);
        title.setBackground(NAVY);
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{
                    "Транзакция",
                    "Карта",
                    "Описание",
                    "Валута",
                    "Бележка"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(new Color(210, 210, 210));
        table.setSelectionBackground(new Color(225, 210, 160));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(100, 30));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );
        buttons.setBackground(BACKGROUND);

        JButton addButton = new JButton("Добави");
        JButton editButton = new JButton("Редактирай");
        JButton deleteButton = new JButton("Изтрий");

        styleButton(addButton);
        styleButton(editButton);
        styleButton(deleteButton);

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addPayment());
        editButton.addActionListener(e -> editPayment());
        deleteButton.addActionListener(e -> deletePayment());

        loadPayments();
    }

    private void styleButton(JButton button) {
        button.setBackground(NAVY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setOpaque(true);
    }

    private void loadPayments() {
        try {
            tableModel.setRowCount(0);

            for (Payment payment : repository.findAll()) {
                tableModel.addRow(new Object[]{
                    payment.getTransactionId(),
                    payment.getCardNumber(),
                    payment.getDescription(),
                    payment.getCurrency(),
                    payment.getReceiptNumber()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Грешка при зареждане на плащанията: " + e.getMessage(),
                    "Грешка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addPayment() {

        Payment payment = showPaymentDialog(null);

        if (payment == null) {
            return;
        }

        try {
            if (repository.findByTransactionId(payment.getTransactionId()) != null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Вече има плащане с тази транзакция!"
                );
                return;
            }

            repository.add(payment);
            loadPayments();

            JOptionPane.showMessageDialog(
                    this,
                    "Плащането е добавено успешно!"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void editPayment() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Моля, избери плащане от таблицата!"
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        Payment payment = new Payment(
                String.valueOf(tableModel.getValueAt(modelRow, 0)),
                String.valueOf(tableModel.getValueAt(modelRow, 1)),
                String.valueOf(tableModel.getValueAt(modelRow, 2)),
                String.valueOf(tableModel.getValueAt(modelRow, 3)),
                String.valueOf(tableModel.getValueAt(modelRow, 4))
        );

        Payment updatedPayment = showPaymentDialog(payment);

        if (updatedPayment == null) {
            return;
        }

        try {
            repository.update(updatedPayment);
            loadPayments();

            JOptionPane.showMessageDialog(
                    this,
                    "Плащането е редактирано успешно!"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void deletePayment() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Моля, избери плащане от таблицата!"
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String id = String.valueOf(tableModel.getValueAt(modelRow, 0));

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Сигурен ли си, че искаш да изтриеш плащане " + id + "?",
                "Потвърждение",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            repository.delete(id);
            loadPayments();

            JOptionPane.showMessageDialog(
                    this,
                    "Плащането е изтрито успешно!"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private Payment showPaymentDialog(Payment existing) {

        JTextField transactionField = new JTextField();
        JTextField cardField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField currencyField = new JTextField();
        JTextField receiptField = new JTextField();

        if (existing != null) {
            transactionField.setText(existing.getTransactionId());
            transactionField.setEditable(false);
            cardField.setText(existing.getCardNumber());
            descriptionField.setText(existing.getDescription());
            currencyField.setText(existing.getCurrency());
            receiptField.setText(existing.getReceiptNumber());
        }

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));

        panel.add(new JLabel("Транзакция:"));
        panel.add(transactionField);

        panel.add(new JLabel("Карта (последни 4 цифри):"));
        panel.add(cardField);

        panel.add(new JLabel("Описание:"));
        panel.add(descriptionField);

        panel.add(new JLabel("Валута (BGN/EUR):"));
        panel.add(currencyField);

        panel.add(new JLabel("Бележка:"));
        panel.add(receiptField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                existing == null ? "Добавяне на плащане"
                        : "Редактиране на плащане",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String transactionId = transactionField.getText().trim();
        String card = cardField.getText().trim();
        String currency = currencyField.getText().trim().toUpperCase();

        if (transactionId.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Въведи номер на транзакция!"
            );
            return null;
        }

        if (!card.matches("\\d{4}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Картата трябва да е точно 4 цифри!"
            );
            return null;
        }

        if (!currency.equals("BGN") && !currency.equals("EUR")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Валутата трябва да е BGN или EUR!"
            );
            return null;
        }

        return new Payment(
                transactionId,
                card,
                descriptionField.getText().trim(),
                currency,
                receiptField.getText().trim()
        );
    }

    private void showError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Грешка при работа с базата данни:\n" + e.getMessage(),
                "Грешка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
