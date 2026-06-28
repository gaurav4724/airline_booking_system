-- ============================================
-- AirBooker Pro v3 — Complete Database Setup
-- ============================================

CREATE DATABASE IF NOT EXISTS airbooker_pro;
USE airbooker_pro;

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS seats;
DROP TABLE IF EXISTS flights;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(150),
    phone      VARCHAR(20),
    role       ENUM('USER','ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE flights (
    flight_id      INT AUTO_INCREMENT PRIMARY KEY,
    flight_name    VARCHAR(50) NOT NULL,
    airline        VARCHAR(100) NOT NULL,
    source         VARCHAR(100) NOT NULL,
    destination    VARCHAR(100) NOT NULL,
    departure_time DATETIME NOT NULL,
    arrival_time   DATETIME,
    economy_price  DECIMAL(10,2) NOT NULL,
    business_price DECIMAL(10,2) NOT NULL,
    economy_seats  INT NOT NULL DEFAULT 90,
    business_seats INT NOT NULL DEFAULT 20
);

-- Seats table: each seat per flight has a status
CREATE TABLE seats (
    seat_id    INT AUTO_INCREMENT PRIMARY KEY,
    flight_id  INT NOT NULL,
    seat_number VARCHAR(5) NOT NULL,
    seat_class  ENUM('Economy','Business') NOT NULL,
    is_booked   TINYINT(1) DEFAULT 0,
    FOREIGN KEY (flight_id) REFERENCES flights(flight_id) ON DELETE CASCADE,
    UNIQUE KEY uq_flight_seat (flight_id, seat_number)
);

CREATE TABLE bookings (
    booking_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    flight_id     INT NOT NULL,
    seat_class    VARCHAR(20) NOT NULL,
    seats_booked  INT NOT NULL,
    seat_numbers  VARCHAR(500),
    total_price   DECIMAL(10,2) NOT NULL,
    passenger_name VARCHAR(200),
    passenger_age  VARCHAR(100),
    payment_method VARCHAR(50) DEFAULT 'UPI',
    status        ENUM('CONFIRMED','CANCELLED') DEFAULT 'CONFIRMED',
    booking_time  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)   REFERENCES users(user_id),
    FOREIGN KEY (flight_id) REFERENCES flights(flight_id)
);

-- Admin user (password: admin123)
INSERT INTO users (username, password, email, role) VALUES
('admin', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'admin@airbooker.com', 'ADMIN');

-- Flights data
INSERT INTO flights (flight_name, airline, source, destination, departure_time, arrival_time, economy_price, business_price, economy_seats, business_seats) VALUES
('AI-101',  'Air India',     'Delhi',     'Mumbai',     '2026-06-01 06:00:00', '2026-06-01 08:10:00', 3500.00,  9000.00,  90, 20),
('AI-202',  'Air India',     'Mumbai',    'Bangalore',  '2026-06-01 09:30:00', '2026-06-01 11:15:00', 2800.00,  7500.00,  90, 20),
('AI-303',  'Air India',     'Delhi',     'Kolkata',    '2026-06-01 11:00:00', '2026-06-01 13:30:00', 4200.00, 10500.00,  90, 20),
('6E-201',  'IndiGo',        'Mumbai',    'Goa',        '2026-06-02 08:00:00', '2026-06-02 09:15:00', 2200.00,  6000.00,  90, 20),
('6E-302',  'IndiGo',        'Delhi',     'Jaipur',     '2026-06-02 10:30:00', '2026-06-02 11:45:00', 1500.00,  4200.00,  90, 20),
('SG-401',  'SpiceJet',      'Hyderabad', 'Mumbai',     '2026-06-03 12:00:00', '2026-06-03 14:00:00', 3100.00,  8000.00,  90, 20),
('UK-502',  'Vistara',       'Kolkata',   'Delhi',      '2026-06-03 15:45:00', '2026-06-03 18:00:00', 3800.00,  9200.00,  90, 20),
('AI-601',  'Air India',     'Delhi',     'Dubai',      '2026-06-04 02:30:00', '2026-06-04 05:00:00', 12500.00,32000.00,  90, 20),
('AI-702',  'Air India',     'Mumbai',    'London',     '2026-06-04 22:00:00', '2026-06-05 05:30:00', 28000.00,75000.00,  90, 20),
('6E-803',  'IndiGo',        'Bangalore', 'Singapore',  '2026-06-05 05:00:00', '2026-06-05 12:00:00', 15000.00,40000.00,  90, 20),
('AI-404',  'Air India',     'Chennai',   'Hyderabad',  '2026-06-05 07:15:00', '2026-06-05 08:30:00', 1800.00,  5000.00,  90, 20),
('AI-505',  'Air India',     'Bangalore', 'Delhi',      '2026-06-06 14:00:00', '2026-06-06 17:00:00', 3900.00,  9500.00,  90, 20);

-- Generate seats for each flight (rows 1-6 Business: A,B,C,D; rows 7-20 Economy: A,B,C,D,E,F)
DELIMITER $$
CREATE PROCEDURE generate_seats()
BEGIN
    DECLARE fid INT;
    DECLARE done INT DEFAULT 0;
    DECLARE cur CURSOR FOR SELECT flight_id FROM flights;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;
    OPEN cur;
    read_loop: LOOP
        FETCH cur INTO fid;
        IF done THEN LEAVE read_loop; END IF;
        -- Business class: rows 1-5, seats A-D
        SET @r = 1;
        WHILE @r <= 5 DO
            INSERT IGNORE INTO seats(flight_id, seat_number, seat_class) VALUES
            (fid, CONCAT(@r,'A'), 'Business'),
            (fid, CONCAT(@r,'B'), 'Business'),
            (fid, CONCAT(@r,'C'), 'Business'),
            (fid, CONCAT(@r,'D'), 'Business');
            SET @r = @r + 1;
        END WHILE;
        -- Economy class: rows 6-20, seats A-F
        SET @r = 6;
        WHILE @r <= 20 DO
            INSERT IGNORE INTO seats(flight_id, seat_number, seat_class) VALUES
            (fid, CONCAT(@r,'A'), 'Economy'),
            (fid, CONCAT(@r,'B'), 'Economy'),
            (fid, CONCAT(@r,'C'), 'Economy'),
            (fid, CONCAT(@r,'D'), 'Economy'),
            (fid, CONCAT(@r,'E'), 'Economy'),
            (fid, CONCAT(@r,'F'), 'Economy');
            SET @r = @r + 1;
        END WHILE;
    END LOOP;
    CLOSE cur;
END$$
DELIMITER ;

CALL generate_seats();
DROP PROCEDURE IF EXISTS generate_seats;
