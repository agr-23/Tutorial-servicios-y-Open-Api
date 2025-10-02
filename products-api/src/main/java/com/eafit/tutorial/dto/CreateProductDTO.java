package com.eafit.tutorial.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "Datos requeridos para crear un nuevo producto")
public class CreateProductDTO {
    @NotBlank @Size(min = 2, max = 100)
    private String name;
    @Size(max = 500)
    private String description;
    @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2)
    private BigDecimal price;
    @NotBlank @Pattern(regexp = "^[A-Za-z\s]+$")
    private String category;
    @NotNull @Min(0)
    private Integer stock;

    public CreateProductDTO() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
}
