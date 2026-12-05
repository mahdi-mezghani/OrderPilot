package com.orderpilot.service;
import com.orderpilot.domain.Product;
import com.orderpilot.repository.Repository;
import com.orderpilot.rest.ApiException;
import com.orderpilot.config.DatabaseConfig;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
public class ProductService {
 private final Repository<Product> repo=new Repository<>(Product.class);
 public List<Product> list(){return repo.list().stream().filter(Product::isActive).toList();}
 public Product get(Long id){Product p=repo.find(id);if(p==null||!p.isActive())throw new ApiException(404,"Product not found");return p;}
 public Product create(Product p){validate(p);if(skuInUse(p.getSku(),null))throw new ApiException(409,"SKU already exists");p.setSku(p.getSku().trim());p.setName(p.getName().trim());p.setActive(true);p.setCreatedAt(Instant.now());p.setUpdatedAt(Instant.now());return repo.save(p);}
 public Product update(Long id,Product input){Product p=get(id);validate(input);if(skuInUse(input.getSku(),id))throw new ApiException(409,"SKU already exists");p.setSku(input.getSku().trim());p.setName(input.getName().trim());p.setDescription(input.getDescription());p.setPrice(input.getPrice());p.setStockQuantity(input.getStockQuantity());p.setUpdatedAt(Instant.now());return repo.save(p);}
 public void delete(Long id){Product p=get(id);p.setActive(false);p.setUpdatedAt(Instant.now());repo.save(p);}
 private void validate(Product p){
  if(p.getSku()==null||p.getSku().isBlank())throw new ApiException(400,"SKU is required");
  if(p.getName()==null||p.getName().isBlank())throw new ApiException(400,"Name is required");
  if(p.getPrice()==null||p.getPrice().compareTo(BigDecimal.ZERO)<=0)throw new ApiException(400,"Price must be greater than zero");
  if(p.getStockQuantity()==null||p.getStockQuantity()<0)throw new ApiException(400,"Stock quantity cannot be negative");
 }
 private boolean skuInUse(String sku,Long exceptId){try(EntityManager em=DatabaseConfig.em()){var query=exceptId==null?em.createQuery("select count(p) from Product p where lower(p.sku)=lower(:sku)",Long.class).setParameter("sku",sku.trim()):em.createQuery("select count(p) from Product p where lower(p.sku)=lower(:sku) and p.id<>:exceptId",Long.class).setParameter("sku",sku.trim()).setParameter("exceptId",exceptId);return query.getSingleResult()>0;}}
}
