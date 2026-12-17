/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bg.hotel.hotelmanagementsystem.model;


public class Payment {

    private String transactionId;
    private String cardNumber;
    private String description;
    private String currency;
    private String receiptNumber;

    public Payment() {
    }

    public Payment(String transactionId, String cardNumber, String description,
            String currency, String receiptNumber) {
        this.transactionId = transactionId;
        this.cardNumber = cardNumber;
        this.description = description;
        this.currency = currency;
        this.receiptNumber = receiptNumber;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getDescription() {
        return description;
    }

    public String getCurrency() {
        return currency;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    @Override
    public String toString() {
        return "Payment{"
                + "transactionId=" + transactionId
                + ", cardNumber=" + cardNumber
                + ", description=" + description
                + ", currency=" + currency
                + ", receiptNumber=" + receiptNumber
                + "}";
    }
} 
