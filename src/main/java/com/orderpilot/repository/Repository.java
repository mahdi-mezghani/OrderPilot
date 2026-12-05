package com.orderpilot.repository;
import jakarta.persistence.*;
import java.util.*;
import com.orderpilot.config.DatabaseConfig;
public class Repository<T> {
 private final Class<T> type;
 public Repository(Class<T> type){this.type=type;}
 public T find(Long id){try(EntityManager em=DatabaseConfig.em()){return em.find(type,id);}}
 public List<T> list(){try(EntityManager em=DatabaseConfig.em()){return em.createQuery("from "+type.getSimpleName(),type).getResultList();}}
 public T save(T entity){EntityManager em=DatabaseConfig.em(); EntityTransaction tx=em.getTransaction();try{tx.begin();T out=em.contains(entity)?entity:em.merge(entity);tx.commit();return out;}catch(RuntimeException e){if(tx.isActive())tx.rollback();throw e;}finally{em.close();}}
 public void delete(T entity){EntityManager em=DatabaseConfig.em();EntityTransaction tx=em.getTransaction();try{tx.begin();T managed=em.contains(entity)?entity:em.merge(entity);em.remove(managed);tx.commit();}catch(RuntimeException e){if(tx.isActive())tx.rollback();throw e;}finally{em.close();}}
}
