CREATE DATABASE IF NOT EXISTS patient
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE patient;

CREATE TABLE IF NOT EXISTS patient (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  prenom VARCHAR(100) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  mot_de_passe VARCHAR(255) NOT NULL,
  date_naissance DATE NOT NULL,
  role ENUM('ADMIN', 'PATIENT') NOT NULL DEFAULT 'PATIENT'
);

-- MDP = TonMotDePasse
INSERT INTO patient (nom, prenom, email, mot_de_passe, date_naissance, role)
VALUES ('Admin', 'Principal', 'admin@example.com', 'pbkdf2$120000$4OJ/2BExm8inYWFKH2btdQ$JIoo/ZrZTZe9VfIhB2Ag6D16HbO0vMh8zLb1Vx2BF7g', '1990-01-01', 'ADMIN');

-- /usr/apache/cdn/patients