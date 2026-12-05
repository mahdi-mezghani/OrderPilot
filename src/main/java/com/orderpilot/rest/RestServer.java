package com.orderpilot.rest;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.orderpilot.rest.resource.*;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.jackson.JacksonFeature;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;
import java.net.URI;
public class RestServer {
 @Provider public static class JacksonProvider implements ContextResolver<ObjectMapper>{private final ObjectMapper mapper=new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);public ObjectMapper getContext(Class<?> type){return mapper;}}
 public static void main(String[] args)throws Exception{
  ResourceConfig rc=new ResourceConfig().packages("com.orderpilot.rest").register(JacksonFeature.class).register(JacksonProvider.class).register(ApiExceptionMapper.class);
  rc.register(ProductResource.class).register(CustomerResource.class).register(OrderResource.class).register(ShipmentResource.class).register(UsageResource.class);
  int port=Integer.getInteger("orderpilot.rest.port",8080);
  HttpServer server=GrizzlyHttpServerFactory.createHttpServer(URI.create("http://localhost:"+port),rc,false);
  server.start();
  System.out.println("REST server started at http://localhost:"+port+"/api");
  Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
  Thread.currentThread().join();
 }
}
