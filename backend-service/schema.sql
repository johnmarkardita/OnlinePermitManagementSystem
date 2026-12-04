-- Valencia City Online Permit Management System
-- Supabase PostgreSQL Database DDL Schema

-- 1. Citizens Table
CREATE TABLE IF NOT EXISTS public.citizens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    citizen_id VARCHAR(50) UNIQUE NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    date_of_birth VARCHAR(50) DEFAULT 'Jan 02, 2000',
    civil_status VARCHAR(20) DEFAULT 'Single',
    role VARCHAR(50) DEFAULT 'Registered Citizen & Business Owner',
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
    status VARCHAR(30) DEFAULT 'Pending',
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

-- Seed Default Inspectors
INSERT INTO public.inspectors (inspector_code, full_name, designation_role, inspection_fee, office_department, is_verified)
VALUES
('INS-2025-001', 'Engr. Henry Curtis', 'Building Inspector', '₱450 / inspection', 'City Building Official (CBO)', TRUE),
('INS-2025-002', 'Engr. Michael Harvey', 'Electrical Inspector', '₱550 / inspection', 'City Building Official (CBO)', FALSE),
('INS-2025-003', 'Arch. Craig Arnold', 'Zoning Administrator', '₱400 / inspection', 'Zoning & Locational Division', TRUE),
('INS-2025-004', 'Engr. Ortiz Wheeler', 'Sanitary Inspector', '₱600 / inspection', 'City Health Office', TRUE),
('INS-2025-005', 'Engr. Curtis Michael', 'Fire Safety Officer', '₱450 / inspection', 'Bureau of Fire Protection', FALSE)
ON CONFLICT (inspector_code) DO NOTHING;
