
package src.model;

import java.sql.Timestamp;
import java.sql.Date;

public class Order {
    private int orderId;
    private int buyerId;
    private int gigId;
    private int sellerId;
    private double amount;
    private OrderStatus status;
    private Timestamp orderDate;
    private Date deliveryDate;
    private String notes;

    public Order(int orderId, int buyerId, int gigId, int sellerId,
            double amount, OrderStatus status, Timestamp orderDate,
            Date deliveryDate, String notes) {
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.gigId = gigId;
        this.sellerId = sellerId;
        this.amount = amount;
        this.status = status;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.notes = notes;
    }

    public int getOrderId() { return orderId; }
    public int getBuyerId() { return buyerId; }
    public int getGigId() { return gigId; }
    public int getSellerId() { return sellerId; }
    public double getAmount() { return amount; }
    public OrderStatus getStatus() { return status; }
    public Timestamp getOrderDate() { return orderDate; }
    public Date getDeliveryDate() { return deliveryDate; }
    public String getNotes() { return notes; }

    public void setAmount(double amount) { this.amount = amount; }
    public void setDeliveryDate(Date deliveryDate) {
        this.deliveryDate = deliveryDate;
    }
    public void setNotes(String notes) { this.notes = notes; }

    public void cancelOrder() {
        this.status = OrderStatus.CANCELLED;
    }

    public void updateStatus(OrderStatus status) {
        this.status = status;
    }

    public Order getOrderDetails() {
        return this;
    }
}
