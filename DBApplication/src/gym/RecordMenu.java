package gym;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Add / view / update / delete menu for one entity. */
final class RecordMenu {
    private final Connection c;
    private final Entity e;

    RecordMenu(Connection c, Entity e) { this.c = c; this.e = e; }

    void run() {
        while (true) {
            int ch = In.menu(e.name() + " Records", "Back", "Add", "View all", "View by " + e.filter().label,
                    "View one (by " + e.pk().label + ")", "Update", "Delete");
            if (ch == 0) return;
            try {
                switch (ch) {
                    case 1 -> add();
                    case 2 -> Printer.query(c, e.viewSql() + " ORDER BY " + e.orderBy());
                    case 3 -> Printer.query(c, e.viewSql() + " WHERE " + e.filterExpr() + " = ? ORDER BY " + e.orderBy(),
                            In.value(e.filter(), null, false));
                    case 4 -> showOne(askPk());
                    case 5 -> update();
                    case 6 -> delete();
                }
            } catch (SQLIntegrityConstraintViolationException ex) {
                System.out.println("Not saved: " + ex.getMessage());
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            }
        }
    }

    private Object askPk() { return In.value(e.pk(), null, false); }

    private int showOne(Object id) throws SQLException {
        return Printer.query(c, e.viewSql() + " WHERE " + e.pkExpr() + " = ?", id);
    }

    private void add() throws SQLException {
        System.out.println("-- New " + e.name() + " (blank = default shown in brackets) --");
        Map<String, Object> v = new LinkedHashMap<>();
        if (!e.autoPk()) v.put(e.pk().col, askPk());
        for (Field f : e.fields()) v.put(f.col, In.value(f, null, false));
        if (e.hook() != null) e.hook().apply(c, v);

        String cols = String.join(", ", v.keySet());
        String qs = String.join(", ", v.keySet().stream().map(k -> "?").toList());
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO " + e.table() + " (" + cols + ") VALUES (" + qs + ")", Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, v.values().toArray());
            ps.executeUpdate();
            Object id = v.get(e.pk().col);
            try (ResultSet k = ps.getGeneratedKeys()) { if (e.autoPk() && k.next()) id = k.getInt(1); }
            System.out.println(e.name() + " saved.");
            showOne(id);
        }
    }

    private void update() throws SQLException {
        Object id = askPk();
        Map<String, Object> cur = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM " + e.table() + " WHERE " + e.pk().col + " = ?")) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { System.out.println("No " + e.name() + " with that " + e.pk().label + "."); return; }
                for (Field f : e.fields()) cur.put(f.col, f.read(rs));
            }
        }
        showOne(id);
        System.out.println("-- Enter new values (blank = keep, '-' = clear optional) --");
        Map<String, Object> v = new LinkedHashMap<>();
        for (Field f : e.fields()) v.put(f.col, In.value(f, cur.get(f.col), true));
        if (e.hook() != null) e.hook().apply(c, v);

        String set = String.join(", ", v.keySet().stream().map(k -> k + " = ?").toList());
        try (PreparedStatement ps = c.prepareStatement("UPDATE " + e.table() + " SET " + set + " WHERE " + e.pk().col + " = ?")) {
            Object[] params = v.values().toArray(new Object[v.size() + 1]);
            params[v.size()] = id;
            bind(ps, params);
            ps.executeUpdate();
            System.out.println(e.name() + " updated.");
            showOne(id);
        }
    }

    private void delete() throws SQLException {
        Object id = askPk();
        if (showOne(id) == 0) { System.out.println("No " + e.name() + " with that " + e.pk().label + "."); return; }
        if (!In.yes("Delete this " + e.name() + "? This cannot be undone")) { System.out.println("Cancelled."); return; }
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM " + e.table() + " WHERE " + e.pk().col + " = ?")) {
            ps.setObject(1, id);
            ps.executeUpdate();
            System.out.println(e.name() + " deleted.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            System.out.println("Cannot delete: other records refer to this " + e.name()
                    + ". Mark it inactive instead (if applicable).");
        }
    }

    private static void bind(PreparedStatement ps, Object[] vals) throws SQLException {
        for (int i = 0; i < vals.length; i++) ps.setObject(i + 1, vals[i]);
    }
}
