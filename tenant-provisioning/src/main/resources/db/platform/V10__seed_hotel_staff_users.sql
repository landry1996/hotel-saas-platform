-- V10: Seed hotel staff users for local development
-- Adds a hotel manager user for the royal-palm tenant.
-- Password: Admin@2026  (BCrypt strength 10)

INSERT INTO platform.platform_user (
    id, first_name, last_name, email, phone_number,
    password_hash, identity_document_type, identity_document_number,
    nationality_code, professional_activity,
    email_verified_at, mfa_enabled, status, created_at, updated_at
)
VALUES (
    '00000000-0000-0000-0000-000000000020',
    'Hotel', 'Manager',
    'manager@royal-palm.local', '+23000000001',
    '$2a$10$qdzQazf/BY0syemuMSNo9ObBtfZl6uj03ga9XIzhte0.Nz3FoXLaO',
    'PASSPORT', 'MGR-0001', 'MU',
    'Hotel Management',
    NOW(), false, 'ACTIVE',
    NOW(), NOW()
)
ON CONFLICT (email) DO NOTHING;

-- Membership: hotel manager belongs to royal-palm with HOTEL_MANAGER role
INSERT INTO platform.tenant_membership (id, tenant_id, platform_user_id, role_code, is_owner, is_default, status, created_at, updated_at)
VALUES (
    '00000000-0000-0000-0001-000000000003',
    '00000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000020',
    'HOTEL_MANAGER', false, true, 'ACTIVE', NOW(), NOW()
)
ON CONFLICT (tenant_id, platform_user_id) DO NOTHING;
