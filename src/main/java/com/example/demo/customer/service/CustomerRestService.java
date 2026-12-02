package com.example.demo.customer.service;

import com.example.demo.customer.model.Customer;
import com.example.demo.customer.model.CustomerNotFoundException;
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

/** REST endpoint of the customer domain (Service layer). Delegates to {@link CustomerService}. */
@RestController
@RequestMapping("/api/customers")
class CustomerRestService {

    record CreateCustomerRequest(String name, String email) {
    }

    private final CustomerService service;

    CustomerRestService(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    List<Customer> list() {
        return service.listCustomers();
    }

    @GetMapping("/{id}")
    Customer get(@PathVariable long id) {
        return service.getCustomer(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Customer create(@RequestBody CreateCustomerRequest request) {
        return service.createCustomer(request.name(), request.email());
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String notFound(CustomerNotFoundException e) {
        return e.getMessage();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String badRequest(IllegalArgumentException e) {
        return e.getMessage();
    }
}
