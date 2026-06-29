package com.example.catalog.api;

import com.example.catalog.service.CatalogService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/v1/catalog")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CatalogResource {

    @Inject
    CatalogService catalogService;

    @POST
    @Path("/categories")
    @RolesAllowed("ADMIN")
    public Response createCategory(@Valid CreateCategoryRequest request) {
        CategoryResponse category = catalogService.createCategory(request);
        return Response.status(Response.Status.CREATED)
                .entity(category)
                .build();
    }

    @POST
    @Path("/products")
    @RolesAllowed("ADMIN")
    public Response createProduct(@Valid CreateProductRequest request) {
        ProductResponse product = catalogService.createProduct(request);
        return Response.status(Response.Status.CREATED)
                .entity(product)
                .build();
    }

    @GET
    @Path("/products")
    @RolesAllowed({"USER", "ADMIN"})
    public List<ProductResponse> listProducts(@QueryParam("page") Integer page, @QueryParam("limit") Integer limit) {
        return catalogService.listProducts(page, limit);
    }

    @GET
    @Path("/products/{productId}")
    @RolesAllowed({"USER", "ADMIN"})
    public ProductResponse getProduct(@PathParam("productId") Long productId) {
        return catalogService.getProduct(productId);
    }

    @DELETE
    @Path("/products/{productId}")
    @RolesAllowed("ADMIN")
    public Response deleteProduct(@PathParam("productId") Long productId) {
        catalogService.deleteProduct(productId);
        return Response.noContent().build();
    }
}
