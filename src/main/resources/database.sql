-- Create the users table in PostgreSQL
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

-- Insert sample data (optional)
INSERT INTO users (name, email, password) VALUES 
('João Silva', 'joao@email.com', '123456'),
('Maria Santos', 'maria@email.com', '654321')
ON CONFLICT (email) DO NOTHING;
