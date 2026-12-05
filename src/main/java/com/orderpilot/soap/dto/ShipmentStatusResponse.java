package com.orderpilot.soap.dto;
import jakarta.xml.bind.annotation.*;
@XmlAccessorType(XmlAccessType.FIELD)
public class ShipmentStatusResponse {
 private String trackingReference;private String currentStatus;private String message;
 public String getTrackingReference(){return trackingReference;} public void setTrackingReference(String v){trackingReference=v;}
 public String getCurrentStatus(){return currentStatus;} public void setCurrentStatus(String v){currentStatus=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
}
