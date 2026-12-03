package klinik.client.ui;

import klinik.client.KlinikClient;
import klinik.common.*;
import klinik.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    DefaultTableModel mPasien = new DefaultTableModel(new String[]{"ID", "Nama", "NIK", "Tgl Lahir", "Gender", "Telepon", "Darah", "Alergi"}, 0);
    DefaultTableModel mAntrian = new DefaultTableModel(new String[]{"ID", "No", "Pasien", "Dokter", "Tanggal", "Jam", "Keluhan", "Status"}, 0);
    DefaultTableModel mRekam = new DefaultTableModel(new String[]{"ID", "Pasien", "Diagnosa", "Tindakan", "Resep", "Tanggal"}, 0);
    DefaultTableModel mDokter = new DefaultTableModel(new String[]{"ID", "Nama", "Spesialis", "Jadwal", "Status"}, 0);
    DefaultTableModel mObat = new DefaultTableModel(new String[]{"ID", "Nama Obat", "Stok", "Harga"}, 0);
    JTable tPasien = new JTable(mPasien), tAntrian = new JTable(mAntrian), tRekam = new JTable(mRekam), tObat = new JTable(mObat), tDokter = new JTable(mDokter);
    JLabel lblTotalTab = new JLabel("Total Pasien: 0");
    boolean sudahPeringatanStok = false;
    JLabel lblJagaCard = new JLabel("Dokter Jaga: -");
    JLabel tglDash = new JLabel("");
    JLabel lblStokWarning = new JLabel("");
    JLabel lblPendapatan = new JLabel("Pendapatan Hari Ini: Rp 0");
    JTabbedPane tab;
    JLabel lblNextAntrian = new JLabel("Antrian Berikutnya: -");
    JLabel lblHariIni = new JLabel("Hari ini: -");
    JLabel lblTotalPasien = new JLabel("0", SwingConstants.LEFT), lblAntrian = new JLabel("0", SwingConstants.LEFT), lblObat = new JLabel("0", SwingConstants.LEFT), lblDokter = new JLabel("dr. Faisal Mahmuda", SwingConstants.CENTER), lblInfo = new JLabel("", SwingConstants.LEFT), lblRekam = new JLabel("0", SwingConstants.LEFT);

    public MainFrame(String role) {
        try {
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
        } catch (Exception e) {
        }
        setTitle("Klinik - Dashboard (" + role + ")");
        setSize(1100, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        tab = new JTabbedPane();
        // === DASHBOARD PRO ===
        JPanel pDash = new JPanel(new BorderLayout());
        pDash.setBackground(new Color(245, 247, 250));
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(new Color(0, 150, 136));
        head.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel sapaan = new JLabel("Selamat Datang, " + role + " 👋");
        sapaan.setFont(new Font("SansSerif", Font.BOLD, 22));
        sapaan.setForeground(Color.WHITE);
        tglDash = new JLabel("Klinik Sehat Nusantara  •  Pematangsiantar  •  " + java.time.LocalDate.now().toString() + "  •  Dokter Jaga: " + dokterJaga());
        tglDash.setForeground(new Color(220, 255, 250));
        tglDash.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel headKiri = new JPanel();
        headKiri.setLayout(new BoxLayout(headKiri, BoxLayout.Y_AXIS));
        headKiri.setOpaque(false);
        headKiri.add(sapaan);
        headKiri.add(tglDash);
        head.add(headKiri, BorderLayout.WEST);
        JButton bRefDash = new JButton("↻ Refresh");
        bRefDash.setBackground(Color.WHITE);
        bRefDash.setForeground(new Color(0, 150, 136));
        bRefDash.setFont(new Font("SansSerif", Font.BOLD, 12));
        JButton bBackup = new JButton("💾 Backup Semua");
        bBackup.setBackground(new java.awt.Color(63, 81, 181));
        bBackup.setForeground(java.awt.Color.WHITE);
        bBackup.addActionListener(e -> {
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("=== PASIEN ===\n");
                for (int i = 0; i < mPasien.getRowCount(); i++) {
                    for (int j = 0; j < mPasien.getColumnCount(); j++) {
                        sb.append(mPasien.getValueAt(i, j)).append(",");
                    }
                    sb.append("\n");
                }
                sb.append("=== ANTRIAN ===\n");
                for (int i = 0; i < mAntrian.getRowCount(); i++) {
                    for (int j = 0; j < mAntrian.getColumnCount(); j++) {
                        sb.append(mAntrian.getValueAt(i, j)).append(",");
                    }
                    sb.append("\n");
                }
                sb.append("=== REKAM MEDIS ===\n");
                for (int i = 0; i < mRekam.getRowCount(); i++) {
                    for (int j = 0; j < mRekam.getColumnCount(); j++) {
                        sb.append(mRekam.getValueAt(i, j)).append(",");
                    }
                    sb.append("\n");
                }
                sb.append("=== OBAT ===\n");
                for (int i = 0; i < mObat.getRowCount(); i++) {
                    for (int j = 0; j < mObat.getColumnCount(); j++) {
                        sb.append(mObat.getValueAt(i, j)).append(",");
                    }
                    sb.append("\n");
                }
                java.nio.file.Files.write(java.nio.file.Paths.get("Backup-Klinik-" + java.time.LocalDate.now() + ".csv"), sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                JOptionPane.showMessageDialog(this, "Backup berhasil! File: Backup-Klinik-" + java.time.LocalDate.now() + ".csv");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal backup: " + ex.getMessage());
            }
        });
        bRefDash.addActionListener(e -> {
            loadPasien();
            loadAntrian();
            loadRekam();
            loadObat();
            loadDokter();
            updateDashboard();
            tObat.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
                public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                    java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                    try {
                        int stok = (int) mObat.getValueAt(row, 2);
                        if (stok < 60 && !isSelected) {
                            c.setBackground(new java.awt.Color(255, 235, 235));
                            c.setForeground(new java.awt.Color(183, 28, 28));
                        } else if (!isSelected) {
                            c.setBackground(java.awt.Color.WHITE);
                            c.setForeground(java.awt.Color.BLACK);
                        }
                    } catch (Exception ex) {
                    }
                    return c;
                }
            });
        });
        tAntrian.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                try {
                    int modelRow = table.convertRowIndexToModel(row);
                    String st = String.valueOf(mAntrian.getValueAt(modelRow, 7));
                    if (!isSelected) {
                        if (st.equals("Menunggu")) {
                            c.setBackground(new java.awt.Color(255, 243, 205));
                            c.setForeground(new java.awt.Color(133, 100, 4));
                        } else if (st.equals("Dipanggil")) {
                            c.setBackground(new java.awt.Color(207, 232, 255));
                            c.setForeground(new java.awt.Color(13, 71, 161));
                        } else if (st.equals("Selesai")) {
                            c.setBackground(new java.awt.Color(200, 230, 201));
                            c.setForeground(new java.awt.Color(27, 94, 32));
                        } else {
                            c.setBackground(java.awt.Color.WHITE);
                            c.setForeground(java.awt.Color.BLACK);
                        }
                    }
                } catch (Exception ex) {
                }
                return c;
            }
        });
        JPanel headKanan = new JPanel(new FlowLayout());
        headKanan.setOpaque(false);
        headKanan.add(bBackup);
        headKanan.add(bRefDash);
        head.add(headKanan, BorderLayout.EAST);
        pDash.add(head, BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 16));
        cards.setBackground(new Color(245, 247, 250));
        cards.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        cards.add(buatKartuPro("👥", "Total Pasien", lblTotalPasien, "Pasien terdaftar • Klik untuk lihat →", new Color(0, 150, 136), 1));
        cards.add(buatKartuPro("⏳", "Antrian Menunggu", lblAntrian, "Menunggu dipanggil • Klik untuk lihat →", new Color(255, 152, 0), 2));
        cards.add(buatKartuPro("💊", "Obat Stok Menipis", lblObat, "Stok < 60, perlu restock • Klik untuk lihat →", new Color(229, 57, 53), 4));
        cards.add(buatKartuPro("📋", "Total Rekam Medis", lblRekam, "Riwayat pemeriksaan • Klik untuk lihat →", new Color(63, 81, 181), 3));
        JPanel grafikKunjungan = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean isGelap = javax.swing.UIManager.getLookAndFeel().getName().toLowerCase().contains("dark");
                g2.setColor(isGelap ? new Color(30, 30, 30) : new Color(245, 247, 250));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(isGelap ? Color.WHITE : new Color(60, 60, 60));
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString("📊  Grafik Kunjungan 7 Hari Terakhir", 16, 22);
                int[] vals = new int[7];
                String[] labels = new String[7];
                for (int d = 6; d >= 0; d--) {
                    java.time.LocalDate dt = java.time.LocalDate.now().minusDays(d);
                    labels[6 - d] = dt.toString().substring(5);
                    int c = 0;
                    for (int i = 0; i < mAntrian.getRowCount(); i++) {
                        if (String.valueOf(mAntrian.getValueAt(i, 4)).equals(dt.toString())) {
                            c++;
                        }
                    }
                    vals[6 - d] = c;
                }
                int max = 1;
                for (int v : vals) {
                    max = Math.max(max, v);
                }
                int bw = (getWidth() - 40) / 7;
                for (int i = 0; i < 7; i++) {
                    int bh = (int) ((getHeight() - 60) * vals[i] / (double) max * 0.8);
                    int x = 20 + i * bw + 10;
                    int y = getHeight() - 30 - bh;
                    g2.setColor(new Color(0, 150, 136));
                    g2.fillRoundRect(x, y, bw - 20, bh, 8, 8);
                    g2.setColor(isGelap ? Color.WHITE : new Color(60, 60, 60));
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    g2.drawString(String.valueOf(vals[i]), x + (bw - 20) / 2 - 4, y - 6);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                    g2.drawString(labels[i], x, getHeight() - 12);
                }
            }
        };
        grafikKunjungan.setPreferredSize(new Dimension(0, 140));
        grafikKunjungan.setBackground(Color.WHITE);
        JPanel dashTengah = new JPanel(new BorderLayout());
        dashTengah.add(cards, BorderLayout.NORTH);
        dashTengah.add(grafikKunjungan, BorderLayout.CENTER);
        pDash.add(dashTengah, BorderLayout.CENTER);
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        quickPanel.setBackground(new java.awt.Color(245, 247, 250));
        JButton bJumpPasien = new JButton("👥 Lihat Pasien");
        JButton bJumpAnt = new JButton("🎫 Lihat Antrian");
        JButton bJumpRek = new JButton("📋 Lihat Rekam Medis");
        JButton bJumpObat = new JButton("💊 Lihat Obat");
        bJumpPasien.addActionListener(evJ -> tab.setSelectedIndex(1));
        bJumpAnt.addActionListener(evJ2 -> tab.setSelectedIndex(2));
        bJumpRek.addActionListener(evJ3 -> tab.setSelectedIndex(3));
        bJumpObat.addActionListener(evJ4 -> tab.setSelectedIndex(4));
        quickPanel.add(new JLabel("Aksi Cepat:"));
        quickPanel.add(bJumpPasien);
        quickPanel.add(bJumpAnt);
        quickPanel.add(bJumpRek);
        quickPanel.add(bJumpObat);
        pDash.add(quickPanel, BorderLayout.SOUTH);
        quickPanel.add(new JLabel("   |   "));
        lblNextAntrian.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        quickPanel.add(lblNextAntrian);
        quickPanel.add(lblHariIni);
        lblJagaCard.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblJagaCard.setForeground(new java.awt.Color(0, 150, 136));
        quickPanel.add(new JLabel("   |   "));
        quickPanel.add(lblJagaCard);
        lblPendapatan.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblPendapatan.setForeground(new java.awt.Color(46, 125, 50));
        quickPanel.add(new JLabel("   |   "));
        quickPanel.add(lblPendapatan);
        lblStokWarning.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblStokWarning.setForeground(new java.awt.Color(183, 28, 28));
        quickPanel.add(new JLabel("   |   "));
        quickPanel.add(lblStokWarning);
        JPanel bawahDash = new JPanel(new BorderLayout());
        bawahDash.setBackground(Color.WHITE);
        bawahDash.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfo.setForeground(new Color(60, 60, 60));
        JLabel judulInfo = new JLabel("⚠  Perlu Perhatian Hari Ini");
        judulInfo.setFont(new Font("SansSerif", Font.BOLD, 13));
        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setBackground(Color.WHITE);
        infoBox.add(judulInfo);
        infoBox.add(lblInfo);
        bawahDash.add(infoBox, BorderLayout.CENTER);
        JLabel tips = new JLabel("<html><i>Tips: Tambah pasien baru, lalu kembali ke Dashboard dan klik Refresh untuk melihat angka berubah.</i></html>");
        tips.setForeground(Color.GRAY);
        tips.setFont(new Font("SansSerif", Font.ITALIC, 11));
        bawahDash.add(tips, BorderLayout.SOUTH);
        pDash.add(bawahDash, BorderLayout.SOUTH);
        tab.add("0. Dashboard", pDash);

        // ===== PASIEN - FIX SCROLL: form dibungkus JScrollPane biar tombol tidak kepotong =====
        JPanel pPasien = new JPanel(new BorderLayout());
        JPanel f1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nNama = new JTextField(12), nNik = new JTextField(12), nTgl = new JTextField(10), nTelp = new JTextField(10), nAlergi = new JTextField(8);
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        JComboBox<String> cbDarah = new JComboBox<>(new String[]{"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"});
        f1.add(new JLabel("Nama:"));
        f1.add(nNama);
        f1.add(new JLabel("NIK:"));
        f1.add(nNik);
        f1.add(new JLabel("Tgl yyyy-mm-dd:"));
        f1.add(nTgl);
        f1.add(new JLabel("Telp:"));
        f1.add(nTelp);
        f1.add(new JLabel("Gender:"));
        f1.add(cbGender);
        f1.add(new JLabel("Darah:"));
        f1.add(cbDarah);
        f1.add(new JLabel("Alergi:"));
        f1.add(nAlergi);
        JButton bTambah = new JButton("Tambah Pasien"), bRef = new JButton("Refresh"), bHapus = new JButton("Hapus"), bEdit = new JButton("Edit Pasien");
        bEdit.setBackground(new java.awt.Color(255, 152, 0));
        bEdit.setForeground(java.awt.Color.WHITE);
        JButton bBersih = new JButton("Bersihkan Form");
        JTextField txtCari = new JTextField(12);
        JButton bCari = new JButton("Cari"), bRiwayat = new JButton("Riwayat Pasien"), bExport = new JButton("Export Excel");
        JButton bDetail = new JButton("Detail Pasien");
        bDetail.setBackground(new java.awt.Color(0, 150, 136));
        bDetail.setForeground(java.awt.Color.WHITE);
        bCari.setBackground(new java.awt.Color(0, 150, 136));
        bCari.setForeground(java.awt.Color.WHITE);
        bRiwayat.setBackground(new java.awt.Color(63, 81, 181));
        bRiwayat.setForeground(java.awt.Color.WHITE);
        bExport.setBackground(new java.awt.Color(46, 125, 50));
        bExport.setForeground(java.awt.Color.WHITE);
        bCari.addActionListener(e -> {
            String key = txtCari.getText().trim().toLowerCase();
            if (key.isEmpty()) {
                loadPasien();
                return;
            }
            loadPasien();
            for (int i = mPasien.getRowCount() - 1; i >= 0; i--) {
                String nama = String.valueOf(mPasien.getValueAt(i, 1)).toLowerCase();
                String nik = String.valueOf(mPasien.getValueAt(i, 2)).toLowerCase();
                if (!nama.contains(key) && !nik.contains(key)) {
                    mPasien.removeRow(i);
                }
            }
            if (mPasien.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Pasien '" + txtCari.getText() + "' tidak ditemukan!");
            }
        });
        txtCari.addActionListener(e -> bCari.doClick());
        JTextField txtCariDash = new JTextField(14);
        JButton bCariDash = new JButton("🔍 Cari Pasien");
        bCariDash.addActionListener(evCDash -> {
            txtCari.setText(txtCariDash.getText());
            tab.setSelectedIndex(1);
            bCari.doClick();
        });
        txtCariDash.addActionListener(evCDash2 -> bCariDash.doClick());
        headKanan.add(txtCariDash, 0);
        headKanan.add(bCariDash, 1);
        headKanan.revalidate();
        bRiwayat.addActionListener(e -> {
            int row = tPasien.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih dulu pasiennya!");
                return;
            }
            String nama = String.valueOf(mPasien.getValueAt(row, 1));
            StringBuilder sb = new StringBuilder();
            sb.append("RIWAYAT PASIEN: ").append(nama).append("\n\n=== REKAM MEDIS ===\n");
            int hit = 0;
            for (int i = 0; i < mRekam.getRowCount(); i++) {
                if (String.valueOf(mRekam.getValueAt(i, 1)).equals(nama)) {
                    sb.append("- ").append(mRekam.getValueAt(i, 5)).append(" | Diagnosa: ").append(mRekam.getValueAt(i, 2)).append(" | Tindakan: ").append(mRekam.getValueAt(i, 3)).append(" | Resep: ").append(mRekam.getValueAt(i, 4)).append("\n");
                    hit++;
                }
            }
            if (hit == 0) {
                sb.append("Belum ada rekam medis.\n");
            }
            sb.append("\n=== ANTRIAN ===\n");
            hit = 0;
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 2)).equals(nama)) {
                    sb.append("- ").append(mAntrian.getValueAt(i, 4)).append(" ").append(mAntrian.getValueAt(i, 5)).append(" | Dokter: ").append(mAntrian.getValueAt(i, 3)).append(" | Keluhan: ").append(mAntrian.getValueAt(i, 6)).append(" | Status: ").append(mAntrian.getValueAt(i, 7)).append("\n");
                    hit++;
                }
            }
            if (hit == 0) {
                sb.append("Belum ada antrian.\n");
            }
            JTextArea area = new JTextArea(sb.toString());
            area.setEditable(false);
            area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Riwayat - " + nama, JOptionPane.INFORMATION_MESSAGE);
        });
        bExport.addActionListener(e -> {
            try {
                String fileNama = "Data-Pasien-Klinik.csv";
                StringBuilder sb = new StringBuilder();
                sb.append("ID,Nama,NIK,Tgl Lahir,Gender,Telepon,Darah,Alergi\n");
                for (int i = 0; i < mPasien.getRowCount(); i++) {
                    for (int j = 0; j < mPasien.getColumnCount(); j++) {
                        sb.append("\"").append(mPasien.getValueAt(i, j)).append("\",");
                    }
                    sb.append("\n");
                }
                java.nio.file.Files.write(java.nio.file.Paths.get(fileNama), sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                JOptionPane.showMessageDialog(this, "Berhasil export!\nFile: " + fileNama + "\nBuka di Excel, lalu Save As .xlsx kalau mau.");
                java.awt.Desktop.getDesktop().open(new java.io.File(fileNama));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal export: " + ex.getMessage());
            }
        });
        bDetail.addActionListener(ev -> {
            int row = tPasien.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih pasien dulu!");
                return;
            }
            String nama = String.valueOf(mPasien.getValueAt(row, 1));
            int jmlRekam = 0;
            for (int i = 0; i < mRekam.getRowCount(); i++) {
                if (String.valueOf(mRekam.getValueAt(i, 1)).equals(nama)) {
                    jmlRekam++;
                }
            }
            int jmlAnt = 0;
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 2)).equals(nama)) {
                    jmlAnt++;
                }
            }
            String msg = "DETAIL PASIEN\n\nNama: " + nama + "\nNIK: " + mPasien.getValueAt(row, 2) + "\nTgl Lahir: " + mPasien.getValueAt(row, 3) + "\nGender: " + mPasien.getValueAt(row, 4) + "\nTelepon: " + mPasien.getValueAt(row, 5) + "\nGol. Darah: " + mPasien.getValueAt(row, 6) + "\nAlergi: " + mPasien.getValueAt(row, 7) + "\n\nTotal Kunjungan (Antrian): " + jmlAnt + "\nTotal Rekam Medis: " + jmlRekam;
            JOptionPane.showMessageDialog(this, msg);
        });
        f1.add(bTambah);
        f1.add(bEdit);
        f1.add(bRef);
        f1.add(bHapus);
        f1.add(bBersih);
        JPanel f1b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        f1b.setBackground(new java.awt.Color(240, 247, 247));
        f1b.add(new JLabel("Cari Nama / NIK:"));
        f1b.add(txtCari);
        f1b.add(bCari);
        f1b.add(bRiwayat);
        f1b.add(bExport);
        f1b.add(lblTotalTab);
        f1b.add(bDetail);
        JButton bUrut = new JButton("Urutkan A-Z");
        bUrut.addActionListener(evU -> {
            javax.swing.table.TableRowSorter<DefaultTableModel> s = new javax.swing.table.TableRowSorter<>(mPasien);
            s.setSortKeys(java.util.Collections.singletonList(new javax.swing.RowSorter.SortKey(1, javax.swing.SortOrder.ASCENDING)));
            tPasien.setRowSorter(s);
        });
        f1b.add(bUrut);
        JButton bPasienSetia = new JButton("⭐ Pasien Setia (3x+)");
        bPasienSetia.setBackground(new Color(255, 193, 7));
        bPasienSetia.addActionListener(evPS -> {
            java.util.Map<String, Integer> hitung = new java.util.HashMap<>();
            for (int i = 0; i < mRekam.getRowCount(); i++) {
                String nm = String.valueOf(mRekam.getValueAt(i, 1));
                hitung.put(nm, hitung.getOrDefault(nm, 0) + 1);
            }
            StringBuilder sb = new StringBuilder("⭐ PASIEN SETIA (Sudah Berobat 3x atau Lebih)\n\n");
            boolean ada = false;
            for (java.util.Map.Entry<String, Integer> e : hitung.entrySet()) {
                if (e.getValue() >= 3) {
                    sb.append(e.getKey()).append(" - ").append(e.getValue()).append("x berobat\n");
                    ada = true;
                }
            }
            if (!ada) {
                sb.append("Belum ada pasien yang berobat 3x+.\nPasien terbanyak saat ini: ").append(hitung.isEmpty() ? "-" : java.util.Collections.max(hitung.entrySet(), java.util.Map.Entry.comparingByValue()).getKey());
            }
            JOptionPane.showMessageDialog(this, sb.toString());
        });
        f1b.add(bPasienSetia);
        JButton bKartuPasien = new JButton("💳 Cetak Kartu Pasien");
        bKartuPasien.setBackground(new Color(63, 81, 181));
        bKartuPasien.setForeground(Color.WHITE);
        bKartuPasien.addActionListener(evKP -> {
            int r = tPasien.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Pilih pasien dulu!");
                return;
            }
            String nama = String.valueOf(mPasien.getValueAt(r, 1));
            JTextArea aKartu = new JTextArea();
            aKartu.setFont(new Font("Monospaced", Font.BOLD, 13));
            aKartu.setText("KARTU PASIEN - KLINIK SEHAT NUSANTARA\nPematangsiantar\n\nNama    : " + nama + "\nNIK     : " + mPasien.getValueAt(r, 2) + "\nTgl Lahir: " + mPasien.getValueAt(r, 3) + "\nGender  : " + mPasien.getValueAt(r, 4) + "\nTelepon : " + mPasien.getValueAt(r, 5) + "\nGol Darah: " + mPasien.getValueAt(r, 6) + "\nAlergi  : " + mPasien.getValueAt(r, 7) + "\n\nBerlaku seumur hidup. Bawa kartu ini\nsaat berobat. Terima kasih!");
            int pil = JOptionPane.showConfirmDialog(this, new JScrollPane(aKartu), "Kartu Pasien - Klik Yes untuk Cetak", JOptionPane.YES_NO_OPTION);
            if (pil == JOptionPane.YES_OPTION) {
                try {
                    aKartu.print();
                } catch (Exception ex) {
                }
            }
        });
        f1b.add(bKartuPasien);
        JButton bPasienBaruLama = new JButton("🆕 Pasien Baru vs Lama");
        bPasienBaruLama.setBackground(new Color(0, 150, 136));
        bPasienBaruLama.setForeground(Color.WHITE);
        bPasienBaruLama.addActionListener(evBL -> {
            java.util.Map<String, Integer> hitung = new java.util.HashMap<>();
            for (int i = 0; i < mRekam.getRowCount(); i++) {
                String nm = String.valueOf(mRekam.getValueAt(i, 1));
                hitung.put(nm, hitung.getOrDefault(nm, 0) + 1);
            }
            StringBuilder baru = new StringBuilder();
            StringBuilder lama = new StringBuilder();
            int jBaru = 0, jLama = 0;
            for (int i = 0; i < mPasien.getRowCount(); i++) {
                String nm = String.valueOf(mPasien.getValueAt(i, 1));
                int c = hitung.getOrDefault(nm, 0);
                if (c <= 1) {
                    baru.append(nm).append(" (").append(c).append("x)\n");
                    jBaru++;
                } else {
                    lama.append(nm).append(" (").append(c).append("x)\n");
                    jLama++;
                }
            }
            String msg = "🆕 PASIEN BARU vs PASIEN LAMA\n\nPasien Baru (0-1x berobat): " + jBaru + " orang\n" + baru.toString() + "\nPasien Lama (2x+ berobat): " + jLama + " orang\n" + lama.toString();
            JOptionPane.showMessageDialog(this, msg);
        });
        f1b.add(bPasienBaruLama);
        // FIX FILTER DARAH: O harus nemu O+ dan O-, dst - pakai startsWith, bukan equals
        JComboBox<String> cbFilterDarah = new JComboBox<>(new String[]{"Semua Gol Darah", "O", "A", "B", "AB"});
        cbFilterDarah.addActionListener(evFD -> {
            String s = (String) cbFilterDarah.getSelectedItem();
            loadPasien();
            if (!s.equals("Semua Gol Darah")) {
                for (int i = mPasien.getRowCount() - 1; i >= 0; i--) {
                    String darah = String.valueOf(mPasien.getValueAt(i, 6));
                    if (!darah.startsWith(s)) {
                        mPasien.removeRow(i);
                    }
                }
            }
        });
        f1b.add(new JLabel("Filter Darah:"));
        f1b.add(cbFilterDarah);
        // FIX SCROLL UTAMA: topPasien dibungkus JScrollPane vertikal
        JPanel topPasien = new JPanel();
        topPasien.setLayout(new BoxLayout(topPasien, BoxLayout.Y_AXIS));
        topPasien.add(f1);
        topPasien.add(f1b);
        JScrollPane scrollFormPasien = new JScrollPane(topPasien);
        scrollFormPasien.setPreferredSize(new Dimension(0, 185));
        scrollFormPasien.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollFormPasien.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollFormPasien.setBorder(BorderFactory.createTitledBorder("Form Pasien - bisa di-scroll, tombol Tambah tidak kepotong lagi"));
        pPasien.add(scrollFormPasien, BorderLayout.NORTH);
        pPasien.add(new JScrollPane(tPasien), BorderLayout.CENTER);
        bTambah.addActionListener(e -> {
            if (nNama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!");
                return;
            }
            if (nNik.getText().trim().length() != 16) {
                JOptionPane.showMessageDialog(this, "NIK harus 16 angka! Sekarang: " + nNik.getText().trim().length() + " angka.");
                return;
            }
            if (!nTgl.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-mm-dd, contoh: 1996-05-15");
                return;
            }
            if (nTelp.getText().trim().length() < 10) {
                JOptionPane.showMessageDialog(this, "Nomor telepon minimal 10 angka!");
                return;
            }
            String alergi = nAlergi.getText().trim().isEmpty() ? "Tidak ada" : nAlergi.getText().trim();
            for (int i = 0; i < mPasien.getRowCount(); i++) {
                if (String.valueOf(mPasien.getValueAt(i, 2)).equals(nNik.getText().trim())) {
                    JOptionPane.showMessageDialog(this, "NIK sudah terdaftar!\nPasien: " + mPasien.getValueAt(i, 1) + "\nNIK: " + mPasien.getValueAt(i, 2) + "\n\nTidak boleh 1 NIK untuk 2 pasien. Cek lagi NIK-nya!");
                    return;
                }
            }
            Response r = KlinikClient.getInstance().kirim(new Request("ADD_PASIEN", new Pasien(nNama.getText().trim(), nNik.getText().trim(), nTgl.getText().trim(), (String) cbGender.getSelectedItem(), nTelp.getText().trim(), "", (String) cbDarah.getSelectedItem(), alergi)));
            JOptionPane.showMessageDialog(this, r.message);
            loadPasien();
            bBersih.doClick();
        });
        nTelp.addActionListener(e -> bTambah.doClick());
        bEdit.addActionListener(e -> {
            int row = tPasien.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih pasien dulu, lalu ubah di form atas, baru klik Edit!");
                return;
            }
            if (nNama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!");
                return;
            }
            KlinikClient.getInstance().kirim(new Request("DELETE_PASIEN", (int) mPasien.getValueAt(row, 0)));
            String alergi = nAlergi.getText().trim().isEmpty() ? "Tidak ada" : nAlergi.getText().trim();
            for (int i = 0; i < mPasien.getRowCount(); i++) {
                if (String.valueOf(mPasien.getValueAt(i, 2)).equals(nNik.getText().trim())) {
                    JOptionPane.showMessageDialog(this, "NIK sudah terdaftar!\nPasien: " + mPasien.getValueAt(i, 1) + "\nNIK: " + mPasien.getValueAt(i, 2) + "\n\nTidak boleh 1 NIK untuk 2 pasien. Cek lagi NIK-nya!");
                    return;
                }
            }
            Response r = KlinikClient.getInstance().kirim(new Request("ADD_PASIEN", new Pasien(nNama.getText().trim(), nNik.getText().trim(), nTgl.getText().trim(), (String) cbGender.getSelectedItem(), nTelp.getText().trim(), "", (String) cbDarah.getSelectedItem(), alergi)));
            JOptionPane.showMessageDialog(this, "Pasien berhasil diedit!");
            loadPasien();
        });
        tPasien.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tPasien.getSelectedRow() >= 0) {
                int row = tPasien.getSelectedRow();
                nNama.setText(String.valueOf(mPasien.getValueAt(row, 1)));
                nNik.setText(String.valueOf(mPasien.getValueAt(row, 2)));
                nTgl.setText(String.valueOf(mPasien.getValueAt(row, 3)));
                cbGender.setSelectedItem(String.valueOf(mPasien.getValueAt(row, 4)));
                nTelp.setText(String.valueOf(mPasien.getValueAt(row, 5)));
                cbDarah.setSelectedItem(String.valueOf(mPasien.getValueAt(row, 6)));
                String al = String.valueOf(mPasien.getValueAt(row, 7));
                nAlergi.setText(al.equals("Tidak ada") ? "" : al);
            }
        });
        bRef.addActionListener(e -> loadPasien());
        bHapus.addActionListener(e -> {
            int row = tPasien.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih pasien dulu!");
                return;
            }
            String namaDel = String.valueOf(mPasien.getValueAt(row, 1));
            int ok = JOptionPane.showConfirmDialog(this, "Yakin hapus pasien " + namaDel + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            KlinikClient.getInstance().kirim(new Request("DELETE_PASIEN", (int) mPasien.getValueAt(row, 0)));
            loadPasien();
            updateDashboard();
        });
        bBersih.addActionListener(e -> {
            nNama.setText("");
            nNik.setText("");
            nTgl.setText("");
            nTelp.setText("");
            nAlergi.setText("");
            cbGender.setSelectedIndex(0);
            cbDarah.setSelectedIndex(0);
            tPasien.clearSelection();
        });
        tab.add("1. Data Pasien", pPasien);

        // ===== ANTRIAN (sama seperti file lu, tidak diubah) =====
        JPanel pAnt = new JPanel(new BorderLayout());
        JPanel f2 = new JPanel(new FlowLayout());
        JTextField aNo = new JTextField(5), aPasien = new JTextField(12), aDok = new JTextField(12), aTgl = new JTextField(10), aJam = new JTextField(5), aKel = new JTextField(12);
        f2.add(new JLabel("No:"));
        f2.add(aNo);
        f2.add(new JLabel("Pasien:"));
        f2.add(aPasien);
        f2.add(new JLabel("Dokter:"));
        f2.add(aDok);
        f2.add(new JLabel("Tgl:"));
        f2.add(aTgl);
        f2.add(new JLabel("Jam:"));
        f2.add(aJam);
        f2.add(new JLabel("Keluhan:"));
        JCheckBox cbPrioritas = new JCheckBox("⚡ Prioritas (Lansia / Anak / Darurat)");
        cbPrioritas.setBackground(new Color(255, 235, 238));
        f2.add(aKel);
        f2.add(cbPrioritas);
        JButton bAnt = new JButton("Tambah Antrian"), bPanggil = new JButton("Panggil / Dilayani"), bSelesai = new JButton("Selesai"), bRefAnt = new JButton("Refresh Antrian"), bStruk = new JButton("Cetak Struk Antrian");
        JButton bHapusAnt = new JButton("Hapus Antrian");
        bHapusAnt.setBackground(new java.awt.Color(229, 57, 53));
        bHapusAnt.setForeground(java.awt.Color.WHITE);
        JComboBox<String> cbFilterAnt = new JComboBox<>(new String[]{"Semua", "Menunggu", "Dipanggil", "Selesai"});
        JButton bHariIni = new JButton("Hari Ini");
        JButton bBookingBesok = new JButton("Booking Besok");
        bBookingBesok.setBackground(new java.awt.Color(63, 81, 181));
        bBookingBesok.setForeground(java.awt.Color.WHITE);
        bStruk.setBackground(new java.awt.Color(0, 150, 136));
        bStruk.setForeground(java.awt.Color.WHITE);
        bStruk.addActionListener(e -> {
            int row = tAntrian.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih dulu antrian yang mau dicetak struknya!");
                return;
            }
            String no = String.valueOf(mAntrian.getValueAt(row, 1)), namaA = String.valueOf(mAntrian.getValueAt(row, 2)), dokA = String.valueOf(mAntrian.getValueAt(row, 3)), tglA = String.valueOf(mAntrian.getValueAt(row, 4)), jamA = String.valueOf(mAntrian.getValueAt(row, 5)), kelA = String.valueOf(mAntrian.getValueAt(row, 6));
            String html = "<html><body><h2>KLINIK SEHAT NUSANTARA</h2><h1>" + no + "</h1><p>" + namaA + " - " + dokA + " - " + tglA + " " + jamA + " - " + kelA + "</p></body></html>";
            try {
                String f = "Struk-" + no + "-" + namaA.replaceAll(" ", "_") + ".html";
                java.nio.file.Files.write(java.nio.file.Paths.get(f), html.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                java.awt.Desktop.getDesktop().browse(new java.io.File(f).toURI());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal: " + ex.getMessage());
            }
        });
        f2.add(bAnt);
        f2.add(bPanggil);
        f2.add(bSelesai);
        f2.add(bRefAnt);
        f2.add(bHapusAnt);
        f2.add(new JLabel("Filter:"));
        f2.add(cbFilterAnt);
        f2.add(bHariIni);
        f2.add(bStruk);
        f2.add(bBookingBesok);
        JButton bEstimasi = new JButton("⏱ Estimasi Tunggu");
        bEstimasi.setBackground(new Color(255, 152, 0));
        bEstimasi.setForeground(Color.WHITE);
        bEstimasi.addActionListener(evEst -> {
            int r = tAntrian.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Pilih antrian dulu!");
                return;
            }
            int mr = tAntrian.convertRowIndexToModel(r);
            String nama = String.valueOf(mAntrian.getValueAt(mr, 2));
            String no = String.valueOf(mAntrian.getValueAt(mr, 1));
            int posisi = 0;
            for (int i = 0; i <= mr; i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 7)).equals("Menunggu")) {
                    posisi++;
                }
            }
            int menit = posisi * 15;
            JOptionPane.showMessageDialog(this, "⏱ ESTIMASI WAKTU TUNGGU\n\nPasien: " + nama + "\nNo Antrian: " + no + "\nPosisi: Ke-" + posisi + " yang menunggu\nEstimasi: " + menit + " menit lagi");
        });
        f2.add(bEstimasi);
        JButton bPanggilBerikutnya = new JButton("⏭ Panggil Berikutnya");
        bPanggilBerikutnya.setBackground(new Color(0, 150, 136));
        bPanggilBerikutnya.setForeground(Color.WHITE);
        bPanggilBerikutnya.addActionListener(evPB -> {
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 7)).equals("Menunggu")) {
                    tAntrian.setRowSelectionInterval(i, i);
                    updateAntrian("Dipanggil");
                    JOptionPane.showMessageDialog(this, "Memanggil: " + mAntrian.getValueAt(i, 1) + " - " + mAntrian.getValueAt(i, 2));
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Tidak ada antrian Menunggu!");
        });
        f2.add(bPanggilBerikutnya);
        JButton bSelesaikanSemua = new JButton("✅ Selesaikan Semua (Tutup Klinik)");
        bSelesaikanSemua.setBackground(new Color(46, 125, 50));
        bSelesaikanSemua.setForeground(Color.WHITE);
        bSelesaikanSemua.addActionListener(evSS -> {
            String today = java.time.LocalDate.now().toString();
            int hitung = 0;
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 4)).equals(today) && !String.valueOf(mAntrian.getValueAt(i, 7)).equals("Selesai")) {
                    hitung++;
                }
            }
            if (hitung == 0) {
                JOptionPane.showMessageDialog(this, "Tidak ada antrian hari ini yang belum Selesai!");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Selesaikan semua " + hitung + " antrian hari ini?", "Tutup Klinik", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 4)).equals(today) && !String.valueOf(mAntrian.getValueAt(i, 7)).equals("Selesai")) {
                    int idAnt = (int) mAntrian.getValueAt(i, 0);
                    KlinikClient.getInstance().kirim(new Request("UPDATE_ANTRIAN", new String[]{String.valueOf(idAnt), "Selesai"}));
                }
            }
            loadAntrian();
            updateDashboard();
            JOptionPane.showMessageDialog(this, "Tutup klinik berhasil! " + hitung + " antrian diselesaikan.");
        });
        f2.add(bSelesaikanSemua);
        JButton bDaftarAntrianHariIni = new JButton("🖨 Cetak Daftar Hari Ini");
        bDaftarAntrianHariIni.setBackground(new Color(63, 81, 181));
        bDaftarAntrianHariIni.setForeground(Color.WHITE);
        bDaftarAntrianHariIni.addActionListener(evDA -> {
            String today = java.time.LocalDate.now().toString();
            StringBuilder sb = new StringBuilder("DAFTAR ANTRIAN HARI INI\nTanggal: " + today + "\n");
            int no = 1;
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 4)).equals(today)) {
                    sb.append(no++).append(". ").append(mAntrian.getValueAt(i, 1)).append(" - ").append(mAntrian.getValueAt(i, 2)).append("\n");
                }
            }
            JTextArea aDaftar = new JTextArea(sb.toString());
            int pil = JOptionPane.showConfirmDialog(this, new JScrollPane(aDaftar), "Daftar Antrian", JOptionPane.YES_NO_OPTION);
            if (pil == JOptionPane.YES_OPTION) {
                try {
                    aDaftar.print();
                } catch (Exception ex) {
                }
            }
        });
        f2.add(bDaftarAntrianHariIni);
        JButton bUrutPrioritas = new JButton("⚡ Prioritas Duluan");
        bUrutPrioritas.setBackground(new Color(229, 57, 53));
        bUrutPrioritas.setForeground(Color.WHITE);
        bUrutPrioritas.addActionListener(evUP -> {
            javax.swing.table.TableRowSorter<DefaultTableModel> s = new javax.swing.table.TableRowSorter<>(mAntrian);
            s.setSortKeys(java.util.Collections.singletonList(new javax.swing.RowSorter.SortKey(6, javax.swing.SortOrder.DESCENDING)));
            tAntrian.setRowSorter(s);
        });
        f2.add(bUrutPrioritas);
        // FIX SCROLL ANTRIAN juga: f2 dibungkus scroll biar tidak kepotong
        JScrollPane scrollAnt = new JScrollPane(f2);
        scrollAnt.setPreferredSize(new Dimension(0, 150));
        scrollAnt.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        pAnt.add(scrollAnt, BorderLayout.NORTH);
        pAnt.add(new JScrollPane(tAntrian), BorderLayout.CENTER);
        bBookingBesok.addActionListener(evBook -> {
            aTgl.setText(java.time.LocalDate.now().plusDays(1).toString());
            JOptionPane.showMessageDialog(this, "Tanggal antrian diubah ke besok: " + aTgl.getText());
        });
        bAnt.addActionListener(e -> {
            Response r = KlinikClient.getInstance().kirim(new Request("ADD_ANTRIAN", new Antrian(aNo.getText(), aPasien.getText(), aDok.getText(), aTgl.getText(), aJam.getText(), (cbPrioritas.isSelected() ? "[PRIORITAS] " : "") + aKel.getText(), "Menunggu")));
            JOptionPane.showMessageDialog(this, r.message);
            loadAntrian();
        });
        bPanggil.addActionListener(e -> updateAntrian("Dipanggil"));
        bSelesai.addActionListener(e -> updateAntrian("Selesai"));
        bRefAnt.addActionListener(e -> loadAntrian());
        javax.swing.table.TableRowSorter<DefaultTableModel> sorterAnt = new javax.swing.table.TableRowSorter<>(mAntrian);
        tAntrian.setRowSorter(sorterAnt);
        cbFilterAnt.addActionListener(e -> {
            String s = (String) cbFilterAnt.getSelectedItem();
            if (s.equals("Semua")) {
                sorterAnt.setRowFilter(null);
            } else {
                sorterAnt.setRowFilter(javax.swing.RowFilter.regexFilter("^" + s + "$", 7));
            }
        });
        bHariIni.addActionListener(e -> {
            aTgl.setText(java.time.LocalDate.now().toString());
            aJam.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
        });
        bHapusAnt.addActionListener(e -> {
            int row = tAntrian.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih antrian dulu!");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Yakin hapus antrian " + mAntrian.getValueAt(row, 1) + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            KlinikClient.getInstance().kirim(new Request("DELETE_ANTRIAN", (int) mAntrian.getValueAt(row, 0)));
            loadAntrian();
            updateDashboard();
        });
        tab.add("2. Antrian", pAnt);

        // ===== REKAM MEDIS =====
        JPanel pRek = new JPanel(new BorderLayout());
        JPanel f3 = new JPanel(new FlowLayout());
        JTextField rPas = new JTextField(12), rDiag = new JTextField(12), rTind = new JTextField(10), rResep = new JTextField(10), rTgl = new JTextField(10);
        f3.add(new JLabel("Pasien:"));
        f3.add(rPas);
        f3.add(new JLabel("Diagnosa:"));
        f3.add(rDiag);
        f3.add(new JLabel("Tindakan:"));
        f3.add(rTind);
        f3.add(new JLabel("Resep:"));
        f3.add(rResep);
        f3.add(new JLabel("Tgl:"));
        f3.add(rTgl);
        JButton bRek = new JButton("Simpan Rekam Medis"), bRefRek = new JButton("Refresh"), bCetak = new JButton("Cetak / PDF Rekam Medis");
        JButton bHapusRekam = new JButton("Hapus Rekam");
        bHapusRekam.setBackground(new java.awt.Color(229, 57, 53));
        bHapusRekam.setForeground(java.awt.Color.WHITE);
        bCetak.setBackground(new java.awt.Color(0, 150, 136));
        bCetak.setForeground(java.awt.Color.WHITE);
        bCetak.addActionListener(e -> {
            int row = tRekam.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih dulu rekam medis pasien yang mau dicetak!");
                return;
            }
            String nama = String.valueOf(mRekam.getValueAt(row, 1));
            JOptionPane.showMessageDialog(this, "Cetak Rekam Medis untuk: " + nama);
        });
        JButton bSuratSakit = new JButton("📄 Surat Sakit");
        bSuratSakit.setBackground(new Color(255, 152, 0));
        bSuratSakit.setForeground(Color.WHITE);
        bSuratSakit.addActionListener(evSS -> {
            int r = tRekam.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Pilih rekam medis dulu!");
                return;
            }
            JOptionPane.showMessageDialog(this, "Surat Sakit untuk: " + mRekam.getValueAt(r, 1));
        });
        JButton bSuratRujukan = new JButton("📄 Surat Rujukan");
        bSuratRujukan.setBackground(new Color(63, 81, 181));
        bSuratRujukan.setForeground(Color.WHITE);
        bSuratRujukan.addActionListener(evSR -> {
            int r = tRekam.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Pilih rekam medis dulu!");
                return;
            }
            JOptionPane.showMessageDialog(this, "Surat Rujukan untuk: " + mRekam.getValueAt(r, 1));
        });
        f3.add(bRek);
        f3.add(bRefRek);
        f3.add(bHapusRekam);
        f3.add(bCetak);
        f3.add(bSuratSakit);
        f3.add(bSuratRujukan);
        JButton bKontrol = new JButton("📅 Jadwal Kontrol");
        bKontrol.setBackground(new Color(0, 150, 136));
        bKontrol.setForeground(Color.WHITE);
        bKontrol.addActionListener(evK -> {
            int r = tRekam.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Pilih rekam medis dulu!");
                return;
            }
            JOptionPane.showMessageDialog(this, "Jadwal Kontrol untuk: " + mRekam.getValueAt(r, 1) + " - " + java.time.LocalDate.now().plusDays(7));
        });
        f3.add(bKontrol);
        JButton bExportRekam = new JButton("📤 Export Rekam CSV");
        bExportRekam.setBackground(new Color(63, 81, 181));
        bExportRekam.setForeground(Color.WHITE);
        bExportRekam.addActionListener(evER -> {
            try {
                String f = "RekamMedis-" + java.time.LocalDate.now() + ".csv";
                java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(f));
                pw.println("ID,Nama,Diagnosa,Tindakan,Resep,Tanggal");
                for (int i = 0; i < mRekam.getRowCount(); i++) {
                    StringBuilder sb = new StringBuilder();
                    for (int j = 0; j < mRekam.getColumnCount(); j++) {
                        sb.append(String.valueOf(mRekam.getValueAt(i, j)).replace(",", " ")).append(",");
                    }
                    pw.println(sb.toString());
                }
                pw.close();
                JOptionPane.showMessageDialog(this, "Export Rekam berhasil! File: " + f);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal export: " + ex.getMessage());
            }
        });
        f3.add(bExportRekam);
        pRek.add(f3, BorderLayout.NORTH);
        pRek.add(new JScrollPane(tRekam), BorderLayout.CENTER);
        JTextField txtCariRekam = new JTextField(12);
        JButton bCariRekam = new JButton("Cari Rekam");
        bCariRekam.addActionListener(evCR -> {
            String key = txtCariRekam.getText().trim().toLowerCase();
            if (key.isEmpty()) {
                loadRekam();
                return;
            }
            loadRekam();
            for (int i = mRekam.getRowCount() - 1; i >= 0; i--) {
                if (!String.valueOf(mRekam.getValueAt(i, 1)).toLowerCase().contains(key) && !String.valueOf(mRekam.getValueAt(i, 2)).toLowerCase().contains(key)) {
                    mRekam.removeRow(i);
                }
            }
        });
        txtCariRekam.addActionListener(evCR2 -> bCariRekam.doClick());
        f3.add(new JLabel("Cari Pasien / Diagnosa:"));
        f3.add(txtCariRekam);
        f3.add(bCariRekam);
        bRek.addActionListener(e -> {
            Response r = KlinikClient.getInstance().kirim(new Request("ADD_REKAM", new RekamMedis(rPas.getText(), rDiag.getText(), rTind.getText(), rResep.getText(), rTgl.getText())));
            JOptionPane.showMessageDialog(this, r.message);
            loadRekam();
        });
        bRefRek.addActionListener(e -> loadRekam());
        bHapusRekam.addActionListener(e -> {
            int row = tRekam.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih rekam medis dulu!");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Yakin hapus rekam medis " + mRekam.getValueAt(row, 1) + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            KlinikClient.getInstance().kirim(new Request("DELETE_REKAM", (int) mRekam.getValueAt(row, 0)));
            loadRekam();
            updateDashboard();
        });
        tab.add("3. Rekam Medis", pRek);

        // ===== OBAT =====
        JPanel pObat = new JPanel(new BorderLayout());
        JButton bRefObat = new JButton("Refresh Obat");
        JTextField txtCariObat = new JTextField(14);
        JButton bCariObat = new JButton("Cari Obat");
        bCariObat.setBackground(new java.awt.Color(0, 150, 136));
        bCariObat.setForeground(java.awt.Color.WHITE);
        JPanel topObat = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topObat.add(bRefObat);
        topObat.add(new JLabel("Cari Obat:"));
        topObat.add(txtCariObat);
        topObat.add(bCariObat);
        JButton bCekObat = new JButton("⚠ Cek Stok Kritis");
        bCekObat.setBackground(new Color(229, 57, 53));
        bCekObat.setForeground(Color.WHITE);
        bCekObat.addActionListener(evCO -> {
            StringBuilder sb = new StringBuilder("⚠ OBAT STOK KRITIS (Stok < 60)\n\n");
            boolean ada = false;
            for (int i = 0; i < mObat.getRowCount(); i++) {
                int stok = (int) mObat.getValueAt(i, 2);
                if (stok < 60) {
                    sb.append(mObat.getValueAt(i, 1)).append(" - Stok: ").append(stok).append("\n");
                    ada = true;
                }
            }
            if (!ada) {
                sb.append("Semua stok aman!\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString());
        });
        topObat.add(bCekObat);
        JButton bRestock = new JButton("📦 Restock +50");
        bRestock.setBackground(new Color(46, 125, 50));
        bRestock.setForeground(Color.WHITE);
        bRestock.addActionListener(evRS -> {
            int r = tObat.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Pilih obat dulu!");
                return;
            }
            int mr = tObat.convertRowIndexToModel(r);
            int idObat = (int) mObat.getValueAt(mr, 0);
            String namaObat = String.valueOf(mObat.getValueAt(mr, 1));
            int stokLama = (int) mObat.getValueAt(mr, 2);
            int hargaObat = (int) mObat.getValueAt(mr, 3);
            String inp = JOptionPane.showInputDialog(this, "Restock " + namaObat + " - Stok: " + stokLama, "50");
            if (inp == null) {
                return;
            }
            try {
                int tambah = Integer.parseInt(inp.trim());
                KlinikClient.getInstance().kirim(new Request("DELETE_OBAT", idObat));
                KlinikClient.getInstance().kirim(new Request("ADD_OBAT", new Obat(namaObat, stokLama + tambah, hargaObat)));
                loadObat();
                updateDashboard();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Jumlah harus angka!");
            }
        });
        topObat.add(bRestock);
        JButton bNilaiStok = new JButton("💰 Nilai Total Stok");
        bNilaiStok.setBackground(new Color(103, 58, 183));
        bNilaiStok.setForeground(Color.WHITE);
        bNilaiStok.addActionListener(evNS -> {
            long total = 0;
            for (int i = 0; i < mObat.getRowCount(); i++) {
                total += (long) (int) mObat.getValueAt(i, 2) * (int) mObat.getValueAt(i, 3);
            }
            JOptionPane.showMessageDialog(this, "💰 NILAI TOTAL STOK OBAT\nTotal: Rp " + total);
        });
        topObat.add(bNilaiStok);
        pObat.add(topObat, BorderLayout.NORTH);
        pObat.add(new JScrollPane(tObat), BorderLayout.CENTER);
        JTextField txtObatNama = new JTextField(12), txtObatStok = new JTextField(5), txtObatHarga = new JTextField(7);
        JButton bTambahObat = new JButton("Tambah Obat");
        bTambahObat.setBackground(new java.awt.Color(46, 125, 50));
        bTambahObat.setForeground(java.awt.Color.WHITE);
        topObat.add(new JLabel("Nama Obat:"));
        topObat.add(txtObatNama);
        topObat.add(new JLabel("Stok:"));
        topObat.add(txtObatStok);
        topObat.add(new JLabel("Harga:"));
        topObat.add(txtObatHarga);
        topObat.add(bTambahObat);
        JButton bHapusObat = new JButton("Hapus Obat");
        bHapusObat.setBackground(new java.awt.Color(229, 57, 53));
        bHapusObat.setForeground(java.awt.Color.WHITE);
        topObat.add(bHapusObat);
        bCariObat.addActionListener(e -> {
            String key = txtCariObat.getText().trim().toLowerCase();
            if (key.isEmpty()) {
                loadObat();
                return;
            }
            loadObat();
            for (int i = mObat.getRowCount() - 1; i >= 0; i--) {
                if (!String.valueOf(mObat.getValueAt(i, 1)).toLowerCase().contains(key)) {
                    mObat.removeRow(i);
                }
            }
        });
        bTambahObat.addActionListener(evObat -> {
            try {
                if (txtObatNama.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nama obat tidak boleh kosong!");
                    return;
                }
                int stok = Integer.parseInt(txtObatStok.getText().trim());
                int harga = Integer.parseInt(txtObatHarga.getText().trim());
                Response r = KlinikClient.getInstance().kirim(new Request("ADD_OBAT", new Obat(txtObatNama.getText().trim(), stok, harga)));
                JOptionPane.showMessageDialog(this, r.message);
                loadObat();
                updateDashboard();
                txtObatNama.setText("");
                txtObatStok.setText("");
                txtObatHarga.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Stok dan Harga harus angka!");
            }
        });
        bHapusObat.addActionListener(evHO -> {
            int row = tObat.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih obat dulu!");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Yakin hapus obat " + mObat.getValueAt(row, 1) + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            KlinikClient.getInstance().kirim(new Request("DELETE_OBAT", (int) mObat.getValueAt(row, 0)));
            loadObat();
            updateDashboard();
        });
        txtCariObat.addActionListener(e -> bCariObat.doClick());
        bRefObat.addActionListener(e -> loadObat());
        tab.add("4. Data Obat", pObat);

        if (role.equals("Dokter")) {
            bHapus.setEnabled(false);
            bAnt.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Login sebagai Dokter: Hapus Pasien & Tambah Antrian dinonaktifkan");
        }
        if (role.equals("Resepsionis")) {
            bRek.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Login sebagai Resepsionis: Rekam Medis hanya bisa dilihat");
        }

        setLayout(new java.awt.BorderLayout());
        JPanel topBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        JLabel lblJam = new JLabel();
        lblJam.setFont(new java.awt.Font("Monospaced", java.awt.Font.BOLD, 13));
        new javax.swing.Timer(1000, evJam -> lblJam.setText("🕐 " + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + "  |  " + java.time.LocalDate.now().toString() + "  ")).start();
        topBar.add(lblJam);
        topBar.add(new JLabel("Login sebagai: " + role + "  "));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            int pilih = JOptionPane.showConfirmDialog(this, "Yakin mau logout dan ganti user?", "Logout", JOptionPane.YES_NO_OPTION);
            if (pilih == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        JButton btnModeMalam = new JButton("🌙 Mode Malam");
        btnModeMalam.addActionListener(evMode -> {
            try {
                boolean gelap = btnModeMalam.getText().contains("Malam");
                if (gelap) {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
                    btnModeMalam.setText("☀ Mode Terang");
                } else {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
                    btnModeMalam.setText("🌙 Mode Malam");
                }
                javax.swing.SwingUtilities.updateComponentTreeUI(this);
            } catch (Exception ex) {
            }
        });
        topBar.add(btnModeMalam);
        JButton btnPanduan = new JButton("❓ Panduan");
        btnPanduan.addActionListener(evPan -> {
            String panduan = "❓ PANDUAN APLIKASI - KLINIK SEHAT NUSANTARA\n\n1. Dashboard: Lihat Total Pasien, Antrian, Obat, Grafik 7 Hari.\n2. Data Pasien: Tambah pasien (NIK 16 angka, tidak boleh duplikat), Edit, Hapus, Detail, Kartu Pasien.\n3. Antrian: Tambah antrian, Prioritas, Panggil Berikutnya, Estimasi Tunggu.\n4. Rekam Medis: Simpan diagnosa, Surat Sakit, Surat Rujukan.\n5. Data Obat: Cek Stok Kritis, Restock, Nilai Total Stok.\n";
            JTextArea aPan = new JTextArea(panduan);
            aPan.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(aPan), "Panduan", JOptionPane.INFORMATION_MESSAGE);
        });
        topBar.add(btnPanduan);
        topBar.add(btnLogout);
        final long[] lastActivity = new long[]{System.currentTimeMillis()};
        java.awt.Toolkit.getDefaultToolkit().addAWTEventListener(evIdle -> {
            if (evIdle instanceof java.awt.event.MouseEvent || evIdle instanceof java.awt.event.KeyEvent) {
                lastActivity[0] = System.currentTimeMillis();
            }
        }, java.awt.AWTEvent.KEY_EVENT_MASK | java.awt.AWTEvent.MOUSE_EVENT_MASK | java.awt.AWTEvent.MOUSE_MOTION_EVENT_MASK);
        javax.swing.Timer timerSesi = new javax.swing.Timer(60000, evSesi -> {
            if (System.currentTimeMillis() - lastActivity[0] > 15 * 60 * 1000) {
                ((javax.swing.Timer) evSesi.getSource()).stop();
                JOptionPane.showMessageDialog(this, "Sesi habis! 15 menit tidak ada aktivitas.");
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        timerSesi.start();
        add(topBar, java.awt.BorderLayout.NORTH);

        JPanel pLap = new JPanel(new BorderLayout());
        JTextArea areaLap = new JTextArea();
        areaLap.setEditable(false);
        areaLap.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        JButton bLap = new JButton("Tampilkan Laporan");
        bLap.setBackground(new java.awt.Color(63, 81, 181));
        bLap.setForeground(java.awt.Color.WHITE);
        bLap.addActionListener(evLap -> {
            StringBuilder sb = new StringBuilder();
            sb.append("LAPORAN KLINIK SEHAT NUSANTARA\nTanggal: ").append(java.time.LocalDate.now()).append("\nDokter Jaga: ").append(dokterJaga()).append("\n\nTotal Pasien: ").append(mPasien.getRowCount()).append("\nTotal Antrian: ").append(mAntrian.getRowCount()).append("\nTotal Rekam Medis: ").append(mRekam.getRowCount()).append("\nTotal Dokter: ").append(mDokter.getRowCount()).append("\n");
            areaLap.setText(sb.toString());
        });
        JPanel topLap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topLap.add(bLap);
        JButton bCetakLaporan = new JButton("🖨 Cetak Laporan");
        bCetakLaporan.setBackground(new java.awt.Color(0, 150, 136));
        bCetakLaporan.setForeground(java.awt.Color.WHITE);
        bCetakLaporan.addActionListener(evCetak -> {
            try {
                if (areaLap.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Klik Tampilkan Laporan dulu!");
                    return;
                }
                areaLap.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal cetak: " + ex.getMessage());
            }
        });
        topLap.add(bCetakLaporan);
        pLap.add(topLap, BorderLayout.NORTH);
        pLap.add(new JScrollPane(areaLap), BorderLayout.CENTER);
        tab.add("5. Laporan", pLap);

        if (role.equalsIgnoreCase("dokter")) {
            bHapus.setEnabled(false);
            bHapus.setToolTipText("Dokter tidak boleh hapus pasien");
        }
        if (role.equalsIgnoreCase("resepsionis")) {
            bHapusRekam.setEnabled(false);
        }
        if (role.equalsIgnoreCase("dokter") || role.equalsIgnoreCase("resepsionis")) {
            bHapusAnt.setEnabled(false);
        }
        new javax.swing.Timer(30000, evTimer -> {
            loadPasien();
            loadAntrian();
            loadRekam();
            loadObat();
            loadDokter();
            updateDashboard();
        }).start();

        JPanel pDokter = new JPanel(new BorderLayout());
        JPanel fDok = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtDokNama = new JTextField(12), txtDokSpes = new JTextField(10), txtDokJadwal = new JTextField(10);
        JComboBox<String> cbDokStatus = new JComboBox<>(new String[]{"Aktif", "Tidak Aktif"});
        JButton bTambahDok = new JButton("Tambah Dokter");
        bTambahDok.setBackground(new java.awt.Color(0, 150, 136));
        bTambahDok.setForeground(java.awt.Color.WHITE);
        fDok.add(new JLabel("Nama:"));
        fDok.add(txtDokNama);
        fDok.add(new JLabel("Spesialis:"));
        fDok.add(txtDokSpes);
        fDok.add(new JLabel("Jadwal:"));
        fDok.add(txtDokJadwal);
        fDok.add(new JLabel("Status:"));
        fDok.add(cbDokStatus);
        fDok.add(bTambahDok);
        JButton bRefDok = new JButton("Refresh Dokter");
        fDok.add(bRefDok);
        pDokter.add(fDok, BorderLayout.NORTH);
        pDokter.add(new JScrollPane(tDokter), BorderLayout.CENTER);
        tab.add("6. Data Dokter", pDokter);
        JButton bHapusDok = new JButton("Hapus Dokter");
        bHapusDok.setBackground(new java.awt.Color(229, 57, 53));
        bHapusDok.setForeground(java.awt.Color.WHITE);
        fDok.add(bHapusDok);
        JTextField txtCariDok = new JTextField(10);
        JButton bCariDok = new JButton("Cari Dokter");
        fDok.add(new JLabel("Cari:"));
        fDok.add(txtCariDok);
        fDok.add(bCariDok);
        JButton bDokHariIni = new JButton("Dokter Hari Ini");
        bDokHariIni.setBackground(new java.awt.Color(255, 152, 0));
        bDokHariIni.setForeground(java.awt.Color.WHITE);
        fDok.add(bDokHariIni);
        bTambahDok.addActionListener(evDok -> {
            if (txtDokNama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama dokter tidak boleh kosong!");
                return;
            }
            Response rDok = KlinikClient.getInstance().kirim(new Request("ADD_DOKTER", new Dokter(txtDokNama.getText().trim(), txtDokSpes.getText().trim(), txtDokJadwal.getText().trim(), (String) cbDokStatus.getSelectedItem())));
            JOptionPane.showMessageDialog(this, rDok.message);
            loadDokter();
            txtDokNama.setText("");
            txtDokSpes.setText("");
            txtDokJadwal.setText("");
        });
        bCariDok.addActionListener(evCD -> {
            String key = txtCariDok.getText().trim().toLowerCase();
            if (key.isEmpty()) {
                loadDokter();
                return;
            }
            loadDokter();
            for (int i = mDokter.getRowCount() - 1; i >= 0; i--) {
                if (!String.valueOf(mDokter.getValueAt(i, 1)).toLowerCase().contains(key)) {
                    mDokter.removeRow(i);
                }
            }
        });
        txtCariDok.addActionListener(evCD2 -> bCariDok.doClick());
        bDokHariIni.addActionListener(evDH -> {
            String hari = hariIniNama();
            if (hari.equals("Minggu")) {
                JOptionPane.showMessageDialog(this, "Hari ini Minggu - Klinik Tutup, hanya piket!");
                return;
            }
            loadDokter();
            for (int i = mDokter.getRowCount() - 1; i >= 0; i--) {
                if (!String.valueOf(mDokter.getValueAt(i, 3)).contains(hari)) {
                    mDokter.removeRow(i);
                }
            }
            if (mDokter.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Tidak ada dokter jadwal " + hari + "!");
            }
        });
        JButton bJadwalMingguan = new JButton("📅 Jadwal Mingguan");
        bJadwalMingguan.setBackground(new Color(103, 58, 183));
        bJadwalMingguan.setForeground(Color.WHITE);
        fDok.add(bJadwalMingguan);
        bJadwalMingguan.addActionListener(evJM -> {
            String[] hari = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
            StringBuilder sb = new StringBuilder("📅 JADWAL DOKTER MINGGUAN\n\n");
            for (String h : hari) {
                sb.append(h).append(" : ");
                java.util.List<String> list = new java.util.ArrayList<>();
                for (int i = 0; i < mDokter.getRowCount(); i++) {
                    if (String.valueOf(mDokter.getValueAt(i, 3)).contains(h)) {
                        list.add(String.valueOf(mDokter.getValueAt(i, 1)));
                    }
                }
                sb.append(list.isEmpty() ? "- Libur -" : String.join(", ", list)).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString());
        });
        bHapusDok.addActionListener(evHD -> {
            int row = tDokter.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih dokter dulu!");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Yakin hapus dokter " + mDokter.getValueAt(row, 1) + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            KlinikClient.getInstance().kirim(new Request("DELETE_DOKTER", (int) mDokter.getValueAt(row, 0)));
            loadDokter();
        });
        bRefDok.addActionListener(evDok2 -> loadDokter());

        // ===== KASIR =====
        JPanel pKasir = new JPanel(new BorderLayout());
        JPanel fKas = new JPanel(new java.awt.GridBagLayout());
        fKas.setBackground(Color.WHITE);
        fKas.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.insets = new java.awt.Insets(6, 6, 6, 6);
        gbc.anchor = java.awt.GridBagConstraints.WEST;
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        JTextField txtBiaya = new JTextField(16), txtBayar = new JTextField(16), txtKembalian = new JTextField(16);
        txtKembalian.setEditable(false);
        JComboBox<String> cbKasPasien = new JComboBox<>();
        cbKasPasien.setPreferredSize(new Dimension(260, 32));
        JComboBox<String> cbLayanan = new JComboBox<>(new String[]{"Periksa Umum - Rp 50.000", "Periksa Gigi - Rp 100.000", "Periksa + Obat - Rp 150.000", "Konsultasi - Rp 30.000"});
        JComboBox<String> cbMetode = new JComboBox<>(new String[]{"💵 Tunai", "📱 QRIS", "🏦 Transfer Bank"});
        JButton bHitung = new JButton("💰  Hitung Kembalian");
        bHitung.setBackground(new java.awt.Color(46, 125, 50));
        bHitung.setForeground(java.awt.Color.WHITE);
        JButton bCetakStrukKasir = new JButton("🖨  Cetak Struk Kasir");
        JButton bRefreshKasPasien = new JButton("↻ Refresh");
        bRefreshKasPasien.addActionListener(evRK -> {
            cbKasPasien.removeAllItems();
            java.util.Set<String> sudah = new java.util.LinkedHashSet<>();
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                String item = String.valueOf(mAntrian.getValueAt(i, 1)) + " - " + String.valueOf(mAntrian.getValueAt(i, 2));
                if (sudah.add(item)) {
                    cbKasPasien.addItem(item);
                }
            }
            if (cbKasPasien.getItemCount() == 0) {
                for (int i = 0; i < mPasien.getRowCount(); i++) {
                    cbKasPasien.addItem(String.valueOf(mPasien.getValueAt(i, 1)));
                }
            }
        });
        gbc.gridx = 0;
        gbc.gridy = 0;
        fKas.add(new JLabel("Pasien (dari Antrian)"), gbc);
        gbc.gridx = 1;
        fKas.add(cbKasPasien, gbc);
        gbc.gridx = 2;
        fKas.add(bRefreshKasPasien, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        fKas.add(new JLabel("Layanan"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        fKas.add(cbLayanan, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 2;
        fKas.add(new JLabel("Biaya (Rp)"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        fKas.add(txtBiaya, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 3;
        fKas.add(new JLabel("Bayar (Rp)"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        fKas.add(txtBayar, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 4;
        fKas.add(new JLabel("Metode Pembayaran"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        fKas.add(cbMetode, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 5;
        fKas.add(new JLabel("Kembalian (Rp)"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        fKas.add(txtKembalian, gbc);
        gbc.gridwidth = 1;
        JPanel btnKasir = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnKasir.setOpaque(false);
        btnKasir.add(bHitung);
        btnKasir.add(Box.createHorizontalStrut(10));
        btnKasir.add(bCetakStrukKasir);
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        fKas.add(btnKasir, gbc);
        gbc.gridwidth = 1;
        JTextArea areaKasir = new JTextArea();
        areaKasir.setEditable(false);
        areaKasir.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        JPanel kasirBawah = new JPanel(new BorderLayout());
        kasirBawah.setBorder(BorderFactory.createTitledBorder("Struk Kasir"));
        kasirBawah.add(new JScrollPane(areaKasir), BorderLayout.CENTER);
        DefaultListModel<String> modelRiwayatKasir = new DefaultListModel<>();
        JList<String> listRiwayatKasir = new JList<>(modelRiwayatKasir);
        JPanel panelRiwayat = new JPanel(new BorderLayout());
        panelRiwayat.setBorder(BorderFactory.createTitledBorder("Riwayat Transaksi Hari Ini"));
        panelRiwayat.add(new JScrollPane(listRiwayatKasir), BorderLayout.CENTER);
        JLabel lblTotalKasir = new JLabel("Total Hari Ini: Rp 0");
        panelRiwayat.add(lblTotalKasir, BorderLayout.SOUTH);
        kasirBawah.add(panelRiwayat, BorderLayout.EAST);
        JPanel pKasirAtas = new JPanel(new BorderLayout());
        pKasirAtas.add(fKas, BorderLayout.CENTER);
        pKasir.add(pKasirAtas, BorderLayout.NORTH);
        pKasir.add(kasirBawah, BorderLayout.CENTER);
        tab.add("7. Kasir", pKasir);
        cbMetode.addActionListener(evMet -> {
            if (!String.valueOf(cbMetode.getSelectedItem()).contains("Tunai")) {
                txtBayar.setText(txtBiaya.getText());
                txtKembalian.setText("0");
            }
        });
        cbLayanan.addActionListener(evLay -> {
            String s = (String) cbLayanan.getSelectedItem();
            if (s.contains("150.000")) {
                txtBiaya.setText("150000");
            } else if (s.contains("100.000")) {
                txtBiaya.setText("100000");
            } else if (s.contains("50.000")) {
                txtBiaya.setText("50000");
            } else {
                txtBiaya.setText("30000");
            }
        });
        bHitung.addActionListener(evHit -> {
            try {
                int biaya = Integer.parseInt(txtBiaya.getText().trim());
                int bayar = Integer.parseInt(txtBayar.getText().trim());
                if (bayar < biaya) {
                    JOptionPane.showMessageDialog(this, "Uang bayar kurang!");
                    return;
                }
                int kembali = bayar - biaya;
                txtKembalian.setText(String.valueOf(kembali));
                areaKasir.setText("STRUK KASIR\nPasien: " + cbKasPasien.getSelectedItem() + "\nLayanan: " + cbLayanan.getSelectedItem() + "\nBiaya: Rp " + biaya + "\nBayar: Rp " + bayar + "\nKembalian: Rp " + kembali + "\nMetode: " + cbMetode.getSelectedItem());
                modelRiwayatKasir.addElement(cbKasPasien.getSelectedItem() + " | Rp " + biaya);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Biaya dan Bayar harus angka!");
            }
        });
        txtBayar.addActionListener(evEnterKasir -> bHitung.doClick());
        bCetakStrukKasir.addActionListener(evCS -> {
            try {
                if (areaKasir.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Hitung dulu!");
                    return;
                }
                areaKasir.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal cetak: " + ex.getMessage());
            }
        });

        // ===== ARSIP =====
        JPanel pArsip = new JPanel(new BorderLayout());
        DefaultTableModel mArsip = new DefaultTableModel(new String[]{"Nama", "Dokter", "Tanggal", "Jam", "Keluhan", "Status"}, 0);
        JTable tArsip = new JTable(mArsip);
        JLabel lblArsip = new JLabel("Arsip: Pasien yang sudah Selesai / Sudah Bayar.");
        JPanel topArsip = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bRefreshArsip = new JButton("↻ Refresh Arsip");
        bRefreshArsip.setBackground(new Color(0, 150, 136));
        bRefreshArsip.setForeground(Color.WHITE);
        Runnable isiArsip = () -> {
            mArsip.setRowCount(0);
            for (int i = 0; i < mAntrian.getRowCount(); i++) {
                if (String.valueOf(mAntrian.getValueAt(i, 7)).equals("Selesai")) {
                    mArsip.addRow(new Object[]{mAntrian.getValueAt(i, 2), mAntrian.getValueAt(i, 3), mAntrian.getValueAt(i, 4), mAntrian.getValueAt(i, 5), mAntrian.getValueAt(i, 6), "Selesai - Sudah Bayar"});
                }
            }
            lblArsip.setText("Arsip: " + mArsip.getRowCount() + " pasien sudah Selesai.");
        };
        bRefreshArsip.addActionListener(evRA -> {
            loadAntrian();
            isiArsip.run();
        });
        topArsip.add(bRefreshArsip);
        topArsip.add(lblArsip);
        pArsip.add(topArsip, BorderLayout.NORTH);
        pArsip.add(new JScrollPane(tArsip), BorderLayout.CENTER);
        tab.add("8. Arsip", pArsip);
        isiArsip.run();

        // ===== SIDEBAR =====
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(13, 71, 101));
        sidebar.setPreferredSize(new Dimension(248, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        JLabel logoSidebar = new JLabel("🏥  Klinik Sehat");
        logoSidebar.setFont(new Font("SansSerif", Font.BOLD, 22));
        logoSidebar.setForeground(Color.WHITE);
        logoSidebar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subSidebar = new JLabel("Nusantara  •  Siantar");
        subSidebar.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subSidebar.setForeground(new Color(180, 220, 230));
        subSidebar.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] menuNama = {"🏠  Dashboard", "👥  Data Pasien", "🎫  Antrian", "📋  Rekam Medis", "💊  Data Obat", "📊  Laporan", "👨⚕  Data Dokter", "💰  Kasir", "🗄  Arsip"};
        java.util.List<JButton> menuBtns = new java.util.ArrayList<>();
        for (int mi = 0; mi < menuNama.length; mi++) {
            JButton mb = new JButton(menuNama[mi]);
            mb.setAlignmentX(Component.LEFT_ALIGNMENT);
            mb.setMaximumSize(new Dimension(216, 56));
            mb.setPreferredSize(new Dimension(216, 56));
            mb.setFont(new Font("SansSerif", Font.BOLD, 15));
            mb.setForeground(Color.WHITE);
            mb.setBackground(mi == 0 ? new Color(0, 150, 136) : new Color(13, 71, 101));
            mb.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            mb.setHorizontalAlignment(SwingConstants.LEFT);
            mb.setFocusPainted(false);
            final int idxFinal = mi;
            mb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            mb.addActionListener(evMenu -> {
                tab.setSelectedIndex(idxFinal);
                for (JButton b : menuBtns) {
                    b.setBackground(new Color(13, 71, 101));
                }
                mb.setBackground(new Color(0, 150, 136));
            });
            menuBtns.add(mb);
            sidebar.add(mb);
            sidebar.add(Box.createVerticalStrut(10));
        }
        sidebar.add(Box.createVerticalGlue());
        JLabel footSidebar = new JLabel("<html><div style='color:#B0D8E0;font-size:11px;'>v16 Modern UI<br/>dr. Faisal Mahmuda<br/>SIP: 4451234567</div></html>");
        footSidebar.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footSidebar);
        add(sidebar, java.awt.BorderLayout.WEST);
        JPanel headSidebar = new JPanel(new BorderLayout(6, 0));
        headSidebar.setOpaque(false);
        headSidebar.setMaximumSize(new Dimension(216, 44));
        headSidebar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel logoBox = new JPanel();
        logoBox.setOpaque(false);
        logoBox.setLayout(new BoxLayout(logoBox, BoxLayout.Y_AXIS));
        logoBox.add(logoSidebar);
        logoBox.add(subSidebar);
        JButton btnPanah = new JButton("◀");
        btnPanah.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnPanah.setForeground(Color.WHITE);
        btnPanah.setBackground(new Color(0, 150, 136));
        btnPanah.setFocusPainted(false);
        btnPanah.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        btnPanah.setPreferredSize(new Dimension(36, 32));
        headSidebar.add(logoBox, BorderLayout.CENTER);
        headSidebar.add(btnPanah, BorderLayout.EAST);
        sidebar.add(headSidebar, 0);
        sidebar.add(Box.createVerticalStrut(18), 1);
        String[] menuLengkap = menuNama.clone();
        String[] menuIkon = {"🏠", "👥", "🎫", "📋", "💊", "📊", "👨⚕", "💰", "🗄"};
        final boolean[] sidebarKecil = {false};
        btnPanah.addActionListener(evP -> {
            sidebarKecil[0] = !sidebarKecil[0];
            if (sidebarKecil[0]) {
                sidebar.setPreferredSize(new Dimension(84, 0));
                btnPanah.setText("▶");
                logoBox.setVisible(false);
                for (int k = 0; k < menuBtns.size(); k++) {
                    JButton bk = menuBtns.get(k);
                    bk.setText(menuIkon[k]);
                    bk.setMaximumSize(new Dimension(56, 56));
                    bk.setPreferredSize(new Dimension(56, 56));
                    bk.setFont(new Font("SansSerif", Font.PLAIN, 22));
                    bk.setHorizontalAlignment(SwingConstants.CENTER);
                }
                footSidebar.setVisible(false);
            } else {
                sidebar.setPreferredSize(new Dimension(248, 0));
                btnPanah.setText("◀");
                logoBox.setVisible(true);
                for (int k = 0; k < menuBtns.size(); k++) {
                    JButton bk = menuBtns.get(k);
                    bk.setText(menuLengkap[k]);
                    bk.setMaximumSize(new Dimension(216, 56));
                    bk.setPreferredSize(new Dimension(216, 56));
                    bk.setFont(new Font("SansSerif", Font.BOLD, 15));
                    bk.setHorizontalAlignment(SwingConstants.LEFT);
                }
                footSidebar.setVisible(true);
            }
            sidebar.revalidate();
            sidebar.repaint();
            revalidate();
            repaint();
        });
        tab.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected int calculateTabAreaHeight(int tabPlacement, int horizRunCount, int maxTabHeight) {
                return 0;
            }

            @Override
            protected void paintTabArea(java.awt.Graphics g, int tabPlacement, int selectedIndex) {
            }

            @Override
            protected void paintTab(java.awt.Graphics g, int tabPlacement, java.awt.Rectangle[] rects, int tabIndex, java.awt.Rectangle iconRect, java.awt.Rectangle textRect) {
            }
        });
        tab.setBorder(BorderFactory.createEmptyBorder());
        java.util.function.Consumer<Integer> kunciTab = (idxTab) -> {
            try {
                tab.setEnabledAt(idxTab, false);
                JButton b = menuBtns.get(idxTab);
                b.setEnabled(false);
                b.setText(b.getText() + "  🔒");
            } catch (Exception ex) {
            }
        };
        if (role.equalsIgnoreCase("dokter")) {
            kunciTab.accept(7);
            kunciTab.accept(4);
        }
        if (role.equalsIgnoreCase("kasir")) {
            kunciTab.accept(3);
            kunciTab.accept(4);
            kunciTab.accept(6);
            kunciTab.accept(5);
        }
        if (role.equalsIgnoreCase("resepsionis")) {
            kunciTab.accept(7);
            kunciTab.accept(5);
        }
        if (role.equalsIgnoreCase("perawat") || role.equalsIgnoreCase("apoteker")) {
            kunciTab.accept(7);
        }
        if (role.equalsIgnoreCase("admin")) {
            JButton bKelolaUser = new JButton("👤  Kelola User");
            bKelolaUser.setAlignmentX(Component.LEFT_ALIGNMENT);
            bKelolaUser.setMaximumSize(new Dimension(216, 56));
            bKelolaUser.setPreferredSize(new Dimension(216, 56));
            bKelolaUser.setFont(new Font("SansSerif", Font.BOLD, 15));
            bKelolaUser.setForeground(Color.WHITE);
            bKelolaUser.setBackground(new Color(103, 58, 183));
            bKelolaUser.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            bKelolaUser.setHorizontalAlignment(SwingConstants.LEFT);
            bKelolaUser.setFocusPainted(false);
            bKelolaUser.setCursor(new Cursor(Cursor.HAND_CURSOR));
            bKelolaUser.addActionListener(evUser -> JOptionPane.showMessageDialog(this, "KELOLA USER - 5 ORANG\n1. Faisal Mahmuda (faisal) - Admin + Dokter\n2. Anggun (anggun) - Dokter\n3. Evi (evi) - Kasir\n4. Clarensia (clarensia) - Resepsionis\n5. Armina (armina) - Perawat"));
            sidebar.add(bKelolaUser);
            sidebar.add(Box.createVerticalStrut(6));
        }
        if (!role.equalsIgnoreCase("admin")) {
            bHapus.setEnabled(false);
            bHapus.setToolTipText("Hanya Admin yang boleh hapus pasien");
        }
        tab.addChangeListener(evTab -> {
            if (tab.getSelectedIndex() == 7) {
                cbKasPasien.removeAllItems();
                java.util.Set<String> sudah2 = new java.util.LinkedHashSet<>();
                for (int i = 0; i < mAntrian.getRowCount(); i++) {
                    String item = String.valueOf(mAntrian.getValueAt(i, 1)) + " - " + String.valueOf(mAntrian.getValueAt(i, 2));
                    if (sudah2.add(item)) {
                        cbKasPasien.addItem(item);
                    }
                }
                if (cbKasPasien.getItemCount() == 0) {
                    for (int i = 0; i < mPasien.getRowCount(); i++) {
                        cbKasPasien.addItem(String.valueOf(mPasien.getValueAt(i, 1)));
                    }
                }
            }
        });
        add(tab, java.awt.BorderLayout.CENTER);
        // FIX: Pasang sorter biar header tabel Pasien / Rekam / Obat / Dokter bisa diklik buat urut
        javax.swing.table.TableRowSorter<DefaultTableModel> sorterPasien = new javax.swing.table.TableRowSorter<>(mPasien);
        tPasien.setRowSorter(sorterPasien);
        javax.swing.table.TableRowSorter<DefaultTableModel> sorterRekam = new javax.swing.table.TableRowSorter<>(mRekam);
        tRekam.setRowSorter(sorterRekam);
        javax.swing.table.TableRowSorter<DefaultTableModel> sorterObat = new javax.swing.table.TableRowSorter<>(mObat);
        tObat.setRowSorter(sorterObat);
        javax.swing.table.TableRowSorter<DefaultTableModel> sorterDokter = new javax.swing.table.TableRowSorter<>(mDokter);
        tDokter.setRowSorter(sorterDokter);
        loadPasien();
        loadAntrian();
        loadRekam();
        loadObat();
        loadDokter();
        updateDashboard();
        JLabel statusBar = new JLabel("  Klinik Sehat Nusantara  |  dr. Faisal Mahmuda  |  SIP: 4451234567  |  Data tersimpan di Server + MySQL");
        statusBar.setForeground(java.awt.Color.GRAY);
        add(statusBar, java.awt.BorderLayout.SOUTH);
        tObat.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                try {
                    int stok = (int) mObat.getValueAt(row, 2);
                    if (stok < 60 && !isSelected) {
                        c.setBackground(new java.awt.Color(255, 235, 235));
                        c.setForeground(new java.awt.Color(183, 28, 28));
                    } else if (!isSelected) {
                        c.setBackground(java.awt.Color.WHITE);
                        c.setForeground(java.awt.Color.BLACK);
                    }
                } catch (Exception e) {
                }
                return c;
            }
        });
    }

    JPanel buatKartuPro(String ikon, String judul, JLabel nilai, String sub, Color warna, int tujuanTab) {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 8, 22, 22);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 22, 22);
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        atas.setOpaque(false);
        JLabel lIkon = new JLabel(ikon);
        lIkon.setFont(new Font("SansSerif", Font.PLAIN, 22));
        lIkon.setForeground(warna);
        JPanel bulat = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 30));
                g2.fillOval(0, 0, 48, 48);
                super.paintComponent(g);
            }
        };
        bulat.setOpaque(false);
        bulat.setPreferredSize(new Dimension(48, 48));
        bulat.setLayout(new GridBagLayout());
        bulat.add(lIkon);
        atas.add(bulat);
        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(new Font("SansSerif", Font.BOLD, 13));
        lJudul.setForeground(new Color(60, 60, 60));
        nilai.setFont(new Font("SansSerif", Font.BOLD, 34));
        nilai.setForeground(warna);
        JLabel lSub = new JLabel(sub);
        lSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lSub.setForeground(new Color(130, 130, 130));
        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.add(Box.createVerticalStrut(10));
        tengah.add(lJudul);
        tengah.add(nilai);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(lSub);
        JPanel garis = new JPanel();
        garis.setBackground(warna);
        garis.setPreferredSize(new Dimension(56, 4));
        garis.setMaximumSize(new Dimension(56, 4));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(garis);
        p.add(atas, BorderLayout.NORTH);
        p.add(tengah, BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        p.setCursor(new Cursor(Cursor.HAND_CURSOR));
        p.setToolTipText("Klik untuk buka " + judul);
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                p.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
            }

            public void mouseClicked(java.awt.event.MouseEvent e) {
                tab.setSelectedIndex(tujuanTab);
            }
        });
        return p;
    }

    String hariIniNama() {
        String[] hari = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
        return hari[java.time.LocalDate.now().getDayOfWeek().getValue() % 7];
    }

    String dokterJaga() {
        if (hariIniNama().equals("Minggu")) {
            return "Klinik Tutup - Hanya Piket";
        }
        if (mDokter.getRowCount() == 0) {
            return "dr. Faisal Mahmuda";
        }
        String hari = hariIniNama();
        java.util.List<String> cocok = new java.util.ArrayList<>();
        for (int i = 0; i < mDokter.getRowCount(); i++) {
            String jadwal = String.valueOf(mDokter.getValueAt(i, 3));
            if (jadwal.contains(hari)) {
                cocok.add(String.valueOf(mDokter.getValueAt(i, 1)) + " - " + mDokter.getValueAt(i, 2));
            }
        }
        if (!cocok.isEmpty()) {
            return cocok.get(0);
        }
        int idx = java.time.LocalDate.now().getDayOfYear() % mDokter.getRowCount();
        return String.valueOf(mDokter.getValueAt(idx, 1)) + " - " + mDokter.getValueAt(idx, 2);
    }

    void updateDashboard() {
        lblJagaCard.setText("Dokter Jaga Hari Ini (" + hariIniNama() + "): " + dokterJaga());
        tglDash.setText("Klinik Sehat Nusantara  •  Pematangsiantar  •  " + java.time.LocalDate.now().toString() + "  •  Dokter Jaga: " + dokterJaga() + " (Rotasi)");
        lblTotalPasien.setText(String.valueOf(mPasien.getRowCount()));
        lblTotalTab.setText("Total Pasien: " + mPasien.getRowCount() + "  |  Total Rekam: " + mRekam.getRowCount() + "  |  Antrian Menunggu: " + mAntrian.getRowCount());
        int menunggu = 0;
        for (int i = 0; i < mAntrian.getRowCount(); i++) {
            if (String.valueOf(mAntrian.getValueAt(i, 7)).equals("Menunggu")) {
                menunggu++;
            }
        }
        lblAntrian.setText(String.valueOf(menunggu));
        int habis = 0;
        StringBuilder namaHabis = new StringBuilder();
        for (int i = 0; i < mObat.getRowCount(); i++) {
            int stok = (int) mObat.getValueAt(i, 2);
            if (stok < 60) {
                habis++;
                namaHabis.append(mObat.getValueAt(i, 1)).append(" (").append(stok).append("), ");
            }
        }
        lblObat.setText(String.valueOf(habis));
        lblRekam.setText(String.valueOf(mRekam.getRowCount()));
        lblInfo.setText("Obat perlu restock: " + (namaHabis.length() > 0 ? namaHabis.toString() : "Tidak ada - stok aman"));
        String next = "-";
        for (int i = 0; i < mAntrian.getRowCount(); i++) {
            if (String.valueOf(mAntrian.getValueAt(i, 7)).equals("Menunggu")) {
                next = mAntrian.getValueAt(i, 1) + " - " + mAntrian.getValueAt(i, 2) + " - " + mAntrian.getValueAt(i, 6);
                break;
            }
        }
        lblNextAntrian.setText("Antrian Berikutnya: " + next);
        int hariIni = 0, hariSelesai = 0;
        String today = java.time.LocalDate.now().toString();
        for (int i = 0; i < mAntrian.getRowCount(); i++) {
            if (String.valueOf(mAntrian.getValueAt(i, 4)).equals(today)) {
                hariIni++;
                if (String.valueOf(mAntrian.getValueAt(i, 7)).equals("Selesai")) {
                    hariSelesai++;
                }
            }
        }
        lblHariIni.setText("Hari ini: " + hariIni + " Antrian, " + hariSelesai + " Selesai");
        lblPendapatan.setText("Pendapatan Hari Ini: Rp " + (hariSelesai * 50000) + " (" + hariSelesai + " pasien Selesai x Rp 50.000)");
        lblStokWarning.setText(habis > 0 ? "⚠ " + habis + " Obat Stok Menipis! Cek Tab Obat" : "✅ Stok Obat Aman");
        if (habis > 0 && !sudahPeringatanStok) {
            sudahPeringatanStok = true;
            JOptionPane.showMessageDialog(this, "⚠ Ada " + habis + " obat stok menipis (< 60)!\n" + namaHabis.toString() + "\nSegera restock ya!");
        }
    }

    void updateAntrian(String st) {
        int viewRow = tAntrian.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih antrian dulu!");
            return;
        }
        int row = tAntrian.convertRowIndexToModel(viewRow);
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih antrian dulu!");
            return;
        }
        KlinikClient.getInstance().kirim(new Request("UPDATE_ANTRIAN", new String[]{String.valueOf(mAntrian.getValueAt(row, 0)), st}));
        loadAntrian();
    }

    void loadDokter() {
        try {
            Response r = KlinikClient.getInstance().kirim(new Request("GET_DOKTER", null));
            mDokter.setRowCount(0);
            List<Dokter> l = (List<Dokter>) r.data;
            if (l != null) {
                for (Dokter d : l) {
                    mDokter.addRow(new Object[]{d.id, d.nama, d.spesialis, d.jadwal, d.status});
                }
            }
        } catch (Exception e) {
        }
    }

    void loadPasien() {
        Response r = KlinikClient.getInstance().kirim(new Request("GET_PASIEN", null));
        mPasien.setRowCount(0);
        List<Pasien> l = (List<Pasien>) r.data;
        if (l != null) {
            for (Pasien p : l) {
                mPasien.addRow(new Object[]{p.id, p.nama, p.nik, p.tglLahir, p.gender, p.telepon, p.darah, p.alergi});
            }
        }
    }

    void loadAntrian() {
        Response r = KlinikClient.getInstance().kirim(new Request("GET_ANTRIAN", null));
        mAntrian.setRowCount(0);
        List<Antrian> l = (List<Antrian>) r.data;
        if (l != null) {
            for (Antrian a : l) {
                mAntrian.addRow(new Object[]{a.id, a.noAntrian, a.namaPasien, a.dokter, a.tanggal, a.jam, a.keluhan, a.status});
            }
        }
    }

    void loadRekam() {
        Response r = KlinikClient.getInstance().kirim(new Request("GET_REKAM", null));
        mRekam.setRowCount(0);
        List<RekamMedis> l = (List<RekamMedis>) r.data;
        if (l != null) {
            for (RekamMedis x : l) {
                mRekam.addRow(new Object[]{x.id, x.namaPasien, x.diagnosa, x.tindakan, x.resep, x.tanggal});
            }
        }
    }

    void loadObat() {
        Response r = KlinikClient.getInstance().kirim(new Request("GET_OBAT", null));
        mObat.setRowCount(0);
        List<Obat> l = (List<Obat>) r.data;
        if (l != null) {
            for (Obat o : l) {
                mObat.addRow(new Object[]{o.id, o.nama, o.stok, o.harga});
            }
        }
    }
}
