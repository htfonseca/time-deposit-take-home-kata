-- Opening dates are relative to the day the database is created, so that an update
-- run "today" shows each plan both earning and not earning interest.
INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance") VALUES
    (1, 'basic',   CURRENT_DATE - 60,  NULL, 1200.00),
    (2, 'basic',   CURRENT_DATE - 10,  NULL, 5000.00),
    (3, 'student', CURRENT_DATE - 100, NULL, 1200.00),
    (4, 'student', CURRENT_DATE - 400, CURRENT_DATE - 40, 2500.00),
    (5, 'premium', CURRENT_DATE - 90,  NULL, 1200.00),
    (6, 'premium', CURRENT_DATE - 40,  NULL, 10000.00);

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES
    (1, 1, 100.00, CURRENT_DATE - 30),
    (2, 1, 50.50,  CURRENT_DATE - 5),
    (3, 5, 250.00, CURRENT_DATE - 20);
