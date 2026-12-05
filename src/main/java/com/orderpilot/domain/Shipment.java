package com.orderpilot.domain;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.Check;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="shipments") @Check(constraints="cod_amount >= 0 and status in ('BOOKED','IN_TRANSIT','DELIVERED','FAILED','RETURNED')")
public class Shipment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @JsonIgnore @OneToOne(optional=false) @JoinColumn(name="order_id",unique=true) private Order order;
 @Column(name="tracking_reference",nullable=false,unique=true,length=50) private String trackingReference;
 @Column(nullable=false,length=20) private String status;
 @Column(name="recipient_name",nullable=false,length=150) private String recipientName;
 @Column(name="recipient_phone",nullable=false,length=20) private String recipientPhone;
 @Column(name="delivery_address",nullable=false,columnDefinition="TEXT") private String deliveryAddress;
 @Column(nullable=false,length=100) private String city;
 @Column(name="cod_amount",nullable=false,precision=10,scale=3) private BigDecimal codAmount;
 @Column(name="booked_at",nullable=false) private Instant bookedAt=Instant.now();
 @Column(name="last_status_update",nullable=false) private Instant lastStatusUpdate=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
 public Long getOrderId(){return order==null?null:order.getId();}
 public String getOrderReference(){return order==null?null:order.getOrderReference();}
 public String getTrackingReference(){return trackingReference;} public void setTrackingReference(String v){trackingReference=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getRecipientName(){return recipientName;} public void setRecipientName(String v){recipientName=v;}
 public String getRecipientPhone(){return recipientPhone;} public void setRecipientPhone(String v){recipientPhone=v;}
 public String getDeliveryAddress(){return deliveryAddress;} public void setDeliveryAddress(String v){deliveryAddress=v;}
 public String getCity(){return city;} public void setCity(String v){city=v;}
 public BigDecimal getCodAmount(){return codAmount;} public void setCodAmount(BigDecimal v){codAmount=v;}
 public Instant getBookedAt(){return bookedAt;} public void setBookedAt(Instant v){bookedAt=v;}
 public Instant getLastStatusUpdate(){return lastStatusUpdate;} public void setLastStatusUpdate(Instant v){lastStatusUpdate=v;}
}
