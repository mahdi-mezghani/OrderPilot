package com.orderpilot.rest.resource;
import com.orderpilot.domain.Product;
import com.orderpilot.service.ProductService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {
 private final ProductService service=new ProductService();
 @POST public Response create(Product p){return Response.status(201).entity(service.create(p)).build();}
 @GET public List<Product> list(){return service.list();}
 @GET @Path("/{id}") public Product get(@PathParam("id")Long id){return service.get(id);}
 @PUT @Path("/{id}") public Product update(@PathParam("id")Long id,Product p){return service.update(id,p);}
 @DELETE @Path("/{id}") public Response delete(@PathParam("id")Long id){service.delete(id);return Response.noContent().build();}
}
