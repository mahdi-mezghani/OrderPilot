package com.orderpilot.soap.dto;
import jakarta.xml.bind.annotation.*;
@XmlAccessorType(XmlAccessType.FIELD)
public class ShipmentResponse {
 private boolean accepted;private String trackingReference;private String shipmentStatus;private String message;
 public boolean isAccepted(){return accepted;} public void setAccepted(boolean v){accepted=v;}
 public String getTrackingReference(){return trackingReference;} public void setTrackingReference(String v){trackingReference=v;}
 public String getShipmentStatus(){return shipmentStatus;} public void setShipmentStatus(String v){shipmentStatus=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
}
