
package src.service;

import java.sql.Timestamp;
import java.util.List;

import src.dao.OrderDAO;
import src.dao.impl.OrderDAOImpl;
import src.model.Order;
import src.model.OrderStatus;
import src.model.User;
import src.model.Buyer;
import src.model.Gig;
import src.model.GigStatus;

public class OrderService {

    private final OrderDAO orderDAO;
    private final UserService userService;
    private final GigService gigService;

    public OrderService(UserService userService, GigService gigService) {
        this.orderDAO = new OrderDAOImpl();
        this.userService = userService;
        this.gigService = gigService;
    }

    public Order placeOrder(int buyerId, int gigId, String notes) {

        User user = userService.getUserById(buyerId);

        if (!(user instanceof Buyer) || !user.isActive()) {
            throw new IllegalArgumentException(
                    "Only registered active buyers can place orders.");
        }

        Gig gig = gigService.getGigById(gigId);

        if (gig == null || gig.getStatus() != GigStatus.ACTIVE) {
            throw new IllegalArgumentException("Gig is not available.");
        }

        if (gig.getSellerId() == buyerId) {
            throw new IllegalArgumentException(
                    "Seller cannot order their own gig.");
        }

        Order order = new Order(
                0,
                buyerId,
                gigId,
                gig.getSellerId(),
                gig.getPrice(),
                OrderStatus.PENDING,
                new Timestamp(System.currentTimeMillis()),
                null,
                notes == null ? "" : notes.trim()
        );

        int generatedId = orderDAO.saveOrder(order);

        if (generatedId <= 0) {
            throw new RuntimeException("Order could not be created.");
        }

        return orderDAO.getOrderById(generatedId)
                .orElseThrow(() ->
                        new RuntimeException("Created order could not be retrieved."));
    }

    public Order getOrderById(int orderId) {
        return orderDAO.getOrderById(orderId).orElse(null);
    }

    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    public List<Order> getOrdersByBuyer(int buyerId) {
        return orderDAO.getOrdersByBuyer(buyerId);
    }

    public List<Order> getOrdersBySeller(int sellerId) {
        return orderDAO.getOrdersBySeller(sellerId);
    }

    public boolean cancelOrder(int orderId, int buyerId) {

        Order order = getOrderById(orderId);

        if (order == null ||
                order.getBuyerId() != buyerId ||
                order.getStatus() == OrderStatus.COMPLETED ||
                order.getStatus() == OrderStatus.CANCELLED) {
            return false;
        }

        return orderDAO.updateOrderStatus(
                orderId, OrderStatus.CANCELLED);
    }

    public boolean updateOrderStatus(
            int orderId, int sellerId, OrderStatus newStatus) {

        Order order = getOrderById(orderId);

        if (order == null ||
                order.getSellerId() != sellerId ||
                newStatus == null ||
                order.getStatus() == OrderStatus.CANCELLED ||
                order.getStatus() == OrderStatus.COMPLETED ||
                newStatus == OrderStatus.CANCELLED) {
            return false;
        }

        if (newStatus != OrderStatus.IN_PROGRESS &&
                newStatus != OrderStatus.COMPLETED) {
            return false;
        }

        if (order.getStatus() == OrderStatus.PENDING &&
                newStatus != OrderStatus.IN_PROGRESS) {
            return false;
        }

        return orderDAO.updateOrderStatus(orderId, newStatus);
    }
}
