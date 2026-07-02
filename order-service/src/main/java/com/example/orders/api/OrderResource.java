package com.example.orders.api;

import com.example.orders.service.OrderService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import java.util.List;

@Path("/api/v1/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject
    OrderService orderService;

    @Inject
    JsonWebToken accessToken;

    @POST
    @RolesAllowed({"USER", "ADMIN"})
    public Response createOrder(@HeaderParam("Idempotency-Key") String idempotencyKey, @Valid CreateOrderRequest request) {
        OrderService.CreateOrderResult result = orderService.createOrder(accessToken.getSubject(), idempotencyKey, request);
        if (result.idempotencyHit()) {
            return Response.ok(result.order())
                    .header("X-Idempotency-Replayed", "true")
                    .build();
        }
        return Response.status(Response.Status.CREATED).entity(result.order()).build();
    }

    @GET
    @RolesAllowed({"USER", "ADMIN"})
    public List<OrderResponse> listOrders(@QueryParam("page") Integer page, @QueryParam("limit") Integer limit) {
        return orderService.listOrders(page, limit);
    }

    @PUT
    @Path("/{orderId}/status")
    @RolesAllowed("ADMIN")
    public Response updateStatus(@PathParam("orderId") Long orderId, @Valid UpdateOrderStatusRequest request) {
        OrderResponse order = orderService.updateStatus(orderId, request);
        return Response.ok(order).build();
    }
}
