package com.orderpilot.config;
import jakarta.persistence.*;
import org.hibernate.cfg.AvailableSettings;
import java.util.*;
public final class DatabaseConfig {
 private static volatile EntityManagerFactory emf;
 public static EntityManagerFactory emf(){
  if(emf==null) synchronized(DatabaseConfig.class){
   if(emf==null){
    Map<String,Object> p=new HashMap<>();
    boolean test=Boolean.getBoolean("orderpilot.test");
    String url=System.getenv("DB_URL");
    if(test){
     url="jdbc:h2:mem:orderpilot-tests;DB_CLOSE_DELAY=-1";
     p.put("jakarta.persistence.jdbc.driver","org.h2.Driver");
     p.put("jakarta.persistence.jdbc.user","sa");
     p.put("jakarta.persistence.jdbc.password","");
     p.put(AvailableSettings.HBM2DDL_AUTO,"create-drop");
    }else if(url==null||url.isBlank()){
     url="jdbc:h2:file:./data/orderpilot;AUTO_SERVER=TRUE";
     p.put("jakarta.persistence.jdbc.driver","org.h2.Driver");
     p.put("jakarta.persistence.jdbc.user","sa");
     p.put("jakarta.persistence.jdbc.password","");
     p.put(AvailableSettings.HBM2DDL_AUTO,"update");
    }else{
     p.put("jakarta.persistence.jdbc.driver","org.postgresql.Driver");
     p.put("jakarta.persistence.jdbc.user",System.getenv().getOrDefault("DB_USERNAME",""));
     p.put("jakarta.persistence.jdbc.password",System.getenv().getOrDefault("DB_PASSWORD",""));
     p.put(AvailableSettings.HBM2DDL_AUTO,"update");
    }
    p.put("jakarta.persistence.jdbc.url",url);
    p.put(AvailableSettings.SHOW_SQL,"false");
    p.put(AvailableSettings.FORMAT_SQL,"false");
    p.put("hibernate.archive.autodetection","class");
    emf=Persistence.createEntityManagerFactory("orderpilot",p);
   }
  }
  return emf;
 }
 public static EntityManager em(){return emf().createEntityManager();}
}
