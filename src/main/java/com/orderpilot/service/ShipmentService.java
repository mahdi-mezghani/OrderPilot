package com.orderpilot.service;
import com.orderpilot.config.DatabaseConfig;
import com.orderpilot.domain.*;
import com.orderpilot.rest.ApiException;
import com.orderpilot.soap.client.ShippingPartnerProxy;
import com.orderpilot.soap.dto.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.List;
public class ShipmentService {
 public List<Shipment> list(){try(EntityManager em=DatabaseConfig.em()){return em.createQuery("select s from Shipment s",Shipment.class).getResultList();}}
 public Shipment get(Long id){try(EntityManager em=DatabaseConfig.em()){Shipment s=em.find(Shipment.class,id);if(s==null)throw new ApiException(404,"Shipment not found");return s;}}
 public Shipment ship(Long orderId){
  EntityManager em=DatabaseConfig.em();EntityTransaction tx=em.getTransaction();
  String acceptedTrackingReference=null;
  boolean partnerAccepted=false;
  try{tx.begin();Order o=em.find(Order.class,orderId);if(o==null||o.getDeletedAt()!=null)throw new ApiException(404,"Order not found");if(o.getStatus()!=OrderStatus.PREPARING)throw new ApiException(409,"Only PREPARING orders may be shipped");
   Shipment existing=em.createQuery("select s from Shipment s where s.order.id=:id",Shipment.class).setParameter("id",orderId).getResultStream().findFirst().orElse(null);if(existing!=null)throw new ApiException(409,"Shipment already exists");
   ShipmentResponse response=new ShippingPartnerProxy().bookShipment(o.getOrderReference(),o.getCustomer().getFullName(),o.getCustomer().getPhone(),o.getCustomer().getAddress(),o.getCustomer().getCity(),o.getTotalAmount().toPlainString());
   if(!response.isAccepted())throw new ApiException(502,"Delivery partner rejected shipment: "+response.getMessage());
   acceptedTrackingReference=response.getTrackingReference();
   partnerAccepted=true;
   Shipment s=new Shipment();s.setOrder(o);s.setTrackingReference(response.getTrackingReference());s.setStatus(response.getShipmentStatus());s.setRecipientName(o.getCustomer().getFullName());s.setRecipientPhone(o.getCustomer().getPhone());s.setDeliveryAddress(o.getCustomer().getAddress());s.setCity(o.getCustomer().getCity());s.setCodAmount(o.getTotalAmount());em.persist(s);
   OrderStatusHistory h=new OrderStatusHistory();h.setOrder(o);h.setPreviousStatus(o.getStatus());h.setNewStatus(OrderStatus.SHIPPED);h.setReason("Shipment booked");h.setChangedAt(Instant.now());em.persist(h);o.setStatus(OrderStatus.SHIPPED);o.setUpdatedAt(Instant.now());tx.commit();return s;
  }catch(ApiException e){if(tx.isActive())tx.rollback();throw e;}catch(RuntimeException e){if(tx.isActive())tx.rollback();if(partnerAccepted)throw new ApiException(502,"Delivery partner accepted shipment with tracking reference "+acceptedTrackingReference+", but local recording failed: "+e.getMessage());throw new ApiException(502,"Delivery partner call failed: "+e.getMessage());}finally{em.close();}
 }
 public Shipment refresh(Long id){
  EntityManager em=DatabaseConfig.em();EntityTransaction tx=em.getTransaction();
  try{tx.begin();Shipment s=em.find(Shipment.class,id);if(s==null)throw new ApiException(404,"Shipment not found");ShipmentStatusResponse r=new ShippingPartnerProxy().getShipmentStatus(s.getTrackingReference());s.setStatus(r.getCurrentStatus());s.setLastStatusUpdate(Instant.now());
   Order order=s.getOrder();
   OrderStatus next=null;
   if("DELIVERED".equals(r.getCurrentStatus())&&order.getStatus()==OrderStatus.SHIPPED)next=OrderStatus.DELIVERED;
   if("RETURNED".equals(r.getCurrentStatus())&&order.getStatus()==OrderStatus.DELIVERED)next=OrderStatus.RETURNED;
   if(next!=null){
    OrderStatusHistory h=new OrderStatusHistory();h.setOrder(order);h.setPreviousStatus(order.getStatus());h.setNewStatus(next);h.setReason("Delivery partner status refresh");h.setChangedAt(Instant.now());em.persist(h);order.setStatus(next);order.setUpdatedAt(Instant.now());
   }
   tx.commit();return s;}catch(ApiException e){if(tx.isActive())tx.rollback();throw e;}finally{em.close();}
 }
}
