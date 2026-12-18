CREATE DATABASE IF NOT EXISTS pawsmap;
USE pawsmap;

CREATE TABLE IF NOT EXISTS reports (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  category ENUM('Needs Help','Feeding Spot','Up for Adoption') NOT NULL,
  description TEXT NOT NULL,
  latitude DOUBLE NOT NULL,
  longitude DOUBLE NOT NULL,
  user_agent VARCHAR(255),
  device_info VARCHAR(255),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
