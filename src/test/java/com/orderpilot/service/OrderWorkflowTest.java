package com.orderpilot.service;

import com.orderpilot.domain.*;
import com.orderpilot.rest.ApiException;
import com.orderpilot.rest.dto.OrderRequest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderWorkflowTest {
    private final ProductService products = new ProductService();
    private final CustomerService customers = new CustomerService();
    private final OrderService orders = new OrderService();

    @Test
    void confirmationDeductsStockOnceAndCancellationRestoresItWithoutDeletingUsage() {
        Product product = createProduct(12);
        Customer customer = createCustomer();
        Order order = orders.create(orderRequest(customer, product, 2, 1));

        assertEquals(new BigDecimal("30.000"), order.getTotalAmount());
        assertEquals(12, products.get(product.getId()).getStockQuantity());

        Order confirmed = orders.transition(order.getId(), OrderStatus.CONFIRMED, "test confirm");
        assertEquals(OrderStatus.CONFIRMED, confirmed.getStatus());
        assertEquals(9, products.get(product.getId()).getStockQuantity());
        assertEquals(1, countUsageEvents(order.getId()));

        ApiException duplicate = assertThrows(ApiException.class,
                () -> orders.transition(order.getId(), OrderStatus.CONFIRMED, null));
        assertEquals(409, duplicate.getStatus());
        assertEquals(9, products.get(product.getId()).getStockQuantity());
        assertEquals(1, countUsageEvents(order.getId()));

        orders.transition(order.getId(), OrderStatus.CANCELLED, "test cancel");
        assertEquals(12, products.get(product.getId()).getStockQuantity());
        assertEquals(1, countUsageEvents(order.getId()));
        assertEquals(2, orders.history(order.getId()).size());
    }

    @Test
    void insufficientStockAtConfirmationLeavesOrderPendingAndDoesNotCreateUsage() {
        Product product = createProduct(0);
        Customer customer = createCustomer();
        Order order = orders.create(orderRequest(customer, product, 1));

        ApiException failure = assertThrows(ApiException.class,
                () -> orders.transition(order.getId(), OrderStatus.CONFIRMED, null));

        assertEquals(409, failure.getStatus());
        assertEquals(OrderStatus.PENDING, orders.get(order.getId()).getStatus());
        assertEquals(0, products.get(product.getId()).getStockQuantity());
        assertEquals(0, countUsageEvents(order.getId()));
        assertTrue(orders.history(order.getId()).isEmpty());
    }

    @Test
    void preparingTransitionReturnsOrderWithItemsAvailableAfterSessionCloses() {
        Product product = createProduct(4);
        Customer customer = createCustomer();
        Order order = orders.create(orderRequest(customer, product, 1));
        orders.transition(order.getId(), OrderStatus.CONFIRMED, null);

        Order preparing = orders.transition(order.getId(), OrderStatus.PREPARING, null);

        assertEquals(OrderStatus.PREPARING, preparing.getStatus());
        assertEquals(1, preparing.getItems().size());
        assertEquals("Workflow item", preparing.getItems().get(0).getProduct().getName());
    }

    @Test
    void pendingEditMergesDuplicateProductLinesAndRecalculatesServerTotal() {
        Product product = createProduct(4);
        Customer customer = createCustomer();
        Order order = orders.create(orderRequest(customer, product, 1));
        OrderRequest edit = orderRequest(customer, product, 2, 1);

        Order updated = orders.update(order.getId(), edit);

        assertEquals(new BigDecimal("30.000"), updated.getTotalAmount());
        assertEquals(1, updated.getItems().size());
        assertEquals(3, updated.getItems().get(0).getQuantity());
    }

    private Product createProduct(int stock) {
        Product product = new Product();
        product.setSku("TEST-" + java.util.UUID.randomUUID());
        product.setName("Workflow item");
        product.setPrice(new BigDecimal("10.000"));
        product.setStockQuantity(stock);
        return products.create(product);
    }

    private Customer createCustomer() {
        Customer customer = new Customer();
        customer.setFullName("Test Merchant Customer");
        customer.setPhone("22123456");
        customer.setAddress("Test address");
        customer.setCity("Tunis");
        return customers.create(customer);
    }

    private OrderRequest orderRequest(Customer customer, Product product, int... quantities) {
        OrderRequest request = new OrderRequest();
        request.customerId = customer.getId();
        for (int quantity : quantities) {
            OrderRequest.OrderItemRequest item = new OrderRequest.OrderItemRequest();
            item.productId = product.getId();
            item.quantity = quantity;
            request.items.add(item);
        }
        return request;
    }

    private long countUsageEvents(Long orderId) {
        try (EntityManager em = com.orderpilot.config.DatabaseConfig.em()) {
            return em.createQuery("select count(u) from UsageEvent u where u.order.id=:id", Long.class)
                    .setParameter("id", orderId).getSingleResult();
        }
    }
}
