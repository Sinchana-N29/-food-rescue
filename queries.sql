USE food_rescue;

-- 1. Inner join of 4 tables: who donated what
SELECT o.donor_name, f.food_name, c.category_name, d.quantity, d.status
FROM donation_details x
JOIN donations d ON d.id = x.donation_id
JOIN donors o ON o.donor_id = x.donor_id
JOIN food_items f ON f.food_id = x.food_id
LEFT JOIN categories c ON c.category_id = f.category_id;

-- 2. Left join: all requests, with volunteer if assigned
SELECT r.id, r.requester_name, r.status, v.volunteer_name
FROM food_requests r
LEFT JOIN deliveries dl ON dl.request_id = r.id
LEFT JOIN volunteers v ON v.volunteer_id = dl.volunteer_id;

-- 3. Right join: every volunteer, even with no delivery
SELECT v.volunteer_name, dl.request_id
FROM deliveries dl RIGHT JOIN volunteers v ON v.volunteer_id = dl.volunteer_id;

-- 4. Group by and having: donors giving more than 40 units in stock
SELECT o.donor_name, SUM(d.quantity) AS total
FROM donors o
JOIN donation_details x ON x.donor_id = o.donor_id
JOIN donations d ON d.id = x.donation_id
GROUP BY o.donor_id, o.donor_name HAVING total > 40;

-- 5. Nested query: food nobody has requested
SELECT food_name FROM food_items
WHERE food_id NOT IN (SELECT food_id FROM request_details);

-- 6. View
CREATE OR REPLACE VIEW allocation_report AS
SELECT r.requester_name, r.food_name, a.quantity, d.donor
FROM allocations a
JOIN food_requests r ON r.id = a.request_id
JOIN donations d ON d.id = a.donation_id;
SELECT * FROM allocation_report;
