package com.orderpilot.domain;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.Check;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="usage_events") @Check(constraints="applied_rate >= 0 and event_type = 'ORDER_CONFIRMED'")
public class UsageEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @JsonIgnore @OneToOne(optional=false) @JoinColumn(name="order_id",unique=true) private Order order;
 @Column(name="event_type",nullable=false,length=30) private String eventType="ORDER_CONFIRMED";
 @Column(name="applied_rate",nullable=false,precision=10,scale=3) private BigDecimal appliedRate;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
 public Long getOrderId(){return order==null?null:order.getId();}
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public BigDecimal getAppliedRate(){return appliedRate;} public void setAppliedRate(BigDecimal v){appliedRate=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
