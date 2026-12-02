package com.example.demo.order.service;

import com.example.demo.order.controller.OrderController;
import com.example.demo.order.model.Order;
import com.example.demo.order.model.OrderDetails;
import java.util.List;
import org.springframework.stereotype.Service;

/** Thin facade: all logic lives in {@link OrderController}. */
@Service
class OrderServiceImpl implements OrderService {

    private final OrderController controller;

    OrderServiceImpl(OrderController controller) {
        this.controller = controller;
    }

    @Override
    public List<Order> listOrders() {
        return controller.listOrders();
    }

    @Override
    public Order getOrder(long id) {
        return controller.getOrder(id);
    }

    @Override
    public OrderDetails getOrderDetails(long id) {
        return controller.getOrderDetails(id);
    }

    @Override
    public Order placeOrder(long customerId, long productId, int quantity) {
        return controller.placeOrder(customerId, productId, quantity);
    }
}
