-- Run after the app has started at least once. Safe to run again.
USE food_rescue;

DROP TABLE IF EXISTS deliveries, request_reviews, allocations, request_details,
    donation_details, volunteers, admins, requesters, food_items, donors, categories;

CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE);

CREATE TABLE food_items (
    food_id INT AUTO_INCREMENT PRIMARY KEY,
    food_name VARCHAR(150) NOT NULL UNIQUE,
    category_id INT,
    FOREIGN KEY (category_id) REFERENCES categories(category_id));

CREATE TABLE donors (
    donor_id INT AUTO_INCREMENT PRIMARY KEY,
    donor_name VARCHAR(150) NOT NULL UNIQUE);

CREATE TABLE requesters (
    requester_id INT AUTO_INCREMENT PRIMARY KEY,
    requester_name VARCHAR(150) NOT NULL,
    contact_number VARCHAR(30) NOT NULL UNIQUE);

CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    admin_name VARCHAR(100) NOT NULL);

CREATE TABLE volunteers (
    volunteer_id INT AUTO_INCREMENT PRIMARY KEY,
    volunteer_name VARCHAR(100) NOT NULL,
    area VARCHAR(100));

CREATE TABLE donation_details (
    donation_id INT PRIMARY KEY,
    donor_id INT NOT NULL,
    food_id INT NOT NULL,
    FOREIGN KEY (donation_id) REFERENCES donations(id) ON DELETE CASCADE,
    FOREIGN KEY (donor_id) REFERENCES donors(donor_id),
    FOREIGN KEY (food_id) REFERENCES food_items(food_id));

CREATE TABLE request_details (
    request_id INT PRIMARY KEY,
    requester_id INT NOT NULL,
    food_id INT NOT NULL,
    FOREIGN KEY (request_id) REFERENCES food_requests(id) ON DELETE CASCADE,
    FOREIGN KEY (requester_id) REFERENCES requesters(requester_id),
    FOREIGN KEY (food_id) REFERENCES food_items(food_id));

-- many-to-many between requests and donations
CREATE TABLE allocations (
    request_id INT,
    donation_id INT,
    quantity INT NOT NULL,
    PRIMARY KEY (request_id, donation_id),
    FOREIGN KEY (request_id) REFERENCES food_requests(id) ON DELETE CASCADE,
    FOREIGN KEY (donation_id) REFERENCES donations(id) ON DELETE CASCADE);

CREATE TABLE request_reviews (
    request_id INT PRIMARY KEY,
    admin_id INT NOT NULL,
    decision VARCHAR(20) NOT NULL,
    FOREIGN KEY (request_id) REFERENCES food_requests(id) ON DELETE CASCADE,
    FOREIGN KEY (admin_id) REFERENCES admins(admin_id));

CREATE TABLE deliveries (
    delivery_id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL UNIQUE,
    volunteer_id INT NOT NULL,
    delivery_status VARCHAR(20) NOT NULL,
    FOREIGN KEY (request_id) REFERENCES food_requests(id) ON DELETE CASCADE,
    FOREIGN KEY (volunteer_id) REFERENCES volunteers(volunteer_id));

-- fill from the app's data
INSERT INTO categories (category_name)
    SELECT DISTINCT TRIM(category) FROM donations WHERE category IS NOT NULL;
INSERT INTO food_items (food_name, category_id)
    SELECT TRIM(d.food_name), MIN(c.category_id) FROM donations d
    LEFT JOIN categories c ON c.category_name = TRIM(d.category)
    WHERE d.food_name IS NOT NULL GROUP BY TRIM(d.food_name);
INSERT IGNORE INTO food_items (food_name)
    SELECT DISTINCT TRIM(food_name) FROM food_requests WHERE food_name IS NOT NULL;
INSERT INTO donors (donor_name)
    SELECT DISTINCT TRIM(donor) FROM donations WHERE donor IS NOT NULL;
INSERT INTO requesters (requester_name, contact_number)
    SELECT MIN(requester_name), contact_number FROM food_requests
    WHERE contact_number IS NOT NULL AND requester_name IS NOT NULL
    GROUP BY contact_number;
INSERT INTO donation_details
    SELECT d.id, o.donor_id, f.food_id FROM donations d
    JOIN donors o ON o.donor_name = TRIM(d.donor)
    JOIN food_items f ON f.food_name = TRIM(d.food_name);
INSERT INTO request_details
    SELECT r.id, q.requester_id, f.food_id FROM food_requests r
    JOIN requesters q ON q.contact_number = r.contact_number
    JOIN food_items f ON f.food_name = TRIM(r.food_name);

-- demo records (the app itself does not write to these)
INSERT INTO admins (admin_name) VALUES ('Main Admin');
INSERT INTO volunteers (volunteer_name, area) VALUES
    ('Rahul','Basavanagudi'), ('Priya','Jayanagar'), ('Imran','Hanumanthanagar');
INSERT INTO allocations
    SELECT r.id, MIN(d.id), r.quantity FROM food_requests r
    JOIN donations d ON TRIM(d.food_name) = TRIM(r.food_name)
    WHERE r.status = 'Accepted' GROUP BY r.id, r.quantity;
INSERT INTO request_reviews
    SELECT id, 1, status FROM food_requests WHERE status IN ('Accepted','Rejected');
INSERT INTO deliveries (request_id, volunteer_id, delivery_status)
    SELECT id, 1 + MOD(id, 3), 'Assigned' FROM food_requests WHERE status = 'Accepted';
