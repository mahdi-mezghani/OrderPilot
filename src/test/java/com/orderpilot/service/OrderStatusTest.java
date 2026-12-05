package com.orderpilot.service;
import com.orderpilot.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class OrderStatusTest {
 private final OrderService service=new OrderService();
 @Test void allowsConfirmFromPending(){assertTrue(service.canTransition(OrderStatus.PENDING,OrderStatus.CONFIRMED));}
 @Test void rejectsDeliveryFromPending(){assertFalse(service.canTransition(OrderStatus.PENDING,OrderStatus.DELIVERED));}
 @Test void allowsPreparingShipmentFlow(){assertTrue(service.canTransition(OrderStatus.CONFIRMED,OrderStatus.PREPARING));assertTrue(service.canTransition(OrderStatus.PREPARING,OrderStatus.SHIPPED));assertTrue(service.canTransition(OrderStatus.SHIPPED,OrderStatus.DELIVERED));}
 @Test void allowsReturnOnlyAfterDelivered(){assertTrue(service.canTransition(OrderStatus.DELIVERED,OrderStatus.RETURNED));assertFalse(service.canTransition(OrderStatus.SHIPPED,OrderStatus.RETURNED));}
}
