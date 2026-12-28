INSERT INTO users (username, email, password, created_at, role)
VALUES ('test1', 'test1@example.com', '$2a$10$WmUfGrt5wTV8Q8J6lA31g.82tAI64w/3GUc6JN2DJGzHbZuQHMzCW', CURRENT_TIMESTAMP,
        'ADMIN'),
       ('test2', 'test2@example.com', '$2a$10$WmUfGrt5wTV8Q8J6lA31g.82tAI64w/3GUc6JN2DJGzHbZuQHMzCW', CURRENT_TIMESTAMP,
        'USER'),
       ('test3', 'test3@example.com', '$2a$10$WmUfGrt5wTV8Q8J6lA31g.82tAI64w/3GUc6JN2DJGzHbZuQHMzCW', CURRENT_TIMESTAMP,
        'USER')
    ON CONFLICT DO NOTHING;
