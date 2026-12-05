package com.orderpilot.rest.resource;
import com.orderpilot.service.ShipmentService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class ShipmentResource {
 private final ShipmentService service=new ShipmentService();
 @GET @Path("/shipments") public Response list(){return Response.ok(service.list()).build();}
 @GET @Path("/shipments/{id}") public Response get(@PathParam("id")Long id){return Response.ok(service.get(id)).build();}
 @POST @Path("/shipments/{id}/refresh-status") public Response refresh(@PathParam("id")Long id){return Response.ok(service.refresh(id)).build();}
}
