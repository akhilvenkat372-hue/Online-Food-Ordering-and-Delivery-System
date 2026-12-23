-- Run this AFTER the services have started (they create their own databases via ddl-auto).
-- This seeds categories and products so the frontend has data to show.

-- ── product-service DB ─────────────────────────────────
USE product_db;

INSERT IGNORE INTO categories (id, name, description, image_url, created_at) VALUES
  (1, 'Mains',        'Main course dishes',       NULL, NOW()),
  (2, 'Beverages',    'Soft drinks, teas, coffees', NULL, NOW()),
  (3, 'Sides',        'Fries, salads, dips',      NULL, NOW()),
  (4, 'Desserts',     'Sweets, ice creams, cakes', NULL, NOW()),
  (5, 'Breakfast',    'Pancakes, omelettes, toast', NULL, NOW());

INSERT IGNORE INTO products (id, name, description, price, image_url, rating, category_id, created_at, updated_at) VALUES
  (1,  'Classic Cheeseburger',   'Beef patty, cheddar lettuce tomato',          199.00, NULL, 4.6, 1, NOW(), NOW()),
  (2,  'Chicken Wrap',           'Grilled chicken, mint chutney, pita',         149.00, NULL, 4.3, 1, NOW(), NOW()),
  (3,  'Paneer Tikka Masala',   'Cottage cheese in tomato-cashew gravy',       249.00, NULL, 4.8, 1, NOW(), NOW()),
  (4,  'Margherita Pizza',       'Mozzarella, basil, tomato sauce',            299.00, NULL, 4.5, 1, NOW(), NOW()),
  (5,  'Cold Coffee',            'Chilled coffee with ice cream',              99.00,  NULL, 4.7, 2, NOW(), NOW()),
  (6,  'Mint Lemonade',          'Fresh mint, lime, sparkling water',          79.00,  NULL, 4.4, 2, NOW(), NOW()),
  (7,  'Classic Fries',          'Crispy golden fries with ketchup',            89.00,  NULL, 4.2, 3, NOW(), NOW()),
  (8,  'Caesar Salad',           'Romaine, croutons, parmesan, dressing',      159.00, NULL, 4.1, 3, NOW(), NOW()),
  (9,  'Chocolate Brownie',      'Warm brownie with vanilla ice cream',        129.00, NULL, 4.9, 4, NOW(), NOW()),
  (10, 'Masala Chai',            'Spiced tea with fresh milk',                 49.00,  NULL, 4.5, 5, NOW(), NOW());

-- ── inventory-service DB ────────────────────────────────
USE inventory_db;

INSERT IGNORE INTO stock_items (id, product_id, product_name, quantity, reserved_quantity) VALUES
  (1,  1, 'Classic Cheeseburger',  50, 0),
  (2,  2, 'Chicken Wrap',          40, 0),
  (3,  3, 'Paneer Tikka Masala',   30, 0),
  (4,  4, 'Margherita Pizza',      25, 0),
  (5,  5, 'Cold Coffee',           60, 0),
  (6,  6, 'Mint Lemonade',         60, 0),
  (7,  7, 'Classic Fries',         80, 0),
  (8,  8, 'Caesar Salad',          35, 0),
  (9,  9, 'Chocolate Brownie',     40, 0),
  (10, 10, 'Masala Chai',          50, 0);
