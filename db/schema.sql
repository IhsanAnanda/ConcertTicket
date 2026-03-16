CREATE DATABASE ticketDB;

USE ticketDB;

-- 1. Create `users` table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'USER',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Create `concerts` table
CREATE TABLE concerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    artist VARCHAR(255) NOT NULL,
    venue VARCHAR(255) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    total_capacity INT NOT NULL,
    status VARCHAR(50) NOT NULL,
    base_price DECIMAL(10, 2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 3. Create `ticket_categories` table
CREATE TABLE ticket_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    concert_id BIGINT NOT NULL,  -- No Foreign Key constraint
    name VARCHAR(100) NOT NULL,
    price_multiplier DECIMAL(4,2) NOT NULL,
    total_quantity INT NOT NULL,
    available_quantity INT NOT NULL,
    version INT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 4. Create `bookings` table
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,     -- No Foreign Key constraint
    concert_id BIGINT NOT NULL,  -- No Foreign Key constraint
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    expires_at DATETIME,
    idempotency_key VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 5. Create `booking_tickets` table
CREATE TABLE booking_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,           -- No Foreign Key constraint
    ticket_category_id BIGINT NOT NULL,   -- No Foreign Key constraint
    price_at_booking DECIMAL(10,2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 6. Create `transactions` table
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,  -- No Foreign Key constraint
    user_id BIGINT NOT NULL,     -- No Foreign Key constraint
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    transaction_type VARCHAR(50) NOT NULL,
    reference_id VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);


-- INSERT 10 RANDOM USERS
INSERT INTO users (email, password_hash, role) VALUES
('alice.smith@example.com', 'hashedpassword1', 'USER'),
('bob.jones@example.com', 'hashedpassword2', 'USER'),
('charlie.brown@example.com', 'hashedpassword3', 'USER'),
('david.miller@example.com', 'hashedpassword4', 'USER'),
('eve.davis@example.com', 'hashedpassword5', 'ADMIN'),
('frank.wilson@example.com', 'hashedpassword6', 'USER'),
('grace.taylor@example.com', 'hashedpassword7', 'USER'),
('henry.moore@example.com', 'hashedpassword8', 'USER'),
('isabella.white@example.com', 'hashedpassword9', 'USER'),
('jack.martin@example.com', 'hashedpassword10', 'USER');

-- INSERT 10 RANDOM CONCERTS
INSERT INTO concerts (name, artist, venue, start_time, end_time, total_capacity, status, base_price) VALUES
('Summer Vibes', 'The Sunshines', 'Open Air Arena', '2026-06-15 19:00:00', '2026-06-15 22:00:00', 5000, 'UPCOMING', 75.00),
('Rock the Night', 'Midnight Runners', 'City Hall', '2026-07-20 20:00:00', '2026-07-20 23:00:00', 3000, 'UPCOMING', 100.00),
('Classical Evening', 'Symphony Orchestra', 'Grand Theater', '2026-08-10 18:00:00', '2026-08-10 21:00:00', 1500, 'UPCOMING', 150.00),
('Electronic Groove', 'DJ Spark', 'Neon Club', '2026-09-05 22:00:00', '2026-09-06 02:00:00', 1000, 'UPCOMING', 50.00),
('Jazz Fest', 'Smooth Quintet', 'Downtown Park', '2026-05-12 17:00:00', '2026-05-12 21:00:00', 2000, 'COMPLETED', 60.00),
('Pop Explosion', 'Stella Nova', 'Mega Stadium', '2026-10-30 19:30:00', '2026-10-30 22:30:00', 20000, 'UPCOMING', 120.00),
('Acoustic Sessions', 'Liam Woods', 'The Coffee House', '2026-04-25 19:00:00', '2026-04-25 21:00:00', 200, 'UPCOMING', 40.00),
('Hip Hop Summit', 'MC Rhythms', 'Urban Expo', '2026-11-15 20:00:00', '2026-11-15 23:30:00', 8000, 'UPCOMING', 90.00),
('Country Roads', 'The Rangers', 'Valley Amphitheater', '2026-07-04 18:00:00', '2026-07-04 22:00:00', 10000, 'UPCOMING', 80.00),
('Reggae Sunsplash', 'Island Boyz', 'Beachfront Stage', '2026-08-25 16:00:00', '2026-08-25 23:00:00', 5000, 'UPCOMING', 65.00);

-- INSERT 10 RANDOM TICKET CATEGORIES
-- Correlated with the 10 concerts generated above
INSERT INTO ticket_categories (concert_id, name, price_multiplier, total_quantity, available_quantity, version) VALUES
(1, 'General Admission', 1.00, 4000, 3500, 1),
(1, 'VIP', 1.50, 1000, 200, 3),
(2, 'Standard', 1.00, 2500, 500, 5),
(2, 'Premium Seating', 1.25, 500, 50, 2),
(3, 'Orchestra', 1.75, 500, 100, 4),
(3, 'Balcony', 1.00, 1000, 800, 1),
(4, 'Dance Floor', 1.00, 900, 100, 6),
(4, 'VIP Booths', 2.00, 100, 5, 8),
(5, 'Lawn', 1.00, 1500, 0, 10),
(6, 'Front Row', 2.50, 500, 0, 20);

-- INSERT 10 RANDOM BOOKINGS
-- Correlating users and concerts
INSERT INTO bookings (user_id, concert_id, total_amount, status, expires_at, idempotency_key) VALUES
(1, 1, 112.50, 'CONFIRMED', '2026-05-01 10:05:00', 'idx-1'),
(2, 2, 100.00, 'PAID', '2026-05-02 11:05:00', 'idx-2'),
(3, 3, 262.50, 'CONFIRMED', '2026-05-03 14:05:00', 'idx-3'),
(4, 4, 50.00, 'PAID', '2026-05-04 15:05:00', 'idx-4'),
(5, 5, 60.00, 'DELIVERED', '2026-05-05 16:05:00', 'idx-5'),
(6, 6, 300.00, 'PENDING', '2026-05-06 17:05:00', 'idx-6'),
(7, 1, 75.00, 'CANCELLED', '2026-05-07 18:05:00', 'idx-7'),
(8, 2, 125.00, 'REFUNDED', '2026-05-08 19:05:00', 'idx-8'),
(9, 3, 150.00, 'PAID', '2026-05-09 20:05:00', 'idx-9'),
(10, 4, 100.00, 'PAID', '2026-05-10 21:05:00', 'idx-10');

-- INSERT 10 RANDOM BOOKING TICKETS
-- Correlating bookings and ticket categories
INSERT INTO booking_tickets (booking_id, ticket_category_id, price_at_booking) VALUES
(1, 2, 112.50),  -- Booking 1 for Concert 1 VIP
(2, 3, 100.00),  -- Booking 2 for Concert 2 Standard
(3, 5, 262.50),  -- Booking 3 for Concert 3 Orchestra
(4, 7, 50.00),   -- Booking 4 for Concert 4 Dance Floor
(5, 9, 60.00),   -- Booking 5 for Concert 5 Lawn
(6, 10, 300.00), -- Booking 6 for Concert 6 Front Row
(7, 1, 75.00),   -- Booking 7 for Concert 1 General Admission
(8, 4, 125.00),  -- Booking 8 for Concert 2 Premium Seating
(9, 6, 150.00),  -- Booking 9 for Concert 3 Balcony
(10, 8, 100.00); -- Booking 10 for Concert 4 VIP Booths

-- INSERT 10 RANDOM TRANSACTIONS
-- Correlating transactions to corresponding bookings and users
INSERT INTO transactions (booking_id, user_id, amount, payment_method, status, transaction_type, reference_id) VALUES
(1, 1, 112.50, 'CREDIT_CARD', 'SUCCESS', 'PAYMENT', 'txn_001'),
(2, 2, 100.00, 'DIGITAL_WALLET', 'SUCCESS', 'PAYMENT', 'txn_002'),
(3, 3, 262.50, 'BANK_TRANSFER', 'PENDING', 'PAYMENT', 'txn_003'),
(4, 4, 50.00, 'CREDIT_CARD', 'SUCCESS', 'PAYMENT', 'txn_004'),
(5, 5, 60.00, 'CREDIT_CARD', 'SUCCESS', 'PAYMENT', 'txn_005'),
(6, 6, 300.00, 'DIGITAL_WALLET', 'FAILED', 'PAYMENT', 'txn_006'),
(7, 7, 75.00, 'CREDIT_CARD', 'SUCCESS', 'REFUND', 'txn_007'),
(8, 8, 125.00, 'BANK_TRANSFER', 'SUCCESS', 'REFUND', 'txn_008'),
(9, 9, 150.00, 'CREDIT_CARD', 'SUCCESS', 'PAYMENT', 'txn_009'),
(10, 10, 100.00, 'DIGITAL_WALLET', 'SUCCESS', 'PAYMENT', 'txn_010');
