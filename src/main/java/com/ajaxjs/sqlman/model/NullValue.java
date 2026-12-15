package com.ajaxjs.sqlman.model;

import java.math.BigDecimal;
import java.util.Date;
import java.time.LocalDateTime;

/**
 * Explicit SQL NULL markers for generated Bean and Map writes.
 * Pass the constants directly to the entity. Raw SQL takes Java null.
 */
public interface NullValue {
    /**
     * Clears a BigDecimal property. Identity comparison preserves all ordinary
     * decimal values, including zero with the same scale.
     */
    BigDecimal NULL_BIG_DECIMAL = new BigDecimal("0");

    /**
     * Clears a boxed Boolean property. The constructor deliberately allocates a
     * distinct instance because valueOf and autoboxing share the normal constants.
     * Unboxing or serialization loses the marker identity.
     */
    @SuppressWarnings({"deprecation", "removal"})
    Boolean NULL_BOOLEAN = new Boolean(false);

    /**
     * Tests for an explicit SQL NULL marker. Existing markers retain value equality.
     *
     * @param value entity property or Map entry
     * @return true for a marker, false for ordinary values including Java null
     */
    static boolean isMarker(Object value) {
        return value == NULL_BIG_DECIMAL || value == NULL_BOOLEAN
                || NULL_DATE.equals(value) || NULL_LOCAL_DATE_TIME.equals(value)
                || NULL_INT.equals(value) || NULL_LONG.equals(value) || NULL_STRING.equals(value);
    }

    /**
     * 表示数据库里面的 null 值（ for Date 类型）
     * 1970 年 1 月 1 日 00:00:00 GMT
     */
    Date NULL_DATE = new Date(0);

    /**
     * Explicit SQL NULL marker for LocalDateTime Bean properties.
     * <p>Uses LocalDateTime.MIN as a reserved value. Entity write generation compares
     * by value, so an equal LocalDateTime is also treated as SQL NULL.</p>
     */
    LocalDateTime NULL_LOCAL_DATE_TIME = LocalDateTime.MIN;

    /**
     * 表示数据库里面的 null 值（for String 类型）
     */
    String NULL_STRING = "__NULL_STRING__";

    /**
     * 表示数据库里面的 null 值（ for int 类型）
     */
    Integer NULL_INT = Integer.MAX_VALUE;

    /**
     * 表示数据库里面的 null 值（ for long 类型）
     */
    Long NULL_LONG = Long.MAX_VALUE;
}
