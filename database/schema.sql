-- MallFood schema v1.0 (PostgreSQL)
-- 11 tabel sesuai docs/database.md

DROP TABLE IF EXISTS pencairan, notifikasi, pembayaran, item_pesanan, pesanan,
    grup_pesanan, kiosk, pengguna, tambahan, menu_item, restoran CASCADE;

CREATE TABLE restoran (
    kode_resto  VARCHAR(10) PRIMARY KEY,
    nama        VARCHAR(100) NOT NULL,
    counter     INT NOT NULL CHECK (counter BETWEEN 1 AND 99),
    jam_buka    VARCHAR(20) NOT NULL DEFAULT '10.00 - 21.00',
    inisial     VARCHAR(4) NOT NULL,
    deskripsi   TEXT,
    aktif       BOOLEAN NOT NULL DEFAULT TRUE,
    web_aktif   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_restoran_aktif ON restoran (aktif);
CREATE INDEX idx_restoran_web_aktif ON restoran (web_aktif);

CREATE TABLE menu_item (
    id          SERIAL PRIMARY KEY,
    kode_resto  VARCHAR(10) NOT NULL REFERENCES restoran (kode_resto) ON DELETE CASCADE,
    nama        VARCHAR(120) NOT NULL,
    harga       NUMERIC(12,2) NOT NULL CHECK (harga >= 0),
    stok        INT NOT NULL DEFAULT 0 CHECK (stok >= 0),
    tipe        VARCHAR(20) NOT NULL CHECK (tipe IN ('MAKANAN','MINUMAN')),
    kategori    VARCHAR(30) NOT NULL,
    level_pedas INT CHECK (level_pedas BETWEEN 0 AND 5),
    porsi       VARCHAR(30),
    ukuran      VARCHAR(30),
    suhu        VARCHAR(20) CHECK (suhu IN ('PANAS','DINGIN')),
    gambar_url  VARCHAR(255),
    tersedia    BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT chk_menu_tipe CHECK (
        (tipe = 'MAKANAN' AND level_pedas IS NOT NULL)
        OR (tipe = 'MINUMAN' AND ukuran IS NOT NULL)
    )
);
CREATE INDEX idx_menu_resto ON menu_item (kode_resto);
CREATE INDEX idx_menu_tersedia ON menu_item (tersedia, stok);
CREATE INDEX idx_menu_kategori ON menu_item (kategori);

CREATE TABLE tambahan (
    id           SERIAL PRIMARY KEY,
    menu_item_id INT NOT NULL REFERENCES menu_item (id) ON DELETE CASCADE,
    nama         VARCHAR(60) NOT NULL,
    harga        NUMERIC(12,2) NOT NULL CHECK (harga >= 0),
    aktif        BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_tambahan_menu ON tambahan (menu_item_id);

CREATE TABLE pengguna (
    id            SERIAL PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama          VARCHAR(100) NOT NULL,
    peran         VARCHAR(20) NOT NULL CHECK (peran IN ('ADMIN','RESTO')),
    kode_resto    VARCHAR(10) REFERENCES restoran (kode_resto),
    aktif         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT chk_pengguna_peran CHECK (
        (peran = 'ADMIN' AND kode_resto IS NULL)
        OR (peran = 'RESTO' AND kode_resto IS NOT NULL)
    )
);
CREATE INDEX idx_pengguna_resto ON pengguna (kode_resto);

CREATE TABLE kiosk (
    id            VARCHAR(20) PRIMARY KEY,
    lokasi        VARCHAR(100) NOT NULL,
    status_online BOOLEAN NOT NULL DEFAULT TRUE,
    versi         VARCHAR(20) NOT NULL DEFAULT '1.0.0',
    last_seen     TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_kiosk_online ON kiosk (status_online);

CREATE TABLE grup_pesanan (
    id             SERIAL PRIMARY KEY,
    nomor_antrean  VARCHAR(10) NOT NULL,
    tanggal        DATE NOT NULL DEFAULT CURRENT_DATE,
    tipe_pesanan   VARCHAR(20) NOT NULL CHECK (tipe_pesanan IN ('MAKAN_DI_SINI','BAWA_PULANG')),
    sumber         VARCHAR(10) NOT NULL CHECK (sumber IN ('KIOSK','MOBILE','KASIR')),
    no_hp          VARCHAR(20),
    kiosk_id       VARCHAR(20) REFERENCES kiosk (id),
    subtotal       NUMERIC(14,2) NOT NULL CHECK (subtotal >= 0),
    pajak          NUMERIC(14,2) NOT NULL CHECK (pajak >= 0),
    total          NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    status_bayar   VARCHAR(20) NOT NULL DEFAULT 'MENUNGGU_BAYAR'
                   CHECK (status_bayar IN ('MENUNGGU_BAYAR','LUNAS')),
    created_at     TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT uq_nomor_antrean_harian UNIQUE (nomor_antrean, tanggal)
);
CREATE INDEX idx_grup_nomor ON grup_pesanan (nomor_antrean);
CREATE INDEX idx_grup_waktu ON grup_pesanan (created_at);
CREATE INDEX idx_grup_bayar ON grup_pesanan (status_bayar);

CREATE TABLE pesanan (
    kode_pesanan VARCHAR(20) PRIMARY KEY,
    grup_id      INT NOT NULL REFERENCES grup_pesanan (id) ON DELETE CASCADE,
    kode_resto   VARCHAR(10) NOT NULL REFERENCES restoran (kode_resto) ON DELETE RESTRICT,
    counter      INT NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'MENUNGGU_BAYAR'
                 CHECK (status IN ('MENUNGGU_BAYAR','BARU','DIPROSES','SIAP','DIAMBIL','DIBATALKAN')),
    created_at   TIMESTAMP NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_pesanan_status ON pesanan (status);
CREATE INDEX idx_pesanan_resto ON pesanan (kode_resto);
CREATE INDEX idx_pesanan_grup ON pesanan (grup_id);
CREATE INDEX idx_pesanan_waktu ON pesanan (created_at);

CREATE TABLE item_pesanan (
    id           SERIAL PRIMARY KEY,
    kode_pesanan VARCHAR(20) NOT NULL REFERENCES pesanan (kode_pesanan) ON DELETE CASCADE,
    menu_item_id INT NOT NULL REFERENCES menu_item (id) ON DELETE RESTRICT,
    jumlah       INT NOT NULL CHECK (jumlah > 0),
    catatan      TEXT,
    harga_satuan NUMERIC(12,2) NOT NULL,
    subtotal     NUMERIC(14,2) NOT NULL
);
CREATE INDEX idx_item_pesanan ON item_pesanan (kode_pesanan);

CREATE TABLE pembayaran (
    id         SERIAL PRIMARY KEY,
    grup_id    INT NOT NULL UNIQUE REFERENCES grup_pesanan (id) ON DELETE CASCADE,
    metode     VARCHAR(20) NOT NULL CHECK (metode IN ('QRIS','KARTU','KASIR')),
    nominal    NUMERIC(14,2) NOT NULL CHECK (nominal >= 0),
    kembalian  NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (kembalian >= 0),
    status     VARCHAR(20) NOT NULL DEFAULT 'LUNAS' CHECK (status IN ('LUNAS','GAGAL')),
    paid_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE notifikasi (
    id           SERIAL PRIMARY KEY,
    kode_pesanan VARCHAR(20) NOT NULL REFERENCES pesanan (kode_pesanan) ON DELETE CASCADE,
    status       VARCHAR(20) NOT NULL,
    kanal        VARCHAR(20) NOT NULL CHECK (kanal IN ('WHATSAPP','DESKTOP','TV','WEB')),
    terkirim     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_notifikasi_pesanan ON notifikasi (kode_pesanan);

CREATE TABLE pencairan (
    id              SERIAL PRIMARY KEY,
    kode_resto      VARCHAR(10) NOT NULL REFERENCES restoran (kode_resto),
    periode_mulai   DATE NOT NULL,
    periode_selesai DATE NOT NULL,
    penjualan       NUMERIC(14,2) NOT NULL CHECK (penjualan >= 0),
    komisi          NUMERIC(14,2) NOT NULL CHECK (komisi >= 0),
    dibayarkan      NUMERIC(14,2) NOT NULL CHECK (dibayarkan >= 0),
    status          VARCHAR(20) NOT NULL DEFAULT 'MENUNGGU'
                    CHECK (status IN ('MENUNGGU','DIPROSES','TERKIRIM')),
    created_at      TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT chk_pencairan_periode CHECK (periode_selesai >= periode_mulai),
    CONSTRAINT chk_pencairan_total CHECK (dibayarkan = penjualan - komisi)
);
CREATE INDEX idx_pencairan_resto ON pencairan (kode_resto);
CREATE INDEX idx_pencairan_status ON pencairan (status);

CREATE OR REPLACE FUNCTION notify_pesanan() RETURNS trigger AS $$
BEGIN
    PERFORM pg_notify('pesanan_channel', json_build_object(
        'kode_pesanan', NEW.kode_pesanan,
        'kode_resto', NEW.kode_resto,
        'status', NEW.status
    )::text);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_pesanan_notify
AFTER INSERT OR UPDATE OF status ON pesanan
FOR EACH ROW EXECUTE FUNCTION notify_pesanan();

CREATE OR REPLACE FUNCTION set_updated_at() RETURNS trigger AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_pesanan_updated
BEFORE UPDATE ON pesanan
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
