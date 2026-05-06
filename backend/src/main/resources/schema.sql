-- ============================================================
--   Online Bookstore – Database Schema
-- ============================================================

DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS users;


-- ── Users ──────
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── Books ─────
CREATE TABLE IF NOT EXISTS books (
    id            BIGINT         AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(255)   NOT NULL,
    author        VARCHAR(150)   NOT NULL,
    description   TEXT,
    price         DECIMAL(10,2)  NOT NULL,
    stock         INT            NOT NULL DEFAULT 0,
    category      VARCHAR(100),
    cover_image   TEXT,
    isbn          VARCHAR(20)    UNIQUE,
    rating        DECIMAL(3,2)   DEFAULT 0.00,
    created_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── Cart ─────────────────────
CREATE TABLE IF NOT EXISTS cart (
    id         BIGINT    AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT    NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_cart (user_id)
);

-- ── Cart Items ────────
CREATE TABLE IF NOT EXISTS cart_items (
    id         BIGINT    AUTO_INCREMENT PRIMARY KEY,
    cart_id    BIGINT    NOT NULL,
    book_id    BIGINT    NOT NULL,
    quantity   INT       NOT NULL DEFAULT 1,
    added_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cart_id) REFERENCES cart(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    UNIQUE KEY uq_cart_book (cart_id, book_id)
);

-- ── Orders ───────────────
CREATE TABLE IF NOT EXISTS orders (
    id              BIGINT         AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT         NOT NULL,
    total_amount    DECIMAL(10,2)  NOT NULL,
    status          VARCHAR(30)    NOT NULL DEFAULT 'CONFIRMED',
    shipping_name   VARCHAR(150),
    shipping_email  VARCHAR(150),
    shipping_phone  VARCHAR(30),
    shipping_address TEXT,
    payment_method  VARCHAR(50)    NOT NULL DEFAULT 'CASH_ON_DELIVERY',
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ── Order Items ────────────
CREATE TABLE IF NOT EXISTS order_items (
    id          BIGINT        AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT        NOT NULL,
    book_id     BIGINT        NOT NULL,
    quantity    INT           NOT NULL DEFAULT 1,
    unit_price  DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id)  REFERENCES books(id)
);

-- ── Reviews ─────────────────
CREATE TABLE IF NOT EXISTS reviews (
    id         BIGINT    AUTO_INCREMENT PRIMARY KEY,
    book_id    BIGINT    NOT NULL,
    user_id    BIGINT    NOT NULL,
    rating     INT       NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment    TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uq_book_user_review (book_id, user_id)
);
