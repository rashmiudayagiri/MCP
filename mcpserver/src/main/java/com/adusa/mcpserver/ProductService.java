package com.adusa.mcpserver;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

@Service
public class ProductService {

    // Create a Concurrent HashMap to store contents of sample-products.json
    private final Map<String, Map<String, Object>> productMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void loadProducts() {
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("sample-products.json")) {

            if (inputStream == null) {
                throw new RuntimeException("sample-products.json not found in resources");
            }

            JsonNode root = objectMapper.readTree(inputStream);
            JsonNode products = root.get("products");

            if (products != null && products.isArray()) {
                for (JsonNode productNode : products) {
                    Map<String, Object> product = objectMapper.convertValue(productNode, Map.class);
                    String productId = (String) product.get("productId");
                    productMap.put(productId, product);
                }
            }

            // System.out.println("Loaded " + productMap.size() + " products into
            // productMap");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load sample-products.json", e);
        }
    }

    @Tool(name = "getProductDetails", description = "Get details of a product or Item using product json file")
    public String getProductDetails(String productId) {
        Map<String, Object> product = productMap.get(productId);

        if (product == null) {
            return "Product not found for ID: " + productId;
        }

        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(product);
        } catch (Exception e) {
            return "Error retrieving product: " + e.getMessage();
        }
    }

    public Map<String, Map<String, Object>> getAllProducts() {
        return productMap;
    }
}
