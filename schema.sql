CREATE DATABASE IF NOT EXISTS traffic_db;
USE traffic_db;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(64) NOT NULL,           -- SHA-256 hash
  role ENUM('ADMIN','OFFICER') NOT NULL
);

CREATE TABLE vehicles (
  id INT AUTO_INCREMENT PRIMARY KEY,
  plate_no VARCHAR(20) UNIQUE NOT NULL,
  owner_name VARCHAR(80) NOT NULL,
  vehicle_type VARCHAR(20) NOT NULL,
  phone VARCHAR(15)
);

CREATE TABLE violations (
  id INT AUTO_INCREMENT PRIMARY KEY,
  vehicle_id INT NOT NULL,
  violation_type VARCHAR(50) NOT NULL,
  location VARCHAR(100),
  fine_amount DECIMAL(10,2) NOT NULL,
  status ENUM('PENDING','PAID') DEFAULT 'PENDING',
  violation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);

CREATE TABLE junctions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(60) NOT NULL,
  green_sec INT DEFAULT 20,
  yellow_sec INT DEFAULT 3,
  red_sec INT DEFAULT 20
);

CREATE TABLE traffic_log (
  id INT AUTO_INCREMENT PRIMARY KEY,
  junction_id INT NOT NULL,
  vehicle_count INT NOT NULL,
  logged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (junction_id) REFERENCES junctions(id) ON DELETE CASCADE
);

-- Seed data (login: admin/admin123 and officer/officer123)
INSERT INTO users(username,password,role) VALUES
 ('admin',SHA2('admin123',256),'ADMIN'),
 ('officer',SHA2('officer123',256),'OFFICER');

INSERT INTO vehicles(plate_no,owner_name,vehicle_type,phone) VALUES
 ('AP16AB1234','Ravi Kumar','Car','9876543210'),
 ('AP39CD5678','Sita Devi','Bike','9123456780'),
 ('AP07EF9012','Anil Reddy','Truck','9988776655');

INSERT INTO violations(vehicle_id,violation_type,location,fine_amount,status) VALUES
 (1,'Over-speeding','Benz Circle',1000,'PENDING'),
 (2,'No helmet','Mangalagiri Main Road',500,'PAID'),
 (3,'Red-light jumping','Guntur Junction',1500,'PENDING');

INSERT INTO junctions(name,green_sec,yellow_sec,red_sec) VALUES
 ('Benz Circle',20,3,25),('Mangalagiri Junction',15,3,20),('Guntur Junction',25,3,30);

INSERT INTO traffic_log(junction_id,vehicle_count) VALUES
 (1,45),(1,60),(1,72),(1,38),(2,25),(2,30),(2,41),(3,55),(3,80),(3,66);
