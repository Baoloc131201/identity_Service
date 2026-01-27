-- Initial database schema for Identity Service
-- V1__Initial_schema.sql

-- Permission table
CREATE TABLE permission (
    name NVARCHAR(255) NOT NULL PRIMARY KEY,
    description NVARCHAR(255),
    localDate DATE
);

-- Role table
CREATE TABLE role (
    name NVARCHAR(255) NOT NULL PRIMARY KEY,
    description NVARCHAR(255)
);

-- Users table
CREATE TABLE users (
    id NVARCHAR(36) NOT NULL PRIMARY KEY,
    userName NVARCHAR(255),
    password NVARCHAR(255),
    firstName NVARCHAR(255),
    lastName NVARCHAR(255),
    email NVARCHAR(255),
    dob DATE,
    status NVARCHAR(50),
    failedLoginAttempts INT DEFAULT 0,
    lockUntil DATETIME2
);

-- Invalidated Token table
CREATE TABLE invalidatedToken (
    id NVARCHAR(255) NOT NULL PRIMARY KEY,
    expiredTime DATETIME2
);

-- Password Reset Token table
CREATE TABLE passwordResetToken (
    id NVARCHAR(36) NOT NULL PRIMARY KEY,
    token NVARCHAR(1024) NOT NULL UNIQUE,
    user_id NVARCHAR(36),
    expiryDate DATETIME2,
    usedAt DATETIME2,
    CONSTRAINT FK_passwordResetToken_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Users-Role join table (Many-to-Many)
CREATE TABLE users_role (
    user_id NVARCHAR(36) NOT NULL,
    role_name NVARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, role_name),
    CONSTRAINT FK_users_role_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT FK_users_role_role FOREIGN KEY (role_name) REFERENCES role(name)
);

-- Role-Permissions join table (Many-to-Many)
CREATE TABLE role_permissions (
    role_name NVARCHAR(255) NOT NULL,
    permissions_name NVARCHAR(255) NOT NULL,
    PRIMARY KEY (role_name, permissions_name),
    CONSTRAINT FK_role_permissions_role FOREIGN KEY (role_name) REFERENCES role(name),
    CONSTRAINT FK_role_permissions_permission FOREIGN KEY (permissions_name) REFERENCES permission(name)
);

-- Create indexes for better query performance
CREATE INDEX IX_users_userName ON users(userName);
CREATE INDEX IX_users_email ON users(email);
CREATE INDEX IX_passwordResetToken_token ON passwordResetToken(token);
CREATE INDEX IX_passwordResetToken_user ON passwordResetToken(user_id);
