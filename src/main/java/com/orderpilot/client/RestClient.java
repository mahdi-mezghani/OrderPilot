package com.orderpilot.client;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
public class RestClient {
 private final HttpClient http=HttpClient.newHttpClient();
 private final ObjectMapper json=new ObjectMapper();
 private final String baseUrl=System.getProperty("orderpilot.api","http://localhost:8080/api");
 public JsonNode get(String path){return request("GET",path,null);}
 public JsonNode post(String path,Object body){return request("POST",path,body);}
 public JsonNode put(String path,Object body){return request("PUT",path,body);}
 public void delete(String path){request("DELETE",path,null);}
 private JsonNode request(String method,String path,Object body){
  if(path==null||!path.startsWith("/")||path.startsWith("//"))throw new IllegalArgumentException("API path must start with one slash, for example /products");
  URI uri=URI.create(baseUrl+path);
  HttpRequest.Builder builder=HttpRequest.newBuilder(uri).header("Accept","application/json");
  if(body!=null)builder.header("Content-Type","application/json");
  switch(method){
   case "GET"->builder.GET();
   case "DELETE"->builder.DELETE();
   case "POST"->builder.POST(HttpRequest.BodyPublishers.ofString(serialize(body),StandardCharsets.UTF_8));
   case "PUT"->builder.PUT(HttpRequest.BodyPublishers.ofString(serialize(body),StandardCharsets.UTF_8));
   default->throw new IllegalArgumentException("Unsupported HTTP method: "+method);
  }
  try{
   HttpResponse<String> response=http.send(builder.build(),HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
   if(response.statusCode()>=400)throw new ApiException(response.statusCode(),errorMessage(response.body()));
   if(response.statusCode()==204||response.body().isBlank())return json.nullNode();
   return json.readTree(response.body());
  }catch(InterruptedException e){Thread.currentThread().interrupt();throw new IllegalStateException("Request to "+uri+" was interrupted",e);}
  catch(IOException e){throw new IllegalStateException("Cannot connect to OrderPilot REST API at "+baseUrl+". Confirm RestServer is running.",e);}
 }
 private String serialize(Object value){try{return json.writeValueAsString(value);}catch(IOException e){throw new IllegalArgumentException("Unable to encode request JSON",e);}}
 private String errorMessage(String body){try{JsonNode node=json.readTree(body);return node.path("error").asText(body);}catch(IOException e){return body;}}
 public static class ApiException extends RuntimeException{
  private final int statusCode;
  public ApiException(int statusCode,String message){super("REST API returned HTTP "+statusCode+": "+message);this.statusCode=statusCode;}
  public int getStatusCode(){return statusCode;}
 }
}
