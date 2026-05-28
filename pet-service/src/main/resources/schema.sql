-- Pet Service Database Schema

-- Pet types table
CREATE TABLE IF NOT EXISTS types (
  id INTEGER AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL
);

-- Pets table with foreign key reference to owner
CREATE TABLE IF NOT EXISTS pets (
  id INTEGER AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(30) NOT NULL,
  birth_date DATE,
  type_id INTEGER NOT NULL,
  owner_id INTEGER NOT NULL,
  FOREIGN KEY (type_id) REFERENCES types(id)
);

-- Visits table with foreign key references to pet and vet
CREATE TABLE IF NOT EXISTS visits (
  id INTEGER AUTO_INCREMENT PRIMARY KEY,
  pet_id INTEGER NOT NULL,
  visit_date DATE,
  description VARCHAR(255),
  vet_id INTEGER,
  FOREIGN KEY (pet_id) REFERENCES pets(id)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_pets_owner_id ON pets(owner_id);
CREATE INDEX IF NOT EXISTS idx_visits_pet_id ON visits(pet_id);
CREATE INDEX IF NOT EXISTS idx_visits_vet_id ON visits(vet_id);