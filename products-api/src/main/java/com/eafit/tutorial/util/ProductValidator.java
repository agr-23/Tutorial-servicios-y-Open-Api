package com.eafit.tutorial.util;

import com.eafit.tutorial.dto.CreateProductDTO;
import com.eafit.tutorial.exception.ValidationException;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class ProductValidator {
    private static final String[] FORBIDDEN_WORDS = {"test", "prueba", "demo", "temporal"};
    private static final BigDecimal MAX_PRICE = new BigDecimal("100000.00");
    private static final int MAX_STOCK = 10000;

    public void validateForCreation(CreateProductDTO dto) {
        Map<String, String> errors = new HashMap<>();
        if (containsForbiddenWords(dto.getName())) {
            errors.put("name", "El nombre del producto no puede contener palabras prohibidas como 'test', 'demo', etc.");
        }
        if (dto.getPrice().compareTo(MAX_PRICE) > 0) {
            errors.put("price", "El precio no puede exceder $" + MAX_PRICE);
        }
        if (dto.getStock() > MAX_STOCK) {
            errors.put("stock", "El stock no puede exceder " + MAX_STOCK + " unidades");
        }
        if (!errors.isEmpty()) throw new ValidationException("Error de validación de reglas de negocio", errors);
    }

    private boolean containsForbiddenWords(String name) {
        if (name == null) return false;
        String lower = name.toLowerCase();
        for (String f : FORBIDDEN_WORDS) if (lower.contains(f)) return true;
        return false;
    }
}
