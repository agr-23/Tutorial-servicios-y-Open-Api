package com.eafit.tutorial.exception;

public class ProductAlreadyExistsException extends RuntimeException {
    public ProductAlreadyExistsException(String message) { super(message); }
    public ProductAlreadyExistsException(String productName, boolean flag) {
        super("Ya existe un producto con el nombre: " + productName);
    }
}
