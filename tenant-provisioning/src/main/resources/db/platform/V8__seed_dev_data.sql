-- Development seed: two tenants + one platform admin user
-- Password: Admin@2026  (BCrypt strength 10)

-- Tenants
INSERT INTO platform.tenant (id, code, schema_name, legal_name, public_name, status, timezone, locale, currency_code, created_at, updated_at)
VALUES
    ('00000000-0000-0000-0000-000000000001',
     'royal-palm', 'htl_royal_palm',
     'Royal Palm Hotels Ltd', 'Royal Palm',
     'ACTIVE', 'Indian/Mauritius', 'fr-MU', 'MUR',
     NOW(), NOW()),
    ('00000000-0000-0000-0000-000000000002',
     'sunset-mauritius', 'htl_sunset_mauritius',
     'Sunset Mauritius Resort Sàrl', 'Sunset Mauritius',
     'ACTIVE', 'Indian/Mauritius', 'en-MU', 'MUR',
     NOW(), NOW())
ON CONFLICT (code) DO NOTHING;

-- Platform admin user
INSERT INTO platform.platform_user (
    id, first_name, last_name, email, phone_number,
    password_hash, identity_document_type, identity_document_number,
    nationality_code, professional_activity,
    email_verified_at, mfa_enabled, status, created_at, updated_at
)
VALUES (
    '00000000-0000-0000-0000-000000000010',
    'Platform', 'Admin',
    'admin@hotel-platform.local', '+23000000000',
    '$2a$10$qdzQazf/BY0syemuMSNo9ObBtfZl6uj03ga9XIzhte0.Nz3FoXLaO',
    'PASSPORT', 'ADMIN-0001', 'MU',
    'Platform Administration',
    NOW(), false, 'ACTIVE',
    NOW(), NOW()
)
ON CONFLICT (email) DO NOTHING;

-- Memberships: admin belongs to both tenants as PLATFORM_ADMIN
INSERT INTO platform.tenant_membership (id, tenant_id, platform_user_id, role_code, is_owner, is_default, status, created_at, updated_at)
VALUES
    ('00000000-0000-0000-0001-000000000001',
     '00000000-0000-0000-0000-000000000001',
     '00000000-0000-0000-0000-000000000010',
     'PLATFORM_ADMIN', true, true, 'ACTIVE', NOW(), NOW()),
    ('00000000-0000-0000-0001-000000000002',
     '00000000-0000-0000-0000-000000000002',
     '00000000-0000-0000-0000-000000000010',
     'PLATFORM_ADMIN', true, false, 'ACTIVE', NOW(), NOW())
ON CONFLICT (tenant_id, platform_user_id) DO NOTHING;
