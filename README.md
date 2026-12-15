<h1 align="center">SqlMan</h1>
<h3 align="center">CRUD Tools for Java</h3>
<hr />
<div>

[![Maven Central](https://img.shields.io/maven-central/v/com.ajaxjs/sqlman?label=Latest%20Release)](https://central.sonatype.com/artifact/com.ajaxjs/sqlman)![Java Version](https://img.shields.io/badge/Java-8-blue)[![Javadoc](https://img.shields.io/badge/javadoc-2.4-brightgreen.svg?)](https://javadoc.io/doc/com.ajaxjs/sqlman)![coverage](https://img.shields.io/badge/coverage-80%25-yellowgreen.svg?maxAge=2592000)[![License](https://img.shields.io/badge/license-Apache--2.0-green.svg?longCache=true&style=flat)](http://www.apache.org/licenses/LICENSE-2.0.txt)[![Ask DeepWiki](https://deepwiki.com/badge.svg)](https://deepwiki.com/lightweight-component/SqlMan)[![Email](https://img.shields.io/badge/Contact--me-Email-orange.svg)](mailto:frank@ajaxjs.com)[![中文](https://img.shields.io/badge/lang-中文-red)](./README.zh-CN.md)

</div>

<hr />

SqlMan 2.4 is a lightweight wrapper over JDBC. It is NOT an ORM but follows an SQL-first approach. It supports raw SQL,
Map/Bean write-SQL generation, pagination, and XML or inline templates with `<if>`, `<else>`, and `<forEach>`. Template
`#{name}` values use JDBC parameter binding, while `${name}` accepts validated SQL identifiers only. Query results are
Maps or JavaBeans, with compact APIs for common JDBC operations.

Generated Map writes convert lower camel-case keys such as `tenantId` to `tenant_id`.

## Source code

[Github](https://github.com/lightweight-component/SqlMan) | [GitCode](https://gitcode.com/lightweight-component/SqlMan)

## Link

[Web Site](https://sqlman.ajaxjs.com) | [Tutorials](https://sqlman.ajaxjs.com/docs/) | [Java Documents](https://javadoc.io/doc/com.ajaxjs/sqlman) | [Ask DeepWiki](https://deepwiki.com/lightweight-component/sqlman)

## Install

Runs on Java8+. Maven:

```xml

<dependency>
    <groupId>com.ajaxjs</groupId>
    <artifactId>sqlman</artifactId>
    <version>2.4</version>
</dependency>
```

Single-row Bean writes skip Java `null` properties. To clear a column, assign
`NullValue.NULL_BIG_DECIMAL` to a `BigDecimal` or `NullValue.NULL_BOOLEAN` to a boxed `Boolean`
immediately before writing. These two markers use reference identity, so zero, `true` and `false`
remain ordinary values. `NullValue.NULL_LOCAL_DATE_TIME` still reserves `LocalDateTime.MIN` by value.
Bind Java `null` directly for raw SQL placeholders.
