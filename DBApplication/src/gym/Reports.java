package gym;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/** The four reports from the proposal. */
final class Reports {
    private final Connection c;

    Reports(Connection c) { this.c = c; }

    void run() {
        while (true) {
            int ch = In.menu("Reports", "Back", "Revenue Summary (year & month)", "Active Membership (year)",
                    "Pending Payments (day)", "Facility Utilization (year & month)");
            if (ch == 0) return;
            try {
                switch (ch) {
                    case 1 -> revenue(year(), month());
                    case 2 -> activeMembership(year());
                    case 3 -> pending(day());
                    case 4 -> facility(year(), month());
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            }
        }
    }

    private static int year() { return In.integer("Year", 1900, 9999); }
    private static int month() { return In.integer("Month", 1, 12); }
    private static LocalDate day() {
        return (LocalDate) In.value(Field.req("d", "Date", Field.Type.DATE).dflt(LocalDate::now, "today"), null, false);
    }

    void revenue(int y, int m) throws SQLException {
        System.out.printf("%nRevenue Summary for %d-%02d%n", y, m);
        Printer.query(c, """
                SELECT p.plan_code AS `Plan Code`, p.plan_name AS `Plan Name`,
                       COUNT(s.subscription_no) AS `Total Transactions`,
                       COALESCE(SUM(s.payment_status = 'Paid'), 0) AS `Successful`,
                       COALESCE(SUM(s.payment_status = 'Failed'), 0) AS `Failed`,
                       COALESCE(SUM(CASE WHEN s.payment_status = 'Paid' THEN s.amount_paid END), 0) AS `Revenue Collected`
                FROM membership_plan p
                LEFT JOIN subscription s ON s.plan_code = p.plan_code
                     AND YEAR(s.transaction_date) = ? AND MONTH(s.transaction_date) = ?
                GROUP BY p.plan_code, p.plan_name
                ORDER BY `Revenue Collected` DESC, p.plan_code""", y, m);
        Printer.query(c, """
                SELECT COUNT(*) AS `All Transactions`,
                       COALESCE(SUM(CASE WHEN payment_status = 'Paid' THEN amount_paid END), 0) AS `Total Revenue`
                FROM subscription WHERE YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?""", y, m);
    }

    /** Active members = active members holding a Paid subscription that overlaps the year. */
    void activeMembership(int y) throws SQLException {
        System.out.printf("%nActive Membership Report for %d%n", y);
        Printer.query(c, """
                SELECT p.plan_code AS `Plan Code`, p.plan_name AS `Plan Name`,
                       COUNT(DISTINCT CASE WHEN m.active THEN m.member_id END) AS `Active Members`,
                       COUNT(DISTINCT CASE WHEN m.active AND YEAR(m.registration_date) = ? THEN m.member_id END) AS `New Sign-ups`
                FROM membership_plan p
                LEFT JOIN subscription s ON s.plan_code = p.plan_code AND s.payment_status = 'Paid'
                     AND s.start_date <= ? AND s.end_date >= ?
                LEFT JOIN member m ON m.member_id = s.member_id
                GROUP BY p.plan_code, p.plan_name
                ORDER BY `Active Members` DESC, p.plan_code""",
                y, LocalDate.of(y, 12, 31), LocalDate.of(y, 1, 1));
    }

    void pending(LocalDate d) throws SQLException {
        System.out.println("\nPending / Failed Payments for " + d);
        Printer.query(c, """
                SELECT s.subscription_no AS `Sub No`, CONCAT(m.first_name, ' ', m.last_name) AS `Member`,
                       m.phone_number AS `Contact`, s.plan_code AS `Plan Code`, s.payment_status AS `Status`,
                       s.amount_due AS `Due`, s.amount_paid AS `Paid`,
                       s.amount_due - s.amount_paid AS `Outstanding`
                FROM subscription s JOIN member m ON m.member_id = s.member_id
                WHERE s.payment_status IN ('Pending', 'Failed') AND s.transaction_date = ?
                ORDER BY `Outstanding` DESC""", d);
    }

    void facility(int y, int m) throws SQLException {
        System.out.printf("%nFacility Utilization for %d-%02d%n", y, m);
        Printer.query(c, """
                SELECT a.area AS `Facility Area`, COUNT(ci.checkin_id) AS `Total Visits`,
                       COALESCE(SUM(ci.is_walk_in = 0), 0) AS `Member Visits`,
                       COALESCE(SUM(ci.is_walk_in = 1), 0) AS `Walk-in Visits`
                FROM (SELECT 'Cardio Area' AS area UNION ALL SELECT 'Class Studio' UNION ALL SELECT 'Free-Weights Area') a
                LEFT JOIN check_in ci ON ci.facility_area = a.area
                     AND YEAR(ci.checkin_date) = ? AND MONTH(ci.checkin_date) = ?
                GROUP BY a.area
                ORDER BY `Total Visits` DESC, a.area""", y, m);
    }
}
