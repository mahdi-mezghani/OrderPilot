package com.orderpilot.rest.resource;
import com.orderpilot.domain.Customer;
import com.orderpilot.service.CustomerService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
@Path("/api/customers")
@Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {
 private final CustomerService service=new CustomerService();
 @POST public Response create(Customer c){return Response.status(201).entity(service.create(c)).build();}
 @GET public List<Customer> list(){return service.list();}
 @GET @Path("/{id}") public Customer get(@PathParam("id")Long id){return service.get(id);}
 @PUT @Path("/{id}") public Customer update(@PathParam("id")Long id,Customer c){return service.update(id,c);}
 @DELETE @Path("/{id}") public Response delete(@PathParam("id")Long id){service.delete(id);return Response.noContent().build();}
}
