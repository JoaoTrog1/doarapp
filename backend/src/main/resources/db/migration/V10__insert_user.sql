INSERT INTO tb_user (
    id,
    name,
    email,
    username,
    password,
    profile_picture,
    birth_date,
    confirmed_account,
    role,
    created_at,
    requested_deletion_at
) VALUES (
             '00000000-0000-0000-0000-000000000001',
             'Default User',
             'default.user@doar.app',
             'default_user',
             '$2a$10$rYk/iYg/1.qD1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0', -- Hash de exemplo (senha: 123456)
             NULL,
             '2000-01-01',
             true,
             'ADMINISTRATOR',
             NOW(),
             NULL
         );