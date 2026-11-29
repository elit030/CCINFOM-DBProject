-- Gym Membership Management DB
CREATE TABLE IF NOT EXISTS member (
    member_id          INT AUTO_INCREMENT PRIMARY KEY,
    last_name          VARCHAR(50)  NOT NULL,
    first_name         VARCHAR(50)  NOT NULL,
    date_of_birth      DATE         NOT NULL,
    phone_number       VARCHAR(20)  NOT NULL,
    email              VARCHAR(100) UNIQUE,
    emergency_contact  VARCHAR(100),
    registration_date  DATE         NOT NULL,
    active             BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS membership_plan (
    plan_code            VARCHAR(10)  PRIMARY KEY,
    plan_name            VARCHAR(50)  NOT NULL UNIQUE,
    monthly_fee          DECIMAL(10,2) NOT NULL CHECK (monthly_fee >= 0),
    billing_cycle_months INT          NOT NULL CHECK (billing_cycle_months > 0),
    access_level         ENUM('Basic','Standard','Premium') NOT NULL,
    active               BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS subscription (
    subscription_no  INT AUTO_INCREMENT PRIMARY KEY,
    transaction_date DATE          NOT NULL,
    payment_time     TIME          NOT NULL,
    member_id        INT           NOT NULL,
    plan_code        VARCHAR(10)   NOT NULL,
    start_date       DATE          NOT NULL,
    end_date         DATE          NOT NULL,
    amount_paid      DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (amount_paid >= 0),
    amount_due       DECIMAL(10,2) NOT NULL CHECK (amount_due >= 0),
    payment_method   ENUM('Cash','Card','E-Wallet','Bank Transfer') NOT NULL,
    payment_status   ENUM('Paid','Pending','Failed') NOT NULL,
    CONSTRAINT fk_sub_member FOREIGN KEY (member_id) REFERENCES member(member_id),
    CONSTRAINT fk_sub_plan   FOREIGN KEY (plan_code) REFERENCES membership_plan(plan_code),
    CONSTRAINT chk_sub_dates CHECK (end_date >= start_date)
);

CREATE TABLE IF NOT EXISTS check_in (
    checkin_id    INT AUTO_INCREMENT PRIMARY KEY,
    member_id     INT NULL,
    checkin_date  DATE NOT NULL,
    time_in       TIME NOT NULL,
    time_out      TIME NULL,
    is_walk_in    BOOLEAN NOT NULL,
    walk_in_name  VARCHAR(100) NULL,
    facility_area ENUM('Cardio Area','Class Studio','Free-Weights Area') NOT NULL,
    CONSTRAINT fk_checkin_member FOREIGN KEY (member_id) REFERENCES member(member_id),
    CONSTRAINT chk_walkin CHECK ((is_walk_in = 1 AND member_id IS NULL AND walk_in_name IS NOT NULL)
                              OR (is_walk_in = 0 AND member_id IS NOT NULL)),
    CONSTRAINT chk_times CHECK (time_out IS NULL OR time_out >= time_in)
);
