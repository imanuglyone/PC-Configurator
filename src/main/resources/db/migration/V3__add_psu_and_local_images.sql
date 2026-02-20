-- Update image URLs to local static assets for existing components
UPDATE components SET image_url = '/images/components/cpu-amd-ryzen-5-5600x.svg' WHERE id = 1;
UPDATE components SET image_url = '/images/components/cpu-intel-core-i5-12400f.svg' WHERE id = 2;
UPDATE components SET image_url = '/images/components/cpu-amd-ryzen-7-7800x3d.svg' WHERE id = 3;
UPDATE components SET image_url = '/images/components/mb-msi-b550-tomahawk.svg' WHERE id = 4;
UPDATE components SET image_url = '/images/components/mb-asus-prime-b660m-a.svg' WHERE id = 5;
UPDATE components SET image_url = '/images/components/mb-gigabyte-x670-aorus-elite.svg' WHERE id = 6;
UPDATE components SET image_url = '/images/components/ram-kingston-fury-beast-16gb.svg' WHERE id = 7;
UPDATE components SET image_url = '/images/components/ram-corsair-vengeance-lpx-32gb.svg' WHERE id = 8;
UPDATE components SET image_url = '/images/components/ram-gskill-trident-z5-32gb.svg' WHERE id = 9;
UPDATE components SET image_url = '/images/components/gpu-nvidia-rtx-3060.svg' WHERE id = 10;
UPDATE components SET image_url = '/images/components/gpu-amd-rx-7900-xt.svg' WHERE id = 11;
UPDATE components SET image_url = '/images/components/psu-corsair-cx650m.svg' WHERE id = 12;
UPDATE components SET image_url = '/images/components/psu-seasonic-focus-gx-850.svg' WHERE id = 13;
UPDATE components SET image_url = '/images/components/case-nzxt-h510.svg' WHERE id = 14;
UPDATE components SET image_url = '/images/components/case-coolermaster-nr200.svg' WHERE id = 15;
UPDATE components SET image_url = '/images/components/storage-samsung-970-evo-plus.svg' WHERE id = 16;
UPDATE components SET image_url = '/images/components/storage-wd-blue-1tb-hdd.svg' WHERE id = 17;
UPDATE components SET image_url = '/images/components/storage-kingston-nv2-2tb.svg' WHERE id = 18;
UPDATE components SET image_url = '/images/components/storage-crucial-mx500-1tb.svg' WHERE id = 19;

-- Add additional PSU models
INSERT INTO components (id, category_id, vendor, model, price, image_url, is_active, created_at)
SELECT 20, 5, 'be quiet!', 'Pure Power 12 M 750W', 130.00, '/images/components/psu-bequiet-pure-power-12m-750w.svg', TRUE, NOW() - INTERVAL '10 days'
WHERE NOT EXISTS (SELECT 1 FROM components WHERE id = 20);

INSERT INTO components (id, category_id, vendor, model, price, image_url, is_active, created_at)
SELECT 21, 5, 'Thermaltake', 'Toughpower GF3 1000W', 210.00, '/images/components/psu-thermaltake-toughpower-gf3-1000w.svg', TRUE, NOW() - INTERVAL '8 days'
WHERE NOT EXISTS (SELECT 1 FROM components WHERE id = 21);

INSERT INTO component_specs (component_id, spec_key, spec_value)
SELECT 20, 'watt', '750'
WHERE NOT EXISTS (
    SELECT 1 FROM component_specs WHERE component_id = 20 AND spec_key = 'watt'
);

INSERT INTO component_specs (component_id, spec_key, spec_value)
SELECT 20, 'efficiency', '80+ Gold'
WHERE NOT EXISTS (
    SELECT 1 FROM component_specs WHERE component_id = 20 AND spec_key = 'efficiency'
);

INSERT INTO component_specs (component_id, spec_key, spec_value)
SELECT 21, 'watt', '1000'
WHERE NOT EXISTS (
    SELECT 1 FROM component_specs WHERE component_id = 21 AND spec_key = 'watt'
);

INSERT INTO component_specs (component_id, spec_key, spec_value)
SELECT 21, 'efficiency', '80+ Gold'
WHERE NOT EXISTS (
    SELECT 1 FROM component_specs WHERE component_id = 21 AND spec_key = 'efficiency'
);

INSERT INTO price_history (component_id, price, captured_at)
SELECT 20, 139.00, NOW() - INTERVAL '14 days'
WHERE NOT EXISTS (
    SELECT 1 FROM price_history WHERE component_id = 20 AND price = 139.00
);

INSERT INTO price_history (component_id, price, captured_at)
SELECT 20, 130.00, NOW() - INTERVAL '1 days'
WHERE NOT EXISTS (
    SELECT 1 FROM price_history WHERE component_id = 20 AND price = 130.00
);

INSERT INTO price_history (component_id, price, captured_at)
SELECT 21, 225.00, NOW() - INTERVAL '14 days'
WHERE NOT EXISTS (
    SELECT 1 FROM price_history WHERE component_id = 21 AND price = 225.00
);

INSERT INTO price_history (component_id, price, captured_at)
SELECT 21, 210.00, NOW() - INTERVAL '1 days'
WHERE NOT EXISTS (
    SELECT 1 FROM price_history WHERE component_id = 21 AND price = 210.00
);

SELECT setval('components_id_seq', (SELECT MAX(id) FROM components));
