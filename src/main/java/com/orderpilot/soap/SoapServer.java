package com.orderpilot.soap;
import jakarta.xml.ws.Endpoint;
public class SoapServer {
 public static void main(String[] args){
  Endpoint.publish("http://localhost:8081/ws/shipping",new ShippingPartnerServiceImpl());
  System.out.println("SOAP server started at http://localhost:8081/ws/shipping");
  System.out.println("WSDL: http://localhost:8081/ws/shipping?wsdl");
  try{Thread.currentThread().join();}catch(InterruptedException e){Thread.currentThread().interrupt();}
 }
}
