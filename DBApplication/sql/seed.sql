-- Sample data (loaded from the main menu when tables are empty)

INSERT INTO membership_plan VALUES
 ('BAS1',  'Basic Monthly',      1200.00, 1,  'Basic',    TRUE),
 ('STD3',  'Standard Quarterly', 1500.00, 3,  'Standard', TRUE),
 ('PRM1',  'Premium Monthly',    2500.00, 1,  'Premium',  TRUE),
 ('PRM12', 'Premium Annual',     2000.00, 12, 'Premium',  TRUE),
 ('OLD1',  'Legacy Basic',       900.00,  1,  'Basic',    FALSE);

INSERT INTO member (last_name, first_name, date_of_birth, phone_number, email, emergency_contact, registration_date, active) VALUES
 ('Santos',   'Maria',  '1995-04-12', '09171234567', 'maria.santos@example.com', 'Jose Santos 09170000001',   '2025-01-05', TRUE),
 ('Reyes',    'Juan',   '1990-08-23', '09181234567', 'juan.reyes@example.com',   'Ana Reyes 09180000002',    '2025-03-10', TRUE),
 ('Cruz',     'Liza',   '1999-12-01', '09191234567', 'liza.cruz@example.com',    'Ben Cruz 09190000003',     '2026-01-15', TRUE),
 ('Garcia',   'Paolo',  '1988-02-17', '09201234567', 'paolo.garcia@example.com', 'Rina Garcia 09200000004',  '2026-02-20', TRUE),
 ('Lim',      'Grace',  '2001-06-30', '09211234567', 'grace.lim@example.com',    'Tom Lim 09210000005',      '2024-11-02', FALSE),
 ('Bautista', 'Carlo',  '1993-09-09', '09221234567', 'carlo.b@example.com',      'Mia Bautista 09220000006', '2026-11-01', TRUE);

INSERT INTO subscription (transaction_date, payment_time, member_id, plan_code, start_date, end_date, amount_paid, amount_due, payment_method, payment_status) VALUES
 ('2026-01-05', '09:15:00', 1, 'PRM12', '2026-01-05', '2027-01-04', 24000.00, 24000.00, 'Card',          'Paid'),
 ('2026-01-15', '17:40:00', 3, 'BAS1',  '2026-01-15', '2026-02-14', 1200.00,  1200.00,  'Cash',          'Paid'),
 ('2026-02-20', '08:05:00', 4, 'STD3',  '2026-02-20', '2026-05-19', 4500.00,  4500.00,  'E-Wallet',      'Paid'),
 ('2026-03-10', '18:30:00', 2, 'PRM1',  '2026-03-10', '2026-04-09', 0.00,     2500.00,  'Card',          'Failed'),
 ('2026-03-10', '18:45:00', 2, 'PRM1',  '2026-03-10', '2026-04-09', 2500.00,  2500.00,  'Cash',          'Paid'),
 ('2026-11-01', '10:00:00', 6, 'STD3',  '2026-11-01', '2027-01-31', 2000.00,  4500.00,  'Bank Transfer', 'Pending'),
 ('2026-11-01', '11:20:00', 3, 'BAS1',  '2026-11-01', '2026-11-30', 0.00,     1200.00,  'Card',          'Failed'),
 ('2026-11-15', '07:30:00', 4, 'STD3',  '2026-11-15', '2027-02-14', 4500.00,  4500.00,  'E-Wallet',      'Paid');

INSERT INTO check_in (member_id, checkin_date, time_in, time_out, is_walk_in, walk_in_name, facility_area) VALUES
 (1,    '2026-11-02', '06:30:00', '08:00:00', FALSE, NULL,           'Cardio Area'),
 (4,    '2026-11-02', '07:00:00', '08:15:00', FALSE, NULL,           'Free-Weights Area'),
 (NULL, '2026-11-03', '18:00:00', '19:00:00', TRUE,  'Kevin Tan',    'Class Studio'),
 (1,    '2026-11-05', '06:45:00', '07:50:00', FALSE, NULL,           'Free-Weights Area'),
 (6,    '2026-11-10', '19:00:00', NULL,       FALSE, NULL,           'Cardio Area'),
 (NULL, '2026-11-12', '12:00:00', '13:10:00', TRUE,  'Rose Dela Paz', 'Cardio Area'),
 (4,    '2026-10-28', '07:10:00', '08:20:00', FALSE, NULL,           'Class Studio');
