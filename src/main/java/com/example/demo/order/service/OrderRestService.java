package com.example.demo.order.service;

import com.example.demo.order.model.Order;
import com.example.demo.order.model.OrderDetails;
import com.example.demo.order.model.OrderNotFoundException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoint of the order domain (Service layer). Delegates to {@link OrderService}. */
@RestController
@RequestMapping("/api/orders")
class OrderRestService {

    record PlaceOrderRequest(long customerId, long productId, int quantity) {
    }

    private final OrderService service;

    OrderRestService(OrderService service) {
        this.service = service;
    }

    @GetMapping
    List<Order> list() {
        return service.listOrders();
    }

    @GetMapping("/{id}")
    OrderDetails get(@PathVariable long id) {
        return service.getOrderDetails(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Order place(@RequestBody PlaceOrderRequest request) {
        return service.placeOrder(request.customerId(), request.productId(), request.quantity());
    }

    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String notFound(OrderNotFoundException e) {
        return e.getMessage();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String badRequest(IllegalArgumentException e) {
        return e.getMessage();
    }
}
