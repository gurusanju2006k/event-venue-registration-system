-- Optional manual reference: the backend initializes this automatically.
CREATE DATABASE IF NOT EXISTS evrms CHARACTER SET utf8mb4;
USE evrms;
-- Executed automatically at startup. Existing tables and rows are never dropped.
CREATE TABLE IF NOT EXISTS venues (
    venue_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    venue_code VARCHAR(30) NOT NULL UNIQUE,
    venue_name VARCHAR(100) NOT NULL,
    address VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0),
    facilities VARCHAR(2000)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS events (
    event_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    event_code VARCHAR(30) NOT NULL UNIQUE,
    event_name VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    description VARCHAR(2000),
    event_status VARCHAR(20) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS speakers (
    speaker_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    speaker_code VARCHAR(30) NOT NULL UNIQUE,
    organisation VARCHAR(100) NOT NULL,
    expertise VARCHAR(500) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS event_sessions (
    session_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    venue_id BIGINT NOT NULL,
    speaker_id BIGINT NOT NULL,
    session_title VARCHAR(150) NOT NULL,
    start_date_time DATETIME(6) NOT NULL,
    end_date_time DATETIME(6) NOT NULL,
    session_capacity INT NOT NULL CHECK(session_capacity > 0),
    FOREIGN KEY (event_id) REFERENCES events(event_id),
    FOREIGN KEY (venue_id) REFERENCES venues(venue_id),
    FOREIGN KEY (speaker_id) REFERENCES speakers(speaker_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS registrations (
    registration_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    attendee_code VARCHAR(50) NOT NULL,
    registration_date DATE NOT NULL,
    registration_status VARCHAR(20) NOT NULL,
    FOREIGN KEY(event_id) REFERENCES events(event_id)
) ENGINE=InnoDB;
