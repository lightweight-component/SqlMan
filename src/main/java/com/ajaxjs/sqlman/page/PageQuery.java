package com.ajaxjs.sqlman.page;

import com.ajaxjs.sqlman.Action;
import com.ajaxjs.sqlman.Query;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Pagination utilities.
 */
public class PageQuery {
    /**
     * Maximum page size accepted by the built-in request helpers.
     */
    public static final int MAX_PAGE_SIZE = 500;

    /**
     * Do the pagination.
     *
     * @param query   Query object
     * @param beanClz The type of result object, null for Map
     * @param start   The start position
     * @param limit   The limit of records, equals to page size
     * @param <T>     The type of result object
     * @return The result object
     */
    @SuppressWarnings({"unchecked"})
    public static <T> PageResult<T> page(Query query, Class<T> beanClz, Integer start, Integer limit) {
        validateStartLimit(start, limit);
        Action action = query.getAction();
        String originalSql = action.getSql();

        try {
            PageControl pageControl = new PageControl(action.getDatabaseVendor(), originalSql, start, limit);
            pageControl.getCount();
            action.setSql(pageControl.getCountSql());
            Integer total = query.oneValue(Integer.class);

            PageResult<T> result = new PageResult<>();
            result.setStart(start);
            result.setPageSize(limit);
            result.setList(Collections.emptyList());

            if (total == null || total <= 0) {
                result.setTotalCount(0);
                result.setZero(true);
            } else {
                action.setSql(pageControl.getPagedSql());
                List<T> list = beanClz == null ? (List<T>) query.list() : query.list(beanClz);

                result.setTotalCount(total);
                result.setList(list == null ? Collections.emptyList() : list);
                setParams(result, total, start);
            }

            return result;
        } finally {
            action.setSql(originalSql);
        }
    }

    /**
     * Calculate the parameters of pagination related, like total page.
     *
     * @param result     The result object
     * @param totalCount The total count of records
     * @param start      The start position
     */
    public static void setParams(PageResult<?> result, int totalCount, int start) {
        int pageSize = result.getPageSize();
        int totalPage = totalCount / pageSize, remainder = totalCount % pageSize;// 余数

        totalPage = (remainder == 0 ? totalPage : totalPage + 1);
        result.setTotalPage(totalPage);

        int currentPage = (start / pageSize) + 1;
        result.setCurrentPage(currentPage);
    }

//    void fastPage() {
//        // 分页时高效的总页数计算 我们一般分页是这样来计算页码的：
//        int row = 200; //记录总数
//        int page = 5;//每页数量 int
//        int count = row % 5 == 0 ? row / page : row / page + 1;
//        //上面这种是用的最多的! 那么下面我们来一种最简单的，不用任何判断！ 看代码：
//
//        row = 21;
//        int pageCount = 5;
//        int sum = (row - 1) / pageCount + 1;//这样就计算好了页码数量，逢1进1
//    }

    /**
     * 将页码和每页数量转换为起始位置
     * pageSize 转换为 MySQL 的 start 分页
     *
     * @param pageNo 页码
     * @param limit  每页数量
     * @return 起始位置
     */
    public static int pageNo2start(int pageNo, int limit) {
        if (pageNo < 1)
            throw new IllegalArgumentException("pageNo must be at least 1");

        validateLimit(limit);

        long start = ((long) pageNo - 1L) * limit;

        if (start > Integer.MAX_VALUE)
            throw new IllegalArgumentException("page offset exceeds supported range");

        return (int) start;
    }

    /**
     * Accepted request parameter names for the result offset.
     */
    public static final String[] START = new String[]{"start", "offset"};

    /**
     * Accepted request parameter names for the page number.
     */
    public static final String[] PAGE_NO = new String[]{"pageNo", "page"};

    /**
     * Accepted request parameter names for the page size.
     */
    public static final String[] PAGE_SIZE = new String[]{"pageSize", "rows", "limit"};

    /**
     * 默认分页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 12;

    /**
     * Reads the first available integer parameter in alias order.
     *
     * @param getter parameter lookup returning null for missing names
     * @param maybe accepted names in priority order
     * @param defaultValue fallback when all names are absent
     * @return the parsed value or the fallback
     * @throws NumberFormatException if the first available value is not an integer
     */
    public static Integer getParameter(Function<String, String> getter, String[] maybe, int defaultValue) {
        Integer value = findParameter(getter, maybe);
        return value == null ? defaultValue : value;
    }

    private static Integer findParameter(Function<String, String> getter, String[] names) {
        for (String name : names) {
            String value = getter.apply(name);

            if (value != null)
                return Integer.parseInt(value);
        }

        return null;
    }

    /**
     * Detects the pagination mode, giving an explicit offset priority over a page number.
     *
     * @param getter parameter lookup such as {@code request::getParameter}
     * @return true for start/limit, false for page number/page size
     * @throws UnsupportedOperationException if neither mode can be detected
     */
    public static boolean autoDetectPageWay(Function<String, String> getter) {
        if (findParameter(getter, START) != null)
            return true;

        if (getParameter(getter, PAGE_NO, 0) != 0)
            return false;

        throw new UnsupportedOperationException("Cannot determine pagination mode");
    }

    private static void validateStartLimit(Integer start, Integer limit) {
        if (start == null || start < 0)
            throw new IllegalArgumentException("start must not be negative");

        validateLimit(limit);
    }

    private static void validateLimit(Integer limit) {
        if (limit == null || limit < 1 || limit > MAX_PAGE_SIZE)
            throw new IllegalArgumentException("page size must be between 1 and " + MAX_PAGE_SIZE);
    }
}
