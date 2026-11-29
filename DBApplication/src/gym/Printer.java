package gym;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Runs a SELECT and prints the result as a text table. */
final class Printer {
    static int query(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                String[] head = new String[n];
                int[] w = new int[n];
                for (int i = 0; i < n; i++) { head[i] = md.getColumnLabel(i + 1); w[i] = head[i].length(); }
                List<String[]> rows = new ArrayList<>();
                while (rs.next()) {
                    String[] r = new String[n];
                    for (int i = 0; i < n; i++) {
                        String v = rs.getString(i + 1);
                        r[i] = v == null ? "" : v;
                        w[i] = Math.max(w[i], r[i].length());
                    }
                    rows.add(r);
                }
                StringBuilder sep = new StringBuilder("+");
                for (int x : w) sep.append("-".repeat(x + 2)).append('+');
                System.out.println(sep);
                printRow(head, w);
                System.out.println(sep);
                for (String[] r : rows) printRow(r, w);
                System.out.println(sep);
                System.out.println(rows.size() + " row(s).");
                return rows.size();
            }
        }
    }

    private static void printRow(String[] r, int[] w) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < r.length; i++) sb.append(' ').append(String.format("%-" + w[i] + "s", r[i])).append(" |");
        System.out.println(sb);
    }
}
