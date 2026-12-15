package com.ajaxjs.sqlman;

import com.ajaxjs.sqlman.annotation.Table;
import com.ajaxjs.sqlman.model.NullValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TestDecimalBooleanNullValue {
    private Connection conn;

    @Data
    @AllArgsConstructor
    @Table("items")
    public static class Item {
        private Integer id;
        private BigDecimal amount;
        private Boolean enabled;
    }

    @BeforeEach
    void setup() throws SQLException {
        conn = DriverManager.getConnection("jdbc:h2:mem:");
        JdbcConnection.setConnection(conn);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE items(id INT PRIMARY KEY, amount DECIMAL(9,2) DEFAULT 7, enabled BOOLEAN DEFAULT TRUE)");
        }
    }

    @AfterEach
    void close() {
        JdbcConnection.closeConnection();
    }

    @Test
    void beanDistinguishesOmittedValuesFromMarkersAndRealValues() throws SQLException {
        Item item = new Item(1, null, null);
        new Action(conn, item).create().execute(false);
        verifyRow(1, "7.00", true);

        item.setAmount(NullValue.NULL_BIG_DECIMAL);
        item.setEnabled(NullValue.NULL_BOOLEAN);
        new Action(conn, item).update().withId();
        verifyRow(1, null, null);

        item.setId(2);
        new Action(conn, item).create().execute(false);
        verifyRow(2, null, null);

        item.setAmount(new BigDecimal("0"));
        item.setEnabled(false);
        new Action(conn, item).update().withId();
        verifyRow(2, "0.00", false);
    }

    @Test
    void mapInsertAndUpdatePreserveBothBooleanValues() throws SQLException {
        Map<String, Object> row = row(1, NullValue.NULL_BIG_DECIMAL, NullValue.NULL_BOOLEAN);
        new Action(conn, row, "items").create().execute(false);
        verifyRow(1, null, null);
        new Action(conn, row(1, BigDecimal.ZERO, false), "items").update().withId();
        verifyRow(1, "0.00", false);
        new Action(conn, row(1, new BigDecimal("-1.25"), true), "items").update().withId();
        verifyRow(1, "-1.25", true);
        new Action(conn, row, "items").update().withId();
        verifyRow(1, null, null);
    }

    @Test
    void batchHandlesMarkersInBeansAndMaps() throws SQLException {
        BatchUpdate batch = new BatchUpdate();
        batch.setTableName("items");
        batch.createBatch(Arrays.asList(new Item(1, NullValue.NULL_BIG_DECIMAL, NullValue.NULL_BOOLEAN),
                new Item(2, BigDecimal.ZERO, false)));
        batch.createBatchMap(Arrays.asList(row(3, BigDecimal.ONE, true),
                row(4, NullValue.NULL_BIG_DECIMAL, NullValue.NULL_BOOLEAN)), "items");
        verifyRow(1, null, null);
        verifyRow(2, "0.00", false);
        verifyRow(3, "1.00", true);
        verifyRow(4, null, null);
    }

    private static Map<String, Object> row(int id, BigDecimal amount, Boolean enabled) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("id", id);
        fields.put("amount", amount);
        fields.put("enabled", enabled);

        return fields;
    }

    private void verifyRow(int id, String amount, Boolean enabled) throws SQLException {
        try (java.sql.PreparedStatement stmt = conn.prepareStatement("SELECT amount, enabled FROM items WHERE id = ?")) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(amount == null ? null : new BigDecimal(amount), rs.getBigDecimal(1));
                assertEquals(enabled, rs.getObject(2));
            }
        }
    }
}
