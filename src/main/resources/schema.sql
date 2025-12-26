-- Schema EXPAND AND DROP TABLES AS NECESSARY

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    location VARCHAR(200) NOT NULL,
    day CHAR(3) NOT NULL,
    course_fee DECIMAL(6,2) NOT NULL,
    enrolled_seats INT NOT NULL,
    total_seats INT NOT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_courses_title_day (title, day),
    INDEX idx_courses_enabled (is_enabled)
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(200) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(200) NOT NULL UNIQUE,
    password_hash VARCHAR(256) NOT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    course_id BIGINT NOT NULL,
    seats INT NOT NULL,
    hours_per_session INT NOT NULL,
    total_value DECIMAL(10,2) NOT NULL,
    status ENUM('CART', 'CONFIRMED') NOT NULL DEFAULT 'CART',
    confirmation_code VARCHAR(6),
    confirmed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_enrollments_user_status (user_id, status),
    INDEX idx_enrollments_course (course_id)
);
