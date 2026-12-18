INSERT INTO public.customer (name, cpf, email, phone, address, status) VALUES
('Ana Paula Ribeiro', '15881399803', 'ana.ribeiro@example.com', '34991110001', 'Rua das Acácias, 120 - Uberaba/MG', 'ATIVO'),
('Bruno Carvalho Lima', '69879730917', 'bruno.lima@example.com', '34991110002', 'Avenida Leopoldino de Oliveira, 845 - Uberaba/MG', 'ATIVO'),
('Carla Mendes Souza', '11417075350', 'carla.souza@example.com', '34991110003', 'Rua Tristão de Castro, 56 - Uberaba/MG', 'ATIVO'),
('Diego Fernandes Rocha', '64556815177', 'diego.rocha@example.com', '34991110004', 'Rua Major Eustáquio, 310 - Uberaba/MG', 'ATIVO');

INSERT INTO public.service_provider (name, document, email, phone, status, category_id) VALUES
('Eletro Silva Instalações', '77848648000147', 'eletrosilva@example.com', '3433330001', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Elétrica')),
('Marcos Antônio Pereira', '88447294072', 'marcos.pereira@example.com', '34992220002', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Elétrica')),
('Hidro Fácil Encanamentos', '87663440000107', 'hidrofacil@example.com', '3433330003', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Hidráulica')),
('José Roberto Alves', '55761698757', 'jose.alves@example.com', '34992220004', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Hidráulica')),
('Renata Gomes', '16897684600', 'renata.gomes@example.com', '34992220005', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Pintura')),
('Paulo Henrique Dias', '97880932054', 'paulo.dias@example.com', '34992220006', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Alvenaria')),
('Luiz Fernando Costa', '81967273138', 'luiz.costa@example.com', '34992220007', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Marcenaria')),
('Clima Frio Refrigeração', '02978753000100', 'climafrio@example.com', '3433330008', 'ATIVO', (SELECT id FROM public.category WHERE name = 'Ar-condicionado'));
