-- =================================================================
-- Migration V7: Insert default system data
-- Description: Creates initial tenants, permissions, roles, and users
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Insert demo tenant
INSERT INTO public.tenants (id, name, subdomain, schema_name, description, contact_email, plan_type, max_users, is_active)
VALUES (
    'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid,
    'Demo Academic Institution',
    'demo',
    'tenant_demo',
    'Demo tenant for testing and development purposes',
    'admin@demo.nexuscore.local',
    'GOLD',
    NULL, -- Unlimited users for demo
    TRUE
) ON CONFLICT (subdomain) DO NOTHING;

-- =================================================================
-- INSERT SYSTEM PERMISSIONS
-- =================================================================

-- Authentication Module Permissions
INSERT INTO public.permissions (id, name, description, resource, action, module, is_system_permission, is_active) VALUES
('11111111-1111-1111-1111-111111111111'::uuid, 'Manage Authentication', 'Full access to authentication system', 'authentication', 'MANAGE', 'AUTH', TRUE, TRUE),
('11111111-1111-1111-1111-111111111112'::uuid, 'View Users', 'View user information', 'users', 'READ', 'AUTH', TRUE, TRUE),
('11111111-1111-1111-1111-111111111113'::uuid, 'Create Users', 'Create new user accounts', 'users', 'CREATE', 'AUTH', TRUE, TRUE),
('11111111-1111-1111-1111-111111111114'::uuid, 'Update Users', 'Update user information', 'users', 'UPDATE', 'AUTH', TRUE, TRUE),
('11111111-1111-1111-1111-111111111115'::uuid, 'Delete Users', 'Delete user accounts', 'users', 'DELETE', 'AUTH', TRUE, TRUE),
('11111111-1111-1111-1111-111111111116'::uuid, 'Manage Roles', 'Manage user roles and permissions', 'roles', 'MANAGE', 'AUTH', TRUE, TRUE),
('11111111-1111-1111-1111-111111111117'::uuid, 'Reset Passwords', 'Reset user passwords', 'passwords', 'RESET', 'AUTH', TRUE, TRUE),
('11111111-1111-1111-1111-111111111118'::uuid, 'Unlock Accounts', 'Unlock locked user accounts', 'accounts', 'UNLOCK', 'AUTH', TRUE, TRUE);

-- Academic Module Permissions
INSERT INTO public.permissions (id, name, description, resource, action, module, is_system_permission, is_active) VALUES
('22222222-2222-2222-2222-222222222221'::uuid, 'Manage Academic System', 'Full access to academic management', 'academic', 'MANAGE', 'ACADEMIC', TRUE, TRUE),
('22222222-2222-2222-2222-222222222222'::uuid, 'View Students', 'View student information', 'students', 'READ', 'ACADEMIC', TRUE, TRUE),
('22222222-2222-2222-2222-222222222223'::uuid, 'Manage Students', 'Create and update student records', 'students', 'MANAGE', 'ACADEMIC', TRUE, TRUE),
('22222222-2222-2222-2222-222222222224'::uuid, 'View Grades', 'View student grades', 'grades', 'READ', 'ACADEMIC', TRUE, TRUE),
('22222222-2222-2222-2222-222222222225'::uuid, 'Manage Grades', 'Create and update grades', 'grades', 'MANAGE', 'ACADEMIC', TRUE, TRUE),
('22222222-2222-2222-2222-222222222226'::uuid, 'View Classes', 'View class information', 'classes', 'READ', 'ACADEMIC', TRUE, TRUE),
('22222222-2222-2222-2222-222222222227'::uuid, 'Manage Classes', 'Create and manage classes', 'classes', 'MANAGE', 'ACADEMIC', TRUE, TRUE),
('22222222-2222-2222-2222-222222222228'::uuid, 'View Own Child', 'View own child information (parents)', 'own_child', 'READ', 'ACADEMIC', TRUE, TRUE);

-- Admissions Module Permissions
INSERT INTO public.permissions (id, name, description, resource, action, module, is_system_permission, is_active) VALUES
('33333333-3333-3333-3333-333333333331'::uuid, 'Manage Admissions', 'Full access to admissions system', 'admissions', 'MANAGE', 'ADMISSIONS', TRUE, TRUE),
('33333333-3333-3333-3333-333333333332'::uuid, 'View Applications', 'View admission applications', 'applications', 'READ', 'ADMISSIONS', TRUE, TRUE),
('33333333-3333-3333-3333-333333333333'::uuid, 'Process Applications', 'Process and review applications', 'applications', 'PROCESS', 'ADMISSIONS', TRUE, TRUE),
('33333333-3333-3333-3333-333333333334'::uuid, 'Approve Applications', 'Approve or reject applications', 'applications', 'APPROVE', 'ADMISSIONS', TRUE, TRUE);

-- System Administration Permissions
INSERT INTO public.permissions (id, name, description, resource, action, module, is_system_permission, is_active) VALUES
('44444444-4444-4444-4444-444444444441'::uuid, 'System Administration', 'Full system administration access', 'system', 'ADMIN', 'SYSTEM', TRUE, TRUE),
('44444444-4444-4444-4444-444444444442'::uuid, 'View Reports', 'View system reports', 'reports', 'READ', 'SYSTEM', TRUE, TRUE),
('44444444-4444-4444-4444-444444444443'::uuid, 'Manage Tenants', 'Manage tenant configurations', 'tenants', 'MANAGE', 'SYSTEM', TRUE, TRUE),
('44444444-4444-4444-4444-444444444444'::uuid, 'View Audit Logs', 'View system audit logs', 'audit_logs', 'READ', 'SYSTEM', TRUE, TRUE);

-- =================================================================
-- INSERT SYSTEM ROLES
-- =================================================================

-- Global System Administrator Role (no tenant restriction)
INSERT INTO public.roles (id, tenant_id, name, code, description, is_system_role, is_active, priority, color, icon, is_assignable, is_visible) VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, NULL, 'System Administrator', 'SYSTEM_ADMIN', 'Full system administrator with global access', TRUE, TRUE, 1000, '#FF0000', 'shield', TRUE, TRUE);

-- Tenant-specific roles for demo tenant
INSERT INTO public.roles (id, tenant_id, name, code, description, is_system_role, is_active, priority, color, icon, is_assignable, is_visible) VALUES
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'Administrator', 'ADMIN', 'Institution administrator with full access', TRUE, TRUE, 900, '#FF4500', 'admin-panel-settings', TRUE, TRUE),
('cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'Teacher', 'TEACHER', 'Teaching staff with classroom management access', TRUE, TRUE, 500, '#4CAF50', 'school', TRUE, TRUE),
('dddddddd-dddd-dddd-dddd-dddddddddddd'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'Parent', 'PARENT', 'Parent with access to their children information', TRUE, TRUE, 300, '#2196F3', 'account-child', TRUE, TRUE),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'Student', 'STUDENT', 'Student with limited access to their own information', TRUE, TRUE, 100, '#9C27B0', 'school-outline', TRUE, TRUE);

-- =================================================================
-- ASSIGN PERMISSIONS TO ROLES
-- =================================================================

-- System Administrator gets all permissions
INSERT INTO public.role_permissions (role_id, permission_id, granted_date) 
SELECT 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, id, CURRENT_TIMESTAMP
FROM public.permissions;

-- Institution Administrator gets most permissions except global system admin
INSERT INTO public.role_permissions (role_id, permission_id, granted_date) VALUES
-- Authentication permissions
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111111'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111112'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111113'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111114'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111115'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111116'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111117'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111118'::uuid, CURRENT_TIMESTAMP),
-- Academic permissions
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '22222222-2222-2222-2222-222222222221'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '22222222-2222-2222-2222-222222222222'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '22222222-2222-2222-2222-222222222223'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '22222222-2222-2222-2222-222222222224'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '22222222-2222-2222-2222-222222222225'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '22222222-2222-2222-2222-222222222226'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '22222222-2222-2222-2222-222222222227'::uuid, CURRENT_TIMESTAMP),
-- Admissions permissions
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '33333333-3333-3333-3333-333333333331'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '33333333-3333-3333-3333-333333333332'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '33333333-3333-3333-3333-333333333333'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '33333333-3333-3333-3333-333333333334'::uuid, CURRENT_TIMESTAMP),
-- System permissions (limited)
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '44444444-4444-4444-4444-444444444442'::uuid, CURRENT_TIMESTAMP),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '44444444-4444-4444-4444-444444444444'::uuid, CURRENT_TIMESTAMP);

-- Teacher permissions
INSERT INTO public.role_permissions (role_id, permission_id, granted_date) VALUES
-- Academic permissions (limited)
('cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, '22222222-2222-2222-2222-222222222222'::uuid, CURRENT_TIMESTAMP),
('cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, '22222222-2222-2222-2222-222222222224'::uuid, CURRENT_TIMESTAMP),
('cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, '22222222-2222-2222-2222-222222222225'::uuid, CURRENT_TIMESTAMP),
('cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, '22222222-2222-2222-2222-222222222226'::uuid, CURRENT_TIMESTAMP),
-- Basic user viewing
('cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, '11111111-1111-1111-1111-111111111112'::uuid, CURRENT_TIMESTAMP);

-- Parent permissions
INSERT INTO public.role_permissions (role_id, permission_id, granted_date) VALUES
-- Academic permissions (very limited - only own child)
('dddddddd-dddd-dddd-dddd-dddddddddddd'::uuid, '22222222-2222-2222-2222-222222222228'::uuid, CURRENT_TIMESTAMP);

-- Student permissions (minimal - mostly viewing own information)
-- No specific permissions assigned yet - will be added as needed

-- =================================================================
-- INSERT DEMO USERS
-- =================================================================

-- System Administrator (global)
INSERT INTO public.users (id, tenant_id, username, email, password, first_name, last_name, is_active, is_first_login, email_verified) VALUES
('99999999-9999-9999-9999-999999999999'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'sysadmin', 'sysadmin@nexuscore.com', '$2a$12$YQWmq2vQQ9G8wm1oPaKKveD.t3UQQl3V5qwOA8WJLvWdnWFxlQYzq', 'System', 'Administrator', TRUE, FALSE, TRUE);

-- Institution Administrator
INSERT INTO public.users (id, tenant_id, username, email, password, first_name, last_name, is_active, is_first_login, email_verified) VALUES
('12345678-1234-1234-1234-123456789012'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'admin', 'admin@demo.nexuscore.local', '$2a$12$YQWmq2vQQ9G8wm1oPaKKveD.t3UQQl3V5qwOA8WJLvWdnWFxlQYzq', 'Demo', 'Administrator', TRUE, FALSE, TRUE);

-- Teacher User
INSERT INTO public.users (id, tenant_id, username, email, password, first_name, last_name, is_active, is_first_login, email_verified) VALUES
('23456789-2345-2345-2345-234567890123'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'teacher', 'teacher@demo.nexuscore.local', '$2a$12$YQWmq2vQQ9G8wm1oPaKKveD.t3UQQl3V5qwOA8WJLvWdnWFxlQYzq', 'Maria', 'Rodriguez', TRUE, FALSE, TRUE);

-- Parent User  
INSERT INTO public.users (id, tenant_id, username, email, password, first_name, last_name, is_active, is_first_login, email_verified) VALUES
('34567890-3456-3456-3456-345678901234'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'parent', 'parent@demo.nexuscore.local', '$2a$12$YQWmq2vQQ9G8wm1oPaKKveD.t3UQQl3V5qwOA8WJLvWdnWFxlQYzq', 'Carlos', 'Mendez', TRUE, FALSE, TRUE);

-- Student User
INSERT INTO public.users (id, tenant_id, username, email, password, first_name, last_name, is_active, is_first_login, email_verified) VALUES
('45678901-4567-4567-4567-456789012345'::uuid, 'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid, 'student', 'student@demo.nexuscore.local', '$2a$12$YQWmq2vQQ9G8wm1oPaKKveD.t3UQQl3V5qwOA8WJLvWdnWFxlQYzq', 'Ana', 'Mendez', TRUE, FALSE, TRUE);

-- =================================================================
-- ASSIGN ROLES TO USERS
-- =================================================================

-- Assign System Administrator role
INSERT INTO public.user_roles (user_id, role_id, assigned_date, assigned_by) VALUES
('99999999-9999-9999-9999-999999999999'::uuid, 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, CURRENT_TIMESTAMP, '99999999-9999-9999-9999-999999999999'::uuid);

-- Assign Institution Administrator role
INSERT INTO public.user_roles (user_id, role_id, assigned_date, assigned_by) VALUES
('12345678-1234-1234-1234-123456789012'::uuid, 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, CURRENT_TIMESTAMP, '99999999-9999-9999-9999-999999999999'::uuid);

-- Assign Teacher role
INSERT INTO public.user_roles (user_id, role_id, assigned_date, assigned_by) VALUES
('23456789-2345-2345-2345-234567890123'::uuid, 'cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, CURRENT_TIMESTAMP, '12345678-1234-1234-1234-123456789012'::uuid);

-- Assign Parent role
INSERT INTO public.user_roles (user_id, role_id, assigned_date, assigned_by) VALUES
('34567890-3456-3456-3456-345678901234'::uuid, 'dddddddd-dddd-dddd-dddd-dddddddddddd'::uuid, CURRENT_TIMESTAMP, '12345678-1234-1234-1234-123456789012'::uuid);

-- Assign Student role
INSERT INTO public.user_roles (user_id, role_id, assigned_date, assigned_by) VALUES
('45678901-4567-4567-4567-456789012345'::uuid, 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee'::uuid, CURRENT_TIMESTAMP, '12345678-1234-1234-1234-123456789012'::uuid);

-- =================================================================
-- VERIFICATION QUERIES (for development/testing)
-- =================================================================

-- These are comments for manual verification after migration
-- SELECT COUNT(*) FROM public.tenants; -- Should return 1
-- SELECT COUNT(*) FROM public.permissions; -- Should return 16+
-- SELECT COUNT(*) FROM public.roles; -- Should return 5
-- SELECT COUNT(*) FROM public.users; -- Should return 5
-- SELECT COUNT(*) FROM public.user_roles; -- Should return 5
-- SELECT COUNT(*) FROM public.role_permissions; -- Should return 20+

-- Test login credentials (all use password: "password123")
-- sysadmin@nexuscore.com / password123 (System Administrator)
-- admin@demo.nexuscore.local / password123 (Institution Administrator)  
-- teacher@demo.nexuscore.local / password123 (Teacher)
-- parent@demo.nexuscore.local / password123 (Parent)
-- student@demo.nexuscore.local / password123 (Student)