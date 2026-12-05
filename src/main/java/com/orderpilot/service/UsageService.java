package com.orderpilot.service;
import com.orderpilot.config.DatabaseConfig;
import com.orderpilot.domain.UsageEvent;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
public class UsageService {
 public List<UsageEvent> list(){try(EntityManager em=DatabaseConfig.em()){return em.createQuery("select u from UsageEvent u",UsageEvent.class).getResultList();}}
 public Map<String,Object> summary(){try(EntityManager em=DatabaseConfig.em()){List<UsageEvent> events=list();BigDecimal total=events.stream().map(UsageEvent::getAppliedRate).reduce(BigDecimal.ZERO,BigDecimal::add);return Map.of("eventCount",events.size(),"totalCharges",total,"illustrativeRate","0.500 TND");}}
}
