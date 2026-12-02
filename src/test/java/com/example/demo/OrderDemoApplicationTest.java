package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.demo.customer.model.Customer;
import com.example.demo.customer.service.CustomerService;
import com.example.demo.order.model.Order;
import com.example.demo.order.model.OrderDetails;
import com.example.demo.order.service.OrderService;
import com.example.demo.product.model.Product;
import com.example.demo.product.service.ProductService;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class OrderDemoApplicationTest {

    private static final Path DATA_DIR = createTempDir();

    @DynamicPropertySource
    static void dataDir(DynamicPropertyRegistry registry) {
        registry.add("demo.data-dir", DATA_DIR::toString);
    }

    @Autowired
    CustomerService customers;

    @Autowired
    ProductService products;

    @Autowired
    OrderService orders;

    @Test
    void placesOrderAcrossDomainsAndPersistsToCsv() throws IOException {
        Customer customer = customers.createCustomer("Carol", "carol@example.com");
        Product product = products.createProduct("Desk", new BigDecimal("120.50"));

        Order order = orders.placeOrder(customer.id(), product.id(), 2);

        assertThat(order.totalPrice()).isEqualByComparingTo("241.00");
        OrderDetails details = orders.getOrderDetails(order.id());
        assertThat(details.customer()).isEqualTo(customer);
        assertThat(details.product()).isEqualTo(product);
        assertThat(Files.readAllLines(DATA_DIR.resolve("orders.csv")))
                .contains(order.id() + "," + customer.id() + "," + product.id() + ",2,241.00");
    }

    @Test
    void rejectsOrderForUnknownCustomer() {
        Product product = products.createProduct("Chair", new BigDecimal("80"));

        assertThatThrownBy(() -> orders.placeOrder(9999, product.id(), 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown customer");
    }

    private static Path createTempDir() {
        try {
            return Files.createTempDirectory("order-demo-test");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
