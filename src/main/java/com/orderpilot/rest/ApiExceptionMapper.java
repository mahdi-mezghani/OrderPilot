package com.orderpilot.rest;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.ext.*;
import java.time.Instant;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
@Provider
public class ApiExceptionMapper implements ExceptionMapper<Exception>{
 private static final Logger LOGGER=Logger.getLogger(ApiExceptionMapper.class.getName());
 public Response toResponse(Exception e){
  int status=e instanceof ApiException ae?ae.getStatus():e instanceof WebApplicationException web?web.getResponse().getStatus():500;
  String message=e instanceof ApiException?e.getMessage():e instanceof WebApplicationException web
   ?web.getMessage():"Internal server error";
  if(status>=500)LOGGER.log(Level.SEVERE,"Request failed with HTTP "+status,e);
  return Response.status(status).type(MediaType.APPLICATION_JSON)
   .entity(Map.of("error",message,"status",status,"timestamp",Instant.now().toString())).build();
 }
}
