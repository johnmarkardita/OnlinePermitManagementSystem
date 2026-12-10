-- Valencia City Online Permit Management System
-- Supabase PostgreSQL Database DDL Schema (Updated with Admin System)

-- 1. Citizens / Users Table (with system_role: citizen, admin, super_admin)
CREATE TABLE IF NOT EXISTS public.citizens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    citizen_id VARCHAR(50) UNIQUE NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    date_of_birth VARCHAR(50) DEFAULT 'Jan 02, 2000',
    civil_status VARCHAR(20) DEFAULT 'Single',
    role VARCHAR(50) DEFAULT 'Registered Citizen & Business Owner',
    system_role VARCHAR(20) DEFAULT 'citizen', -- 'citizen', 'admin', 'super_admin'
    home_address TEXT NOT NULL,
    registered_business_name VARCHAR(200),
    business_location_address TEXT,
    tin_number VARCHAR(30),
    dti_reg_number VARCHAR(50),
    tax_clearance_number VARCHAR(50),
    password_hash TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 2. Permit Applications Table
CREATE TABLE IF NOT EXISTS public.permit_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_no VARCHAR(50) UNIQUE NOT NULL,
    citizen_email VARCHAR(150) NOT NULL REFERENCES public.citizens(email) ON DELETE CASCADE,
    applicant_name VARCHAR(150) NOT NULL,
    business_name VARCHAR(200) NOT NULL,
    permit_type VARCHAR(50) NOT NULL,
    business_address TEXT NOT NULL,
    status VARCHAR(30) DEFAULT 'Pending', -- 'Pending', 'Under Review', 'For Inspection', 'Approved', 'Rejected'
    step_level INT DEFAULT 1,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 3. Inspectors Table
CREATE TABLE IF NOT EXISTS public.inspectors (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    inspector_code VARCHAR(30) UNIQUE NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    designation_role VARCHAR(100) NOT NULL,
    inspection_fee VARCHAR(50) DEFAULT '₱450 / inspection',
    office_department VARCHAR(150) DEFAULT 'City Building Official (CBO)',
    is_verified BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 4. Application Status History Table
CREATE TABLE IF NOT EXISTS public.application_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_no VARCHAR(50) NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by VARCHAR(150) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 5. Audit Logs Table
CREATE TABLE IF NOT EXISTS public.audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    admin_email VARCHAR(150) NOT NULL,
    action TEXT NOT NULL,
    details TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 6. Announcements Table
CREATE TABLE IF NOT EXISTS public.announcements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    author VARCHAR(150) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 7. Inspector Assignments Table
CREATE TABLE IF NOT EXISTS public.inspector_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_no VARCHAR(50) NOT NULL,
    inspector_code VARCHAR(30) NOT NULL,
    status VARCHAR(30) DEFAULT 'Assigned',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Seed Default Super Admin Account (Email: admin@valenciacity.gov.ph, Password: admin123)
-- Password hash generated using bcrypt for 'admin123'
INSERT INTO public.citizens (citizen_id, full_name, email, phone_number, home_address, system_role, password_hash)
VALUES (
    'VC-ADMIN-001',
    'Valencia City Super Administrator',
    'admin@valenciacity.gov.ph',
    '+63 917 000 0000',
    'Valencia City Hall, Sayre Highway, Poblacion, Valencia City',
    'super_admin',
    '$2a$10$123456789012345678901uABCDEF...' -- placeholder hash or valid bcrypt hash
)
ON CONFLICT (email) DO UPDATE SET system_role = 'super_admin';

-- Seed Default Inspectors
INSERT INTO public.inspectors (inspector_code, full_name, designation_role, inspection_fee, office_department, is_verified)
VALUES
('INS-2025-001', 'Engr. Henry Curtis', 'Building Inspector', '₱450 / inspection', 'City Building Official (CBO)', TRUE),
('INS-2025-002', 'Engr. Michael Harvey', 'Electrical Inspector', '₱550 / inspection', 'City Building Official (CBO)', FALSE),
('INS-2025-003', 'Arch. Craig Arnold', 'Zoning Administrator', '₱400 / inspection', 'Zoning & Locational Division', TRUE),
('INS-2025-004', 'Engr. Ortiz Wheeler', 'Sanitary Inspector', '₱600 / inspection', 'City Health Office', TRUE),
('INS-2025-005', 'Engr. Curtis Michael', 'Fire Safety Officer', '₱450 / inspection', 'Bureau of Fire Protection', FALSE)
ON CONFLICT (inspector_code) DO NOTHING;
