CREATE EXTENSION IF NOT EXISTS pg_trgm;

DROP TABLE IF EXISTS write_offs, returns, sale_items, sales, batches, receipts,
                     medicines, suppliers, categories, users, category CASCADE;

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    login         VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'PHARMACIST')),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE categories (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE suppliers (
    id      BIGSERIAL PRIMARY KEY,
    name    VARCHAR(150) NOT NULL,
    phone   VARCHAR(30),
    address VARCHAR(200),
    inn     VARCHAR(12) CHECK (inn ~ '^[0-9]{10}([0-9]{2})?$')
);

CREATE TABLE medicines (
    id              BIGSERIAL PRIMARY KEY,
    trade_name      VARCHAR(150)  NOT NULL,
    inn_name        VARCHAR(150),
    category_id     BIGINT        NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    dosage_form     VARCHAR(50),
    dosage          VARCHAR(50),
    manufacturer    VARCHAR(150),
    barcode         VARCHAR(13)   NOT NULL UNIQUE CHECK (barcode ~ '^[0-9]{13}$'),
    price           NUMERIC(12,2) NOT NULL CHECK (price >= 0),
    is_prescription BOOLEAN       NOT NULL DEFAULT FALSE,
    min_stock       INTEGER       NOT NULL DEFAULT 0 CHECK (min_stock >= 0),
    is_archived     BOOLEAN       NOT NULL DEFAULT FALSE
);

CREATE TABLE receipts (
    id          BIGSERIAL PRIMARY KEY,
    supplier_id BIGINT      NOT NULL REFERENCES suppliers(id) ON DELETE RESTRICT,
    doc_number  VARCHAR(50) NOT NULL,
    doc_date    DATE        NOT NULL,
    user_id     BIGINT      NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    UNIQUE (supplier_id, doc_number)
);

CREATE TABLE batches (
    id             BIGSERIAL PRIMARY KEY,
    medicine_id    BIGINT        NOT NULL REFERENCES medicines(id) ON DELETE RESTRICT,
    receipt_id     BIGINT        NOT NULL REFERENCES receipts(id)  ON DELETE RESTRICT,
    series         VARCHAR(50)   NOT NULL,
    expiry_date    DATE          NOT NULL,
    purchase_price NUMERIC(12,2) NOT NULL CHECK (purchase_price >= 0),
    qty_received   INTEGER       NOT NULL CHECK (qty_received > 0),
    qty_left       INTEGER       NOT NULL CHECK (qty_left >= 0 AND qty_left <= qty_received)
);

CREATE TABLE sales (
    id            BIGSERIAL PRIMARY KEY,
    sale_datetime TIMESTAMP     NOT NULL DEFAULT now(),
    user_id       BIGINT        NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    payment_type  VARCHAR(10)   NOT NULL CHECK (payment_type IN ('CASH', 'CARD')),
    total         NUMERIC(12,2) NOT NULL CHECK (total >= 0)
);

CREATE TABLE sale_items (
    id        BIGSERIAL PRIMARY KEY,
    sale_id   BIGINT        NOT NULL REFERENCES sales(id)   ON DELETE CASCADE,
    batch_id  BIGINT        NOT NULL REFERENCES batches(id) ON DELETE RESTRICT,
    quantity  INTEGER       NOT NULL CHECK (quantity > 0),
    price     NUMERIC(12,2) NOT NULL CHECK (price >= 0),
    rx_number VARCHAR(30)
);

CREATE TABLE returns (
    id              BIGSERIAL PRIMARY KEY,
    sale_item_id    BIGINT    NOT NULL REFERENCES sale_items(id) ON DELETE RESTRICT,
    quantity        INTEGER   NOT NULL CHECK (quantity > 0),
    return_datetime TIMESTAMP NOT NULL DEFAULT now(),
    user_id         BIGINT    NOT NULL REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE write_offs (
    id         BIGSERIAL PRIMARY KEY,
    batch_id   BIGINT      NOT NULL REFERENCES batches(id) ON DELETE RESTRICT,
    quantity   INTEGER     NOT NULL CHECK (quantity > 0),
    reason     VARCHAR(20) NOT NULL CHECK (reason IN ('EXPIRED', 'DEFECT', 'DAMAGED', 'OTHER')),
    written_at TIMESTAMP   NOT NULL DEFAULT now(),
    user_id    BIGINT      NOT NULL REFERENCES users(id) ON DELETE RESTRICT
);
CREATE INDEX idx_medicines_trade_name_trgm ON medicines USING gin (lower(trade_name) gin_trgm_ops);
CREATE INDEX idx_batches_medicine_expiry   ON batches (medicine_id, expiry_date);
CREATE INDEX idx_batches_receipt           ON batches (receipt_id);
CREATE INDEX idx_sales_datetime            ON sales (sale_datetime);
CREATE INDEX idx_sale_items_sale           ON sale_items (sale_id);
CREATE INDEX idx_returns_sale_item         ON returns (sale_item_id)