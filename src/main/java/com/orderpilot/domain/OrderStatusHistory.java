package com.orderpilot.domain;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;
@Entity @Table(name="order_status_history")
public class OrderStatusHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @JsonIgnore @ManyToOne(optional=false) @JoinColumn(name="order_id") private Order order;
 @Enumerated(EnumType.STRING) @Column(name="previous_status") private OrderStatus previousStatus;
 @Enumerated(EnumType.STRING) @Column(name="new_status",nullable=false) private OrderStatus newStatus;
 @Column(name="changed_at",nullable=false) private Instant changedAt=Instant.now();
 private String reason;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
 public OrderStatus getPreviousStatus(){return previousStatus;} public void setPreviousStatus(OrderStatus v){previousStatus=v;}
 public OrderStatus getNewStatus(){return newStatus;} public void setNewStatus(OrderStatus v){newStatus=v;}
 public Instant getChangedAt(){return changedAt;} public void setChangedAt(Instant v){changedAt=v;}
 public String getReason(){return reason;} public void setReason(String v){reason=v;}
}
