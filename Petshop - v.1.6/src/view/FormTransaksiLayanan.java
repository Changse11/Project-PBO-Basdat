package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.*;
import model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import util.IDGenerator;
import util.TableIconUtils;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */
//Styling + Logic
public class FormTransaksiLayanan extends javax.swing.JPanel {

    private javax.swing.JPopupMenu popupMenu;
    private javax.swing.JList<String> suggestionList;
    private javax.swing.DefaultListModel<String> listModel;

    private List<Layanan> daftarLayananDb;
    private List<Pelanggan> daftarPelangganDb;
    private List<Hewan> daftarHewanDb;

    private BigDecimal totalAmount;

    private void clearTextFields() {
        textFieldIDTLayanan.setText("");
        textFieldIDTransaksi.setText("");
        textFieldIDLayanan.setText("");
        textFieldIDHewan.setText("");
    }

    public FormTransaksiLayanan() {
        initComponents();
        setupSuggestionPopup();
        setupTableColumns();
        setupTableActions();
        setupBayarListener();
        setupButtonListeners();
        totalAmount = BigDecimal.ZERO;
        loadAllData();
        TableIconUtils.applyIconColumn(tableTransaksiLayanan, 8, "resources/images/icon_delete.svg", 16);

        setupAutoCompleteFields();
        String idTLayananAwal = IDGenerator.generateIdTransaksiLayanan();
        if (idTLayananAwal != null) {
            textFieldIDTLayanan.setText(idTLayananAwal);
        } else {
            textFieldIDTLayanan.setText("Error: Cek koneksi DB");
        }
    }

    private void loadAllData() {
        loadLayananData();
        loadPelangganData();
        loadHewanData();
    }

    private void setupButtonListeners() {
        btnTambah.addActionListener(e -> tambahLayananKeTable());
        btnBatal.addActionListener(e -> clearTextFields());
    }

    private void loadLayananData() {
        try {
            LayananDAO dao = new LayananDAO();
            daftarLayananDb = dao.getAllLayanan();
            System.out.println("✓ Loaded " + daftarLayananDb.size() + " layanan");
        } catch (Exception e) {
            System.out.println("✗ Error load layanan: " + e.getMessage());
            daftarLayananDb = new java.util.ArrayList<>();
        }
    }

    private void loadPelangganData() {
        try {
            PelangganDAO dao = new PelangganDAO();
            daftarPelangganDb = dao.getAllPelanggan();
            System.out.println("✓ Loaded " + daftarPelangganDb.size() + " pelanggan");
        } catch (Exception e) {
            System.out.println("✗ Error load pelanggan: " + e.getMessage());
            daftarPelangganDb = new java.util.ArrayList<>();
        }
    }

    private void loadHewanData() {
        try {
            HewanDAO dao = new HewanDAO();
            daftarHewanDb = dao.getAllHewan();
            System.out.println("✓ Loaded " + daftarHewanDb.size() + " hewan");
        } catch (Exception e) {
            System.out.println("✗ Error load hewan: " + e.getMessage());
            daftarHewanDb = new java.util.ArrayList<>();
        }
    }

    private void setupSuggestionPopup() {
        popupMenu = new javax.swing.JPopupMenu();
        popupMenu.setFocusable(false);
        popupMenu.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 180, 180), 1),
                javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        listModel = new javax.swing.DefaultListModel<>();
        suggestionList = new javax.swing.JList<>(listModel);
        suggestionList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        suggestionList.setFont(new java.awt.Font("Segoe UI", 0, 12));
        suggestionList.setBackground(java.awt.Color.WHITE);
        suggestionList.setSelectionBackground(new java.awt.Color(230, 240, 255));
        suggestionList.setSelectionForeground(java.awt.Color.BLACK);
        suggestionList.setFixedCellHeight(40);
        suggestionList.setFocusable(false);

        suggestionList.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                javax.swing.JLabel label = (javax.swing.JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 15, 8, 15));
                String text = value.toString();
                if (text.startsWith("[L]")) {
                    label.setIcon(new FlatSVGIcon("resources/images/icon_layanan.svg", 16, 16));
                    label.setText(text.substring(3).trim());
                }
                label.setIconTextGap(10);
                if (isSelected) {
                    label.setBackground(new java.awt.Color(230, 240, 255));
                    label.setForeground(java.awt.Color.BLACK);
                } else {
                    label.setBackground(java.awt.Color.WHITE);
                    label.setForeground(new java.awt.Color(60, 60, 60));
                }
                return label;
            }
        });
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(suggestionList);
        scrollPane.setPreferredSize(new java.awt.Dimension(300, 250));
        scrollPane.setBorder(null);
        scrollPane.setFocusable(false);
        popupMenu.add(scrollPane);

        // Mouse listener untuk suggestion list
        suggestionList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                int index = suggestionList.locationToIndex(evt.getPoint());
                if (index >= 0) {
                    String selected = listModel.getElementAt(index);
                    String idLayanan = "";
                    for (Layanan l : daftarLayananDb) {
                        String namaLayanan = selected.replaceFirst("^\\[L\\]\\s*", "").split(" - Rp")[0].trim();
                        if (l.getJenisLayanan().equalsIgnoreCase(namaLayanan)) {
                            idLayanan = l.getIdLayanan();
                            break;
                        }
                    }
                    popupMenu.setVisible(false);
                    textFieldIDLayanan.setText(idLayanan);
                    searchBar.setText("");
                    btnTambah.requestFocus();
                }
            }
        });

        // Keyboard listener untuk suggestion list (Enter key)
        suggestionList.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    int index = suggestionList.getSelectedIndex();
                    if (index >= 0) {
                        String selected = listModel.getElementAt(index);
                        String idLayanan = "";
                        for (Layanan l : daftarLayananDb) {
                            String namaLayanan = selected.replaceFirst("^\\[L\\]\\s*", "").split(" - Rp")[0].trim();
                            if (l.getJenisLayanan().equalsIgnoreCase(namaLayanan)) {
                                idLayanan = l.getIdLayanan();
                                break;
                            }
                        }
                        popupMenu.setVisible(false);
                        textFieldIDLayanan.setText(idLayanan);
                        searchBar.setText("");
                        btnTambah.requestFocus();
                    }
                }
            }
        });
    }

    private void tambahLayananKeTable() {
        // ✅ AMBIL ID DARI TEXTFIELD (bukan generate ulang)
        String idTLayanan = textFieldIDTLayanan.getText().trim();

        // Ambil input dari textfield
        String idTransaksi = textFieldIDTransaksi.getText().trim();
        String idLayanan = textFieldIDLayanan.getText().trim();
        String idHewan = textFieldIDHewan.getText().trim();

        // Validasi input
        if (idTransaksi.isEmpty() || idLayanan.isEmpty() || idHewan.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "ID Transaksi, ID Layanan, dan ID Hewan harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ✅ Cek apakah ID TLayanan sudah ada (jika kosong)
        if (idTLayanan.isEmpty() || idTLayanan.equals("Error: Cek koneksi DB")) {
            JOptionPane.showMessageDialog(this,
                    "ID TLayanan belum ter-generate! Refresh halaman atau cek koneksi database.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // VALIDASI 1: Cek apakah ID Hewan ada
        String idPelangganDariHewan = null;
        String namaHewan = "";
        for (Hewan h : daftarHewanDb) {
            if (h.getIdHewan().equalsIgnoreCase(idHewan)) {
                idPelangganDariHewan = h.getIdPelanggan();
                namaHewan = h.getNamaHewan();
                break;
            }
        }

        if (idPelangganDariHewan == null) {
            JOptionPane.showMessageDialog(this,
                    "ID Hewan tidak ditemukan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        //Cek apakah sudah ada data di table
        DefaultTableModel model = (DefaultTableModel) tableTransaksiLayanan.getModel();
        if (model.getRowCount() > 0) {
            // Ambil ID Hewan dari baris pertama
            String idHewanPertama = (String) model.getValueAt(0, 4);
            String idPelangganPertama = null;

            for (Hewan h : daftarHewanDb) {
                if (h.getIdHewan().equalsIgnoreCase(idHewanPertama)) {
                    idPelangganPertama = h.getIdPelanggan();
                    break;
                }
            }

            // Pelanggan harus sama!
            if (!idPelangganDariHewan.equals(idPelangganPertama)) {
                // Cari nama pelanggan
                String namaPelanggan1 = "";
                String namaPelanggan2 = "";
                for (Pelanggan p : daftarPelangganDb) {
                    if (p.getIdPelanggan().equals(idPelangganPertama)) {
                        namaPelanggan1 = p.getNamaPelanggan();
                    }
                    if (p.getIdPelanggan().equals(idPelangganDariHewan)) {
                        namaPelanggan2 = p.getNamaPelanggan();
                    }
                }

                JOptionPane.showMessageDialog(this,
                        "❌ TIDAK BISA MENAMBAHKAN!\n\n"
                        + "Transaksi ini untuk pelanggan: " + namaPelanggan1 + " (" + idPelangganPertama + ")\n"
                        + "Hewan '" + namaHewan + "' milik: " + namaPelanggan2 + " (" + idPelangganDariHewan + ")\n\n"
                        + "Satu transaksi hanya untuk SATU pelanggan.\n"
                        + "Gunakan ID Transaksi berbeda untuk pelanggan lain.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ID Transaksi harus sama
            String idTransaksiPertama = (String) model.getValueAt(0, 1);
            if (!idTransaksi.equals(idTransaksiPertama)) {
                JOptionPane.showMessageDialog(this,
                        "❌ ID Transaksi tidak konsisten!\n\n"
                        + "ID Transaksi di tabel: " + idTransaksiPertama + "\n"
                        + "ID Transaksi yang diinput: " + idTransaksi + "\n\n"
                        + "Gunakan ID Transaksi yang sama untuk satu transaksi.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            // VALIDASI 3: Jika ini adalah baris pertama, cek apakah ID Transaksi sudah ada di database
            if (!validateHewanBelongsToPelanggan(idTransaksi, idHewan)) {
                return;
            }
        }

        // Validasi ID Layanan
        Layanan layanan = null;
        for (Layanan l : daftarLayananDb) {
            if (l.getIdLayanan().equalsIgnoreCase(idLayanan)) {
                layanan = l;
                break;
            }
        }

        if (layanan == null) {
            JOptionPane.showMessageDialog(this,
                    "ID Layanan tidak ditemukan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        //Cek duplikasi ID TLayanan
        for (int i = 0; i < model.getRowCount(); i++) {
            String existingId = (String) model.getValueAt(i, 0);
            if (existingId.equals(idTLayanan)) {
                JOptionPane.showMessageDialog(this,
                        "ID TLayanan sudah ada di tabel!",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }

        //Tambahkan ke table
        model.addRow(new Object[]{
            idTLayanan,
            idTransaksi,
            idLayanan,
            layanan.getJenisLayanan(),
            idHewan,
            new Timestamp(System.currentTimeMillis()),
            null,
            layanan.getBiaya(),
            "Delete"
        });

        updateTotal();

        // GENERATE ID TLAYANAN BARU UNTUK INPUT BERIKUTNYA
        String idTLayananBaru = IDGenerator.generateIdTransaksiLayanan();
        if (idTLayananBaru != null) {
            textFieldIDTLayanan.setText(idTLayananBaru);
        }

        // Clear field lain
        textFieldIDTransaksi.setText("");
        textFieldIDLayanan.setText("");
        textFieldIDHewan.setText("");

        // Tampilkan info sukses dengan detail
        String namaPelanggan = "";
        for (Pelanggan p : daftarPelangganDb) {
            if (p.getIdPelanggan().equals(idPelangganDariHewan)) {
                namaPelanggan = p.getNamaPelanggan();
                break;
            }
        }

        labelShowData.setText("<html><b style='color:green;'>✓ "
                + layanan.getJenisLayanan() + " untuk " + namaHewan + " (" + namaPelanggan + ") ditambahkan</b></html>");
    }

    private void setupTableColumns() {
        tableTransaksiLayanan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        tableTransaksiLayanan.getTableHeader().setOpaque(false);
        tableTransaksiLayanan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tableTransaksiLayanan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tableTransaksiLayanan.setRowHeight(30);

        // Set column widths
        tableTransaksiLayanan.getColumnModel().getColumn(0).setPreferredWidth(100); // ID TLayanan
        tableTransaksiLayanan.getColumnModel().getColumn(1).setPreferredWidth(100); // ID Transaksi
        tableTransaksiLayanan.getColumnModel().getColumn(2).setPreferredWidth(100); // ID Layanan
        tableTransaksiLayanan.getColumnModel().getColumn(3).setPreferredWidth(150); // Nama Layanan
        tableTransaksiLayanan.getColumnModel().getColumn(4).setPreferredWidth(100); // ID Hewan
        tableTransaksiLayanan.getColumnModel().getColumn(5).setPreferredWidth(120); // Tanggal Masuk
        tableTransaksiLayanan.getColumnModel().getColumn(6).setPreferredWidth(120); // Tanggal Keluar
        tableTransaksiLayanan.getColumnModel().getColumn(7).setPreferredWidth(100); // Subtotal
        tableTransaksiLayanan.getColumnModel().getColumn(8).setPreferredWidth(80);  // Delete

        // Kolom 4 (ID Hewan) editable
        tableTransaksiLayanan.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(new JTextField()));
    }

    private void setupTableActions() {
        tableTransaksiLayanan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableTransaksiLayanan.rowAtPoint(evt.getPoint());
                int col = tableTransaksiLayanan.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 8) { // Delete column
                    deleteLayanan(row);
                }
            }
        });
    }

    private void deleteLayanan(int row) {
        DefaultTableModel model = (DefaultTableModel) tableTransaksiLayanan.getModel();
        String namaLayanan = (String) model.getValueAt(row, 3);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus layanan '" + namaLayanan + "'?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            updateTotal();
            labelShowData.setText("<html><b style='color:orange;'>⚠ " + namaLayanan + " dihapus</b></html>");
        }
    }

    private void setupBayarListener() {
        bayarTextField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calculateKembalian();
            }
        });
    }

    private void updateTotal() {
        DefaultTableModel model = (DefaultTableModel) tableTransaksiLayanan.getModel();
        totalAmount = BigDecimal.ZERO;

        for (int i = 0; i < model.getRowCount(); i++) {
            BigDecimal biaya = (BigDecimal) model.getValueAt(i, 7);
            if (biaya != null) {
                totalAmount = totalAmount.add(biaya);
            }
        }

        totalTextField.setText("Rp " + String.format("%,.0f", totalAmount));
        calculateKembalian();
    }

    private void calculateKembalian() {
        try {
            String bayarStr = bayarTextField.getText().replaceAll("[^0-9]", "");
            if (bayarStr.isEmpty()) {
                kembalianTextField.setText("");
                return;
            }
            BigDecimal bayar = new BigDecimal(bayarStr);
            BigDecimal kembalian = bayar.subtract(totalAmount);

            if (kembalian.compareTo(BigDecimal.ZERO) < 0) {
                kembalianTextField.setText("-Rp " + String.format("%,.0f", kembalian.abs()));
                kembalianTextField.setForeground(new Color(255, 0, 0));
            } else {
                kembalianTextField.setText("Rp " + String.format("%,.0f", kembalian));
                kembalianTextField.setForeground(new Color(0, 0, 0));
            }
        } catch (Exception e) {
            kembalianTextField.setText("Error");
        }
    }

    private boolean validatePelanggan(String idPelanggan) {
        for (Pelanggan p : daftarPelangganDb) {
            if (p.getIdPelanggan().equalsIgnoreCase(idPelanggan)) {
                return true;
            }
        }
        return false;
    }

    private boolean validateHewan(String idHewan) {
        for (Hewan h : daftarHewanDb) {
            if (h.getIdHewan().equalsIgnoreCase(idHewan)) {
                return true;
            }
        }
        return false;
    }

    private boolean validateHewanBelongsToPelanggan(String idTransaksi, String idHewan) {
        // Cari ID Pelanggan dari ID Transaksi
        String idPelangganDariTransaksi = null;

        TransaksiDAO transaksiDAO = new TransaksiDAO();
        Transaksi transaksi = transaksiDAO.getTransaksiById(idTransaksi);

        if (transaksi != null) {
            idPelangganDariTransaksi = transaksi.getIdPelanggan();
        } else {
            // Jika transaksi belum ada di database, berarti transaksi baru
            // Kita tidak bisa validasi, return true (akan divalidasi saat tambah ke table)
            return true;
        }

        // Cari ID Pelanggan dari ID Hewan
        String idPelangganDariHewan = null;
        for (Hewan h : daftarHewanDb) {
            if (h.getIdHewan().equalsIgnoreCase(idHewan)) {
                idPelangganDariHewan = h.getIdPelanggan();
                break;
            }
        }

        // Bandingkan
        if (idPelangganDariHewan == null) {
            JOptionPane.showMessageDialog(this,
                    "ID Hewan tidak ditemukan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!idPelangganDariTransaksi.equalsIgnoreCase(idPelangganDariHewan)) {
            // Cari nama pelanggan untuk pesan error yang lebih jelas
            String namaPelangganTransaksi = "";
            String namaPelangganHewan = "";

            for (Pelanggan p : daftarPelangganDb) {
                if (p.getIdPelanggan().equalsIgnoreCase(idPelangganDariTransaksi)) {
                    namaPelangganTransaksi = p.getNamaPelanggan();
                }
                if (p.getIdPelanggan().equalsIgnoreCase(idPelangganDariHewan)) {
                    namaPelangganHewan = p.getNamaPelanggan();
                }
            }

            // Cari nama hewan
            String namaHewan = "";
            for (Hewan h : daftarHewanDb) {
                if (h.getIdHewan().equalsIgnoreCase(idHewan)) {
                    namaHewan = h.getNamaHewan();
                    break;
                }
            }

            JOptionPane.showMessageDialog(this,
                    "❌ HEWAN TIDAK SESUAI DENGAN TRANSAKSI!\n\n"
                    + "Transaksi " + idTransaksi + " milik: " + namaPelangganTransaksi + " (" + idPelangganDariTransaksi + ")\n"
                    + "Hewan " + namaHewan + " (" + idHewan + ") milik: " + namaPelangganHewan + " (" + idPelangganDariHewan + ")\n\n"
                    + "Silakan pilih hewan yang sesuai dengan pelanggan transaksi!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void selesaiTransaksi() {
        DefaultTableModel model = (DefaultTableModel) tableTransaksiLayanan.getModel();

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan layanan terlebih dahulu!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek pembayaran
        String bayarStr = bayarTextField.getText().replaceAll("[^0-9]", "");
        if (bayarStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah pembayaran!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            bayarTextField.requestFocus();
            return;
        }

        BigDecimal bayar = new BigDecimal(bayarStr);
        if (bayar.compareTo(totalAmount) < 0) {
            JOptionPane.showMessageDialog(this,
                    "Uang tidak cukup!\nTotal: Rp " + String.format("%,.0f", totalAmount)
                    + "\nBayar: Rp " + String.format("%,.0f", bayar),
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Ambil ID Transaksi dan ID Pelanggan dari baris pertama table
            String idTransaksi = (String) model.getValueAt(0, 1);

            // Cari ID Pelanggan dari ID Hewan di baris pertama
            String idHewanPertama = (String) model.getValueAt(0, 4);
            String idPelanggan = null;

            for (Hewan h : daftarHewanDb) {
                if (h.getIdHewan().equalsIgnoreCase(idHewanPertama)) {
                    idPelanggan = h.getIdPelanggan();
                    break;
                }
            }

            if (idPelanggan == null) {
                JOptionPane.showMessageDialog(this,
                        "Error: ID Pelanggan tidak ditemukan dari hewan!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Simpan transaksi utama
            TransaksiDAO transaksiDAO = new TransaksiDAO();
            Timestamp tanggalTransaksi = new Timestamp(System.currentTimeMillis());
            Transaksi transaksi = new Transaksi(idTransaksi, idPelanggan, tanggalTransaksi, totalAmount);

            TransaksiLayananDAO transaksiLayananDAO = new TransaksiLayananDAO();

            for (int i = 0; i < model.getRowCount(); i++) {
                String idTLayanan = (String) model.getValueAt(i, 0);
                String idLayanan = (String) model.getValueAt(i, 2);
                String idHewan = (String) model.getValueAt(i, 4);
                Timestamp tanggalMasuk = (Timestamp) model.getValueAt(i, 5);
                Timestamp tanggalKeluar = (Timestamp) model.getValueAt(i, 6);
                BigDecimal subtotal = (BigDecimal) model.getValueAt(i, 7);

                TransaksiLayanan tl = new TransaksiLayanan(
                        idTLayanan, idTransaksi, idLayanan, idHewan,
                        tanggalMasuk, tanggalKeluar, subtotal
                );

                if (!transaksiLayananDAO.tambahTransaksiLayanan(tl)) {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan detail layanan!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            BigDecimal kembalian = bayar.subtract(totalAmount);
            JOptionPane.showMessageDialog(this,
                    "✓ TRANSAKSI BERHASIL!\n\n"
                    + "ID Transaksi: " + idTransaksi + "\n"
                    + "Pelanggan: " + idPelanggan + "\n"
                    + "Total: Rp " + String.format("%,.0f", totalAmount) + "\n"
                    + "Bayar: Rp " + String.format("%,.0f", bayar) + "\n"
                    + "Kembalian: Rp " + String.format("%,.0f", kembalian),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);

            resetForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void batalkanTransaksi() {
        if (tableTransaksiLayanan.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tabel sudah kosong!",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus semua data di tabel?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            DefaultTableModel model = (DefaultTableModel) tableTransaksiLayanan.getModel();
            model.setRowCount(0);
            updateTotal();
            labelShowData.setText("<html><b style='color:orange;'>⚠ Semua data dihapus</b></html>");
        }
    }

    private void resetForm() {
        DefaultTableModel model = (DefaultTableModel) tableTransaksiLayanan.getModel();
        model.setRowCount(0);
        totalAmount = BigDecimal.ZERO;
        totalTextField.setText("");
        bayarTextField.setText("");
        kembalianTextField.setText("");
        searchBar.setText("Search");
        searchBar.setForeground(Color.GRAY);

        clearTextFields();

        labelShowData.setText("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        bungkusAtas = new javax.swing.JPanel();
        wrapperHeader = new javax.swing.JPanel();
        containerDetailPanel = new javax.swing.JPanel();
        detailPanel = new javax.swing.JLabel();
        labelShowData = new javax.swing.JLabel();
        containerUltilites = new javax.swing.JPanel();
        containerSearch = new javax.swing.JPanel();
        wrapperSearch = new javax.swing.JPanel();
        searchBar = new javax.swing.JTextField();
        buttonSearch = new javax.swing.JButton();
        containerDetail1 = new javax.swing.JPanel();
        body1 = new javax.swing.JPanel();
        labelIDTLayanan = new javax.swing.JLabel();
        textFieldIDTLayanan = new javax.swing.JTextField();
        labelIDTransaksi = new javax.swing.JLabel();
        textFieldIDTransaksi = new javax.swing.JTextField();
        labelIDLayanan = new javax.swing.JLabel();
        textFieldIDLayanan = new javax.swing.JTextField();
        labelIDHewan = new javax.swing.JLabel();
        textFieldIDHewan = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        containerContent = new javax.swing.JPanel();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tableTransaksiLayanan = new javax.swing.JTable();
        containerDetail = new javax.swing.JPanel();
        body = new javax.swing.JPanel();
        wrapperDetail = new javax.swing.JPanel();
        totalTextField = new javax.swing.JTextField();
        bayarTextField = new javax.swing.JTextField();
        kembalianTextField = new javax.swing.JTextField();
        totalLabel = new javax.swing.JLabel();
        bayarLabel = new javax.swing.JLabel();
        kembalianLabel = new javax.swing.JLabel();
        btnBatalkanTransaksi = new javax.swing.JButton();
        btnSelesaikanTransaksi = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 153, 153));
        setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 1, 1, new java.awt.Color(180, 180, 180)));
        setMaximumSize(new java.awt.Dimension(1720, 1080));
        setMinimumSize(new java.awt.Dimension(1720, 1080));
        setPreferredSize(new java.awt.Dimension(1720, 1080));
        setLayout(new java.awt.BorderLayout());

        bungkusAtas.setMaximumSize(new java.awt.Dimension(100, 160));
        bungkusAtas.setMinimumSize(new java.awt.Dimension(100, 160));
        bungkusAtas.setPreferredSize(new java.awt.Dimension(100, 160));
        bungkusAtas.setLayout(new java.awt.BorderLayout());

        wrapperHeader.setMaximumSize(new java.awt.Dimension(1720, 100));
        wrapperHeader.setMinimumSize(new java.awt.Dimension(1720, 100));
        wrapperHeader.setName(""); // NOI18N
        wrapperHeader.setPreferredSize(new java.awt.Dimension(1720, 100));
        wrapperHeader.setRequestFocusEnabled(false);
        wrapperHeader.setLayout(new java.awt.GridLayout(1, 0));

        containerDetailPanel.setBackground(new java.awt.Color(102, 102, 255));
        containerDetailPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        containerDetailPanel.setMaximumSize(new java.awt.Dimension(150, 50));
        containerDetailPanel.setMinimumSize(new java.awt.Dimension(200, 50));
        containerDetailPanel.setOpaque(false);
        containerDetailPanel.setPreferredSize(new java.awt.Dimension(200, 50));
        containerDetailPanel.setLayout(new java.awt.BorderLayout());

        detailPanel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        detailPanel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_transaksi.svg"));
        detailPanel.setText("TRANSAKSI - LAYANAN");
        detailPanel.setIconTextGap(10);
        detailPanel.setMaximumSize(new java.awt.Dimension(250, 50));
        detailPanel.setMinimumSize(new java.awt.Dimension(250, 50));
        detailPanel.setPreferredSize(new java.awt.Dimension(250, 50));
        containerDetailPanel.add(detailPanel, java.awt.BorderLayout.WEST);

        wrapperHeader.add(containerDetailPanel);

        labelShowData.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        labelShowData.setMaximumSize(new java.awt.Dimension(680, 100));
        labelShowData.setMinimumSize(new java.awt.Dimension(680, 100));
        labelShowData.setPreferredSize(new java.awt.Dimension(680, 100));
        wrapperHeader.add(labelShowData);

        containerUltilites.setBackground(new java.awt.Color(255, 204, 102));
        containerUltilites.setMaximumSize(new java.awt.Dimension(930, 100));
        containerUltilites.setMinimumSize(new java.awt.Dimension(930, 100));
        containerUltilites.setOpaque(false);
        containerUltilites.setPreferredSize(new java.awt.Dimension(930, 100));
        containerUltilites.setLayout(new java.awt.BorderLayout());

        containerSearch.setBackground(new java.awt.Color(204, 255, 153));
        containerSearch.setMaximumSize(new java.awt.Dimension(930, 100));
        containerSearch.setMinimumSize(new java.awt.Dimension(930, 100));
        containerSearch.setName(""); // NOI18N
        containerSearch.setOpaque(false);
        containerSearch.setPreferredSize(new java.awt.Dimension(930, 100));
        containerSearch.setRequestFocusEnabled(false);
        containerSearch.setLayout(new java.awt.BorderLayout());

        wrapperSearch.setMaximumSize(new java.awt.Dimension(250, 25));
        wrapperSearch.setMinimumSize(new java.awt.Dimension(250, 100));
        wrapperSearch.setOpaque(false);
        wrapperSearch.setPreferredSize(new java.awt.Dimension(250, 100));
        wrapperSearch.setLayout(new java.awt.GridBagLayout());

        searchBar.setText("Search");
        searchBar.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 180, 180)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        searchBar.setMaximumSize(new java.awt.Dimension(150, 25));
        searchBar.setMinimumSize(new java.awt.Dimension(150, 25));
        searchBar.setPreferredSize(new java.awt.Dimension(200, 25));
        searchBar.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                searchBarFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                searchBarFocusLost(evt);
            }
        });
        searchBar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchBarActionPerformed(evt);
            }
        });
        searchBar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchBarKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(0, -10, 0, 0);
        wrapperSearch.add(searchBar, gridBagConstraints);

        buttonSearch.setIcon(new FlatSVGIcon("resources/images/icon_search.svg"));
        buttonSearch.setBorderPainted(false);
        buttonSearch.setContentAreaFilled(false);
        buttonSearch.setFocusPainted(false);
        buttonSearch.setMaximumSize(new java.awt.Dimension(25, 25));
        buttonSearch.setMinimumSize(new java.awt.Dimension(25, 25));
        buttonSearch.setPreferredSize(new java.awt.Dimension(25, 25));
        buttonSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        wrapperSearch.add(buttonSearch, gridBagConstraints);

        containerSearch.add(wrapperSearch, java.awt.BorderLayout.EAST);

        containerUltilites.add(containerSearch, java.awt.BorderLayout.NORTH);

        wrapperHeader.add(containerUltilites);

        bungkusAtas.add(wrapperHeader, java.awt.BorderLayout.NORTH);

        containerDetail1.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        containerDetail1.setMaximumSize(new java.awt.Dimension(1720, 60));
        containerDetail1.setMinimumSize(new java.awt.Dimension(1720, 60));
        containerDetail1.setPreferredSize(new java.awt.Dimension(1720, 60));
        containerDetail1.setLayout(new java.awt.BorderLayout());

        body1.setMaximumSize(new java.awt.Dimension(1550, 60));
        body1.setMinimumSize(new java.awt.Dimension(1550, 60));
        body1.setPreferredSize(new java.awt.Dimension(1550, 60));
        body1.setRequestFocusEnabled(false);
        body1.setLayout(new java.awt.GridBagLayout());

        labelIDTLayanan.setText("ID TLayanan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(labelIDTLayanan, gridBagConstraints);

        textFieldIDTLayanan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldIDTLayanan.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldIDTLayanan.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldIDTLayanan.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldIDTLayanan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDTLayananActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFieldIDTLayanan, gridBagConstraints);

        labelIDTransaksi.setText("ID Transaksi");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelIDTransaksi, gridBagConstraints);

        textFieldIDTransaksi.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldIDTransaksi.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldIDTransaksi.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldIDTransaksi.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldIDTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFieldIDTransaksi, gridBagConstraints);

        labelIDLayanan.setText("ID Layanan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelIDLayanan, gridBagConstraints);

        textFieldIDLayanan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldIDLayanan.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldIDLayanan.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldIDLayanan.setPreferredSize(new java.awt.Dimension(300, 30));
        textFieldIDLayanan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDLayananActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFieldIDLayanan, gridBagConstraints);

        labelIDHewan.setText("ID Hewan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelIDHewan, gridBagConstraints);

        textFieldIDHewan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldIDHewan.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldIDHewan.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldIDHewan.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldIDHewan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDHewanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFieldIDHewan, gridBagConstraints);

        btnTambah.setBackground(new java.awt.Color(153, 255, 153));
        btnTambah.setText("Tambah");
        btnTambah.setBorder(null);
        btnTambah.setMaximumSize(new java.awt.Dimension(75, 30));
        btnTambah.setMinimumSize(new java.awt.Dimension(75, 30));
        btnTambah.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(btnTambah, gridBagConstraints);

        btnBatal.setBackground(new java.awt.Color(255, 102, 102));
        btnBatal.setText("Batal");
        btnBatal.setBorder(null);
        btnBatal.setMaximumSize(new java.awt.Dimension(75, 30));
        btnBatal.setMinimumSize(new java.awt.Dimension(75, 30));
        btnBatal.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(btnBatal, gridBagConstraints);

        containerDetail1.add(body1, java.awt.BorderLayout.CENTER);

        bungkusAtas.add(containerDetail1, java.awt.BorderLayout.SOUTH);

        add(bungkusAtas, java.awt.BorderLayout.NORTH);

        containerContent.setMaximumSize(new java.awt.Dimension(1720, 820));
        containerContent.setMinimumSize(new java.awt.Dimension(1720, 820));
        containerContent.setPreferredSize(new java.awt.Dimension(1720, 820));
        containerContent.setLayout(new java.awt.BorderLayout());

        containerTable.setMaximumSize(new java.awt.Dimension(1720, 780));
        containerTable.setMinimumSize(new java.awt.Dimension(1720, 780));
        containerTable.setPreferredSize(new java.awt.Dimension(1720, 780));
        containerTable.setLayout(new java.awt.BorderLayout());

        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0))));

        tableTransaksiLayanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID TLayanan", "ID Transaksi", "ID Layanan", "Nama Layanan", "ID Hewan", "Tanggal Masuk", "Tanggal Keluar", "Subtotal", "Action"
            }
        ));
        tableTransaksiLayanan.setGridColor(new java.awt.Color(255, 255, 255));
        tableTransaksiLayanan.setRowHeight(30);
        tableTransaksiLayanan.getTableHeader().setResizingAllowed(false);
        tableTransaksiLayanan.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableTransaksiLayanan);
        tableTransaksiLayanan.getAccessibleContext().setAccessibleName("");
        tableTransaksiLayanan.getAccessibleContext().setAccessibleDescription("");

        containerTable.add(scrollPane, java.awt.BorderLayout.CENTER);

        containerContent.add(containerTable, java.awt.BorderLayout.CENTER);

        containerDetail.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        containerDetail.setMaximumSize(new java.awt.Dimension(1720, 100));
        containerDetail.setMinimumSize(new java.awt.Dimension(1720, 100));
        containerDetail.setPreferredSize(new java.awt.Dimension(1720, 100));
        containerDetail.setLayout(new java.awt.BorderLayout());

        body.setMaximumSize(new java.awt.Dimension(200, 100));
        body.setMinimumSize(new java.awt.Dimension(200, 100));
        body.setPreferredSize(new java.awt.Dimension(200, 100));
        body.setLayout(new java.awt.BorderLayout());

        wrapperDetail.setBackground(new java.awt.Color(255, 204, 0));
        wrapperDetail.setToolTipText("");
        wrapperDetail.setMaximumSize(new java.awt.Dimension(700, 200));
        wrapperDetail.setMinimumSize(new java.awt.Dimension(700, 200));
        wrapperDetail.setOpaque(false);
        wrapperDetail.setPreferredSize(new java.awt.Dimension(510, 200));
        wrapperDetail.setLayout(new java.awt.GridBagLayout());

        totalTextField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        totalTextField.setMaximumSize(new java.awt.Dimension(180, 30));
        totalTextField.setMinimumSize(new java.awt.Dimension(180, 30));
        totalTextField.setPreferredSize(new java.awt.Dimension(180, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(totalTextField, gridBagConstraints);

        bayarTextField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        bayarTextField.setMaximumSize(new java.awt.Dimension(180, 30));
        bayarTextField.setMinimumSize(new java.awt.Dimension(180, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(bayarTextField, gridBagConstraints);

        kembalianTextField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        kembalianTextField.setMaximumSize(new java.awt.Dimension(180, 30));
        kembalianTextField.setMinimumSize(new java.awt.Dimension(180, 30));
        kembalianTextField.setPreferredSize(new java.awt.Dimension(180, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_END;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(kembalianTextField, gridBagConstraints);

        totalLabel.setText("Total");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(totalLabel, gridBagConstraints);

        bayarLabel.setText("Bayar");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(bayarLabel, gridBagConstraints);

        kembalianLabel.setText("Kembalian");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(kembalianLabel, gridBagConstraints);

        btnBatalkanTransaksi.setBackground(new java.awt.Color(255, 153, 153));
        btnBatalkanTransaksi.setText("Batalkan");
        btnBatalkanTransaksi.setBorderPainted(false);
        btnBatalkanTransaksi.setMaximumSize(new java.awt.Dimension(75, 30));
        btnBatalkanTransaksi.setMinimumSize(new java.awt.Dimension(75, 30));
        btnBatalkanTransaksi.setPreferredSize(new java.awt.Dimension(75, 30));
        btnBatalkanTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalkanTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(btnBatalkanTransaksi, gridBagConstraints);

        btnSelesaikanTransaksi.setBackground(new java.awt.Color(153, 255, 153));
        btnSelesaikanTransaksi.setText("Selesai");
        btnSelesaikanTransaksi.setBorderPainted(false);
        btnSelesaikanTransaksi.setMaximumSize(new java.awt.Dimension(75, 30));
        btnSelesaikanTransaksi.setMinimumSize(new java.awt.Dimension(75, 30));
        btnSelesaikanTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelesaikanTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_END;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(btnSelesaikanTransaksi, gridBagConstraints);

        body.add(wrapperDetail, java.awt.BorderLayout.LINE_END);

        containerDetail.add(body, java.awt.BorderLayout.CENTER);

        containerContent.add(containerDetail, java.awt.BorderLayout.SOUTH);

        add(containerContent, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void searchBarFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusGained
        // TODO add your handling code here:
        if (searchBar.getText().equals("Search")) {
            searchBar.setText("");
            searchBar.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_searchBarFocusGained

    private void searchBarFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusLost
        // TODO add your handling code here:
        if (searchBar.getText().isEmpty()) {
            searchBar.setText("Search");
            searchBar.setForeground(Color.GRAY);
        }
        popupMenu.setVisible(false);
    }//GEN-LAST:event_searchBarFocusLost

    private void buttonSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSearchActionPerformed
        String keyword = searchBar.getText().trim();

        if (keyword == null || keyword.isEmpty() || keyword.equals("Search")) {
            labelShowData.setText("Masukkan nama layanan");
            return;
        }

        keyword = keyword.toLowerCase();
        StringBuilder result = new StringBuilder();

        try {
            result.append("<html>");

            // Search di LAYANAN
            LayananDAO layananDAO = new LayananDAO();
            List<Layanan> daftarLayanan = layananDAO.getAllLayanan();
            int countLayanan = 0;

            //result.append("<br><b style='color:black;'>LAYANAN:</b>");
            for (Layanan l : daftarLayanan) {
                if (l.getJenisLayanan().toLowerCase().contains(keyword)) {
                    result.append("<b style='color:black;'>LAYANAN:</b>");
                    result.append(" ID: <b>").append(l.getIdLayanan()).append("</b> | ")
                            .append("Jenis: <b>").append(l.getJenisLayanan()).append("</b> | ")
                            .append("Biaya: <b>Rp ").append(String.format("%,.0f", l.getBiaya()))
                            .append("</b> | Ket: <b>").append(l.getKeterangan())
                            .append("</b><br>");
                    countLayanan++;
                }
            }

            if (countLayanan == 0) {
                result.append("<b style='color:black;'>LAYANAN:</b><i>Tidak ada layanan ditemukan</i>");
            }

            result.append("</html>");

            // Tampilkan di labelShowData
            labelShowData.setText(result.toString());

        } catch (Exception e) {
            labelShowData.setText("Error: " + e.getMessage());
            System.out.println("Error search: " + e.getMessage());
        }
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
        String keyword = searchBar.getText().trim();

        if (keyword == null || keyword.isEmpty() || keyword.equals("Search Layanan")) {
            popupMenu.setVisible(false);
            return;
        }

        keyword = keyword.toLowerCase();
        listModel.clear();

        try {
            for (Layanan l : daftarLayananDb) {
                if (l.getJenisLayanan().toLowerCase().contains(keyword)) {
                    String item = "[L] " + l.getJenisLayanan() + " - Rp "
                            + String.format("%,.0f", l.getBiaya());
                    listModel.addElement(item);
                }
            }

            if (listModel.size() > 0) {
                popupMenu.show(searchBar, 0, searchBar.getHeight() + 2);
            } else {
                popupMenu.setVisible(false);
            }
        } catch (Exception e) {
            System.out.println("Error search: " + e.getMessage());
            popupMenu.setVisible(false);
        }
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed

    }//GEN-LAST:event_searchBarActionPerformed

    private void btnSelesaikanTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelesaikanTransaksiActionPerformed
        selesaiTransaksi();
    }//GEN-LAST:event_btnSelesaikanTransaksiActionPerformed

    private void btnBatalkanTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalkanTransaksiActionPerformed
        batalkanTransaksi();
    }//GEN-LAST:event_btnBatalkanTransaksiActionPerformed

    private void textFieldIDTLayananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldIDTLayananActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldIDTLayananActionPerformed

    private void textFieldIDTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldIDTransaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldIDTransaksiActionPerformed

    private void textFieldIDHewanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldIDHewanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldIDHewanActionPerformed

    private void textFieldIDLayananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldIDLayananActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldIDLayananActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bayarLabel;
    private javax.swing.JTextField bayarTextField;
    private javax.swing.JPanel body;
    private javax.swing.JPanel body1;
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnBatalkanTransaksi;
    private javax.swing.JButton btnSelesaikanTransaksi;
    private javax.swing.JButton btnTambah;
    private javax.swing.JPanel bungkusAtas;
    private javax.swing.JButton buttonSearch;
    private javax.swing.JPanel containerContent;
    private javax.swing.JPanel containerDetail;
    private javax.swing.JPanel containerDetail1;
    private javax.swing.JPanel containerDetailPanel;
    private javax.swing.JPanel containerSearch;
    private javax.swing.JPanel containerTable;
    private javax.swing.JPanel containerUltilites;
    private javax.swing.JLabel detailPanel;
    private javax.swing.JLabel kembalianLabel;
    private javax.swing.JTextField kembalianTextField;
    private javax.swing.JLabel labelIDHewan;
    private javax.swing.JLabel labelIDLayanan;
    private javax.swing.JLabel labelIDTLayanan;
    private javax.swing.JLabel labelIDTransaksi;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tableTransaksiLayanan;
    private javax.swing.JTextField textFieldIDHewan;
    private javax.swing.JTextField textFieldIDLayanan;
    private javax.swing.JTextField textFieldIDTLayanan;
    private javax.swing.JTextField textFieldIDTransaksi;
    private javax.swing.JLabel totalLabel;
    private javax.swing.JTextField totalTextField;
    private javax.swing.JPanel wrapperDetail;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables

//Suggestion di textfield
    private void setupAutoCompleteFields() {
        // Buat popup untuk ID Transaksi
        JPopupMenu transaksiPopup = new JPopupMenu();
        transaksiPopup.setFocusable(false);
        DefaultListModel<String> transaksiModel = new DefaultListModel<>();
        JList<String> transaksiList = new JList<>(transaksiModel);

        transaksiList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transaksiList.setFont(new Font("Segoe UI", 0, 12));
        transaksiList.setFocusable(false);

        JScrollPane transaksiScroll = new JScrollPane(transaksiList);
        transaksiScroll.setPreferredSize(new Dimension(350, 150));
        transaksiScroll.setFocusable(false);
        transaksiPopup.add(transaksiScroll);

        // Buat popup untuk ID Layanan
        JPopupMenu layananPopup = new JPopupMenu();
        layananPopup.setFocusable(false);
        DefaultListModel<String> layananModel = new DefaultListModel<>();
        JList<String> layananList = new JList<>(layananModel);

        layananList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        layananList.setFont(new Font("Segoe UI", 0, 12));
        layananList.setFocusable(false);

        JScrollPane layananScroll = new JScrollPane(layananList);
        layananScroll.setPreferredSize(new Dimension(350, 150));
        layananScroll.setFocusable(false);
        layananPopup.add(layananScroll);

        // Buat popup untuk ID Hewan
        JPopupMenu hewanPopup = new JPopupMenu();
        hewanPopup.setFocusable(false);
        DefaultListModel<String> hewanModel = new DefaultListModel<>();
        JList<String> hewanList = new JList<>(hewanModel);

        hewanList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hewanList.setFont(new Font("Segoe UI", 0, 12));
        hewanList.setFocusable(false);

        JScrollPane hewanScroll = new JScrollPane(hewanList);
        hewanScroll.setPreferredSize(new Dimension(350, 150));
        hewanScroll.setFocusable(false);
        hewanPopup.add(hewanScroll);

        // Load data transaksi dari database 
        List<Transaksi> transaksiDbList = new ArrayList<>();
        try {
            TransaksiDAO transaksiDAO = new TransaksiDAO();
            transaksiDbList = transaksiDAO.getAllTransaksi();
            System.out.println("✓ Loaded " + transaksiDbList.size() + " transaksi");
        } catch (Exception e) {
            System.out.println("✗ Error load transaksi: " + e.getMessage());
        }

        final List<Transaksi> daftarTransaksiDbFinal = transaksiDbList;

        textFieldIDTransaksi.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = textFieldIDTransaksi.getText().trim().toLowerCase();
                transaksiModel.clear();

                if (text.isEmpty()) {
                    transaksiPopup.setVisible(false);
                    return;
                }

                for (Transaksi t : daftarTransaksiDbFinal) {
                    // Cari nama pelanggan berdasarkan id_pelanggan
                    String namaPelanggan = "";
                    for (Pelanggan p : daftarPelangganDb) {
                        if (p.getIdPelanggan().equalsIgnoreCase(t.getIdPelanggan())) {
                            namaPelanggan = p.getNamaPelanggan();
                            break;
                        }
                    }

                    String display = t.getIdTransaksi() + " - " + namaPelanggan;
                    if (display.toLowerCase().contains(text)) {
                        transaksiModel.addElement(display);
                    }
                }

                if (transaksiModel.getSize() > 0) {
                    transaksiList.setSelectedIndex(0);
                    transaksiPopup.show(textFieldIDTransaksi, 0, textFieldIDTransaksi.getHeight());
                } else {
                    transaksiPopup.setVisible(false);
                }
            }

            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (transaksiPopup.isVisible()) {
                    if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN) {
                        int idx = transaksiList.getSelectedIndex();
                        if (idx < transaksiModel.getSize() - 1) {
                            transaksiList.setSelectedIndex(idx + 1);
                            transaksiList.ensureIndexIsVisible(idx + 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_UP) {
                        int idx = transaksiList.getSelectedIndex();
                        if (idx > 0) {
                            transaksiList.setSelectedIndex(idx - 1);
                            transaksiList.ensureIndexIsVisible(idx - 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                        String selected = transaksiList.getSelectedValue();
                        if (selected != null) {
                            String id = selected.split(" - ")[0];
                            textFieldIDTransaksi.setText(id);
                            transaksiPopup.setVisible(false);
                            textFieldIDLayanan.requestFocus();
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                        transaksiPopup.setVisible(false);
                        evt.consume();
                    }
                }
            }
        });

        transaksiList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                String selected = transaksiList.getSelectedValue();
                if (selected != null) {
                    String id = selected.split(" - ")[0];
                    textFieldIDTransaksi.setText(id);
                    transaksiPopup.setVisible(false);
                    textFieldIDLayanan.requestFocus();
                }
            }
        });

        textFieldIDLayanan.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = textFieldIDLayanan.getText().trim().toLowerCase();
                layananModel.clear();

                if (text.isEmpty()) {
                    layananPopup.setVisible(false);
                    return;
                }

                for (Layanan l : daftarLayananDb) {
                    String display = l.getIdLayanan() + " - " + l.getJenisLayanan()
                            + " (Rp " + String.format("%,.0f", l.getBiaya()) + ")";
                    if (display.toLowerCase().contains(text)) {
                        layananModel.addElement(display);
                    }
                }

                if (layananModel.getSize() > 0) {
                    layananList.setSelectedIndex(0);
                    layananPopup.show(textFieldIDLayanan, 0, textFieldIDLayanan.getHeight());
                } else {
                    layananPopup.setVisible(false);
                }
            }

            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (layananPopup.isVisible()) {
                    if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN) {
                        int idx = layananList.getSelectedIndex();
                        if (idx < layananModel.getSize() - 1) {
                            layananList.setSelectedIndex(idx + 1);
                            layananList.ensureIndexIsVisible(idx + 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_UP) {
                        int idx = layananList.getSelectedIndex();
                        if (idx > 0) {
                            layananList.setSelectedIndex(idx - 1);
                            layananList.ensureIndexIsVisible(idx - 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                        String selected = layananList.getSelectedValue();
                        if (selected != null) {
                            String id = selected.split(" - ")[0];
                            textFieldIDLayanan.setText(id);
                            layananPopup.setVisible(false);
                            textFieldIDHewan.requestFocus();
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                        layananPopup.setVisible(false);
                        evt.consume();
                    }
                }
            }
        });

        layananList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                String selected = layananList.getSelectedValue();
                if (selected != null) {
                    String id = selected.split(" - ")[0];
                    textFieldIDLayanan.setText(id);
                    layananPopup.setVisible(false);
                    textFieldIDHewan.requestFocus();
                }
            }
        });

        textFieldIDHewan.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = textFieldIDHewan.getText().trim().toLowerCase();
                hewanModel.clear();

                if (text.isEmpty()) {
                    hewanPopup.setVisible(false);
                    return;
                }

                for (Hewan h : daftarHewanDb) {
                    String display = h.getIdHewan() + " - " + h.getNamaHewan()
                            + " (" + h.getJenisHewan() + ")";
                    if (display.toLowerCase().contains(text)) {
                        hewanModel.addElement(display);
                    }
                }

                if (hewanModel.getSize() > 0) {
                    hewanList.setSelectedIndex(0);
                    hewanPopup.show(textFieldIDHewan, 0, textFieldIDHewan.getHeight());
                } else {
                    hewanPopup.setVisible(false);
                }
            }

            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (hewanPopup.isVisible()) {
                    if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN) {
                        int idx = hewanList.getSelectedIndex();
                        if (idx < hewanModel.getSize() - 1) {
                            hewanList.setSelectedIndex(idx + 1);
                            hewanList.ensureIndexIsVisible(idx + 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_UP) {
                        int idx = hewanList.getSelectedIndex();
                        if (idx > 0) {
                            hewanList.setSelectedIndex(idx - 1);
                            hewanList.ensureIndexIsVisible(idx - 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                        String selected = hewanList.getSelectedValue();
                        if (selected != null) {
                            String id = selected.split(" - ")[0];
                            textFieldIDHewan.setText(id);
                            hewanPopup.setVisible(false);
                            btnTambah.requestFocus();
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                        hewanPopup.setVisible(false);
                        evt.consume();
                    }
                }
            }
        });

        hewanList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                String selected = hewanList.getSelectedValue();
                if (selected != null) {
                    String id = selected.split(" - ")[0];
                    textFieldIDHewan.setText(id);
                    hewanPopup.setVisible(false);
                    btnTambah.requestFocus();
                }
            }
        });

        System.out.println("✓ AutoComplete setup berhasil!"); //KEBUTUHAN DEBUGGING
    }
}