-- FolkBridge — initial schema (MySQL 8)
-- All tables, indexes and foreign keys for the MVP.

CREATE TABLE users (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('PERFORMER','ORGANIZER','ADMIN'))
) ENGINE=InnoDB;

CREATE TABLE art_forms (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(1000),
    PRIMARY KEY (id),
    CONSTRAINT uk_art_forms_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE performers (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    display_name VARCHAR(200) NOT NULL,
    type VARCHAR(30) NOT NULL,
    group_size INT NOT NULL,
    experience_years INT NOT NULL,
    district VARCHAR(100) NOT NULL,
    latitude DECIMAL(9,6) NOT NULL,
    longitude DECIMAL(9,6) NOT NULL,
    bio VARCHAR(2000),
    phone VARCHAR(50),
    profile_image_url VARCHAR(500),
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_performers_user_id UNIQUE (user_id),
    CONSTRAINT fk_performer_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_performer_type CHECK (type IN ('INDIVIDUAL','GROUP')),
    CONSTRAINT chk_performer_group_size CHECK (group_size >= 1),
    CONSTRAINT chk_performer_experience CHECK (experience_years >= 0),
    CONSTRAINT chk_performer_latitude CHECK (latitude >= -90 AND latitude <= 90),
    CONSTRAINT chk_performer_longitude CHECK (longitude >= -180 AND longitude <= 180)
) ENGINE=InnoDB;

CREATE TABLE performer_art_forms (
    performer_id BIGINT UNSIGNED NOT NULL,
    art_form_id BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (performer_id, art_form_id),
    CONSTRAINT fk_paf_performer FOREIGN KEY (performer_id) REFERENCES performers(id) ON DELETE CASCADE,
    CONSTRAINT fk_paf_art_form FOREIGN KEY (art_form_id) REFERENCES art_forms(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE organizers (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    organization_name VARCHAR(200) NOT NULL,
    district VARCHAR(100) NOT NULL,
    phone VARCHAR(50),
    PRIMARY KEY (id),
    CONSTRAINT uk_organizers_user_id UNIQUE (user_id),
    CONSTRAINT fk_organizer_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE festivals (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    organizer_id BIGINT UNSIGNED NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    district VARCHAR(100) NOT NULL,
    latitude DECIMAL(9,6) NOT NULL,
    longitude DECIMAL(9,6) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_festival_organizer FOREIGN KEY (organizer_id) REFERENCES organizers(id),
    CONSTRAINT chk_festival_latitude CHECK (latitude >= -90 AND latitude <= 90),
    CONSTRAINT chk_festival_longitude CHECK (longitude >= -180 AND longitude <= 180)
) ENGINE=InnoDB;

CREATE TABLE festival_art_forms (
    festival_id BIGINT UNSIGNED NOT NULL,
    art_form_id BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (festival_id, art_form_id),
    CONSTRAINT fk_faf_festival FOREIGN KEY (festival_id) REFERENCES festivals(id) ON DELETE CASCADE,
    CONSTRAINT fk_faf_art_form FOREIGN KEY (art_form_id) REFERENCES art_forms(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_paf_art_form ON performer_art_forms(art_form_id);
CREATE INDEX idx_performers_location ON performers(latitude, longitude);
CREATE INDEX idx_festivals_start_date ON festivals(start_date);
