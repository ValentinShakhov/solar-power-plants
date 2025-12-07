CREATE TABLE IF NOT EXISTS power_plant
(
    name VARCHAR(150) PRIMARY KEY NOT NULL,
    age_in_days SMALLINT NOT NULL CHECK (age_in_days >= 0),
    created_on DATE DEFAULT CURRENT_DATE NOT NULL
);
