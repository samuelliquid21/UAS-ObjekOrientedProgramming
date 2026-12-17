package com.mallfood.repository;

import com.mallfood.model.Pencairan;
import com.mallfood.model.enums.StatusPencairan;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;

public class AdminOperasionalRepository {
    private static final String PENJUALAN = """
        SELECT p.kode_resto, count(distinct p.kode_pesanan) transaksi, sum(i.subtotal) bruto
        FROM pesanan p JOIN grup_pesanan g ON g.id=p.grup_id
        JOIN item_pesanan i USING(kode_pesanan)
        WHERE g.status_bayar='LUNAS' AND p.status <> 'DIBATALKAN'
          AND p.created_at >= ? AND p.created_at < ?
        GROUP BY p.kode_resto
        """;

    private PreparedStatement prepare(Connection c, String sql, Object... args) throws SQLException {
        PreparedStatement stmt = c.prepareStatement(sql);
        for (int i=0; i<args.length; i++) stmt.setObject(i+1,args[i]);
        return stmt;
    }

    private List<Object[]> rows(String sql, Object... args) throws SQLException {
        try (Connection c=KoneksiDb.getConnection(); PreparedStatement s=prepare(c,sql,args);
             ResultSet rs=s.executeQuery()) {
            List<Object[]> result=new ArrayList<>();
            while (rs.next()) {
                Object[] row=new Object[rs.getMetaData().getColumnCount()];
                for(int i=0;i<row.length;i++) row[i]=rs.getObject(i+1);
                result.add(row);
            }
            return result;
        }
    }

    public List<Object[]> kiosk() throws SQLException {
        return rows("SELECT id,lokasi,status_online,versi,last_seen FROM kiosk ORDER BY id");
    }

    public void simpanKiosk(boolean baru,String id,String lokasi,boolean online,String versi) throws SQLException {
        if (id.isBlank() || lokasi.isBlank() || versi.isBlank()) throw new IllegalArgumentException("Lengkapi ID, lokasi, dan versi.");
        String sql=baru ? "INSERT INTO kiosk(lokasi,status_online,versi,id) VALUES(?,?,?,?)"
                        : "UPDATE kiosk SET lokasi=?,status_online=?,versi=? WHERE id=?";
        try(Connection c=KoneksiDb.getConnection(); PreparedStatement s=prepare(c,sql,lokasi,online,versi,id)) {
            if(s.executeUpdate()!=1) throw new SQLException("Kiosk tidak ditemukan.");
        }
    }

    public List<Object[]> laporan(LocalDate awal,LocalDate akhir) throws SQLException {
        cekPeriode(awal,akhir);
        return rows(PENJUALAN+" ORDER BY p.kode_resto",awal,akhir.plusDays(1));
    }

    private void cekPeriode(LocalDate awal,LocalDate akhir) {
        if(akhir.isBefore(awal)) throw new IllegalArgumentException("Tanggal akhir mendahului tanggal awal.");
    }

    public List<Object[]> pencairan() throws SQLException {
        return rows("SELECT id,kode_resto,periode_mulai,periode_selesai,penjualan,komisi,dibayarkan,status FROM pencairan ORDER BY id DESC");
    }

    public int buatPencairan(LocalDate awal,LocalDate akhir) throws SQLException {
        cekPeriode(awal,akhir);
        try(Connection c=KoneksiDb.getConnection()) {
            c.setAutoCommit(false);
            try(Statement lock=c.createStatement()) {
                lock.execute("LOCK TABLE pencairan IN SHARE ROW EXCLUSIVE MODE");
                String sql="SELECT s.* FROM ("+PENJUALAN+") s WHERE bruto>0 AND NOT EXISTS "
                    +"(SELECT 1 FROM pencairan d WHERE d.kode_resto=s.kode_resto AND d.periode_mulai<=? AND d.periode_selesai>=?)";
                int count=0;
                try(PreparedStatement query=prepare(c,sql,awal,akhir.plusDays(1),akhir,awal);
                    ResultSet rs=query.executeQuery()) {
                    while(rs.next()) {
                        String kode=rs.getString("kode_resto");
                        BigDecimal bruto=rs.getBigDecimal("bruto");
                        Pencairan p=new Pencairan(0,kode,awal,akhir,bruto,StatusPencairan.MENUNGGU);
                        try(PreparedStatement insert=prepare(c,"INSERT INTO pencairan(kode_resto,periode_mulai,periode_selesai,penjualan,komisi,dibayarkan) VALUES(?,?,?,?,?,?)",
                                kode,awal,akhir,bruto,p.hitungKomisi(),p.hitungDibayarkan())) {
                            count+=insert.executeUpdate();
                        }
                    }
                }
                c.commit();
                return count;
            } catch(SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void lanjutkan(int id,String status) throws SQLException {
        String tujuan=switch(status) {
            case "MENUNGGU" -> "DIPROSES";
            case "DIPROSES" -> "TERKIRIM";
            default -> throw new IllegalArgumentException("Pencairan sudah selesai.");
        };
        try(Connection c=KoneksiDb.getConnection(); PreparedStatement s=prepare(c,"UPDATE pencairan SET status=? WHERE id=? AND status=?",tujuan,id,status)) {
            if(s.executeUpdate()!=1) throw new SQLException("Status telah berubah. Muat ulang tabel.");
        }
    }
}
