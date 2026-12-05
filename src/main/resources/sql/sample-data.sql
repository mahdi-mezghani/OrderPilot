INSERT INTO products(sku,name,description,price,stock_quantity,created_at,updated_at,is_active)
VALUES ('PHONE-001','Phone Case','Tunisian sample product',25.500,20,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,true)
ON CONFLICT (sku) DO NOTHING;
