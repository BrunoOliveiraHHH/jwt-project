-- Perfis base. O usuario admin e criado pelo DataInitializer (senha BCrypt).
INSERT INTO perfil (nome, descricao) VALUES
    ('ADMIN', 'Administrador do sistema'),
    ('USER',  'Usuario padrao')
ON CONFLICT (nome) DO NOTHING;
