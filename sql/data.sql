-- =========================================================================
-- StockFlow - Dados iniciais (seed) para ambiente de desenvolvimento/demo
-- =========================================================================

-- Usuário ADMIN padrão (senha: admin123)
INSERT INTO usuarios (username, password, nome, email, perfil, ativo, criado_em, criado_por)
VALUES ('admin', '$2b$10$6EV8Q3o.t7/JN440r5BQVe9Xx2iD7deVBVjcZjSSqFA/pBFFldqAK',
        'Administrador', 'admin@stockflow.com', 'ADMIN', TRUE, NOW(), 'system')
ON CONFLICT (username) DO NOTHING;

-- Usuário OPERADOR padrão (senha: operador123)
INSERT INTO usuarios (username, password, nome, email, perfil, ativo, criado_em, criado_por)
VALUES ('operador', '$2b$10$IhwnVj8/ElP5.Ba3TIu8SO9gIS3g3gDSPmz0nOuz0H8H/IAqskTN.',
        'Operador de Estoque', 'operador@stockflow.com', 'OPERADOR', TRUE, NOW(), 'system')
ON CONFLICT (username) DO NOTHING;

-- Produtos de exemplo
INSERT INTO produtos (sku, nome, descricao, categoria, preco_compra, preco_venda, quantidade_atual, estoque_minimo, criado_em, criado_por)
VALUES
    ('SKU-0001', 'Parafuso Sextavado M8', 'Parafuso sextavado em aço inox, 8mm', 'Ferragens', 0.50, 1.20, 500, 100, NOW(), 'system'),
    ('SKU-0002', 'Arruela Lisa M8', 'Arruela lisa em aço zincado, 8mm', 'Ferragens', 0.10, 0.30, 800, 150, NOW(), 'system'),
    ('SKU-0003', 'Mangueira Hidráulica 1/2"', 'Mangueira hidráulica de alta pressão', 'Hidráulica', 35.00, 69.90, 12, 15, NOW(), 'system'),
    ('SKU-0004', 'Rolamento 6204 ZZ', 'Rolamento rígido de esferas blindado', 'Componentes Mecânicos', 8.50, 18.90, 40, 20, NOW(), 'system'),
    ('SKU-0005', 'Disco de Corte 4.1/2"', 'Disco de corte para metal', 'Abrasivos', 3.20, 7.50, 5, 30, NOW(), 'system')
ON CONFLICT (sku) DO NOTHING;
