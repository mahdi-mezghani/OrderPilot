package com.orderpilot.domain;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Entity @Table(name="orders") @Check(constraints="status in ('PENDING','CONFIRMED','PREPARING','SHIPPED','DELIVERED','CANCELLED','RETURNED') and total_amount >= 0")
public class Order {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="order_reference",nullable=false,unique=true,length=30) private String orderReference;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="customer_id") private Customer customer;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private OrderStatus status=OrderStatus.PENDING;
 @Column(name="total_amount",nullable=false,precision=10,scale=3) private BigDecimal totalAmount=BigDecimal.ZERO;
 @Column(columnDefinition="TEXT") private String notes;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
 @Column(name="confirmed_at") private Instant confirmedAt;
 @Column(name="deleted_at") private Instant deletedAt;
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) private List<OrderItem> items=new ArrayList<>();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getOrderReference(){return orderReference;} public void setOrderReference(String v){orderReference=v;}
 public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;}
 public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus v){status=v;}
 public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal v){totalAmount=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
 public Instant getConfirmedAt(){return confirmedAt;} public void setConfirmedAt(Instant v){confirmedAt=v;}
 public Instant getDeletedAt(){return deletedAt;} public void setDeletedAt(Instant v){deletedAt=v;}
 public List<OrderItem> getItems(){return items;} public void setItems(List<OrderItem> v){items=v;}
}
