-- ============================================================
-- 网上书店系统 · SQLite 建表脚本
-- 数据库文件：./data/bookshop.db（应用启动时自动创建）
-- 本脚本幂等，由 spring.sql.init 在每次启动时执行
-- 与 src/main/resources/schema.sql 内容保持一致
-- ============================================================

-- ---------- 1. 读者表 ----------
CREATE TABLE IF NOT EXISTS reader (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  username    TEXT    NOT NULL COLLATE NOCASE UNIQUE,       -- 登录名，唯一且忽略大小写
  password    TEXT    NOT NULL,                             -- BCrypt 哈希（60 字符）
  nickname    TEXT,
  phone       TEXT,
  email       TEXT,
  balance     NUMERIC NOT NULL DEFAULT 1000.00 CHECK (balance >= 0),
  status      INTEGER NOT NULL DEFAULT 1 CHECK (status IN (0, 1)),
  created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  updated_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- ---------- 2. 管理员表 ----------
CREATE TABLE IF NOT EXISTS admin (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  username    TEXT    NOT NULL COLLATE NOCASE UNIQUE,
  password    TEXT    NOT NULL,
  real_name   TEXT,
  role        TEXT    NOT NULL DEFAULT 'ADMIN',
  created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- ---------- 3. 图书表 ----------
CREATE TABLE IF NOT EXISTS book (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  title       TEXT    NOT NULL,
  author      TEXT,
  publisher   TEXT,
  isbn        TEXT,
  category    TEXT,
  price       NUMERIC NOT NULL CHECK (price > 0),
  stock       INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
  cover_url   TEXT,
  description TEXT,
  status      INTEGER NOT NULL DEFAULT 1 CHECK (status IN (0, 1)),
  created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  updated_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);
CREATE INDEX IF NOT EXISTS idx_book_title  ON book (title);
CREATE INDEX IF NOT EXISTS idx_book_author ON book (author);
CREATE INDEX IF NOT EXISTS idx_book_status ON book (status);

-- ---------- 4. 购物车表 ----------
CREATE TABLE IF NOT EXISTS cart_item (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  reader_id  INTEGER NOT NULL REFERENCES reader (id) ON DELETE CASCADE,
  book_id    INTEGER NOT NULL REFERENCES book (id),
  quantity   INTEGER NOT NULL DEFAULT 1 CHECK (quantity BETWEEN 1 AND 99),
  created_at TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  updated_at TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  UNIQUE (reader_id, book_id)
);
CREATE INDEX IF NOT EXISTS idx_cart_book ON cart_item (book_id);

-- ---------- 5. 订单表 ----------
CREATE TABLE IF NOT EXISTS orders (
  id           INTEGER PRIMARY KEY AUTOINCREMENT,
  order_no     TEXT    NOT NULL UNIQUE,
  reader_id    INTEGER NOT NULL REFERENCES reader (id),
  total_amount NUMERIC NOT NULL CHECK (total_amount > 0),
  status       TEXT    NOT NULL DEFAULT 'PAID',
  pay_time     TEXT,
  created_at   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);
CREATE INDEX IF NOT EXISTS idx_orders_reader ON orders (reader_id);

-- ---------- 6. 订单明细表 ----------
CREATE TABLE IF NOT EXISTS order_item (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  order_id   INTEGER NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
  book_id    INTEGER NOT NULL,
  book_title TEXT    NOT NULL,
  unit_price NUMERIC NOT NULL,
  quantity   INTEGER NOT NULL CHECK (quantity > 0),
  subtotal   NUMERIC NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_item_order ON order_item (order_id);
