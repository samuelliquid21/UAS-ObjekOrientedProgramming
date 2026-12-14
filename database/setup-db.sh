#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

DB_USER="sardenggan"
DB_PASS="sardenggan"
DB_NAME="mallfood_db"

echo ">> [1/4] Membuat role '$DB_USER' (butuh password sudo kamu)..."
sudo -u postgres psql -v ON_ERROR_STOP=1 <<SQL
DO \$\$ BEGIN
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = '$DB_USER') THEN
    CREATE ROLE $DB_USER LOGIN PASSWORD '$DB_PASS' SUPERUSER;
  ELSE
    ALTER ROLE $DB_USER LOGIN PASSWORD '$DB_PASS' SUPERUSER;
  END IF;
END \$\$;
SQL

echo ">> [2/4] Membuat database '$DB_NAME'..."
sudo -u postgres createdb -O "$DB_USER" "$DB_NAME" 2>/dev/null || echo "   (database sudah ada, lanjut)"

echo ">> [3/4] Memuat schema.sql..."
export PGPASSWORD="$DB_PASS"
psql -h localhost -U "$DB_USER" -d "$DB_NAME" -v ON_ERROR_STOP=1 -q -f schema.sql

echo ">> [4/4] Memuat seed.sql..."
psql -h localhost -U "$DB_USER" -d "$DB_NAME" -v ON_ERROR_STOP=1 -q -f seed.sql

echo
echo ">> SELESAI. Ringkasan isi database:"
psql -h localhost -U "$DB_USER" -d "$DB_NAME" -tAc \
  "SELECT 'restoran='||count(*) FROM restoran UNION ALL SELECT 'menu_item='||count(*) FROM menu_item UNION ALL SELECT 'pengguna='||count(*) FROM pengguna UNION ALL SELECT 'grup_pesanan='||count(*) FROM grup_pesanan;"
