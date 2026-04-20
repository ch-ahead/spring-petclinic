-- Base migration that works across all database types
-- This uses standard SQL that is compatible with H2, MySQL, and PostgreSQL

CREATE TABLE IF NOT EXISTS vets (
  id INTEGER NOT NULL PRIMARY KEY,
  first_name VARCHAR(30),
  last_name VARCHAR(30)
);

CREATE INDEX IF NOT EXISTS idx_vets_last_name ON vets (last_name);

CREATE TABLE IF NOT EXISTS specialties (
  id INTEGER NOT NULL PRIMARY KEY,
  name VARCHAR(80)
);

CREATE INDEX IF NOT EXISTS idx_specialties_name ON specialties (name);

CREATE TABLE IF NOT EXISTS vet_specialties (
  vet_id INTEGER NOT NULL,
  specialty_id INTEGER NOT NULL,
  CONSTRAINT fk_vet_specialties_vet FOREIGN KEY (vet_id) REFERENCES vets(id),
  CONSTRAINT fk_vet_specialties_specialty FOREIGN KEY (specialty_id) REFERENCES specialties(id),
  CONSTRAINT uk_vet_specialties UNIQUE (vet_id, specialty_id)
);

CREATE TABLE IF NOT EXISTS types (
  id INTEGER NOT NULL PRIMARY KEY,
  name VARCHAR(80)
);

CREATE INDEX IF NOT EXISTS idx_types_name ON types (name);

CREATE TABLE IF NOT EXISTS owners (
  id INTEGER NOT NULL PRIMARY KEY,
  first_name VARCHAR(30),
  last_name VARCHAR(30),
  address VARCHAR(255),
  city VARCHAR(80),
  telephone VARCHAR(20)
);

CREATE INDEX IF NOT EXISTS idx_owners_last_name ON owners (last_name);

CREATE TABLE IF NOT EXISTS pets (
  id INTEGER NOT NULL PRIMARY KEY,
  name VARCHAR(30),
  birth_date DATE,
  type_id INTEGER NOT NULL,
  owner_id INTEGER,
  CONSTRAINT fk_pets_owner FOREIGN KEY (owner_id) REFERENCES owners(id),
  CONSTRAINT fk_pets_type FOREIGN KEY (type_id) REFERENCES types(id)
);

CREATE INDEX IF NOT EXISTS idx_pets_name ON pets (name);

CREATE TABLE IF NOT EXISTS visits (
  id INTEGER NOT NULL PRIMARY KEY,
  pet_id INTEGER,
  visit_date DATE,
  description VARCHAR(255),
  CONSTRAINT fk_visits_pet FOREIGN KEY (pet_id) REFERENCES pets(id)
);