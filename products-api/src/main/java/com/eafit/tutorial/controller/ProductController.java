package com.eafit.tutorial.controller;

import com.eafit.tutorial.dto.*;
import com.eafit.tutorial.model.Product;
import com.eafit.tutorial.service.ProductService;
import com.eafit.tutorial.util.ProductMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "API para gestión de productos")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired private ProductService productService;
    @Autowired private ProductMapper productMapper;

    @Operation(summary = "Obtener productos", description = "Obtiene todos los productos activos con paginación opcional y ordenamiento")
    @GetMapping
    public ResponseEntity<ApiResponse<Object>> getAllProducts(
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(value = "size", defaultValue = "20") @Min(1) int size,
            @RequestParam(value = "sort", defaultValue = "id") String sortField,
            @RequestParam(value = "direction", defaultValue = "asc") String sortDirection,
            @RequestParam(value = "unpaged", defaultValue = "false") boolean unpaged
    ) {
        try {
            if (unpaged) {
                List<Product> products = productService.getAllProducts();
                List<ProductDTO> productDTOs = productMapper.toDTOList(products);
                return ResponseEntity.ok(ApiResponse.success(productDTOs, "Productos obtenidos exitosamente"));
            } else {
                Sort.Direction dir = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
                Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortField));
                Page<Product> productPage = productService.getAllProducts(pageable);
                Page<ProductDTO> dtoPage = productPage.map(productMapper::toDTO);
                PagedResponse<ProductDTO> paged = new PagedResponse<>(dtoPage.getContent(),
                        new PagedResponse.PageMetadata(
                                dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(),
                                dtoPage.getTotalPages(), dtoPage.isFirst(), dtoPage.isLast(),
                                dtoPage.hasNext(), dtoPage.hasPrevious()));
                return ResponseEntity.ok(ApiResponse.success(paged, "Productos paginados obtenidos exitosamente"));
            }
        } catch (Exception e) {
            logger.error("Error al obtener productos", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error interno del servidor", 500));
        }
    }

    @Operation(summary = "Obtener producto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductById(@PathVariable @Min(1) Long id) {
        try {
            Optional<Product> product = productService.getProductById(id);
            if (product.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(productMapper.toDTO(product.get()), "Producto encontrado exitosamente"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Producto no encontrado con ID: " + id, 404));
            }
        } catch (Exception e) {
            logger.error("Error al obtener producto", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error interno del servidor", 500));
        }
    }

    @Operation(summary = "Crear producto")
    @PostMapping
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(@Valid @RequestBody CreateProductDTO createProductDTO) {
        try {
            Product saved = productService.createProduct(productMapper.toEntity(createProductDTO));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(productMapper.toDTO(saved), "Producto creado exitosamente", 201));
        } catch (Exception e) {
            logger.error("Error al crear producto", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Error";
            int code = msg.contains("existe") ? 409 : 500;
            return ResponseEntity.status(code).body(ApiResponse.error(msg, code));
        }
    }

    @Operation(summary = "Actualizar producto")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(
            @PathVariable @Min(1) Long id, @Valid @RequestBody CreateProductDTO updateProductDTO) {
        try {
            Product updated = productService.updateProduct(id, productMapper.toEntity(updateProductDTO));
            return ResponseEntity.ok(ApiResponse.success(productMapper.toDTO(updated), "Producto actualizado exitosamente"));
        } catch (Exception e) {
            logger.error("Error al actualizar producto", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Error";
            int code = msg.contains("no encontrado") ? 404 : (msg.contains("existe") ? 409 : 500);
            return ResponseEntity.status(code).body(ApiResponse.error(msg, code));
        }
    }

    @Operation(summary = "Eliminar producto (soft delete)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable @Min(1) Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Producto eliminado exitosamente"));
        } catch (Exception e) {
            logger.error("Error al eliminar producto", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Error";
            int code = msg.contains("no encontrado") ? 404 : 500;
            return ResponseEntity.status(code).body(ApiResponse.error(msg, code));
        }
    }

    @Operation(summary = "Buscar por categoría")
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getProductsByCategory(@PathVariable String category) {
        try {
            List<ProductDTO> out = productMapper.toDTOList(productService.getProductsByCategory(category));
            return ResponseEntity.ok(ApiResponse.success(out, "Productos encontrados para la categoría: " + category));
        } catch (Exception e) {
            logger.error("Error al buscar por categoría", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error interno del servidor", 500));
        }
    }

    @Operation(summary = "Buscar por rango de precio")
    @GetMapping("/price-range")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice, @RequestParam BigDecimal maxPrice) {
        try {
            List<ProductDTO> out = productMapper.toDTOList(productService.getProductsByPriceRange(minPrice, maxPrice));
            return ResponseEntity.ok(ApiResponse.success(out, String.format("Productos encontrados en rango $%.2f - $%.2f", minPrice, maxPrice)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage(), 400));
        } catch (Exception e) {
            logger.error("Error al buscar por rango", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error interno del servidor", 500));
        }
    }

    @Operation(summary = "Buscar por nombre (contiene)")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> searchProductsByName(@RequestParam String name) {
        try {
            List<ProductDTO> out = productMapper.toDTOList(productService.searchProductsByName(name));
            return ResponseEntity.ok(ApiResponse.success(out, "Productos encontrados para búsqueda: " + name));
        } catch (Exception e) {
            logger.error("Error al buscar por nombre", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error interno del servidor", 500));
        }
    }

    @Operation(summary = "Productos con stock bajo")
    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getProductsWithLowStock(@RequestParam @Min(0) Integer minStock) {
        try {
            List<ProductDTO> out = productMapper.toDTOList(productService.getProductsWithLowStock(minStock));
            return ResponseEntity.ok(ApiResponse.success(out, "Productos con stock menor a " + minStock));
        } catch (Exception e) {
            logger.error("Error al obtener low-stock", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error interno del servidor", 500));
        }
    }

    @Operation(summary = "Actualizar stock (parcial)")
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProductStock(
            @PathVariable @Min(1) Long id, @RequestParam @Min(0) Integer stock) {
        try {
            Product updated = productService.updateStock(id, stock);
            return ResponseEntity.ok(ApiResponse.success(productMapper.toDTO(updated), "Stock actualizado exitosamente"));
        } catch (Exception e) {
            logger.error("Error al actualizar stock", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Error";
            int code = msg.contains("no encontrado") ? 404 : 500;
            return ResponseEntity.status(code).body(ApiResponse.error(msg, code));
        }
    }
}
