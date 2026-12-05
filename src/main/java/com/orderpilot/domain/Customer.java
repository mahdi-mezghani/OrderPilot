package com.orderpilot.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="customers")
public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="full_name",nullable=false,length=150) private String fullName;
 @Column(nullable=false,length=20) private String phone;
 @Column(length=150) private String email;
 @Column(nullable=false,columnDefinition="TEXT") private String address;
 @Column(nullable=false,length=100) private String city;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
 @Column(name="is_active",nullable=false) private boolean active=true;
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public String getCity(){return city;} public void setCity(String v){city=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
