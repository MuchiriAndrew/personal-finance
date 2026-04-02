CREATE TABLE recurring_bills (
    id CHAR(36) NOT NULL PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    name VARCHAR(150) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    frequency VARCHAR(20) NOT NULL,
    next_due_date DATE NOT NULL,
    last_paid_date DATE NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    theme_color VARCHAR(30) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_recurring_bills_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_recurring_bills_user_id ON recurring_bills(user_id);
CREATE INDEX idx_recurring_bills_next_due_date ON recurring_bills(next_due_date);
CREATE INDEX idx_recurring_bills_active ON recurring_bills(active);

