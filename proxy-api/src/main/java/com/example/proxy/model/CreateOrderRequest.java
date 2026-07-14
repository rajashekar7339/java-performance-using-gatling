package com.example.proxy.model;

public record CreateOrderRequest(
        String product,
        int quantity
) {
    public boolean isValid() {
        return product != null && !product.isBlank() && quantity > 0;
    }
}
