package com.agrilink.demo.jdbc;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JdbcProductDaoTest {

    @Test
    void crudAndManualTransactionRollbackWork() {
        JdbcProductDao dao = new JdbcProductDao("jdbc:h2:mem:jdbc_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        dao.initDemoTable();

        UUID id = UUID.randomUUID();
        dao.insert(id, "Red Onion", new BigDecimal("85.00"), new BigDecimal("50.000"));
        assertEquals(new BigDecimal("85.00"), dao.findPriceById(id).orElseThrow());

        assertEquals(1, dao.updatePrice(id, new BigDecimal("90.00")));
        assertEquals(new BigDecimal("90.00"), dao.findPriceById(id).orElseThrow());

        UUID firstId = UUID.randomUUID();
        assertThrows(IllegalStateException.class, () -> dao.demonstrateRollback(firstId, UUID.randomUUID()));
        assertTrue(dao.findPriceById(firstId).isEmpty(), "Rolled-back row must not persist");

        assertEquals(1, dao.deleteById(id));
        assertTrue(dao.findPriceById(id).isEmpty());
    }
}
