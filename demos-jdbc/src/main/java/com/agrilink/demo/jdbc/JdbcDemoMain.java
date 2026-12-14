package com.agrilink.demo.jdbc;

import java.math.BigDecimal;
import java.util.UUID;

public class JdbcDemoMain {
    public static void main(String[] args) {
        String url = System.getenv().getOrDefault("DB_URL",
                "jdbc:h2:mem:jdbc_demo;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        String user = System.getenv().getOrDefault("DB_USERNAME", "sa");
        String pass = System.getenv().getOrDefault("DB_PASSWORD", "");

        JdbcProductDao dao = new JdbcProductDao(url, user, pass);
        dao.initDemoTable();

        UUID id = UUID.randomUUID();
        dao.insert(id, "White Magna Teff", new BigDecimal("9800.00"), new BigDecimal("20.000"));
        System.out.println("Inserted product price: " + dao.findPriceById(id).orElseThrow());

        dao.updatePrice(id, new BigDecimal("9950.00"));
        System.out.println("Updated product price: " + dao.findPriceById(id).orElseThrow());

        UUID rollbackId = UUID.randomUUID();
        try {
            dao.demonstrateRollback(rollbackId, UUID.randomUUID());
        } catch (IllegalStateException ex) {
            System.out.println("Expected rollback triggered: " + ex.getMessage());
        }
        System.out.println("First insert present after rollback? " + dao.findPriceById(rollbackId).isPresent());
        dao.deleteById(id);
    }
}
