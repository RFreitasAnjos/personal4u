-- Add tenant_id column to users table for multi-tenancy support
ALTER TABLE users
ADD COLUMN tenant_id UUID NOT NULL;

-- Create index for tenant-based queries
CREATE INDEX idx_users_tenant_id ON users(tenant_id);

-- Create unique constraint: each tenant can have only one user per email
CREATE UNIQUE INDEX idx_users_tenant_email ON users(tenant_id, email);
