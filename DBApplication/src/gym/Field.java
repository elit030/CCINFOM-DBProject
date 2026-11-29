package gym;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.function.Supplier;

/** One editable column of a table. */
final class Field {
    enum Type { INT, TEXT, DATE, TIME, DECIMAL, BOOL, ENUM }

    final String col, label;
    final Type type;
    final boolean required;
    final String[] choices;
    Supplier<Object> dflt;   // value used when input is left blank on add
    String hint;             // shown in brackets on add

    private Field(String col, String label, Type type, boolean required, String[] choices) {
        this.col = col; this.label = label; this.type = type; this.required = required; this.choices = choices;
    }

    static Field req(String col, String label, Type t, String... choices) { return new Field(col, label, t, true, choices); }
    static Field opt(String col, String label, Type t, String... choices) { return new Field(col, label, t, false, choices); }

    Field dflt(Supplier<Object> s, String hint) { this.dflt = s; this.hint = hint; return this; }
    Field hint(String hint) { this.hint = hint; return this; }

    String format() {
        return switch (type) {
            case DATE -> " (YYYY-MM-DD)";
            case TIME -> " (HH:MM)";
            case BOOL -> " (y/n)";
            case INT, DECIMAL -> " (number)";
            default -> "";
        };
    }

    Object parse(String s) {
        return switch (type) {
            case INT -> Integer.parseInt(s);
            case DECIMAL -> new BigDecimal(s);
            case DATE -> s.equalsIgnoreCase("today") ? LocalDate.now() : LocalDate.parse(s);
            case TIME -> s.equalsIgnoreCase("now") ? now() : LocalTime.parse(s.length() == 4 ? "0" + s : s);
            case BOOL -> switch (s.toLowerCase()) {
                case "y", "yes", "true", "1" -> true;
                case "n", "no", "false", "0" -> false;
                default -> throw new IllegalArgumentException();
            };
            case ENUM -> {
                if (s.matches("\\d+")) {
                    int i = Integer.parseInt(s);
                    if (i >= 1 && i <= choices.length) yield choices[i - 1];
                }
                for (String c : choices) if (c.equalsIgnoreCase(s)) yield c;
                throw new IllegalArgumentException();
            }
            case TEXT -> s;
        };
    }

    Object read(ResultSet rs) throws SQLException {
        return switch (type) {
            case INT -> rs.getObject(col, Integer.class);
            case DECIMAL -> rs.getBigDecimal(col);
            case DATE -> rs.getObject(col, LocalDate.class);
            case TIME -> rs.getObject(col, LocalTime.class);
            case BOOL -> rs.getObject(col, Boolean.class);
            default -> rs.getString(col);
        };
    }

    String show(Object v) {
        if (v == null) return "none";
        if (v instanceof Boolean b) return b ? "y" : "n";
        return v.toString();
    }

    static LocalTime now() { return LocalTime.now().withNano(0); }
}
