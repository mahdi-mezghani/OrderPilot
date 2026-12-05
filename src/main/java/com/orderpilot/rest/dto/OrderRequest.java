package com.orderpilot.rest.dto;
import java.util.*;
public class OrderRequest {
 public Long customerId;
 public String notes;
 public List<OrderItemRequest> items=new ArrayList<>();
 public static class OrderItemRequest{public Long productId;public Integer quantity;}
}
