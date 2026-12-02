package com.example.demo.order.service;

import com.example.demo.order.model.Order;
import com.example.demo.order.model.OrderDetails;
import java.util.List;

/** Service layer: the published API of the order domain. */
public interface OrderService {

    List<Order> listOrders();

    Order getOrder(long id);

    OrderDetails getOrderDetails(long id);

    Order placeOrder(long customerId, long productId, int quantity);
}
