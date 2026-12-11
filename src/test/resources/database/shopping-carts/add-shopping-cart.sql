INSERT IGNORE INTO books (id, title, author, isbn, price, is_deleted)
VALUES (1, 'Clean Code', 'Robert Martin', '978-0132350884', 50.00, false);

-- 2. Створюємо кошик для користувача з id = 1
INSERT IGNORE INTO shopping_carts (id, user_id, is_deleted)
VALUES (1, 1, false);

-- 3. Додаємо позицію (товар) у кошик
INSERT IGNORE INTO cart_items (id, shopping_cart_id, book_id, quantity)
VALUES (1, 1, 1, 2);


