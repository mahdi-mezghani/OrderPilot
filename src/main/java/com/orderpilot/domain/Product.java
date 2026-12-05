package com.orderpilot.domain;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="products") @Check(constraints="price > 0 AND stock_quantity >= 0")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=50) private String sku;
 @Column(nullable=false,length=150) private String name;
 @Column(columnDefinition="TEXT") private String description;
 @Column(nullable=false,precision=10,scale=3) private BigDecimal price;
 @Column(name="stock_quantity",nullable=false) private Integer stockQuantity;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
 @Column(name="is_active",nullable=false) private boolean active=true;
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getSku(){return sku;} public void setSku(String sku){this.sku=sku;}
 public String getName(){return name;} public void setName(String name){this.name=name;}
 public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
 public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal price){this.price=price;}
 public Integer getStockQuantity(){return stockQuantity;} public void setStockQuantity(Integer stockQuantity){this.stockQuantity=stockQuantity;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
 public boolean isActive(){return active;} public void setActive(boolean active){this.active=active;}
}
