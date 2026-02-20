INSERT INTO users (id, email, password_hash, role, created_at) VALUES
(1, 'admin@local', crypt('admin123', gen_salt('bf', 10)), 'ADMIN', NOW() - INTERVAL '120 days'),
(2, 'user@local', crypt('user123', gen_salt('bf', 10)), 'USER', NOW() - INTERVAL '90 days');

INSERT INTO component_category (id, name) VALUES
(1, 'CPU'),
(2, 'GPU'),
(3, 'MOTHERBOARD'),
(4, 'RAM'),
(5, 'PSU'),
(6, 'CASE'),
(7, 'STORAGE');

INSERT INTO components (id, category_id, vendor, model, price, image_url, is_active, created_at) VALUES
(1, 1, 'AMD', 'Ryzen 5 5600X', 180.00, 'https://example.com/img/cpu-5600x.jpg', TRUE, NOW() - INTERVAL '100 days'),
(2, 1, 'Intel', 'Core i5-12400F', 170.00, 'https://example.com/img/cpu-12400f.jpg', TRUE, NOW() - INTERVAL '80 days'),
(3, 1, 'AMD', 'Ryzen 7 7800X3D', 390.00, 'https://example.com/img/cpu-7800x3d.jpg', TRUE, NOW() - INTERVAL '70 days'),
(4, 3, 'MSI', 'B550 Tomahawk', 150.00, 'https://example.com/img/mb-b550.jpg', TRUE, NOW() - INTERVAL '90 days'),
(5, 3, 'ASUS', 'Prime B660M-A', 140.00, 'https://example.com/img/mb-b660m.jpg', TRUE, NOW() - INTERVAL '85 days'),
(6, 3, 'Gigabyte', 'X670 Aorus Elite', 280.00, 'https://example.com/img/mb-x670.jpg', TRUE, NOW() - INTERVAL '60 days'),
(7, 4, 'Kingston', 'Fury Beast 16GB Kit', 55.00, 'https://example.com/img/ram-16-ddr4.jpg', TRUE, NOW() - INTERVAL '95 days'),
(8, 4, 'Corsair', 'Vengeance LPX 32GB Kit', 95.00, 'https://example.com/img/ram-32-ddr4.jpg', TRUE, NOW() - INTERVAL '88 days'),
(9, 4, 'G.Skill', 'Trident Z5 32GB Kit', 150.00, 'https://example.com/img/ram-32-ddr5.jpg', TRUE, NOW() - INTERVAL '50 days'),
(10, 2, 'NVIDIA', 'GeForce RTX 3060 12G', 280.00, 'https://example.com/img/gpu-3060.jpg', TRUE, NOW() - INTERVAL '75 days'),
(11, 2, 'AMD', 'Radeon RX 7900 XT', 750.00, 'https://example.com/img/gpu-7900xt.jpg', TRUE, NOW() - INTERVAL '40 days'),
(12, 5, 'Corsair', 'CX650M', 85.00, 'https://example.com/img/psu-650.jpg', TRUE, NOW() - INTERVAL '110 days'),
(13, 5, 'Seasonic', 'Focus GX-850', 150.00, 'https://example.com/img/psu-850.jpg', TRUE, NOW() - INTERVAL '65 days'),
(14, 6, 'NZXT', 'H510', 90.00, 'https://example.com/img/case-h510.jpg', TRUE, NOW() - INTERVAL '105 days'),
(15, 6, 'Cooler Master', 'NR200', 110.00, 'https://example.com/img/case-nr200.jpg', TRUE, NOW() - INTERVAL '55 days'),
(16, 7, 'Samsung', '970 EVO Plus 1TB', 95.00, 'https://example.com/img/nvme-970evo.jpg', TRUE, NOW() - INTERVAL '100 days'),
(17, 7, 'WD', 'Blue 1TB HDD', 45.00, 'https://example.com/img/hdd-blue.jpg', TRUE, NOW() - INTERVAL '95 days'),
(18, 7, 'Kingston', 'NV2 2TB', 120.00, 'https://example.com/img/nvme-nv2.jpg', TRUE, NOW() - INTERVAL '45 days'),
(19, 7, 'Crucial', 'MX500 1TB', 70.00, 'https://example.com/img/ssd-mx500.jpg', TRUE, NOW() - INTERVAL '35 days');

INSERT INTO component_specs (component_id, spec_key, spec_value) VALUES
(1, 'socket', 'AM4'), (1, 'tdp', '65'), (1, 'benchmark_score', '22000'),
(2, 'socket', 'LGA1700'), (2, 'tdp', '65'), (2, 'benchmark_score', '17000'),
(3, 'socket', 'AM5'), (3, 'tdp', '120'), (3, 'benchmark_score', '31000'),
(4, 'socket', 'AM4'), (4, 'ram_type', 'DDR4'), (4, 'max_ram_mhz', '3200'), (4, 'form_factor', 'ATX'), (4, 'm2_slots', '1'), (4, 'sata_ports', '6'),
(5, 'socket', 'LGA1700'), (5, 'ram_type', 'DDR4'), (5, 'max_ram_mhz', '4800'), (5, 'form_factor', 'mATX'), (5, 'm2_slots', '2'), (5, 'sata_ports', '4'),
(6, 'socket', 'AM5'), (6, 'ram_type', 'DDR5'), (6, 'max_ram_mhz', '6000'), (6, 'form_factor', 'ATX'), (6, 'm2_slots', '3'), (6, 'sata_ports', '4'),
(7, 'ram_type', 'DDR4'), (7, 'size_gb', '16'), (7, 'speed_mhz', '3200'), (7, 'sticks', '2'),
(8, 'ram_type', 'DDR4'), (8, 'size_gb', '32'), (8, 'speed_mhz', '3600'), (8, 'sticks', '2'),
(9, 'ram_type', 'DDR5'), (9, 'size_gb', '32'), (9, 'speed_mhz', '6000'), (9, 'sticks', '2'),
(10, 'length_mm', '242'), (10, 'tdp', '170'), (10, 'benchmark_score', '17000'),
(11, 'length_mm', '338'), (11, 'tdp', '300'), (11, 'benchmark_score', '28000'),
(12, 'watt', '650'), (12, 'efficiency', '80+ Bronze'),
(13, 'watt', '850'), (13, 'efficiency', '80+ Gold'),
(14, 'max_gpu_length_mm', '381'), (14, 'supported_form_factors', 'ATX,mATX,ITX'),
(15, 'max_gpu_length_mm', '330'), (15, 'supported_form_factors', 'mATX,ITX'),
(16, 'type', 'M2'), (16, 'size_gb', '1000'), (16, 'is_ssd', 'true'),
(17, 'type', 'SATA'), (17, 'size_gb', '1000'), (17, 'is_ssd', 'false'),
(18, 'type', 'M2'), (18, 'size_gb', '2000'), (18, 'is_ssd', 'true'),
(19, 'type', 'SATA'), (19, 'size_gb', '1000'), (19, 'is_ssd', 'true');

INSERT INTO compatibility_rules (rule_type, left_key, left_value, right_key, right_value, message, severity) VALUES
('PLATFORM_DDR5', 'socket', 'AM5', 'ram_type', 'DDR5', 'Для платформы AM5 рекомендуется память DDR5.', 'ERROR'),
('HIGH_TDP_PSU', 'tdp', '300', 'watt', '850', 'Для высокопроизводительной сборки с большим TDP лучше использовать БП 850W.', 'WARNING'),
('NVME_RECOMMEND', 'type', 'M2', 'is_ssd', 'true', 'Накопитель M.2 обычно должен быть SSD.', 'WARNING'),
('DDR5_SPEED_HINT', 'ram_type', 'DDR5', 'max_ram_mhz', '6000', 'Для DDR5 желательно использовать плату с поддержкой 6000MHz.', 'WARNING');

INSERT INTO builds (id, user_id, name, description, created_at, updated_at) VALUES
(1, 2, 'Balanced Gaming', 'Mostly compatible gaming build with good value.', NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days'),
(2, 2, 'Mismatch Monster', 'Intentionally incompatible build for demo checks.', NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 day');

INSERT INTO build_items (build_id, category_id, component_id, qty) VALUES
(1, 1, 1, 1),
(1, 3, 4, 1),
(1, 4, 8, 1),
(1, 2, 10, 1),
(1, 5, 12, 1),
(1, 6, 14, 1),
(1, 7, 16, 1),
(1, 7, 19, 1),
(2, 1, 2, 1),
(2, 3, 4, 1),
(2, 4, 9, 1),
(2, 2, 11, 1),
(2, 5, 12, 1),
(2, 6, 15, 1),
(2, 7, 16, 1),
(2, 7, 18, 1);

INSERT INTO build_metrics (build_id, total_price, total_power, performance_score, perf_per_price) VALUES
(1, 1045.00, 295, 17562, 16.806),
(2, 1630.00, 425, 20262, 12.430);

INSERT INTO price_history (component_id, price, captured_at) VALUES
(1, 199.00, NOW() - INTERVAL '60 days'),
(1, 189.00, NOW() - INTERVAL '20 days'),
(1, 180.00, NOW() - INTERVAL '1 days'),
(10, 320.00, NOW() - INTERVAL '45 days'),
(10, 300.00, NOW() - INTERVAL '15 days'),
(10, 280.00, NOW() - INTERVAL '1 days'),
(16, 110.00, NOW() - INTERVAL '35 days'),
(16, 100.00, NOW() - INTERVAL '10 days'),
(16, 95.00, NOW() - INTERVAL '1 days');

INSERT INTO audit_log (user_id, action, entity_type, entity_id, details, created_at) VALUES
(2, 'CREATE_BUILD', 'BUILD', 1, 'Seed build created', NOW() - INTERVAL '20 days'),
(2, 'CREATE_BUILD', 'BUILD', 2, 'Seed build created', NOW() - INTERVAL '15 days'),
(1, 'ADMIN_CREATE_COMPONENT', 'COMPONENT', 18, 'Seed component created', NOW() - INTERVAL '45 days');

SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('component_category_id_seq', (SELECT MAX(id) FROM component_category));
SELECT setval('components_id_seq', (SELECT MAX(id) FROM components));
SELECT setval('builds_id_seq', (SELECT MAX(id) FROM builds));
