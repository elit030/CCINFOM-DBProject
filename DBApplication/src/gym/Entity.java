package gym;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Describes a table for the generic record menu.
 *
 * @param fields     columns the user enters (excluding an auto-increment pk)
 * @param viewSql    SELECT ... FROM ... used for listings (no WHERE / ORDER BY)
 * @param pkExpr     pk column as named inside viewSql
 * @param filter     field used for "View by ..." (asked as required)
 * @param filterExpr filter column as named inside viewSql
 * @param hook       optional: fills computed values / validates before insert or update
 */
record Entity(String name, String table, Field pk, boolean autoPk, List<Field> fields,
              String viewSql, String pkExpr, String orderBy, Field filter, String filterExpr, Hook hook) {

    interface Hook { void apply(Connection c, Map<String, Object> values) throws SQLException; }
}
