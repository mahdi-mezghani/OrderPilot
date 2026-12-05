package com.orderpilot.rest.resource;
import com.orderpilot.service.UsageService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
@Path("/api/usage")
@Produces(MediaType.APPLICATION_JSON)
public class UsageResource {
 private final UsageService service=new UsageService();
 @GET public Response list(){return Response.ok(service.list()).build();}
 @GET @Path("/summary") public Response summary(){return Response.ok(service.summary()).build();}
}
