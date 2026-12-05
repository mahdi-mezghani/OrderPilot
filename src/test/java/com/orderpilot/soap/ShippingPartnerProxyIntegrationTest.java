package com.orderpilot.soap;

import com.orderpilot.soap.client.ShippingPartnerProxy;
import com.orderpilot.soap.dto.ShipmentResponse;
import com.orderpilot.soap.dto.ShipmentStatusResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.*;

class ShippingPartnerProxyIntegrationTest {
    @Test
    @EnabledIfSystemProperty(named = "orderpilot.soap.integration", matches = "true")
    void wsdlProxyBooksAndReadsShipmentStatus() {
        ShippingPartnerProxy proxy = new ShippingPartnerProxy();
        String reference = "ORD-PROXY-" + java.util.UUID.randomUUID();

        ShipmentResponse booked = proxy.bookShipment(reference, "Proxy Test", "22123456",
                "12 Test Street", "Tunis", "10.000");

        assertTrue(booked.isAccepted());
        assertNotNull(booked.getTrackingReference());
        assertEquals("BOOKED", booked.getShipmentStatus());
        ShipmentStatusResponse status = proxy.getShipmentStatus(booked.getTrackingReference());
        assertEquals(booked.getTrackingReference(), status.getTrackingReference());
        assertEquals("IN_TRANSIT", status.getCurrentStatus());
    }
}
