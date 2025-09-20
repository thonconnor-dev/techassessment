package com.assessment.systemdesign;

import com.assessment.systemdesign.db.DBClient;
import com.assessment.systemdesign.service.InventoryService;

public class InvetoryManagement {
    public static void main(String[] args) {
        DBClient dbClient = new DBClient();
        InventoryService inventoryService = new InventoryService(dbClient);
        inventoryService.addProduct(102, "Computer", 300.30, 100);
        inventoryService.addProduct(103, "Laptop", 200.30, 150);
        inventoryService.addProduct(104, "CPU", 500.30, 200);
        inventoryService.addProduct(105, "IPad", 100.30, 300);
        inventoryService.addProduct(106, "Ram", 100, 50);
        inventoryService.recordSale(106, 10);
        inventoryService.recordSale(106, 10);
        inventoryService.recordSale(102, 10);
        inventoryService.recordSale(102, 10);
        inventoryService.recordSale(102, 10);
        inventoryService.recordSale(104, 30);
        inventoryService.recordSale(104, 10);
        inventoryService.recordSale(105, 20);
        inventoryService.recordSale(105, 10);
        System.out.println(inventoryService.topSellingProducts());
        // [product name = CPU, quantity sold = 40,
        // product name = IPad, quantity sold = 30,
        // product name = Computer, quantity sold = 30]
    }

}
