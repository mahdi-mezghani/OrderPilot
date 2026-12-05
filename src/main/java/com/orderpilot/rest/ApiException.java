package com.orderpilot.rest;
import jakarta.ws.rs.core.Response;
public class ApiException extends RuntimeException {
 private final int status;
 public ApiException(int status,String message){super(message);this.status=status;}
 public int getStatus(){return status;}
 public Response.StatusType status(){return Response.Status.fromStatusCode(status);}
}
