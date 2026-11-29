package gym;

import java.io.Console;
import java.util.Scanner;

/** Console input helpers. */
final class In {
    static final class EndOfInput extends RuntimeException {}

    private static final Scanner SC = new Scanner(System.in);

    static String line(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) { System.out.println(); throw new EndOfInput(); }
        return SC.nextLine().trim();
    }

    static String line(String prompt, String dflt) {
        String s = line(prompt + " [" + dflt + "]: ");
        return s.isEmpty() ? dflt : s;
    }

    static String password(String prompt) {
        Console c = System.console();
        if (c == null) return line(prompt);
        char[] p = c.readPassword(prompt);
        if (p == null) throw new EndOfInput();
        return new String(p);
    }

    /** Prints a numbered menu; returns 1..n, or 0 for Back/Exit. */
    static int menu(String title, String zero, String... options) {
        System.out.println("\n=== " + title + " ===");
        for (int i = 0; i < options.length; i++) System.out.printf("  %d) %s%n", i + 1, options[i]);
        System.out.println("  0) " + zero);
        while (true) {
            String s = line("Choose: ");
            try {
                int n = Integer.parseInt(s);
                if (n >= 0 && n <= options.length) return n;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number from 0 to " + options.length + ".");
        }
    }

    static int integer(String prompt, int min, int max) {
        while (true) {
            try {
                int n = Integer.parseInt(line(prompt + " (" + min + "-" + max + "): "));
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    static boolean yes(String prompt) {
        return line(prompt + " (y/n): ").toLowerCase().startsWith("y");
    }

    /**
     * Reads a value for a field. On edit, blank keeps {@code current}; "-" clears an optional field.
     * On add, blank uses the field default, or null for optional fields.
     */
    static Object value(Field f, Object current, boolean editing) {
        if (f.type == Field.Type.ENUM) {
            StringBuilder sb = new StringBuilder("  " + f.label + " options:");
            for (int i = 0; i < f.choices.length; i++) sb.append(" ").append(i + 1).append(") ").append(f.choices[i]);
            System.out.println(sb);
        }
        String bracket = editing ? " [" + f.show(current) + "]"
                : f.hint != null ? " [" + f.hint + "]"
                : f.required ? "" : " [optional]";
        while (true) {
            String s = line(f.label + f.format() + bracket + ": ");
            if (s.isEmpty()) {
                if (editing) return current;
                if (f.dflt != null) return f.dflt.get();
                if (!f.required) return null;
                System.out.println("This field is required.");
                continue;
            }
            if (s.equals("-") && !f.required) return null;
            try {
                return f.parse(s);
            } catch (RuntimeException e) {
                System.out.println("Invalid value for " + f.label + f.format() + ".");
            }
        }
    }
}
