-- ========================
-- Create users
-- ========================
CREATE ROLE master_user LOGIN PASSWORD 'master_password';
CREATE ROLE audit_user  LOGIN PASSWORD 'audit_password';

-- ========================
-- Create databases
-- ========================
CREATE DATABASE masterdb OWNER master_user;
CREATE DATABASE auditdb OWNER audit_user;

-- ========================
-- Lock down access
-- ========================

       -- Revoke public access
REVOKE ALL ON DATABASE masterdb FROM PUBLIC;
REVOKE ALL ON DATABASE auditdb  FROM PUBLIC;

-- Grant only correct access
GRANT CONNECT ON DATABASE masterdb TO master_user;
GRANT CONNECT ON DATABASE auditdb TO audit_user;