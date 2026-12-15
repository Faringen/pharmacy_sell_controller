
TRUNCATE write_offs, returns, sale_items, sales, batches, receipts,
         medicines, suppliers, categories RESTART IDENTITY CASCADE;

DO $$
DECLARE
    admin_id BIGINT;
BEGIN
    SELECT id INTO admin_id FROM users WHERE login = 'admin';
    IF admin_id IS NULL THEN
        RAISE EXCEPTION 'Пользователь admin не найден: сначала запустите сервер';
    END IF;

    INSERT INTO categories (id, name) VALUES
     (1, 'Обезболивающие и жаропонижающие'),
     (2, 'Антибиотики'),
     (3, 'Противоаллергические'),
     (4, 'Для пищеварения'),
     (5, 'Витамины'),
     (6, 'Средства от простуды');

    INSERT INTO suppliers (id, name, phone, address, inn) VALUES
     (1, 'ООО «Фармлогистика»',  '+7 (8412) 11-22-33', 'г. Пенза, ул. Московская, 12', '5836123456'),
     (2, 'АО «Медснаб»',         '+7 (8412) 44-55-66', 'г. Пенза, ул. Лермонтова, 8',  '5835123456'),
     (3, 'ООО «Аптечный склад»', '+7 (8412) 77-88-99', 'г. Пенза, пр. Победы, 101',    '5837123456');

    INSERT INTO medicines (id, trade_name, inn_name, category_id, dosage_form, dosage, manufacturer,
                           barcode, price, is_prescription, min_stock) VALUES
     (1,  'Парацетамол',          'Парацетамол',                          1, 'таблетки', '500 мг',    'Фармстандарт',    '4600000000001',  79.00, FALSE, 20),
     (2,  'Нурофен',              'Ибупрофен',                            1, 'таблетки', '200 мг',    'Рекитт Бенкизер', '4600000000002', 289.00, FALSE, 10),
     (3,  'Амоксиклав',           'Амоксициллин + клавулановая кислота',  2, 'таблетки', '625 мг',    'Sandoz',          '4600000000003', 485.50, TRUE,  10),
     (4,  'Азитромицин',          'Азитромицин',                          2, 'капсулы',  '500 мг',    'Вертекс',         '4600000000004', 312.00, TRUE,  10),
     (5,  'Лоратадин',            'Лоратадин',                            3, 'таблетки', '10 мг',     'Озон',            '4600000000005',  98.00, FALSE, 15),
     (6,  'Супрастин',            'Хлоропирамин',                         3, 'таблетки', '25 мг',     'Egis',            '4600000000006', 165.00, FALSE, 10),
     (7,  'Мезим форте',          'Панкреатин',                           4, 'таблетки', '10000 ЕД',  'Berlin-Chemie',   '4600000000007', 245.00, FALSE, 30),
     (8,  'Омез',                 'Омепразол',                            4, 'капсулы',  '20 мг',     'Dr. Reddy''s',    '4600000000008', 178.00, FALSE, 10),
     (9,  'Аскорбиновая кислота', 'Аскорбиновая кислота',                 5, 'таблетки', '100 мг',    'Борисовский ЗМП', '4600000000009',  45.00, FALSE, 50),
     (10, 'Компливит',            'Поливитамины',                         5, 'таблетки', NULL,        'Фармстандарт',    '4600000000010', 320.00, FALSE, 10),
     (11, 'Називин',              'Оксиметазолин',                        6, 'спрей',    '0,05 %',    'Merck',           '4600000000011', 215.00, FALSE, 10),
     (12, 'Терафлю',              'Парацетамол + фенилэфрин + фенирамин', 6, 'порошок',  '1 пакетик', 'GSK',             '4600000000012', 390.00, FALSE, 10);

    INSERT INTO receipts (id, supplier_id, doc_number, doc_date, user_id) VALUES
     (1, 1, 'НКЛ-0101', '2026-11-10', admin_id),
     (2, 2, 'НКЛ-0245', '2026-11-17', admin_id),
     (3, 3, 'НКЛ-0312', '2026-11-24', admin_id);

    -- qty_left указан с учётом продаж, возврата и списания ниже
    INSERT INTO batches (id, medicine_id, receipt_id, series, expiry_date, purchase_price, qty_received, qty_left) VALUES
     (1,  1,  1, 'A1011', '2028-05-31',  32.00, 100,  96),
     (2,  2,  1, 'N2210', '2028-02-28', 210.00,  50,  49),
     (3,  3,  1, 'AC045', '2027-09-30', 360.00,  30,  29),
     (4,  4,  2, 'AZ778', '2027-12-31', 220.00,  20,  20),
     (5,  5,  2, 'L3301', '2028-03-31',  60.00,  80,  79),
     (6,  6,  2, 'S9012', '2027-04-30', 110.00,  40,  36),
      (7,  7,  2, 'M5567', '2027-01-31', 170.00,  25,  23),
      (8,  8,  3, 'O1234', '2027-08-31', 120.00,  60,  58),
      (9,  9,  3, 'V0099', '2026-12-31',  20.00, 200, 195),
      (10, 10, 3, 'K4455', '2027-11-30', 230.00,  30,  29),
      (11, 11, 1, 'NV321', '2026-11-30', 150.00,  15,  15),
      (12, 12, 3, 'T7788', '2027-06-30', 280.00,  40,  39),
      (13, 1,  3, 'A1105', '2028-09-30',  34.00, 100, 100);

     INSERT INTO sales (id, sale_datetime, user_id, payment_type, total) VALUES
      (1, '2026-11-25 10:15', admin_id, 'CASH', 447.00),
      (2, '2026-11-25 14:40', admin_id, 'CARD', 454.00),
      (3, '2026-11-26 09:05', admin_id, 'CASH', 485.50),
      (4, '2026-11-26 17:20', admin_id, 'CARD', 545.00),
      (5, '2026-11-27 12:10', admin_id, 'CASH', 880.00),
      (6, '2026-11-27 18:45', admin_id, 'CARD', 402.00);

     INSERT INTO sale_items (id, sale_id, batch_id, quantity, price, rx_number) VALUES
      (1,  1, 1,  2,  79.00, NULL),
      (2,  1, 2,  1, 289.00, NULL),
      (3,  2, 5,  1,  98.00, NULL),
      (4,  2, 8,  2, 178.00, NULL),
      (5,  3, 3,  1, 485.50, 'РЦ-123456'),
      (6,  4, 9,  5,  45.00, NULL),
      (7,  4, 10, 1, 320.00, NULL),
      (8,  5, 7,  2, 245.00, NULL),
      (9,  5, 12, 1, 390.00, NULL),
      (10, 6, 1,  3,  79.00, NULL),
      (11, 6, 6,  1, 165.00, NULL);

     INSERT INTO returns (id, sale_item_id, quantity, return_datetime, user_id) VALUES
      (1, 1, 1, '2026-11-26 11:00', admin_id);

     INSERT INTO write_offs (id, batch_id, quantity, reason, written_at, user_id) VALUES
      (1, 6, 3, 'DAMAGED', '2026-11-28 09:30', admin_id);
 END $$;

 -- Синхронизация счётчиков id после вставки с явными значениями
 SELECT setval(pg_get_serial_sequence('categories', 'id'), (SELECT MAX(id) FROM categories));
 SELECT setval(pg_get_serial_sequence('suppliers', 'id'),  (SELECT MAX(id) FROM suppliers));
 SELECT setval(pg_get_serial_sequence('medicines', 'id'),  (SELECT MAX(id) FROM medicines));
 SELECT setval(pg_get_serial_sequence('receipts', 'id'),   (SELECT MAX(id) FROM receipts));
 SELECT setval(pg_get_serial_sequence('batches', 'id'),    (SELECT MAX(id) FROM batches));
 SELECT setval(pg_get_serial_sequence('sales', 'id'),      (SELECT MAX(id) FROM sales));
 SELECT setval(pg_get_serial_sequence('sale_items', 'id'), (SELECT MAX(id) FROM sale_items));
 SELECT setval(pg_get_serial_sequence('returns', 'id'),    (SELECT MAX(id) FROM returns));
 SELECT setval(pg_get_serial_sequence('write_offs', 'id'), (SELECT MAX(id) FROM write_offs));