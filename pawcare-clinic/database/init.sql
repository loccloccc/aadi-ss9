CREATE DATABASE IF NOT EXISTS pawcare_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pawcare_db;

CREATE TABLE IF NOT EXISTS stays (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pet_name VARCHAR(100) NOT NULL,
  owner_name VARCHAR(100) NOT NULL,
  kennel_type VARCHAR(10) NOT NULL,
  check_in_date DATE NOT NULL,
  nights INT NOT NULL,
  total_price INT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
  total_fee INT NOT NULL DEFAULT 0,
  reschedule_count INT NOT NULL DEFAULT 0,
  discount INT NOT NULL DEFAULT 0,
  final_amount INT NOT NULL DEFAULT 0
);

DROP PROCEDURE IF EXISTS ensure_pawcare_stay_columns;
DELIMITER //
CREATE PROCEDURE ensure_pawcare_stay_columns()
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'stays' AND COLUMN_NAME = 'total_fee'
  ) THEN
    ALTER TABLE stays ADD COLUMN total_fee INT NOT NULL DEFAULT 0;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'stays' AND COLUMN_NAME = 'reschedule_count'
  ) THEN
    ALTER TABLE stays ADD COLUMN reschedule_count INT NOT NULL DEFAULT 0;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'stays' AND COLUMN_NAME = 'discount'
  ) THEN
    ALTER TABLE stays ADD COLUMN discount INT NOT NULL DEFAULT 0;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'stays' AND COLUMN_NAME = 'final_amount'
  ) THEN
    ALTER TABLE stays ADD COLUMN final_amount INT NOT NULL DEFAULT 0;
  END IF;
END//
DELIMITER ;

CALL ensure_pawcare_stay_columns();
DROP PROCEDURE ensure_pawcare_stay_columns;

CREATE TABLE IF NOT EXISTS reschedule_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  stay_id BIGINT NOT NULL,
  old_check_in_date DATE NOT NULL,
  new_check_in_date DATE NOT NULL,
  days_notice INT NOT NULL,
  fee INT NOT NULL,
  action_date DATE NOT NULL,
  CONSTRAINT fk_reschedule_logs_stay
    FOREIGN KEY (stay_id) REFERENCES stays(id)
);

-- Default system date (PAWCARE_TODAY): 2026-12-20
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Milo', 'Nguyen Minh Anh', 'SMALL', '2026-12-25', 2, 400000, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Milo' AND owner_name = 'Nguyen Minh Anh'
  AND kennel_type = 'SMALL' AND check_in_date = '2026-12-25' AND nights = 2);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Bong', 'Tran Quoc Bao', 'SMALL', '2026-12-22', 3, 600000, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Bong' AND owner_name = 'Tran Quoc Bao'
  AND kennel_type = 'SMALL' AND check_in_date = '2026-12-22' AND nights = 3);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Lucky', 'Le Thu Ha', 'LARGE', '2026-12-20', 2, 500000, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Lucky' AND owner_name = 'Le Thu Ha'
  AND kennel_type = 'LARGE' AND check_in_date = '2026-12-20' AND nights = 2);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Kiki', 'Pham Gia Huy', 'SMALL', '2026-12-28', 1, 200000, 'CANCELLED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Kiki' AND owner_name = 'Pham Gia Huy'
  AND kennel_type = 'SMALL' AND check_in_date = '2026-12-28' AND nights = 1);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Max', 'Do Hai Nam', 'LARGE', '2026-12-15', 2, 500000, 'COMPLETED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Max' AND owner_name = 'Do Hai Nam'
  AND kennel_type = 'LARGE' AND check_in_date = '2026-12-15' AND nights = 2);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Su', 'Vo Lan Chi', 'SMALL', '2026-12-26', 1, 200000, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Su' AND owner_name = 'Vo Lan Chi'
  AND kennel_type = 'SMALL' AND check_in_date = '2026-12-26' AND nights = 1);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Bi', 'Hoang Duc Anh', 'SMALL', '2026-12-26', 1, 200000, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Bi' AND owner_name = 'Hoang Duc Anh'
  AND kennel_type = 'SMALL' AND check_in_date = '2026-12-26' AND nights = 1);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Na', 'Bui Thanh Mai', 'SMALL', '2026-12-26', 1, 200000, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Na' AND owner_name = 'Bui Thanh Mai'
  AND kennel_type = 'SMALL' AND check_in_date = '2026-12-26' AND nights = 1);
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status)
SELECT 'Xoai', 'Dang Quang Vinh', 'SMALL', '2026-12-26', 1, 200000, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM stays WHERE pet_name = 'Xoai' AND owner_name = 'Dang Quang Vinh'
  AND kennel_type = 'SMALL' AND check_in_date = '2026-12-26' AND nights = 1);
