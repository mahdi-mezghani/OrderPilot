package com.orderpilot.soap;
import jakarta.jws.*;
import com.orderpilot.soap.dto.*;
@WebService(name="ShippingPartnerService",targetNamespace="http://soap.orderpilot.com/shipping")
public interface ShippingPartnerService {
 @WebMethod ShipmentResponse bookShipment(@WebParam(name="orderReference")String orderReference,@WebParam(name="recipientName")String recipientName,@WebParam(name="phone")String phone,@WebParam(name="address")String address,@WebParam(name="city")String city,@WebParam(name="codAmount")String codAmount);
 @WebMethod ShipmentStatusResponse getShipmentStatus(@WebParam(name="trackingReference")String trackingReference);
}
