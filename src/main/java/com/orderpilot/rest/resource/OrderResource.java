package com.orderpilot.rest.resource;
import com.orderpilot.domain.OrderStatus;
import com.orderpilot.rest.dto.OrderRequest;
import com.orderpilot.service.OrderService;
import com.orderpilot.service.ShipmentService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {
 private final OrderService service=new OrderService();
 private final ShipmentService shipments=new ShipmentService();
 @POST public Response create(OrderRequest r){return Response.status(201).entity(service.create(r)).build();}
 @GET public Response list(){return Response.ok(service.list()).build();}
 @GET @Path("/{id}") public Response get(@PathParam("id")Long id){return Response.ok(service.get(id)).build();}
 @PUT @Path("/{id}") public Response update(@PathParam("id")Long id,OrderRequest r){return Response.ok(service.update(id,r)).build();}
 @DELETE @Path("/{id}") public Response delete(@PathParam("id")Long id){service.delete(id);return Response.noContent().build();}
 @POST @Path("/{id}/confirm") public Response confirm(@PathParam("id")Long id){return Response.ok(service.transition(id,OrderStatus.CONFIRMED,null)).build();}
 @POST @Path("/{id}/prepare") public Response prepare(@PathParam("id")Long id){return Response.ok(service.transition(id,OrderStatus.PREPARING,null)).build();}
 @POST @Path("/{id}/cancel") public Response cancel(@PathParam("id")Long id){return Response.ok(service.transition(id,OrderStatus.CANCELLED,null)).build();}
 @POST @Path("/{id}/ship") public Response ship(@PathParam("id")Long id){return Response.ok(shipments.ship(id)).build();}
 @GET @Path("/{id}/history") public Response history(@PathParam("id")Long id){return Response.ok(service.history(id)).build();}
}
