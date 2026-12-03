-- liquibase formatted sql

-- changeset Patai Zoltan:create-users-table
-- Creates Users table keyed by Keycloak UUID
-- rollback DROP TABLE users
CREATE TABLE users
(
    user_id     CHAR(36) PRIMARY KEY,
    daily_limit DECIMAL(38, 2),
    created_at  DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

-- changeset Patai Zoltan:create-food_type-table
-- Creates Food Type table
-- rollback DROP TABLE food_type
CREATE TABLE food_type
(
    food_type_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    multiplier   INT          NOT NULL,
    is_deleted   BOOLEAN      NOT NULL,
    user_id      CHAR(36),
    created_at   DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_food_type_user FOREIGN KEY (user_id) REFERENCES users (user_id)
);

-- changeset Patai Zoltan:create-food-table
-- Creates Food table
-- rollback DROP TABLE food
CREATE TABLE food
(
    food_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(255)   NOT NULL,
    protein       DECIMAL(10, 2) NOT NULL,
    calories      DECIMAL(10, 2) NOT NULL,
    user_id       CHAR(36),
    food_type_id  BIGINT         NULL,
    phenylalanine DECIMAL(10, 2),
    is_deleted    BOOLEAN        NOT NULL,
    is_private    BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at    DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    FOREIGN KEY (user_id) REFERENCES users (user_id),
    FOREIGN KEY (food_type_id) REFERENCES food_type (food_type_id)
);

-- changeset Patai Zoltan:create-food_consumption-table
-- Creates Food Consumption table
-- rollback DROP TABLE food_consumption
CREATE TABLE food_consumption
(
    food_consumption_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount               DECIMAL(10, 2),
    phenylalanine_amount DECIMAL(12, 4),
    consumed_at          DATETIME(6),
    food_id              BIGINT,
    user_id              CHAR(36),
    created_at           DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at           DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    FOREIGN KEY (food_id) REFERENCES food (food_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id)
);

-- changeset Patai Zoltan:add-idx-food-consumption-user-consumed-at
-- Adds composite index on (user_id, consumed_at) to optimize date-range queries
-- rollback DROP INDEX idx_food_consumption_user_consumed_at ON food_consumption;
CREATE INDEX idx_food_consumption_user_consumed_at ON food_consumption (user_id, consumed_at);

-- changeset Patai Zoltan:add-macros-and-ingredient-flags-to-food
-- Adds additional macronutrient columns and aspartame/gelatin indicator flags to food table
-- rollback ALTER TABLE food DROP COLUMN fat, DROP COLUMN saturated_fat, DROP COLUMN carbohydrates, DROP COLUMN sugars, DROP COLUMN fiber, DROP COLUMN salt, DROP COLUMN sodium, DROP COLUMN contains_aspartame, DROP COLUMN contains_gelatin;
ALTER TABLE food
    ADD COLUMN fat                DECIMAL(10, 2) NULL,
    ADD COLUMN saturated_fat      DECIMAL(10, 2) NULL,
    ADD COLUMN carbohydrates      DECIMAL(10, 2) NULL,
    ADD COLUMN sugars             DECIMAL(10, 2) NULL,
    ADD COLUMN fiber              DECIMAL(10, 2) NULL,
    ADD COLUMN salt               DECIMAL(10, 2) NULL,
    ADD COLUMN sodium             DECIMAL(10, 2) NULL,
    ADD COLUMN contains_aspartame BOOLEAN        NOT NULL DEFAULT FALSE,
    ADD COLUMN contains_gelatin   BOOLEAN        NOT NULL DEFAULT FALSE;
