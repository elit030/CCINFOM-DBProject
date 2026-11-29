package gym;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static gym.Field.Type.*;

/** The four record-management modules from the proposal. */
final class Entities {
    static final String[] ACCESS = {"Basic", "Standard", "Premium"};
    static final String[] METHODS = {"Cash", "Card", "E-Wallet", "Bank Transfer"};
    static final String[] STATUS = {"Paid", "Pending", "Failed"};
    static final String[] AREAS = {"Cardio Area", "Class Studio", "Free-Weights Area"};

    static final Entity MEMBER = new Entity("Member", "member",
            Field.req("member_id", "Member ID", INT), true,
            List.of(
                    Field.req("last_name", "Last name", TEXT),
                    Field.req("first_name", "First name", TEXT),
                    Field.req("date_of_birth", "Date of birth", DATE),
                    Field.req("phone_number", "Phone number", TEXT),
                    Field.opt("email", "Email", TEXT),
                    Field.opt("emergency_contact", "Emergency contact", TEXT),
                    Field.req("registration_date", "Registration date", DATE).dflt(LocalDate::now, "today"),
                    Field.req("active", "Active", BOOL).dflt(() -> true, "y")),
            """
            SELECT member_id AS `ID`, last_name AS `Last Name`, first_name AS `First Name`,
                   date_of_birth AS `Birth Date`, phone_number AS `Phone`, email AS `Email`,
                   emergency_contact AS `Emergency Contact`, registration_date AS `Registered`,
                   IF(active, 'Yes', 'No') AS `Active`
            FROM member""",
            "member_id", "member_id",
            Field.req("active", "Active status", BOOL), "active", null);

    static final Entity PLAN = new Entity("Membership Plan", "membership_plan",
            Field.req("plan_code", "Plan code", TEXT), false,
            List.of(
                    Field.req("plan_name", "Plan name", TEXT),
                    Field.req("monthly_fee", "Monthly fee", DECIMAL),
                    Field.req("billing_cycle_months", "Billing cycle (months)", INT),
                    Field.req("access_level", "Access level", ENUM, ACCESS),
                    Field.req("active", "Active", BOOL).dflt(() -> true, "y")),
            """
            SELECT plan_code AS `Code`, plan_name AS `Plan Name`, monthly_fee AS `Monthly Fee`,
                   billing_cycle_months AS `Cycle (mo)`, monthly_fee * billing_cycle_months AS `Cycle Price`,
                   access_level AS `Access Level`, IF(active, 'Yes', 'No') AS `Active`
            FROM membership_plan""",
            "plan_code", "plan_code",
            Field.req("access_level", "Access level", ENUM, ACCESS), "access_level", null);

    static final Entity SUBSCRIPTION = new Entity("Subscription", "subscription",
            Field.req("subscription_no", "Subscription no.", INT), true,
            List.of(
                    Field.req("transaction_date", "Transaction date", DATE).dflt(LocalDate::now, "today"),
                    Field.req("payment_time", "Payment time", TIME).dflt(Field::now, "now"),
                    Field.req("member_id", "Member ID", INT),
                    Field.req("plan_code", "Plan code", TEXT),
                    Field.req("start_date", "Subscription start", DATE).dflt(LocalDate::now, "today"),
                    Field.opt("end_date", "Subscription end", DATE).hint("auto from plan cycle"),
                    Field.opt("amount_due", "Amount due", DECIMAL).hint("auto: fee x cycle"),
                    Field.req("amount_paid", "Amount paid", DECIMAL).dflt(() -> BigDecimal.ZERO, "0"),
                    Field.req("payment_method", "Payment method", ENUM, METHODS),
                    Field.opt("payment_status", "Payment status", ENUM, STATUS).hint("auto: Paid if fully paid, else Pending")),
            """
            SELECT s.subscription_no AS `Sub No`, s.transaction_date AS `Txn Date`, s.payment_time AS `Time`,
                   s.member_id AS `Member ID`, CONCAT(m.last_name, ', ', m.first_name) AS `Member`,
                   s.plan_code AS `Plan`, s.start_date AS `Start`, s.end_date AS `End`,
                   s.amount_due AS `Due`, s.amount_paid AS `Paid`, s.payment_method AS `Method`,
                   s.payment_status AS `Status`
            FROM subscription s JOIN member m ON m.member_id = s.member_id""",
            "s.subscription_no", "s.subscription_no",
            Field.req("payment_status", "Payment status", ENUM, STATUS), "s.payment_status",
            Entities::subscriptionDefaults);

    static final Entity CHECK_IN = new Entity("Check-In", "check_in",
            Field.req("checkin_id", "Check-in ID", INT), true,
            List.of(
                    Field.opt("member_id", "Member ID", INT).hint("blank = walk-in"),
                    Field.opt("walk_in_name", "Walk-in name", TEXT).hint("walk-ins only"),
                    Field.req("checkin_date", "Check-in date", DATE).dflt(LocalDate::now, "today"),
                    Field.req("time_in", "Time in", TIME).dflt(Field::now, "now"),
                    Field.opt("time_out", "Time out", TIME).hint("blank if still inside"),
                    Field.req("facility_area", "Facility area", ENUM, AREAS)),
            """
            SELECT c.checkin_id AS `ID`, c.checkin_date AS `Date`, c.time_in AS `In`, c.time_out AS `Out`,
                   IF(c.is_walk_in, 'Walk-in', 'Member') AS `Type`,
                   COALESCE(CONCAT(m.last_name, ', ', m.first_name, ' (#', m.member_id, ')'), c.walk_in_name) AS `Visitor`,
                   c.facility_area AS `Facility Area`
            FROM check_in c LEFT JOIN member m ON m.member_id = c.member_id""",
            "c.checkin_id", "c.checkin_date DESC, c.time_in DESC",
            Field.req("facility_area", "Facility area", ENUM, AREAS), "c.facility_area",
            Entities::checkInRules);

    /** Fills end date, amount due and status from the chosen plan when left blank. */
    private static void subscriptionDefaults(Connection c, Map<String, Object> v) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT monthly_fee, billing_cycle_months, active FROM membership_plan WHERE plan_code = ?")) {
            ps.setObject(1, v.get("plan_code"));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Plan code " + v.get("plan_code") + " does not exist.");
                int cycle = rs.getInt(2);
                if (v.get("end_date") == null)
                    v.put("end_date", ((LocalDate) v.get("start_date")).plusMonths(cycle).minusDays(1));
                if (v.get("amount_due") == null)
                    v.put("amount_due", rs.getBigDecimal(1).multiply(BigDecimal.valueOf(cycle)));
            }
        }
        if (v.get("payment_status") == null) {
            BigDecimal paid = (BigDecimal) v.get("amount_paid"), due = (BigDecimal) v.get("amount_due");
            v.put("payment_status", paid.compareTo(due) >= 0 ? "Paid" : "Pending");
        }
    }

    /** A check-in is either a member (member ID) or a walk-in (name, no member ID). */
    private static void checkInRules(Connection c, Map<String, Object> v) throws SQLException {
        boolean walkIn = v.get("member_id") == null;
        if (walkIn && v.get("walk_in_name") == null)
            throw new SQLException("Walk-ins need a name (or enter a Member ID).");
        if (!walkIn) v.put("walk_in_name", null);
        v.put("is_walk_in", walkIn);
    }
}
