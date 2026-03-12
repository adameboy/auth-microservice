--liquibase formatted sql
--changeset oscar:001-create-tenants
CREATE TABLE apps (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

--changeset oscar:002-create-users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    app_id BIGINT NOT NULL,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(150),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_tenant FOREIGN KEY (app_id) REFERENCES apps(id) ON DELETE CASCADE
);

--changeset oscar:003-create-roles
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    app_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT fk_roles_tenant FOREIGN KEY (app_id) REFERENCES apps(id) ON DELETE CASCADE
);

--changeset oscar:004-create-permissions
CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    app_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT fk_permissions_tenant FOREIGN KEY (app_id) REFERENCES apps(id) ON DELETE CASCADE
);

--changeset oscar:005-create-groups
CREATE TABLE groups (
    id BIGSERIAL PRIMARY KEY,
    app_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT fk_groups_tenant FOREIGN KEY (app_id) REFERENCES apps(id) ON DELETE CASCADE
);

--changeset oscar:006-user-roles
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

--changeset oscar:007-role-permissions
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

--changeset oscar:008-user-groups
CREATE TABLE user_groups (
    user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, group_id),
    CONSTRAINT fk_user_groups_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_groups_group FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE
);

--changeset oscar:009-group-roles
CREATE TABLE group_roles (
    group_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (group_id, role_id),
    CONSTRAINT fk_group_roles_group FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE,
    CONSTRAINT fk_group_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);