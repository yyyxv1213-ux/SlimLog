-- ============================================================
-- V2 种子数据：角色、权限点及关联
-- 管理员账号由 DataInitializer 在启动时创建（密码需 BCrypt 加密，不便写死在 SQL）
-- ============================================================

-- 角色
INSERT INTO sys_role (code, name) SELECT 'USER', '普通用户'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE code = 'USER');
INSERT INTO sys_role (code, name) SELECT 'ADMIN', '管理员'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE code = 'ADMIN');

-- 权限点
INSERT INTO sys_permission (code, name, type) SELECT 'food:view', '查看食物库', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'food:view');
INSERT INTO sys_permission (code, name, type) SELECT 'food:manage', '管理食物库', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'food:manage');
INSERT INTO sys_permission (code, name, type) SELECT 'user:view', '查看用户', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'user:view');
INSERT INTO sys_permission (code, name, type) SELECT 'user:manage', '管理用户', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'user:manage');
INSERT INTO sys_permission (code, name, type) SELECT 'metric:manage', '管理身体指标', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'metric:manage');
INSERT INTO sys_permission (code, name, type) SELECT 'diet:manage', '管理饮食记录', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'diet:manage');
INSERT INTO sys_permission (code, name, type) SELECT 'exercise:manage', '管理运动记录', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'exercise:manage');
INSERT INTO sys_permission (code, name, type) SELECT 'report:view', '查看健康报告', 'api'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'report:view');

-- 角色-权限关联：ADMIN 拥有全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id FROM sys_role r, sys_permission p
WHERE r.code = 'ADMIN'
  AND NOT EXISTS (SELECT 1 FROM sys_role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);
