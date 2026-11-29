package gym;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

/** Gym Membership Management — console DB application (MySQL via JDBC). */
public final class Main {
    static final String DB = "gym_db";

    public static void main(String[] args) {
        System.out.println("==== Gym Membership Management System ====");
        try (Connection c = login()) {
            if (c == null) return;
            init(c);
            mainMenu(c);
        } catch (In.EndOfInput e) {
            System.out.println("Input closed.");
        } catch (SQLException | IOException e) {
            System.out.println("Fatal: " + e.getMessage());
            System.exit(1);
        }
        System.out.println("Goodbye.");
    }

    private static Connection login() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.println("\n-- MySQL login --");
            String host = In.line("Host", "localhost");
            String port = In.line("Port", "3306");
            String user = In.line("User", "root");
            String pass = In.password("Password: ");
            String url = "jdbc:mysql://" + host + ":" + port + "/?allowPublicKeyRetrieval=true";
            try {
                Connection c = DriverManager.getConnection(url, user, pass);
                System.out.println("Connected.");
                return c;
            } catch (SQLException e) {
                System.out.println("Login failed: " + e.getMessage());
            }
        }
        System.out.println("Too many failed attempts.");
        return null;
    }

    /** Creates the database and tables if missing. */
    private static void init(Connection c) throws SQLException, IOException {
        try (Statement st = c.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS " + DB);
        }
        c.setCatalog(DB);
        runScript(c, "schema.sql");
    }

    private static void runScript(Connection c, String name) throws SQLException, IOException {
        Path p = Path.of("sql", name);
        if (!Files.exists(p)) throw new IOException("Missing " + p.toAbsolutePath() + " (run from the project folder).");
        StringBuilder sb = new StringBuilder();
        for (String line : Files.readAllLines(p)) if (!line.trim().startsWith("--")) sb.append(line).append('\n');
        try (Statement st = c.createStatement()) {
            for (String sql : sb.toString().split(";")) if (!sql.isBlank()) st.execute(sql);
        }
    }

    private static void mainMenu(Connection c) {
        while (true) {
            int ch = In.menu("Main Menu", "Exit", "Member Records", "Membership Plan Records",
                    "Gym Subscription Records", "Check-In Records", "Reports", "Load sample data");
            switch (ch) {
                case 0 -> { return; }
                case 1 -> new RecordMenu(c, Entities.MEMBER).run();
                case 2 -> new RecordMenu(c, Entities.PLAN).run();
                case 3 -> new RecordMenu(c, Entities.SUBSCRIPTION).run();
                case 4 -> new RecordMenu(c, Entities.CHECK_IN).run();
                case 5 -> new Reports(c).run();
                case 6 -> loadSample(c);
            }
        }
    }

    private static void loadSample(Connection c) {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT (SELECT COUNT(*) FROM member) + (SELECT COUNT(*) FROM membership_plan)")) {
            rs.next();
            if (rs.getInt(1) > 0) { System.out.println("Tables already have data; sample data not loaded."); return; }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return;
        }
        try {
            c.setAutoCommit(false);
            runScript(c, "seed.sql");
            c.commit();
            System.out.println("Sample data loaded.");
        } catch (SQLException | IOException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("Could not load sample data: " + e.getMessage());
        } finally {
            try { c.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }
}
