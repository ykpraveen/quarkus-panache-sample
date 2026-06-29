package com.example.catalog.service;

import com.example.catalog.api.CategoryResponse;
import com.example.catalog.api.CreateCategoryRequest;
import com.example.catalog.api.CreateProductRequest;
import com.example.catalog.api.ProductResponse;
import com.example.common.api.ApiException;
import com.example.catalog.domain.CategoryEntity;
import com.example.catalog.domain.ProductEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.eclipse.microprofile.faulttolerance.Bulkhead;
import io.smallrye.faulttolerance.api.RateLimit;

@ApplicationScoped
public class CatalogService {

    @Bulkhead(5)
    @RateLimit(value = 20, window = 1, windowUnit = ChronoUnit.SECONDS)
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        CategoryEntity category = new CategoryEntity();
        category.setName(request.name().trim());
        category.persist();
        return toResponse(category);
    }

    @Bulkhead(5)
    @RateLimit(value = 20, window = 1, windowUnit = ChronoUnit.SECONDS)
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        CategoryEntity category = CategoryEntity.findById(request.categoryId());
        if (category == null) {
            throw new ApiException(Response.Status.BAD_REQUEST, "Invalid categoryId");
        }

        ProductEntity product = new ProductEntity();
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(category);
        product.persist();
        return toResponse(product);
    }

    @Bulkhead(10)
    public ProductResponse getProduct(Long productId) {
        ProductEntity product = ProductEntity.findById(productId);
        if (product == null || product.getDeletedAt() != null) {
            throw new ApiException(Response.Status.NOT_FOUND, "Product not found");
        }
        return toResponse(product);
    }

    @Bulkhead(10)
    public List<ProductResponse> listProducts(Integer page, Integer limit) {
        int resolvedPage = page == null || page < 0 ? 0 : page;
        int resolvedLimit = (limit == null || limit < 1) ? 20 : Math.min(limit, 100);
        return ProductEntity.findActive(resolvedPage, resolvedLimit).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void deleteProduct(Long productId) {
        ProductEntity product = ProductEntity.findById(productId);
        if (product == null || product.getDeletedAt() != null) {
            throw new ApiException(Response.Status.NOT_FOUND, "Product not found");
        }
        product.setDeletedAt(OffsetDateTime.now());
    }

    private CategoryResponse toResponse(CategoryEntity entity) {
        return new CategoryResponse(
                entity.getId(),
                entity.getName(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private ProductResponse toResponse(ProductEntity entity) {
        return new ProductResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                toResponse(entity.getCategory()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
