package com.assessment.systemdesign.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.assessment.systemdesign.db.DBClient;
import com.assessment.systemdesign.dto.Product;
import com.assessment.systemdesign.dto.Sale;

public class InventoryService {
    private DBClient dbClient;

    public InventoryService(DBClient dbClient) {
        this.dbClient = dbClient;
    }

    public void addProduct(int productId, String productName, double price, int stock) {
        if (productName == null || productName.isEmpty()) {
            throw new IllegalArgumentException("product name is missing");
        }
        if (price < 0) {
            throw new IllegalArgumentException("price cannot be negative value");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("stock cannot be negative value");
        }
        Product newProduct = new Product(productId, productName, price, stock);
        try {
            dbClient.insertProduct(newProduct);
        } catch (SQLException e) {
            throw new RuntimeException("exception during adding product", e);
        }
    }

    public void recordSale(int produtId, int qtySold) {
        Optional<Product> productOpt = Optional.empty();
        try {
            productOpt = dbClient.findProduct(produtId);
        } catch (SQLException e) {
            throw new RuntimeException("exception during find existing product", e);
        }
        if (!productOpt.isPresent()) {
            throw new IllegalArgumentException("There is no record for given productId");
        }
        Product product = productOpt.get();
        if (product.stock() - qtySold < 0) {
            throw new RuntimeException("current stock is insufficient");
        }
        Sale sale = new Sale(produtId, qtySold);
        try {
            dbClient.insertSale(sale);
        } catch (SQLException e) {
            throw new RuntimeException("exception during insert sale record", e);
        }
    }

    public List<String> topSellingProducts() {
        try {
            return dbClient.getTopSellingProducts(3).stream()
                    .map(sellingProduct -> "product name = " + sellingProduct.productName()
                            + ", quantity sold = " + sellingProduct.quantitySold())
                    .collect(Collectors.toList());
        } catch (SQLException e) {
            throw new RuntimeException("exception during get top selling product", e);
        }
    }

}
