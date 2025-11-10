DROP TABLE IF EXISTS recipes;
CREATE TABLE recipes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    continent VARCHAR(100),
    country_state VARCHAR(100),
    cuisine VARCHAR(100),
    title VARCHAR(255) NOT NULL,
    url VARCHAR(255),
    rating FLOAT,
    prep_time INTEGER,
    cook_time INTEGER,
    total_time INTEGER,
    description TEXT,
    ingredients VARCHAR(MAX) CHECK (ingredients IS JSON),
    instructions VARCHAR(MAX) CHECK (instructions IS JSON),
    nutrients VARCHAR(MAX) CHECK (nutrients IS JSON),
    serves VARCHAR(50)
);