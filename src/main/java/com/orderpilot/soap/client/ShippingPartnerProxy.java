package com.orderpilot.soap.client;
import com.orderpilot.soap.dto.ShipmentResponse;
import com.orderpilot.soap.dto.ShipmentStatusResponse;
import com.orderpilot.soap.generated.ShippingPartnerService;
import com.orderpilot.soap.generated.ShippingPartnerService_Service;
import jakarta.xml.ws.BindingProvider;
import java.net.URL;
public class ShippingPartnerProxy {
 private final ShippingPartnerService port;
 public ShippingPartnerProxy(){
  try{
   URL wsdl=new URL(System.getProperty("orderpilot.soap.wsdl","http://localhost:8081/ws/shipping?wsdl"));
   ShippingPartnerService_Service service=new ShippingPartnerService_Service(wsdl);
   port=service.getShippingPartnerPort();
   ((BindingProvider)port).getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY,
    System.getProperty("orderpilot.soap.endpoint","http://localhost:8081/ws/shipping"));
  }catch(Exception e){throw new IllegalStateException("Cannot initialize SOAP client from WSDL",e);}
 }
 public ShipmentResponse bookShipment(String orderReference,String recipientName,String phone,String address,String city,String codAmount){
  com.orderpilot.soap.generated.ShipmentResponse generated=port.bookShipment(orderReference,recipientName,phone,address,city,codAmount);
  ShipmentResponse response=new ShipmentResponse();
  response.setAccepted(generated.isAccepted());
  response.setTrackingReference(generated.getTrackingReference());
  response.setShipmentStatus(generated.getShipmentStatus());
  response.setMessage(generated.getMessage());
  return response;
 }
 public ShipmentStatusResponse getShipmentStatus(String trackingReference){
  com.orderpilot.soap.generated.ShipmentStatusResponse generated=port.getShipmentStatus(trackingReference);
  ShipmentStatusResponse response=new ShipmentStatusResponse();
  response.setTrackingReference(generated.getTrackingReference());
  response.setCurrentStatus(generated.getCurrentStatus());
  response.setMessage(generated.getMessage());
  return response;
 }
}
