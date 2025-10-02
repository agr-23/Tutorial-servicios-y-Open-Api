package com.eafit.tutorial.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String message) { super(message); }
    public ProductNotFoundException(Long productId) { super("Producto no encontrado con ID: " + productId); }
}
