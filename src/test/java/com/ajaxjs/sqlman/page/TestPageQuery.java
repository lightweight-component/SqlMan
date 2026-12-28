package com.ajaxjs.sqlman.page;

import com.ajaxjs.sqlman.Action;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TestPageQuery {
    @Test
    void readsOffsetAndPageAliasesFromMethodReferences() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("offset", "1");
        params.put("limit", "1");
        params.put("page", "2");

        try (Connection conn = createDatabase()) {
            Action action = new Action(conn, "SELECT id, name FROM page_items ORDER BY id");
            PageResult<Map<String, Object>> rows = action.query().pageByStartLimit(params::get);
            assertEquals(1, rows.getStart());
            assertEquals(1, rows.getPageSize());
            assertEquals("second", rows.getList().get(0).get("NAME"));

            params.remove("offset");
            PageResult<PageItem> beans = action.query().pageByPageNo(params::get, PageItem.class);
            assertEquals(2, beans.getCurrentPage());
            assertEquals("second", beans.getList().get(0).getName());
        }
    }

    @Test
    void defaultsToFirstPageAndRejectsInvalidValues() throws Exception {
        try (Connection conn = createDatabase()) {
            Action action = new Action(conn, "SELECT id, name FROM page_items ORDER BY id");
            PageResult<Map<String, Object>> page = action.query().pageByPageNo(name -> null);
            assertEquals(0, page.getStart());
            assertEquals(12, page.getPageSize());
            assertEquals(2, page.getList().size());
            assertThrows(NumberFormatException.class, () -> action.query().pageByPageNo(name -> "bad"));
            assertThrows(IllegalArgumentException.class, () ->
                    action.query().pageByStartLimit(name -> "limit".equals(name) ? "501" : null, PageItem.class));
        }
    }

    @Test
    void distinguishesMissingOffsetFromExplicitZero() {
        Map<String, String> params = new HashMap<>();
        assertThrows(UnsupportedOperationException.class, () -> PageQuery.autoDetectPageWay(params::get));
        params.put("pageNo", "2");
        assertFalse(PageQuery.autoDetectPageWay(params::get));
        params.put("start", "0");
        assertTrue(PageQuery.autoDetectPageWay(params::get));
    }

    @Test
    void returnsEmptyMapListWhenOffsetExceedsLastPage() throws Exception {
        try (Connection conn = createDatabase()) {
            PageResult<Map<String, Object>> result = new Action(conn,
                    "SELECT id, name FROM page_items ORDER BY id")
                    .query().pageByStartLimit(100, 10);

            assertOutOfRangePage(result);
        }
    }

    @Test
    void returnsEmptyBeanListWhenOffsetExceedsLastPage() throws Exception {
        try (Connection conn = createDatabase()) {
            PageResult<PageItem> result = new Action(conn,
                    "SELECT id, name FROM page_items ORDER BY id")
                    .query().pageByStartLimit(100, 10, PageItem.class);

            assertOutOfRangePage(result);
        }
    }

    @Test
    void returnsEmptyListWhenQueryHasNoRows() throws Exception {
        try (Connection conn = createDatabase()) {
            PageResult<Map<String, Object>> result = new Action(conn,
                    "SELECT id, name FROM page_items WHERE id < 0 ORDER BY id")
                    .query().pageByStartLimit(0, 10);

            assertEquals(0, result.getTotalCount());
            assertTrue(result.isZero());
            assertNotNull(result.getList());
            assertTrue(result.getList().isEmpty());
        }
    }

    private static Connection createDatabase() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:page_out_of_range;DB_CLOSE_DELAY=-1");
        Connection conn = dataSource.getConnection();

        try (Statement statement = conn.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS page_items");
            statement.execute("CREATE TABLE page_items (id INT PRIMARY KEY, name VARCHAR(20))");
            statement.execute("INSERT INTO page_items VALUES (1, 'first'), (2, 'second')");
        }

        return conn;
    }

    private static void assertOutOfRangePage(PageResult<?> result) {
        assertEquals(2, result.getTotalCount());
        assertEquals(1, result.getTotalPage());
        assertEquals(11, result.getCurrentPage());
        assertFalse(result.isZero());
        assertNotNull(result.getList());
        assertTrue(result.getList().isEmpty());
    }

    public static class PageItem {
        private int id;
        private String name;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
