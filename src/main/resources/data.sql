INSERT INTO hotels (id, name, city, address) VALUES
 (1, 'Sunrise Inn', 'Mumbai', 'Bandra West'),
 (2, 'Lakeside Hotel', 'Bengaluru', 'MG Road');

INSERT INTO rooms (id, hotel_id, room_number, type, price_per_night) VALUES
 (101, 1, '101', 'STANDARD', 2500.00),
 (102, 1, '102', 'DELUXE', 3500.00),
 (201, 2, '201', 'STANDARD', 2200.00),
 (202, 2, '202', 'SUITE', 5000.00);

INSERT INTO customers (id, name, email) VALUES
 (1, 'Ritesh Singh', 'ritesh@example.com'),
 (2, 'Asha Kumar', 'asha@example.com');
-- Replace the last INSERT with fixed DATE literals
INSERT INTO bookings (id, room_id, customer_id, check_in, check_out, status)
VALUES (1001, 101, 1, DATE '2025-11-22', DATE '2025-11-25', 'CONFIRMED');
