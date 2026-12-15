---
name: sql-man
description: Use SqlMan 2.4 in Java application services and maintain, review, test and document the JDBC library. Use for work involving Action, JdbcConnection, Query/Create/Update/BatchUpdate, pagination, Map/Bean write SQL, result mapping, SQL XML and inline templates, JSqlParser expression evaluation, SQL logging, database-vendor compatibility, Maven tests, or the bilingual Eleventy documentation under docs-src.
---

# SqlMan

Work from the current repository state. Treat reference files as orientation, then verify behavior against source
because the API is evolving.

## Start every task

1. Read `pom.xml` and inspect `git status --short`.
2. Locate the relevant source and tests with `rg`; do not infer an API from generated docs.
3. Read [references/architecture.md](references/architecture.md) when crossing packages or tracing execution.
4. Read [references/api.md](references/api.md) for public API conventions and compatibility constraints.
5. Read [references/workflow.md](references/workflow.md) before implementing, testing, or editing documentation.

Preserve unrelated working-tree changes. Do not modify generated `docs/` when the source of truth is `docs-src/`.

## Review and diagnose

Trace the full path:

```text
Action input
  -> SQL/template or entity SQL generation
  -> PreparedStatement parameter binding
  -> JDBC execution and resource cleanup
  -> result conversion
  -> SQL logging
```

Check both raw-SQL and Map/JavaBean entry points. Pay special attention to:

- empty/null input and reused mutable `Action` state;
- SQL identifiers versus bindable data values;
- quotes, comments, and literals when parsing SQL;
- numeric conversion and overflow;
- missing getters/setters and reflection exceptions;
- transaction ownership, auto-commit restoration, rollback, and suppressed exceptions;
- connection ownership and thread-local cleanup;
- empty results and offsets beyond the final page;
- database product names, identifier quoting, and pagination syntax;
- logging failures masking successful or failed database operations;
- API compatibility when changing public constructors or methods.

Report findings by severity with exact file and line references. Do not repeat issues already fixed in the current tree.

## Implement changes

Prefer narrow internal helpers and overloads over breaking public APIs. Retain a deprecated delegating overload when
replacing a reasonable public method.

Use `PreparedStatement` placeholders for data. In templates, `#{name}` is a JDBC binding and `${name}` is restricted
to a validated identifier. Treat table names, column names, ordering, and raw WHERE fragments as identifiers or SQL
syntax; validate or constrain them rather than pretending they are bind parameters.

Keep transaction behavior explicit:

- join caller-managed transactions without committing or rolling back them;
- create, finish, and restore only transactions opened locally;
- restore connection state in `finally`;
- attach rollback/restoration failures as suppressed exceptions when a primary failure exists.

Close statements and result sets with try-with-resources. Close a connection only when the current API clearly owns it.

## Application CRUD

- Prefer a write-specific Bean for routine single-table inserts, primary-key updates and logical deletes.
  Populate only permitted fields. Keep audit values server-owned and exclude joined DTO properties.
- Use an allowlisted Map for dynamic patches or types without a compatible null marker.
  Preserve the difference between an omitted property and an explicit request to clear a column.
- For multi-row inserts consider BatchUpdate. For computed updates, multi-row predicates, joins and locks
  use parameterized SQL. Preserve caller-managed transactions and required WHERE conditions.
- Check the actual resolved JAR before using newer constants. A local 2.4 build can differ from another 2.4 artifact.

## Explicit SQL NULL

Before changing entity null handling, read the Explicit SQL NULL section in
[references/api.md](references/api.md). Bean writes skip Java null properties. NullValue markers
are supported during entity generation, subject to property-type restrictions.
Pass NULL_BIG_DECIMAL and NULL_BOOLEAN directly by reference. Keep Boolean boxed, and never
use equals to identify these two markers. Bind actual Java null in raw SQL.

## Test proportionally

Add focused regression tests for the failure mode, including negative and boundary cases. Prefer H2-backed tests for
JDBC behavior and proxies/mocks for driver-specific metadata or generated-key types.

Run focused tests first, then the relevant suite. Confirm from Maven output that tests actually ran; inherited Surefire
configuration may skip them unless explicitly overridden. See [references/workflow.md](references/workflow.md).

## Maintain documentation

Treat every Markdown file under `docs-src` as Eleventy/Nunjucks source. Keep English and `-cn` Chinese pages aligned.

Every Markdown front matter must contain meaningful, non-placeholder:

```yaml
title:
description:
tags:
```

Document the current source API, including limitations that materially affect safe usage. Build with Eleventy after
edits and scan for removed API names such as `SmallMyBatis` and `Entity2WriteSql`. Do not hand-edit generated site output.
