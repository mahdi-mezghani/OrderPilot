package com.orderpilot.service;
import com.orderpilot.config.*;
import com.orderpilot.domain.*;
import com.orderpilot.rest.ApiException;
import com.orderpilot.rest.dto.OrderRequest;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
public class OrderService {
 public List<Order> list(){
  try(EntityManager em=DatabaseConfig.em()){
  return em.createQuery("select distinct o from Order o join fetch o.customer left join fetch o.items i left join fetch i.product where o.deletedAt is null order by o.id desc",Order.class).getResultList();
  }
 }
 public Order get(Long id){
  try(EntityManager em=DatabaseConfig.em()){Order o=em.createQuery("select distinct o from Order o join fetch o.customer left join fetch o.items i left join fetch i.product where o.id=:id",Order.class).setParameter("id",id).getResultStream().findFirst().orElse(null);if(o==null||o.getDeletedAt()!=null)throw new ApiException(404,"Order not found");return o;}
 }
 public Order create(OrderRequest r){
  if(r.customerId==null||r.items==null||r.items.isEmpty())throw new ApiException(400,"Customer and at least one item are required");
  EntityManager em=DatabaseConfig.em(); EntityTransaction tx=em.getTransaction();
  try{tx.begin();Customer customer=em.find(Customer.class,r.customerId);if(customer==null||!customer.isActive())throw new ApiException(400,"Active customer is required");
   Order order=new Order();order.setCustomer(customer);order.setNotes(r.notes);order.setOrderReference(generateReference());
   Map<Long,Integer> qty=new LinkedHashMap<>();
   for(OrderRequest.OrderItemRequest i:r.items){if(i.productId==null||i.quantity==null||i.quantity<=0)throw new ApiException(400,"Valid product and quantity are required");qty.merge(i.productId,i.quantity,Integer::sum);}
   BigDecimal total=BigDecimal.ZERO;
   for(var entry:qty.entrySet()){Product p=em.find(Product.class,entry.getKey());if(p==null||!p.isActive())throw new ApiException(400,"All products must be active");int q=entry.getValue();BigDecimal subtotal=p.getPrice().multiply(BigDecimal.valueOf(q)).setScale(3);total=total.add(subtotal);
    OrderItem oi=new OrderItem();oi.setOrder(order);oi.setProduct(p);oi.setQuantity(q);oi.setUnitPrice(p.getPrice());oi.setSubtotal(subtotal);order.getItems().add(oi);
   }
   order.setTotalAmount(total);em.persist(order);for(OrderItem i:order.getItems())em.persist(i);tx.commit();return order;
  }catch(ApiException e){if(tx.isActive())tx.rollback();throw e;}catch(RuntimeException e){if(tx.isActive())tx.rollback();throw e;}finally{em.close();}
 }
 public Order update(Long id,OrderRequest r){if(r==null||r.items==null||r.items.isEmpty())throw new ApiException(400,"At least one order item is required");EntityManager em=DatabaseConfig.em();EntityTransaction tx=em.getTransaction();try{tx.begin();Order order=em.find(Order.class,id);if(order==null||order.getDeletedAt()!=null)throw new ApiException(404,"Order not found");if(order.getStatus()!=OrderStatus.PENDING)throw new ApiException(409,"Only pending orders may be edited");
  if(r.customerId!=null){Customer customer=em.find(Customer.class,r.customerId);if(customer==null||!customer.isActive())throw new ApiException(400,"Active customer is required");order.setCustomer(customer);}
  Map<Long,Integer> quantities=new LinkedHashMap<>();
  for(OrderRequest.OrderItemRequest ri:r.items){if(ri.productId==null||ri.quantity==null||ri.quantity<=0)throw new ApiException(400,"Valid product and quantity are required");quantities.merge(ri.productId,ri.quantity,Integer::sum);}
  order.getItems().clear();em.flush();BigDecimal total=BigDecimal.ZERO;
  for(var entry:quantities.entrySet()){Product p=em.find(Product.class,entry.getKey());if(p==null||!p.isActive())throw new ApiException(400,"All products must be active");int quantity=entry.getValue();
   BigDecimal sub=p.getPrice().multiply(BigDecimal.valueOf(quantity)).setScale(3);total=total.add(sub);OrderItem oi=new OrderItem();oi.setOrder(order);oi.setProduct(p);oi.setQuantity(quantity);oi.setUnitPrice(p.getPrice());oi.setSubtotal(sub);order.getItems().add(oi);em.persist(oi);}
  order.setNotes(r.notes);order.setTotalAmount(total);order.setUpdatedAt(Instant.now());tx.commit();return order;}catch(ApiException e){if(tx.isActive())tx.rollback();throw e;}catch(RuntimeException e){if(tx.isActive())tx.rollback();throw e;}finally{em.close();}}
 public void delete(Long id){EntityManager em=DatabaseConfig.em();EntityTransaction tx=em.getTransaction();try{tx.begin();Order o=em.find(Order.class,id);if(o==null)throw new ApiException(404,"Order not found");if(o.getStatus()!=OrderStatus.PENDING)throw new ApiException(409,"Only pending orders may be deleted");o.setDeletedAt(Instant.now());o.setUpdatedAt(Instant.now());tx.commit();}catch(ApiException e){if(tx.isActive())tx.rollback();throw e;}finally{em.close();}}
 public Order transition(Long id,OrderStatus target,String reason){EntityManager em=DatabaseConfig.em();EntityTransaction tx=em.getTransaction();try{tx.begin();Order o=em.find(Order.class,id);if(o==null||o.getDeletedAt()!=null)throw new ApiException(404,"Order not found");
  if(o.getStatus()==target&&target==OrderStatus.CONFIRMED)throw new ApiException(409,"Order is already confirmed");
  if(!canTransition(o.getStatus(),target))throw new ApiException(409,"Invalid status transition "+o.getStatus()+" -> "+target);
  if(target==OrderStatus.CONFIRMED){
   for(OrderItem oi:o.getItems()){if(!oi.getProduct().isActive())throw new ApiException(409,"Inactive product "+oi.getProduct().getName());if(oi.getProduct().getStockQuantity()<oi.getQuantity())throw new ApiException(409,"Insufficient stock");
    oi.getProduct().setStockQuantity(oi.getProduct().getStockQuantity()-oi.getQuantity());oi.getProduct().setUpdatedAt(Instant.now());}
   UsageEvent existing=em.createQuery("select u from UsageEvent u where u.order.id=:id",UsageEvent.class).setParameter("id",id).getResultStream().findFirst().orElse(null);if(existing!=null)throw new ApiException(409,"Usage event already exists");
   UsageEvent ue=new UsageEvent();ue.setOrder(o);ue.setEventType("ORDER_CONFIRMED");ue.setAppliedRate(Config.USAGE_RATE);em.persist(ue);o.setConfirmedAt(Instant.now());
  }
  if(target==OrderStatus.CANCELLED&&(o.getStatus()==OrderStatus.CONFIRMED||o.getStatus()==OrderStatus.PREPARING)){
   for(OrderItem oi:o.getItems()){Product p=oi.getProduct();p.setStockQuantity(p.getStockQuantity()+oi.getQuantity());p.setUpdatedAt(Instant.now());}
  }
  if(target==OrderStatus.CANCELLED&&o.getStatus()==OrderStatus.SHIPPED)throw new ApiException(409,"Cannot cancel after shipment");
  record(em,o,target,reason);o.setStatus(target);o.setUpdatedAt(Instant.now());tx.commit();hydrate(o);return o;}catch(ApiException e){if(tx.isActive())tx.rollback();throw e;}catch(RuntimeException e){if(tx.isActive())tx.rollback();throw e;}finally{em.close();}}
 private void hydrate(Order order){order.getCustomer().getFullName();for(OrderItem item:order.getItems())item.getProduct().getName();}
 private void record(EntityManager em,Order o,OrderStatus target,String reason){OrderStatus prev=o.getStatus();OrderStatusHistory h=new OrderStatusHistory();h.setOrder(o);h.setPreviousStatus(prev);h.setNewStatus(target);h.setReason(reason);h.setChangedAt(Instant.now());em.persist(h);}
 public List<OrderStatusHistory> history(Long id){try(EntityManager em=DatabaseConfig.em()){Order order=em.find(Order.class,id);if(order==null)throw new ApiException(404,"Order not found");return em.createQuery("select h from OrderStatusHistory h where h.order.id=:id order by h.changedAt",OrderStatusHistory.class).setParameter("id",id).getResultList();}}
 public boolean canTransition(OrderStatus a,OrderStatus b){
  return switch(a){case PENDING->b==OrderStatus.CONFIRMED||b==OrderStatus.CANCELLED;case CONFIRMED->b==OrderStatus.PREPARING||b==OrderStatus.CANCELLED;case PREPARING->b==OrderStatus.SHIPPED||b==OrderStatus.CANCELLED;case SHIPPED->b==OrderStatus.DELIVERED;case DELIVERED->b==OrderStatus.RETURNED;default->false;};
 }
 private String generateReference(){return "ORD-"+UUID.randomUUID().toString().substring(0,12).toUpperCase(Locale.ROOT);}
}
