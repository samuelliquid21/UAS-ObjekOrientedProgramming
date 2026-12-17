package com.mallfood.view;

import com.mallfood.repository.AdminOperasionalRepository;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.sql.SQLException;

class AdminOperasionalPanel extends JPanel {
    private final AdminOperasionalRepository repository = new AdminOperasionalRepository();
    private final String halaman;
    private final JTextField awal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(),10);
    private final JTextField akhir = new JTextField(LocalDate.now().toString(),10);
    private final JTable tabel = new JTable();
    private final JLabel info = new JLabel(" ");
    private final JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));

    AdminOperasionalPanel(String halaman) {
        super(new BorderLayout(8,8));
        this.halaman=halaman;
        setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        JPanel atas=new JPanel(new GridLayout(0,1));
        if(!halaman.equals("Kiosk")) {
            JPanel filter=new JPanel(new FlowLayout(FlowLayout.LEFT));
            filter.add(new JLabel("Periode (YYYY-MM-DD)"));
            filter.add(awal);
            filter.add(new JLabel("sampai"));
            filter.add(akhir);
            atas.add(filter);
        }
        atas.add(aksi);
        tombol("Muat ulang",this::muat);
        if(halaman.equals("Kiosk")) {
            tombol("Tambah kiosk",()->edit(true));
            tombol("Edit kiosk",()->edit(false));
        } else if(halaman.equals("Pencairan")) {
            tombol("Buat untuk periode",()->{
                int jumlah=repository.buatPencairan(tanggal(awal),tanggal(akhir));
                muat();
                if (jumlah == 0) {
                    String pesan = "Tidak ada pencairan baru. Tidak ada penjualan yang memenuhi syarat "
                            + "atau periode yang dipilih tumpang tindih dengan pencairan yang sudah ada.";
                    info.setText("Tidak ada pencairan baru.");
                    JOptionPane.showMessageDialog(this, pesan, "Pencairan",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    info.setText(jumlah + " pencairan dibuat. Restoran dengan periode tumpang tindih dilewati.");
                }
            });
            tombol("Lanjutkan status",()->{
                int baris=pilihan();
                if(JOptionPane.showConfirmDialog(this,"Lanjutkan status pencairan #"+nilai(baris,0)+"?","Konfirmasi",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
                repository.lanjutkan(Integer.parseInt(nilai(baris,0)),nilai(baris,7));
                muat();
            });
        }
        tabel.setRowHeight(28);
        add(atas,BorderLayout.NORTH);
        add(new JScrollPane(tabel),BorderLayout.CENTER);
        add(info,BorderLayout.SOUTH);
    }

    private LocalDate tanggal(JTextField field) {
        try {return LocalDate.parse(field.getText().trim());}
        catch(java.time.format.DateTimeParseException e){throw new IllegalArgumentException("Gunakan format tanggal YYYY-MM-DD.");}
    }

    interface Aksi {void run() throws SQLException;}
    private void tombol(String nama,Aksi kerja) {
        JButton b=new JButton(nama);
        b.addActionListener(e->jalankan(kerja));
        aksi.add(b);
    }

    private void jalankan(Aksi kerja) {
        try { kerja.run(); }
        catch (IllegalArgumentException e) {
            info.setText(e.getMessage());
            if (!halaman.equals("Kiosk")) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Periksa masukan",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            info.setText(e.getMessage());
        }
    }

    void buka(){jalankan(this::muat);}

    private void muat() throws SQLException {
        String[] kolom;
        java.util.List<Object[]> rows;
        switch(halaman) {
            case "Kiosk" -> {
                kolom=new String[]{"ID","Lokasi","Online","Versi","Terakhir aktif"};
                rows=repository.kiosk();
            }
            case "Pencairan" -> {
                kolom=new String[]{"ID","Resto","Mulai","Selesai","Penjualan (Rp)","Komisi (Rp)","Dibayarkan (Rp)","Status"};
                rows=repository.pencairan();
            }
            default -> {
                kolom=new String[]{"Restoran","Transaksi","Penjualan (Rp)"};
                rows=repository.laporan(tanggal(awal),tanggal(akhir));
            }
        }
        tabel.setModel(new DefaultTableModel(rows.toArray(new Object[0][]),kolom){
            @Override public boolean isCellEditable(int r,int c){return false;}
        });
        info.setText(rows.size()+" baris");
    }

    private int pilihan() {
        int i=tabel.getSelectedRow();
        if(i<0) throw new IllegalArgumentException("Pilih satu baris terlebih dahulu.");
        return i;
    }
    private String nilai(int r,int c){return String.valueOf(tabel.getValueAt(r,c));}

    private void edit(boolean baru) throws SQLException {
        int i=baru ? -1 : pilihan();
        JTextField id=new JTextField(baru?"":nilai(i,0));
        id.setEditable(baru);
        JTextField lokasi=new JTextField(baru?"":nilai(i,1));
        JCheckBox online=new JCheckBox("Online",baru || Boolean.parseBoolean(nilai(i,2)));
        JTextField versi=new JTextField(baru?"1.0.0":nilai(i,3));
        Object[] fields={"ID",id,"Lokasi",lokasi,online,"Versi",versi};
        while (true) {
            int pilihanSimpan = JOptionPane.showConfirmDialog(this, fields, "Data kiosk",
                    JOptionPane.OK_CANCEL_OPTION);
            if (pilihanSimpan != JOptionPane.OK_OPTION) return;
            if (!lokasi.getText().isBlank()) break;

            JOptionPane.showMessageDialog(this, "Lokasi kiosk wajib diisi.",
                    "Data kiosk belum lengkap", JOptionPane.WARNING_MESSAGE);
        }
        repository.simpanKiosk(baru,id.getText().trim(),lokasi.getText().trim(),online.isSelected(),versi.getText().trim());
        muat();
    }
}
