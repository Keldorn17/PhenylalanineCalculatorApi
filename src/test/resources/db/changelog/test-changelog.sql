-- liquibase formatted sql

-- Test User
-- changeset Patai Zoltán:load-test-user
-- Loads test user
INSERT INTO users (user_id, daily_limit)
VALUES ('11111111-1111-1111-1111-111111111111', 400);
INSERT INTO users (user_id, daily_limit)
VALUES ('22222222-2222-2222-2222-222222222222', null);

-- Test Food Type
-- changeset Patai Zoltán:load-test-food-type
-- Loads food type
INSERT INTO food_type (name, multiplier, is_deleted, user_id)
VALUES ('testFoodType', 10, false, '11111111-1111-1111-1111-111111111111');
INSERT INTO food_type (name, multiplier, is_deleted, user_id)
VALUES ('testFoodType', 10, false, '22222222-2222-2222-2222-222222222222');
INSERT INTO food_type (name, multiplier, is_deleted, user_id)
VALUES ('testFoodType', 10, true, '11111111-1111-1111-1111-111111111111');

-- Test Food
-- changeset Patai Zoltán:load-test-food
-- Loads food
INSERT INTO food (name, protein, calories, user_id, food_type_id, phenylalanine, is_deleted, is_private)
VALUES ('testFood', 10, 10, '11111111-1111-1111-1111-111111111111', 1, 10, false, false);
INSERT INTO food (name, protein, calories, fat, saturated_fat, carbohydrates, sugars, fiber, salt, sodium, user_id, food_type_id, phenylalanine, is_deleted, is_private, contains_aspartame, contains_gelatin)
VALUES ('apple', .26, 52, 0.17, 0.03, 13.81, 10.39, 2.40, 0.00, 1.00, '11111111-1111-1111-1111-111111111111', 1, 2.60, false, false, true, false);
INSERT INTO food (name, protein, calories, user_id, food_type_id, phenylalanine, is_deleted, is_private)
VALUES ('apple2', .26, 52, '11111111-1111-1111-1111-111111111111', 1, 2.60, true, false);
INSERT INTO food (name, protein, calories, fat, saturated_fat, carbohydrates, sugars, fiber, salt, sodium, user_id, food_type_id, phenylalanine, is_deleted, is_private, contains_aspartame, contains_gelatin)
VALUES ('apple3', .26, 52, 5.00, 1.50, 60.00, 30.00, 4.00, 0.50, 200.00, '22222222-2222-2222-2222-222222222222', 1, 2.60, false, false, false, true);
INSERT INTO food (name, protein, calories, user_id, food_type_id, phenylalanine, is_deleted, is_private)
VALUES ('apple4', .26, 52, '22222222-2222-2222-2222-222222222222', 1, 2.60, false, true);

-- Test Food Consumption
-- changeset Patai Zoltán:load-test-food-consumption
-- Loads food consumption
INSERT INTO food_consumption (amount, phenylalanine_amount, consumed_at, food_id, user_id)
VALUES (10, 10, '2026-01-01T00:00', 1, '11111111-1111-1111-1111-111111111111');
INSERT INTO food_consumption (amount, phenylalanine_amount, consumed_at, food_id, user_id)
VALUES (150, 3.9000, '2026-02-15T10:00:00', 2, '11111111-1111-1111-1111-111111111111');
INSERT INTO food_consumption (amount, phenylalanine_amount, consumed_at, food_id, user_id)
VALUES (50, 1.3000, '2026-02-15T14:00:00', 4, '11111111-1111-1111-1111-111111111111');
INSERT INTO food_consumption (amount, phenylalanine_amount, consumed_at, food_id, user_id)
VALUES (100, 10.0000, '2026-02-15T18:00:00', 1, '11111111-1111-1111-1111-111111111111');
INSERT INTO food_consumption (amount, phenylalanine_amount, consumed_at, food_id, user_id)
VALUES (100, 2.6000, '2026-03-10T12:00:00', 3, '11111111-1111-1111-1111-111111111111');
