-- Create tables for the CRM system

-- Roles table
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    name VARCHAR(255) NOT NULL UNIQUE
);

-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    organization_id BIGINT,
    team_id BIGINT,
    INDEX idx_users_org (organization_id),
    INDEX idx_users_team (team_id),
    INDEX idx_users_email (email)
);

-- User Roles join table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Contacts table
CREATE TABLE contacts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    phone VARCHAR(255),
    address TEXT,
    notes TEXT,
    status VARCHAR(255),
    owner_id BIGINT,
    lead_id BIGINT,
    FOREIGN KEY (owner_id) REFERENCES users(id),
    FOREIGN KEY (lead_id) REFERENCES leads(id)
);

-- Leads table
CREATE TABLE leads (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    title VARCHAR(255) NOT NULL,
    source VARCHAR(255),
    amount_estimate DECIMAL(19,2),
    status VARCHAR(255),
    contact_id BIGINT,
    assigned_to_id BIGINT,
    FOREIGN KEY (contact_id) REFERENCES contacts(id),
    FOREIGN KEY (assigned_to_id) REFERENCES users(id)
);

-- Deals table
CREATE TABLE deals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    title VARCHAR(255) NOT NULL,
    amount DECIMAL(19,2),
    stage VARCHAR(255),
    owner_id BIGINT,
    lead_id BIGINT,
    contact_id BIGINT,
    organization_id BIGINT,
    team_id BIGINT,
    visibility VARCHAR(255) DEFAULT 'PRIVATE',
    shared_with TEXT,
    FOREIGN KEY (owner_id) REFERENCES users(id),
    FOREIGN KEY (lead_id) REFERENCES leads(id)
);

-- Tasks table
CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATETIME,
    status VARCHAR(255),
    assigned_to_id BIGINT,
    related_entity_id BIGINT,
    related_entity_type VARCHAR(255),
    owner_id BIGINT,
    organization_id BIGINT,
    team_id BIGINT,
    visibility VARCHAR(255) DEFAULT 'PRIVATE',
    shared_with TEXT,
    FOREIGN KEY (assigned_to_id) REFERENCES users(id)
);

-- Tickets table
CREATE TABLE tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    subject VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(255),
    priority VARCHAR(255),
    customer_id BIGINT,
    assigned_to_id BIGINT,
    queue_id BIGINT,
    due_date DATETIME,
    sla_deadline DATETIME,
    sla_state VARCHAR(255) DEFAULT 'ACTIVE',
    contact_id BIGINT,
    deal_id BIGINT,
    organization_id BIGINT,
    team_id BIGINT,
    visibility VARCHAR(255) DEFAULT 'PRIVATE',
    shared_with TEXT,
    closed_at DATETIME,
    FOREIGN KEY (customer_id) REFERENCES contacts(id),
    FOREIGN KEY (assigned_to_id) REFERENCES users(id),
    FOREIGN KEY (contact_id) REFERENCES contacts(id),
    FOREIGN KEY (deal_id) REFERENCES deals(id)
);

-- Notifications table
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(255),
    status VARCHAR(255),
    created_for_id BIGINT,
    reference_type VARCHAR(255),
    reference_id BIGINT,
    read_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (created_for_id) REFERENCES users(id)
);