
package com.inventory.inventory_management.dto;

public class ProductStockRequest {

    private Integer currentStock;

    public ProductStockRequest() {
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(Integer currentStock) {
        this.currentStock = currentStock;
    }
}
