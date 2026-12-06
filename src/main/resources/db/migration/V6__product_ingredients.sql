ALTER TABLE product ADD COLUMN ingredients varchar(500);

UPDATE product SET ingredients = 'брашно, краве масло, пудра захар, ванилия' WHERE id = '11111111-1111-4111-8111-111111111111';
UPDATE product SET ingredients = 'бадеми, пудра захар, белтък, канела, глазура' WHERE id = '22222222-2222-4222-8222-222222222222';
UPDATE product SET ingredients = 'брашно, мед, джинджифил, карамфил, канела' WHERE id = '33333333-3333-4333-8333-333333333333';
UPDATE product SET ingredients = 'брашно, масло, кафява захар, орехи' WHERE id = '44444444-4444-4444-8444-444444444444';
UPDATE product SET ingredients = 'брашно, масло, захар, лимонова кора, глазура' WHERE id = '55555555-5555-4555-8555-555555555555';
UPDATE product SET ingredients = 'белтък, захар, тъмен шоколад, ванилия' WHERE id = '66666666-6666-4666-8666-666666666666';

ALTER TABLE product ALTER COLUMN ingredients SET NOT NULL;
