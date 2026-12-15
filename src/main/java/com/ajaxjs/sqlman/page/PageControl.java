package com.ajaxjs.sqlman.page;

import com.ajaxjs.sqlman.model.DatabaseVendor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Function;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.select.*;

import java.util.Collections;

/**
 * Generate the paging SQL
 */
@Data
@Slf4j
@RequiredArgsConstructor
public class PageControl {
    final DatabaseVendor databaseVendor;

    /**
     * The SQL of list data, before paging
     */
    final String sql;

    final int start;

    final int limit;

    String pagedSql;

    String countSql;

    /**
     * Generate a single total count and the ordered page for the same result set.
     */
    public void getCount() {
        Select select = getSelectStatement();
        buildPagedSql();

        // Only the outer sort is irrelevant to the total. Keep nested queries intact.
        select.setOrderByElements(null);
        PlainSelect plain = select instanceof PlainSelect ? (PlainSelect) select : null;

        // Counting within each group returns multiple totals. Count the finished result
        // instead, preserving HAVING, duplicate removal and UNION ALL multiplicity.
        if (plain == null || plain.getGroupBy() != null || plain.getHaving() != null || plain.getDistinct() != null) {
            countSql = "SELECT COUNT(*) FROM (" + select + ") sqlman_count";

            return;
        }

        Function count = new Function();
        count.setName("COUNT");
        count.setParameters(new ExpressionList<>(new AllColumns()));
        plain.setSelectItems(Collections.singletonList(new SelectItem<>(count)));
        countSql = plain.toString();
    }

    private void buildPagedSql() {
        if (databaseVendor == DatabaseVendor.MYSQL || databaseVendor == DatabaseVendor.MARIADB || databaseVendor == DatabaseVendor.H2)
            pagedSql = sql + " LIMIT " + start + ", " + limit;
        else if (databaseVendor == DatabaseVendor.POSTGRESQL || databaseVendor == DatabaseVendor.SQLLITE || databaseVendor == DatabaseVendor.HSQLDB)
            pagedSql = sql + " LIMIT " + limit + " OFFSET " + start;
        else if (databaseVendor == DatabaseVendor.SQL_SERVER || databaseVendor == DatabaseVendor.ORACLE || databaseVendor == DatabaseVendor.DB2 || databaseVendor == DatabaseVendor.DERBY)
            pagedSql = sql + " OFFSET " + start + " ROWS FETCH NEXT " + limit + " ROWS ONLY";
        else
            throw new UnsupportedOperationException("TODO: add db vendor");
    }

    private Select getSelectStatement() {
        Select selectStatement;

        try {
            selectStatement = (Select) CCJSqlParserUtil.parse(sql);
        } catch (JSQLParserException e) {
            log.warn("Parsed Paging SQL error. {}", sql);
            throw new RuntimeException("Parsed Paging SQL error.", e);
        }

        return selectStatement;
    }
}
