DELETE FROM order_items;
DELETE FROM orders WHERE user_id = 1;
DELETE FROM cart_items WHERE shopping_cart_id = 1;
DELETE FROM shopping_carts WHERE user_id = 1;
DELETE FROM books WHERE id = 1;
DELETE FROM users_roles WHERE user_id = 1;
DELETE FROM users WHERE id = 1;