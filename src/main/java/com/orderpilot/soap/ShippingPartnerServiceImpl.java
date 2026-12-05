package com.orderpilot.soap;
import jakarta.jws.*;
import com.orderpilot.soap.dto.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
@WebService(endpointInterface="com.orderpilot.soap.ShippingPartnerService",serviceName="ShippingPartnerService",portName="ShippingPartnerPort",targetNamespace="http://soap.orderpilot.com/shipping")
public class ShippingPartnerServiceImpl implements ShippingPartnerService {
 private static final Map<String,ShipmentStatusResponse> shipments=new ConcurrentHashMap<>();
 @Override public ShipmentResponse bookShipment(String orderReference,String recipientName,String phone,String address,String city,String codAmount){
  ShipmentResponse r=new ShipmentResponse();
  if(orderReference==null||orderReference.isBlank()){r.setAccepted(false);r.setMessage("Order reference is required");return r;}
  String tracking="TRK-"+Integer.toHexString((orderReference+recipientName).hashCode()).toUpperCase(Locale.ROOT)+"-"+Math.abs(orderReference.hashCode()%10000);
  r.setAccepted(true);r.setTrackingReference(tracking);r.setShipmentStatus("BOOKED");r.setMessage("Shipment accepted");
  ShipmentStatusResponse s=new ShipmentStatusResponse();s.setTrackingReference(tracking);s.setCurrentStatus("BOOKED");s.setMessage("Shipment booked");
  shipments.putIfAbsent(tracking,s);return r;
 }
 @Override public ShipmentStatusResponse getShipmentStatus(String trackingReference){
  ShipmentStatusResponse s=shipments.get(trackingReference);
  if(s==null){s=new ShipmentStatusResponse();s.setTrackingReference(trackingReference);s.setCurrentStatus("FAILED");s.setMessage("Tracking reference not found");}
  else if("BOOKED".equals(s.getCurrentStatus())){s.setCurrentStatus("IN_TRANSIT");s.setMessage("Status progressed by deterministic simulator");}
  else if("IN_TRANSIT".equals(s.getCurrentStatus())){s.setCurrentStatus("DELIVERED");s.setMessage("Status progressed by deterministic simulator");}
  return s;
 }
 public static void progress(String trackingReference,String status){ShipmentStatusResponse s=shipments.get(trackingReference);if(s!=null){s.setCurrentStatus(status);s.setMessage("Status updated by demonstration mechanism");}}
}
