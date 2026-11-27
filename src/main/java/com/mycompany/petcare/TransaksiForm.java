package com.mycompany.petcare;

import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TransaksiForm extends JPanel {

    private JTextField txtNamaHewan, txtCatatan, txtJumlahHari, txtTarifDasar;
    private JComboBox<String> cmbJenisHewan, cmbJenisLayanan;
    private JCheckBox chkPotongKuku;
    private JButton btnSimpan, btnCetak;
    private JTable tblTransaksi;
    private DefaultTableModel tableModel;
    private TransaksiDAO transaksiDAO;
    private JTextField txtSearch;
    private JButton btnLogout;
    private JButton btnAbout;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JComboBox<String> cmbMetodeBayar;
    private JTextField txtTanggalJadwal;
    private JComboBox<String> cmbJamJadwal;
    private String currentUsername;
    private String currentRole;

    // Konstruktor tanpa parameter (default guest/USER)
    public TransaksiForm() {
        this("guest", "USER");
    }

    // Konstruktor dengan parameter username dan role dari halaman Login
    public TransaksiForm(String username, String role) {
        this.currentUsername = username;
        this.currentRole = role;
        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);

        // 1. Inisialisasi Spring DAO
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        transaksiDAO = context.getBean(TransaksiDAO.class);

        // 2. Pengaturan Ukuran & Layout JPanel
        setPreferredSize(new Dimension(950, 680));
        setLayout(new BorderLayout(10, 10));

        // Panel Header (Search Bar, Info Akun & Role, About, & Log Out)
        JPanel panelHeader = new JPanel(new BorderLayout(10, 5));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel panelKiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelKiri.add(new JLabel("Cari Nama Hewan:"));
        txtSearch = new JTextField(15);
        panelKiri.add(txtSearch);

        JPanel panelKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel lblRole = new JLabel("User: " + username + " (" + role.toUpperCase() + ")  ");
        lblRole.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnAbout = new JButton("About");
        btnLogout = new JButton("Log Out");
        panelKanan.add(lblRole);
        panelKanan.add(btnAbout);
        panelKanan.add(btnLogout);

        panelHeader.add(panelKiri, BorderLayout.WEST);
        panelHeader.add(panelKanan, BorderLayout.EAST);

        // 3. Panel Input Form (Bagian Atas)
        JPanel panelForm = new JPanel(new GridLayout(10, 2, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder(
                isAdmin ? "Data Transaksi Layanan PetCare (Admin)" : "Form Booking Layanan PetCare"
        ));

        txtNamaHewan = new JTextField();
        cmbJenisHewan = new JComboBox<>(new String[]{"Kucing", "Anjing", "Kelinci"});
        txtCatatan = new JTextField();
        cmbJenisLayanan = new JComboBox<>(new String[]{"Grooming", "Penitipan"});
        chkPotongKuku = new JCheckBox("Tambah Potong Kuku (+Rp 15.000)");
        txtJumlahHari = new JTextField("1");
        txtJumlahHari.setEnabled(false);
        txtTarifDasar = new JTextField();
        cmbMetodeBayar = new JComboBox<>(new String[]{"Tunai (Cash)", "Transfer Bank", "QRIS Statis"});
        txtTanggalJadwal = new JTextField("2026-11-27");
        cmbJamJadwal = new JComboBox<>(new String[]{
            "08:00", "09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00", "17:00"
        });

        panelForm.add(new JLabel("Tanggal Jadwal (YYYY-MM-DD):"));
        panelForm.add(txtTanggalJadwal);
        panelForm.add(new JLabel("Jam Layanan:"));
        panelForm.add(cmbJamJadwal);
        panelForm.add(new JLabel("Metode Pembayaran:"));
        panelForm.add(cmbMetodeBayar);
        panelForm.add(new JLabel("Nama Hewan:"));
        panelForm.add(txtNamaHewan);
        panelForm.add(new JLabel("Jenis Hewan:"));
        panelForm.add(cmbJenisHewan);
        panelForm.add(new JLabel("Catatan Khusus:"));
        panelForm.add(txtCatatan);
        panelForm.add(new JLabel("Jenis Layanan:"));
        panelForm.add(cmbJenisLayanan);
        panelForm.add(new JLabel("Opsi Grooming:"));
        panelForm.add(chkPotongKuku);
        panelForm.add(new JLabel("Jumlah Hari (Penitipan):"));
        panelForm.add(txtJumlahHari);
        panelForm.add(new JLabel("Tarif Dasar (Rp):"));
        panelForm.add(txtTarifDasar);

        // 4. Panel Tombol (Tengah)
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnSimpan = new JButton(isAdmin ? "Simpan Transaksi" : "Booking Sekarang");
        btnCetak = new JButton("Cetak Laporan (JasperReport)");
        panelTombol.add(btnSimpan);
        panelTombol.add(btnCetak);

        // Pembatasan hak akses berdasarkan role
        if (!isAdmin) {
            txtTarifDasar.setText("50000"); // Tarif default Grooming untuk customer
            txtTarifDasar.setEditable(false);
            btnCetak.setVisible(false);
        } else {
            btnCetak.setVisible(true);
        }

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelHeader, BorderLayout.NORTH);
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        // 5. Tabel Data Transaksi / Riwayat Booking (Bagian Bawah)
        String[] kolom = {"ID", "Nama Hewan", "Jenis", "Catatan", "Layanan", "Detail", "Tanggal", "Jam", "Total Biaya", "Pembayaran"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Mencegah edit langsung di sel tabel
            }
        };
        tblTransaksi = new JTable(tableModel);

        // Fitur Search Bar otomatis memfilter tabel
        rowSorter = new TableRowSorter<>(tableModel);
        tblTransaksi.setRowSorter(rowSorter);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String text = txtSearch.getText().trim();
                if (text.isEmpty()) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 1));
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filter();
            }
        });

        // Fitur Page About
        btnAbout.addActionListener(e -> {
            String infoAbout = "=== PETCARE MANAGEMENT SYSTEM ===\n\n"
                    + "Layanan Tersedia:\n"
                    + "- Pet Grooming (Rp 50.000 | Tambah Potong Kuku +Rp 15.000)\n"
                    + "- Penitipan Hewan (Rp 100.000/hari - Kucing, Anjing, Kelinci)\n\n"
                    + "Jam Operasional: 08.00 - 20.00 WIB\n"
                    + "Kontak Pengelola: 0812-3456-7890 (Admin PetCare)";
            JOptionPane.showMessageDialog(this, infoAbout, "About PetCare", JOptionPane.INFORMATION_MESSAGE);
        });

        // Fitur Log Out dengan Pop-up Konfirmasi
        btnLogout.addActionListener(e -> {
            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Apakah Anda yakin ingin keluar (Log Out)?",
                    "Konfirmasi Log Out",
                    JOptionPane.YES_NO_OPTION
            );
            if (konfirmasi == JOptionPane.YES_OPTION) {
                JFrame loginFrame = new JFrame("Login PetCare");
                loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                loginFrame.setContentPane(new LoginForm()); // Sesuaikan jika nama kelas Login berbeda
                loginFrame.pack();
                loginFrame.setLocationRelativeTo(null);
                loginFrame.setVisible(true);

                SwingUtilities.getWindowAncestor(this).dispose();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblTransaksi);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                isAdmin ? "Semua Data Transaksi" : "Riwayat Booking Saya"
        ));
        add(scrollPane, BorderLayout.CENTER);

        // 6. Event Ubah Input Sesuai Jenis Layanan
        cmbJenisLayanan.addActionListener(e -> {
            boolean isGrooming = cmbJenisLayanan.getSelectedItem().equals("Grooming");
            chkPotongKuku.setEnabled(isGrooming);
            txtJumlahHari.setEnabled(!isGrooming);
            if (!isAdmin) {
                txtTarifDasar.setText(isGrooming ? "50000" : "100000");
            }
        });

        // 7. Event Simpan / Booking & Cetak
        btnSimpan.addActionListener(e -> simpanData());
        btnCetak.addActionListener(e -> cetakLaporan());

        // Muat data awal
        loadDataTabel();
    }

    private void simpanData() {
        try {
            String namaHewan = txtNamaHewan.getText().trim();
            String jenisHewan = cmbJenisHewan.getSelectedItem().toString();
            String catatan = txtCatatan.getText().trim();
            String jenisLayanan = cmbJenisLayanan.getSelectedItem().toString();
            double tarifDasar = Double.parseDouble(txtTarifDasar.getText().trim());
            String metodeBayar = cmbMetodeBayar.getSelectedItem().toString();

            if (namaHewan.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama hewan wajib diisi!");
                return;
            }

            String tanggalJadwal = txtTanggalJadwal.getText().trim();
            String jamJadwal = cmbJamJadwal.getSelectedItem().toString();

            if (tanggalJadwal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tanggal jadwal wajib diisi!");
                return;
            }

            // Cek apakah sudah ada jadwal dengan Layanan, Tanggal, dan Jam yang sama (Anti Double Booking)
            for (Transaksi existing : transaksiDAO.getAllTransaksi()) {
                if (existing.getJenisLayanan().equalsIgnoreCase(jenisLayanan)
                        && tanggalJadwal.equals(existing.getTanggalJadwal())
                        && jamJadwal.equals(existing.getJamJadwal())) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Jadwal bentrok! Layanan " + jenisLayanan + " pada " + tanggalJadwal + " jam " + jamJadwal + " sudah terisi.",
                            "Peringatan Double Booking",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
            }

            LayananPetCare layanan;
            String detailLayanan;

            if (jenisLayanan.equals("Grooming")) {
                boolean potongKuku = chkPotongKuku.isSelected();
                layanan = new LayananGrooming("LG", "Grooming", tarifDasar, potongKuku);
                detailLayanan = potongKuku ? "Plus Potong Kuku" : "Grooming Standar";
            } else {
                int hari = Integer.parseInt(txtJumlahHari.getText().trim());
                layanan = new LayananPenitipan("LP", "Penitipan", tarifDasar, hari);
                detailLayanan = hari + " Hari";
            }

            double totalBiaya = layanan.hitungTotalBiaya();

            Transaksi trx = new Transaksi(currentUsername, namaHewan, jenisHewan, catatan, jenisLayanan,
                    detailLayanan, totalBiaya, metodeBayar, tanggalJadwal, jamJadwal);
            transaksiDAO.saveTransaksi(trx);

            JOptionPane.showMessageDialog(this, "Booking / Transaksi berhasil! Total: Rp " + totalBiaya);
            resetForm();
            loadDataTabel();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan Tarif Dasar dan Jumlah Hari diisi angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error simpan: " + ex.getMessage());
        }
    }

    private void loadDataTabel() {
        tableModel.setRowCount(0);
        List<Transaksi> list = transaksiDAO.getAllTransaksi();
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole);

        for (Transaksi t : list) {
            // Jika USER, hanya tampilkan riwayat transaksi milik akun yang sedang login
            if (!isAdmin && !currentUsername.equalsIgnoreCase(t.getUsername())) {
                continue;
            }

            tableModel.addRow(new Object[]{
                t.getIdTransaksi(),
                t.getNamaHewan(),
                t.getJenisHewan(),
                t.getCatatanKhusus(),
                t.getJenisLayanan(),
                t.getDetailLayanan(),
                t.getTanggalJadwal(),
                t.getJamJadwal(),
                t.getTotalBiaya(),
                t.getMetodePembayaran()
            });
        }
    }

    private void resetForm() {
        txtNamaHewan.setText("");
        txtCatatan.setText("");
        txtJumlahHari.setText("1");
        chkPotongKuku.setSelected(false);

        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole);
        if (isAdmin) {
            txtTarifDasar.setText("");
        } else {
            boolean isGrooming = cmbJenisLayanan.getSelectedItem().equals("Grooming");
            txtTarifDasar.setText(isGrooming ? "50000" : "100000");
        }
    }

    private void cetakLaporan() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/petcare",
                    "root", "");
            String reportPath = "src/main/resources/laporan_transaksi.jrxml";

            JasperReport jr = JasperCompileManager.compileReport(reportPath);
            JasperPrint jp = JasperFillManager.fillReport(jr, null, conn);
            JasperViewer.viewReport(jp, false);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
