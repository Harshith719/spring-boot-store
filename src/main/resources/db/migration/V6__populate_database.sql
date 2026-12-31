INSERT INTO categories (name)
VALUES ('Electronics'),
       ('Books'),
       ('Home & Kitchen'),
       ('Sports & Fitness'),
       ('Clothing');

INSERT INTO products (name, price, description, category_id)
VALUES ('Wireless Bluetooth Earbuds', 1999.00,
        'In-ear earbuds with noise isolation, 20-hour battery life with the case and a USB-C charging port.',
        (SELECT id FROM categories WHERE name = 'Electronics' LIMIT 1)),

  ('27-inch Full HD Monitor', 11499.00, 'IPS panel, 75 Hz refresh rate, HDMI and VGA inputs with a thin-bezel design.',
    (SELECT id FROM categories WHERE name = 'Electronics' LIMIT 1)),

  ('Clean Code (Paperback)', 749.50, 'A handbook of agile software craftsmanship covering naming, functions, comments and refactoring.',
    (SELECT id FROM categories WHERE name = 'Books' LIMIT 1)),

  ('Designing Data-Intensive Applications', 1299.00, 'Covers the ideas behind reliable, scalable and maintainable data systems.',
    (SELECT id FROM categories WHERE name = 'Books' LIMIT 1)),

  ('Non-Stick Frying Pan 26 cm', 899.00, 'Induction-compatible pan with a scratch-resistant coating and a heat-resistant handle.',
    (SELECT id FROM categories WHERE name = 'Home & Kitchen' LIMIT 1)),

  ('Stainless Steel Water Bottle 1 L', 549.00, 'Double-wall insulated bottle that keeps drinks cold for 24 hours or hot for 12.',
    (SELECT id FROM categories WHERE name = 'Home & Kitchen' LIMIT 1)),

  ('Yoga Mat 6 mm', 699.00, 'Anti-slip textured surface with a carry strap, suitable for yoga and floor exercises.',
    (SELECT id FROM categories WHERE name = 'Sports & Fitness' LIMIT 1)),

  ('Adjustable Dumbbell Set 20 kg', 3499.00, 'Pair of adjustable dumbbells with a quick-lock mechanism and rubber-coated plates.',
    (SELECT id FROM categories WHERE name = 'Sports & Fitness' LIMIT 1)),

  ('Cotton Crew-Neck T-Shirt', 399.00, 'Regular-fit 100% cotton tee, pre-shrunk and machine washable.',
    (SELECT id FROM categories WHERE name = 'Clothing' LIMIT 1)),

  ('Slim-Fit Denim Jeans', 1599.00, 'Mid-rise stretch denim with a five-pocket design.',
    (SELECT id FROM categories WHERE name = 'Clothing' LIMIT 1));