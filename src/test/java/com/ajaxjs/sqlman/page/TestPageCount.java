package com.ajaxjs.sqlman.page;

import com.ajaxjs.sqlman.Action;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TestPageCount {
    @Test
    void countsProductsIncludingThoseWithoutSkus() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:h2:mem:products;MODE=MySQL");
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE spu(id INT PRIMARY KEY, stat INT)");
            stmt.execute("CREATE TABLE sku(spu_id INT, price INT)");
            stmt.execute("INSERT INTO spu SELECT X, 0 FROM SYSTEM_RANGE(1, 8)");
            stmt.execute("INSERT INTO sku SELECT 1, X FROM SYSTEM_RANGE(1, 12)");
            String sql = "SELECT p.id, MIN(s.price) AS min_price FROM spu p LEFT JOIN sku s ON p.id = s.spu_id " +
                    "WHERE p.stat = ? GROUP BY p.id ORDER BY p.id";
            PageResult<Map<String, Object>> second = new Action(conn, sql).query(0).pageByPageNo(2, 8);
            assertEquals(8, second.getTotalCount());
            assertEquals(1, second.getTotalPage());
            assertTrue(second.getList().isEmpty());

            PageResult<Map<String, Object>> last = new Action(conn, sql).query(0).pageByPageNo(2, 5);
            assertEquals(8, last.getTotalCount());
            assertEquals(3, last.getList().size());
            assertEquals(0, new Action(conn, sql).query(1).pageByPageNo(1, 8).getTotalCount());
        }
    }

    @Test
    void countsDistinctAndHavingResults() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:h2:mem:groups");
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE items(n INT)");
            stmt.execute("INSERT INTO items VALUES (1), (1), (2), (3), (3)");
            assertEquals(3, new Action(conn, "SELECT DISTINCT n FROM items ORDER BY n").query()
                    .pageByPageNo(1, 2).getTotalCount());
            assertEquals(2, new Action(conn, "SELECT n FROM items GROUP BY n HAVING COUNT(*) > ?").query(1)
                    .pageByPageNo(1, 1).getTotalCount());
            assertEquals(1, new Action(conn, "SELECT COUNT(*) AS amount FROM items HAVING COUNT(*) > ?").query(2)
                    .pageByPageNo(1, 1).getTotalCount());
        }
    }

    @Test
    void pagesCombinedResults() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:h2:mem:combined")) {
            String sql = "SELECT 1 AS n UNION SELECT 1 UNION SELECT 2 ORDER BY n";
            PageResult<Map<String, Object>> page = new Action(conn, sql).query().pageByPageNo(2, 1);
            assertEquals(2, page.getTotalCount());
            assertEquals(1, page.getList().size());
            assertEquals(2, page.getList().get(0).values().iterator().next());
            assertEquals(3, new Action(conn, sql.replace("UNION", "UNION ALL")).query()
                    .pageByPageNo(1, 1).getTotalCount());
        }
    }
}
