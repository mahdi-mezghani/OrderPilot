package com.orderpilot.service;
import com.orderpilot.domain.Customer;
import com.orderpilot.repository.Repository;
import com.orderpilot.rest.ApiException;
import java.time.Instant;
import java.util.List;
public class CustomerService {
 private final Repository<Customer> repo=new Repository<>(Customer.class);
 public List<Customer> list(){return repo.list().stream().filter(Customer::isActive).toList();}
 public Customer get(Long id){Customer c=repo.find(id);if(c==null||!c.isActive())throw new ApiException(404,"Customer not found");return c;}
 public Customer create(Customer c){validate(c);c.setActive(true);c.setCreatedAt(Instant.now());c.setUpdatedAt(Instant.now());return repo.save(c);}
 public Customer update(Long id,Customer input){Customer c=get(id);validate(input);c.setFullName(input.getFullName());c.setPhone(input.getPhone());c.setEmail(input.getEmail());c.setAddress(input.getAddress());c.setCity(input.getCity());c.setUpdatedAt(Instant.now());return repo.save(c);}
 public void delete(Long id){Customer c=get(id);c.setActive(false);c.setUpdatedAt(Instant.now());repo.save(c);}
 private void validate(Customer c){
  if(c.getFullName()==null||c.getFullName().isBlank())throw new ApiException(400,"Full name is required");
  if(c.getPhone()==null||c.getPhone().isBlank())throw new ApiException(400,"Phone is required");
  if(c.getAddress()==null||c.getAddress().isBlank())throw new ApiException(400,"Address is required");
  if(c.getCity()==null||c.getCity().isBlank())throw new ApiException(400,"City is required");
 }
}
