-- Initial data migration for Pet Clinic application
-- This script inserts reference data for vets, specialties, pet types, owners, pets, and visits
-- Uses MERGE statement for idempotency (H2 compatible)

-- Insert vets data
MERGE INTO vets (id, first_name, last_name) KEY(id) VALUES (1, 'James', 'Carter');
MERGE INTO vets (id, first_name, last_name) KEY(id) VALUES (2, 'Helen', 'Leary');
MERGE INTO vets (id, first_name, last_name) KEY(id) VALUES (3, 'Linda', 'Douglas');
MERGE INTO vets (id, first_name, last_name) KEY(id) VALUES (4, 'Rafael', 'Ortega');
MERGE INTO vets (id, first_name, last_name) KEY(id) VALUES (5, 'Henry', 'Stevens');
MERGE INTO vets (id, first_name, last_name) KEY(id) VALUES (6, 'Sharon', 'Jenkins');

-- Insert specialties data
MERGE INTO specialties (id, name) KEY(id) VALUES (1, 'radiology');
MERGE INTO specialties (id, name) KEY(id) VALUES (2, 'surgery');
MERGE INTO specialties (id, name) KEY(id) VALUES (3, 'dentistry');

-- Insert vet-specialty relationships
MERGE INTO vet_specialties (vet_id, specialty_id) KEY(vet_id, specialty_id) VALUES (2, 1);
MERGE INTO vet_specialties (vet_id, specialty_id) KEY(vet_id, specialty_id) VALUES (3, 2);
MERGE INTO vet_specialties (vet_id, specialty_id) KEY(vet_id, specialty_id) VALUES (3, 3);
MERGE INTO vet_specialties (vet_id, specialty_id) KEY(vet_id, specialty_id) VALUES (4, 2);
MERGE INTO vet_specialties (vet_id, specialty_id) KEY(vet_id, specialty_id) VALUES (5, 1);

-- Insert pet types data
MERGE INTO types (id, name) KEY(id) VALUES (1, 'cat');
MERGE INTO types (id, name) KEY(id) VALUES (2, 'dog');
MERGE INTO types (id, name) KEY(id) VALUES (3, 'lizard');
MERGE INTO types (id, name) KEY(id) VALUES (4, 'snake');
MERGE INTO types (id, name) KEY(id) VALUES (5, 'bird');
MERGE INTO types (id, name) KEY(id) VALUES (6, 'hamster');

-- Insert owners data
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (1, 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (2, 'Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (3, 'Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (4, 'Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (5, 'Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (6, 'Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (7, 'Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (8, 'Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (9, 'David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435');
MERGE INTO owners (id, first_name, last_name, address, city, telephone) KEY(id) VALUES (10, 'Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487');

-- Insert pets data
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (1, 'Leo', '2010-09-07', 1, 1);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (2, 'Basil', '2012-08-06', 6, 2);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (3, 'Rosy', '2011-04-17', 2, 3);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (4, 'Jewel', '2010-03-07', 2, 3);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (5, 'Iggy', '2010-11-30', 3, 4);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (6, 'George', '2010-01-20', 4, 5);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (7, 'Samantha', '2012-09-04', 1, 6);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (8, 'Max', '2012-09-04', 1, 6);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (9, 'Lucky', '2011-08-06', 5, 7);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (10, 'Mulligan', '2007-02-24', 2, 8);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (11, 'Freddy', '2010-03-09', 5, 9);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (12, 'Lucky', '2010-06-24', 2, 10);
MERGE INTO pets (id, name, birth_date, type_id, owner_id) KEY(id) VALUES (13, 'Sly', '2012-06-08', 1, 10);

-- Insert visits data
MERGE INTO visits (id, pet_id, visit_date, description) KEY(id) VALUES (1, 7, '2013-01-01', 'rabies shot');
MERGE INTO visits (id, pet_id, visit_date, description) KEY(id) VALUES (2, 8, '2013-01-02', 'rabies shot');
MERGE INTO visits (id, pet_id, visit_date, description) KEY(id) VALUES (3, 8, '2013-01-03', 'neutered');
MERGE INTO visits (id, pet_id, visit_date, description) KEY(id) VALUES (4, 7, '2013-01-04', 'spayed');