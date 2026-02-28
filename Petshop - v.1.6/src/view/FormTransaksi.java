package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.LayananDAO;
import model.Layanan;
import util.IDGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import dao.*;
import java.text.SimpleDateFormat;
import model.Transaksi;

import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.sql.Timestamp;
import dao.TransaksiDAO;
import dao.PelangganDAO;
import model.Pelanggan;
import model.Transaksi;
import util.TableIconUtils;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */
public class FormTransaksi extends javax.swing.JPanel {

    private TransaksiDAO transaksiDAO;
    private DefaultTableModel tableModel;
    private boolean isEditMode = false;

    private List<Pelanggan> daftarPelangganDb;

    public FormTransaksi() {
        initComponents();
        btnBatal.putClientProperty("JButton.disabledText", Color.BLACK);

        transaksiDAO = new TransaksiDAO();
        setupTable();
        loadTransaksiData();
        btnBatal.setEnabled(false);
        loadPelangganData();
        setupButtonActions();
        setupAutoCompleteFields();
        TableIconUtils.applyIconColumn(tableTransaksi, 4, "resources/images/icon_delete.svg", 16);

        String idTransaksiAwal = IDGenerator.generateIdTransaksi();
        if (txtfieldIDTransaksi != null) {
            txtfieldIDTransaksi.setText(idTransaksiAwal);
        } else {
            txtfieldIDTransaksi.setText("Error: Cek koneksi DB");
        }
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) tableTransaksi.getModel();
        tableTransaksi.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        tableTransaksi.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        tableTransaksi.getTableHeader().setOpaque(false);
        tableTransaksi.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tableTransaksi.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tableTransaksi.setRowHeight(30);
        tableTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tableTransaksi.getColumnModel().getColumn(0).setPreferredWidth(120); // ID Transaksi
        tableTransaksi.getColumnModel().getColumn(1).setPreferredWidth(120); // ID Pelanggan
        tableTransaksi.getColumnModel().getColumn(2).setPreferredWidth(180); // Tanggal Transaksi
        tableTransaksi.getColumnModel().getColumn(3).setPreferredWidth(150); // Total Biaya Belanja

        tableTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tableTransaksi.getSelectedRow();
                if (row >= 0) {
                    loadFormData(row);
                }
            }
        });

        if (tableModel.getColumnCount() == 4) {
            tableModel.addColumn("Action");
        }
    }

    private void setupButtonActions() {
        tableTransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableTransaksi.rowAtPoint(evt.getPoint());
                int col = tableTransaksi.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 4) {
                    deleteTransaksi(row);
                }
            }
        });
    }

    private void loadTransaksiData() {
        try {
            tableModel.setRowCount(0);
            List<Transaksi> daftar = transaksiDAO.getAllTransaksi();

            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");

            for (Transaksi t : daftar) {
                String tanggal = "";
                if (t.getTanggalTransaksi() != null) {
                    tanggal = sdf.format(t.getTanggalTransaksi());
                }

                String biaya = "";
                if (t.getTotalBiaya() != null) {
                    biaya = "Rp " + String.format("%,.0f", t.getTotalBiaya());
                }

                tableModel.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getIdPelanggan(),
                    tanggal, // bisa kosong jika null
                    biaya, // bisa kosong jika null
                    "Delete"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFormData(int row) {
        txtfieldIDTransaksi.setText((String) tableModel.getValueAt(row, 0));
        txtFieldIDPelanggan.setText((String) tableModel.getValueAt(row, 1));

        // Tanggal (bisa kosong)
        String tanggal = (String) tableModel.getValueAt(row, 2);
        txtFieldTanggalTransaksi.setText(tanggal != null ? tanggal : "");

        // Total Biaya (bisa kosong)
        String biayaStr = tableModel.getValueAt(row, 3).toString();
        if (biayaStr != null && !biayaStr.isEmpty() && !biayaStr.equals("Rp ")) {
            biayaStr = biayaStr.replace("Rp ", "")
                    .replace(",", "")
                    .replace(".", "");
            textFieldTotalBiaya.setText(biayaStr);
        } else {
            textFieldTotalBiaya.setText("");
        }

        txtfieldIDTransaksi.setEditable(false);
        btnTambah.setText("Update");
        btnBatal.setEnabled(true);
        isEditMode = true;
    }

    private void clearForm() {
        txtfieldIDTransaksi.setText("");
        txtFieldIDPelanggan.setText("");
        txtFieldTanggalTransaksi.setText("");
        textFieldTotalBiaya.setText("");
        txtfieldIDTransaksi.setEditable(true);
        btnTambah.setText("Tambah");
        btnBatal.setEnabled(false);
        isEditMode = false;
        tableTransaksi.clearSelection();
        labelShowData.setText("");
    }

    private void tambahTransaksi() {
        String id = txtfieldIDTransaksi.getText().trim();
        String idPelanggan = txtFieldIDPelanggan.getText().trim();
        String tanggalStr = txtFieldTanggalTransaksi.getText().trim();
        String biayaStr = textFieldTotalBiaya.getText().trim();

        String idTransaksiAwal = IDGenerator.generateIdTransaksi();

        // Validasi wajib hanya ID Transaksi dan ID Pelanggan
        if (id.isEmpty() || idPelanggan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Transaksi dan ID Pelanggan harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi apakah pelanggan ada
        PelangganDAO pelangganDAO = new PelangganDAO();
        if (pelangganDAO.getPelangganById(idPelanggan) == null) {
            JOptionPane.showMessageDialog(this, "ID Pelanggan tidak ditemukan!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Parse tanggal (bisa null)
        Timestamp tanggal = null;
        if (!tanggalStr.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
                java.util.Date parsed = sdf.parse(tanggalStr);
                tanggal = new Timestamp(parsed.getTime());
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this,
                        "Format tanggal salah! Gunakan format: dd-MM-yyyy HH:mm\nContoh: 25-12-2024 14:30",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // Parse total biaya (bisa null)
        BigDecimal totalBiaya = null;
        if (!biayaStr.isEmpty()) {
            try {
                totalBiaya = new BigDecimal(biayaStr);
                if (totalBiaya.compareTo(BigDecimal.ZERO) <= 0) {
                    JOptionPane.showMessageDialog(this, "Total biaya harus lebih dari 0!",
                            "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Total biaya harus berupa angka!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (transaksiDAO.getTransaksiById(id) != null) {
            JOptionPane.showMessageDialog(this, "ID Transaksi sudah ada! Gunakan ID lain.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Transaksi t = new Transaksi(id, idPelanggan, tanggal, totalBiaya);

        if (transaksiDAO.tambahTransaksi(t)) {
            JOptionPane.showMessageDialog(this, "✓ Transaksi berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadTransaksiData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan transaksi!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTransaksi() {
        String id = txtfieldIDTransaksi.getText().trim();
        String idPelanggan = txtFieldIDPelanggan.getText().trim();
        String tanggalStr = txtFieldTanggalTransaksi.getText().trim();
        String biayaStr = textFieldTotalBiaya.getText().trim();

        // Validasi wajib hanya ID Transaksi dan ID Pelanggan
        if (id.isEmpty() || idPelanggan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Transaksi dan ID Pelanggan harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi apakah pelanggan ada
        PelangganDAO pelangganDAO = new PelangganDAO();
        if (pelangganDAO.getPelangganById(idPelanggan) == null) {
            JOptionPane.showMessageDialog(this, "ID Pelanggan tidak ditemukan!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Parse tanggal (bisa null)
        Timestamp tanggal = null;
        if (!tanggalStr.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
                java.util.Date parsed = sdf.parse(tanggalStr);
                tanggal = new Timestamp(parsed.getTime());
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this,
                        "Format tanggal salah! Gunakan format: dd-MM-yyyy HH:mm\nContoh: 25-12-2024 14:30",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // Parse total biaya (bisa null)
        BigDecimal totalBiaya = null;
        if (!biayaStr.isEmpty()) {
            try {
                totalBiaya = new BigDecimal(biayaStr);
                if (totalBiaya.compareTo(BigDecimal.ZERO) <= 0) {
                    JOptionPane.showMessageDialog(this, "Total biaya harus lebih dari 0!",
                            "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Total biaya harus berupa angka!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Transaksi t = new Transaksi(id, idPelanggan, tanggal, totalBiaya);

        if (transaksiDAO.updateTransaksi(t)) {
            JOptionPane.showMessageDialog(this, "✓ Transaksi berhasil diupdate!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadTransaksiData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate transaksi!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTransaksi(int row) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus transaksi ini?\nPeringatan: Data detail transaksi (produk & layanan) juga akan terhapus!",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String id = (String) tableModel.getValueAt(row, 0);

            if (transaksiDAO.deleteTransaksi(id)) {
                JOptionPane.showMessageDialog(this, "✓ Transaksi berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadTransaksiData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus transaksi!\nMungkin ada data terkait yang masih ada.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchTransaksi() {
        String keyword = searchBar.getText().trim();

        if (keyword.isEmpty() || keyword.equals("Search Pelanggan")) {
            loadTransaksiData();
            labelShowData.setText("");
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<Transaksi> daftar = transaksiDAO.getAllTransaksi();
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            keyword = keyword.toLowerCase();
            int count = 0;

            for (Transaksi t : daftar) {
                String tanggal = "";
                if (t.getTanggalTransaksi() != null) {
                    tanggal = sdf.format(t.getTanggalTransaksi());
                }

                String biaya = "";
                if (t.getTotalBiaya() != null) {
                    biaya = "Rp " + String.format("%,.0f", t.getTotalBiaya());
                }

                // Cari di semua field (termasuk yang null)
                if (t.getIdTransaksi().toLowerCase().contains(keyword)
                        || t.getIdPelanggan().toLowerCase().contains(keyword)
                        || tanggal.toLowerCase().contains(keyword)
                        || biaya.toLowerCase().contains(keyword)) {
                    tableModel.addRow(new Object[]{
                        t.getIdTransaksi(),
                        t.getIdPelanggan(),
                        tanggal,
                        biaya,
                        "Delete"
                    });
                    count++;
                }
            }

            labelShowData.setText("<html><b style='color:black;'>" + count + " transaksi ditemukan</b></html>");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error search: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        wrapperHeader = new javax.swing.JPanel();
        containerDetailPanel = new javax.swing.JPanel();
        detailPanel = new javax.swing.JLabel();
        labelShowData = new javax.swing.JLabel();
        containerUltilites = new javax.swing.JPanel();
        containerSearch = new javax.swing.JPanel();
        wrapperSearch = new javax.swing.JPanel();
        searchBar = new javax.swing.JTextField();
        buttonSearch = new javax.swing.JButton();
        containerContent = new javax.swing.JPanel();
        containerDetail = new javax.swing.JPanel();
        body = new javax.swing.JPanel();
        labelIDTransaksi = new javax.swing.JLabel();
        txtfieldIDTransaksi = new javax.swing.JTextField();
        labelIDPelanggan = new javax.swing.JLabel();
        txtFieldIDPelanggan = new javax.swing.JTextField();
        labelTanggalTransaksi = new javax.swing.JLabel();
        txtFieldTanggalTransaksi = new javax.swing.JTextField();
        labelTotalBiaya = new javax.swing.JLabel();
        textFieldTotalBiaya = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tableTransaksi = new javax.swing.JTable();

        setBackground(new java.awt.Color(255, 153, 153));
        setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 1, 1, new java.awt.Color(180, 180, 180)));
        setMaximumSize(new java.awt.Dimension(1720, 1080));
        setMinimumSize(new java.awt.Dimension(1720, 1080));
        setPreferredSize(new java.awt.Dimension(1720, 1080));
        setLayout(new java.awt.BorderLayout());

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
        detailPanel.setText("TRANSAKSI");
        detailPanel.setIconTextGap(10);
        detailPanel.setMaximumSize(new java.awt.Dimension(150, 50));
        detailPanel.setMinimumSize(new java.awt.Dimension(150, 50));
        detailPanel.setPreferredSize(new java.awt.Dimension(150, 50));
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

        add(wrapperHeader, java.awt.BorderLayout.PAGE_START);

        containerContent.setMaximumSize(new java.awt.Dimension(1720, 980));
        containerContent.setMinimumSize(new java.awt.Dimension(1720, 980));
        containerContent.setPreferredSize(new java.awt.Dimension(1720, 980));
        containerContent.setLayout(new java.awt.BorderLayout());

        containerDetail.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        containerDetail.setMaximumSize(new java.awt.Dimension(1720, 60));
        containerDetail.setMinimumSize(new java.awt.Dimension(1720, 60));
        containerDetail.setPreferredSize(new java.awt.Dimension(1720, 60));
        containerDetail.setLayout(new java.awt.BorderLayout());

        body.setMaximumSize(new java.awt.Dimension(1550, 60));
        body.setMinimumSize(new java.awt.Dimension(1550, 60));
        body.setPreferredSize(new java.awt.Dimension(1550, 60));
        body.setRequestFocusEnabled(false);
        body.setLayout(new java.awt.GridBagLayout());

        labelIDTransaksi.setText("ID Transaksi");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(labelIDTransaksi, gridBagConstraints);

        txtfieldIDTransaksi.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtfieldIDTransaksi.setMaximumSize(new java.awt.Dimension(100, 30));
        txtfieldIDTransaksi.setMinimumSize(new java.awt.Dimension(100, 30));
        txtfieldIDTransaksi.setPreferredSize(new java.awt.Dimension(100, 30));
        txtfieldIDTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtfieldIDTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtfieldIDTransaksi, gridBagConstraints);

        labelIDPelanggan.setText("ID Pelanggan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelIDPelanggan, gridBagConstraints);

        txtFieldIDPelanggan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldIDPelanggan.setMaximumSize(new java.awt.Dimension(100, 30));
        txtFieldIDPelanggan.setMinimumSize(new java.awt.Dimension(100, 30));
        txtFieldIDPelanggan.setPreferredSize(new java.awt.Dimension(100, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtFieldIDPelanggan, gridBagConstraints);

        labelTanggalTransaksi.setText("Tanggal Transaksi");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelTanggalTransaksi, gridBagConstraints);

        txtFieldTanggalTransaksi.setEditable(false);
        txtFieldTanggalTransaksi.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldTanggalTransaksi.setMaximumSize(new java.awt.Dimension(300, 30));
        txtFieldTanggalTransaksi.setMinimumSize(new java.awt.Dimension(300, 30));
        txtFieldTanggalTransaksi.setPreferredSize(new java.awt.Dimension(300, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtFieldTanggalTransaksi, gridBagConstraints);

        labelTotalBiaya.setText("Total Biaya Belanja");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelTotalBiaya, gridBagConstraints);

        textFieldTotalBiaya.setEditable(false);
        textFieldTotalBiaya.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldTotalBiaya.setMaximumSize(new java.awt.Dimension(200, 30));
        textFieldTotalBiaya.setMinimumSize(new java.awt.Dimension(200, 30));
        textFieldTotalBiaya.setPreferredSize(new java.awt.Dimension(200, 30));
        textFieldTotalBiaya.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldTotalBiayaActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldTotalBiaya, gridBagConstraints);

        btnTambah.setBackground(new java.awt.Color(153, 255, 153));
        btnTambah.setText("Tambah");
        btnTambah.setBorder(null);
        btnTambah.setMaximumSize(new java.awt.Dimension(75, 30));
        btnTambah.setMinimumSize(new java.awt.Dimension(75, 30));
        btnTambah.setPreferredSize(new java.awt.Dimension(75, 30));
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(btnTambah, gridBagConstraints);

        btnBatal.setBackground(new java.awt.Color(255, 102, 102));
        btnBatal.setText("Batal");
        btnBatal.setBorder(null);
        btnBatal.setMaximumSize(new java.awt.Dimension(75, 30));
        btnBatal.setMinimumSize(new java.awt.Dimension(75, 30));
        btnBatal.setPreferredSize(new java.awt.Dimension(75, 30));
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(btnBatal, gridBagConstraints);

        containerDetail.add(body, java.awt.BorderLayout.CENTER);

        containerContent.add(containerDetail, java.awt.BorderLayout.NORTH);

        containerTable.setMaximumSize(new java.awt.Dimension(1720, 780));
        containerTable.setMinimumSize(new java.awt.Dimension(1720, 780));
        containerTable.setPreferredSize(new java.awt.Dimension(1720, 780));
        containerTable.setLayout(new java.awt.BorderLayout());

        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0))));

        tableTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Transaksi", "ID Pelanggan", "Tanggal Transaksi", "Total Biaya Belanja"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, true, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableTransaksi.setGridColor(new java.awt.Color(255, 255, 255));
        tableTransaksi.setRowHeight(30);
        tableTransaksi.getTableHeader().setResizingAllowed(false);
        tableTransaksi.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableTransaksi);
        tableTransaksi.getAccessibleContext().setAccessibleName("");
        tableTransaksi.getAccessibleContext().setAccessibleDescription("");

        containerTable.add(scrollPane, java.awt.BorderLayout.CENTER);

        containerContent.add(containerTable, java.awt.BorderLayout.CENTER);

        add(containerContent, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void searchBarFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusGained
        if (searchBar.getText().equals("Search")) {
            searchBar.setText("");
            searchBar.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_searchBarFocusGained

    private void searchBarFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusLost
        if (searchBar.getText().isEmpty()) {
            searchBar.setText("Search");
            searchBar.setForeground(Color.GRAY);
        }
    }//GEN-LAST:event_searchBarFocusLost

    private void buttonSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSearchActionPerformed
        searchTransaksi();
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
        searchTransaksi();
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed

    }//GEN-LAST:event_searchBarActionPerformed

    private void txtfieldIDTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfieldIDTransaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtfieldIDTransaksiActionPerformed

    private void textFieldTotalBiayaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldTotalBiayaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldTotalBiayaActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        if (isEditMode) {
            updateTransaksi();
        } else {
            tambahTransaksi();
        }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        clearForm();
    }//GEN-LAST:event_btnBatalActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel body;
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton buttonSearch;
    private javax.swing.JPanel containerContent;
    private javax.swing.JPanel containerDetail;
    private javax.swing.JPanel containerDetailPanel;
    private javax.swing.JPanel containerSearch;
    private javax.swing.JPanel containerTable;
    private javax.swing.JPanel containerUltilites;
    private javax.swing.JLabel detailPanel;
    private javax.swing.JLabel labelIDPelanggan;
    private javax.swing.JLabel labelIDTransaksi;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JLabel labelTanggalTransaksi;
    private javax.swing.JLabel labelTotalBiaya;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tableTransaksi;
    private javax.swing.JTextField textFieldTotalBiaya;
    private javax.swing.JTextField txtFieldIDPelanggan;
    private javax.swing.JTextField txtFieldTanggalTransaksi;
    private javax.swing.JTextField txtfieldIDTransaksi;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables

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

    private void setupAutoCompleteFields() {
        // ========== POPUP UNTUK ID PELANGGAN ==========
        JPopupMenu pelangganPopup = new JPopupMenu();
        pelangganPopup.setFocusable(false);
        pelangganPopup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        DefaultListModel<String> pelangganModel = new DefaultListModel<>();
        JList<String> pelangganList = new JList<>(pelangganModel);
        pelangganList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pelangganList.setFont(new Font("Segoe UI", 0, 12));
        pelangganList.setFocusable(false);

        JScrollPane pelangganScroll = new JScrollPane(pelangganList);
        pelangganScroll.setPreferredSize(new Dimension(400, 150));
        pelangganScroll.setBorder(null);
        pelangganScroll.setFocusable(false);
        pelangganPopup.add(pelangganScroll);

        // ========== LISTENER UNTUK ID PELANGGAN ==========
        txtFieldIDPelanggan.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = txtFieldIDPelanggan.getText().trim().toLowerCase();
                pelangganModel.clear();

                if (text.isEmpty()) {
                    pelangganPopup.setVisible(false);
                    return;
                }

                for (Pelanggan p : daftarPelangganDb) {
                    String display = p.getIdPelanggan() + " - " + p.getNamaPelanggan()
                            + " (" + p.getNoTelepon() + ")";
                    if (display.toLowerCase().contains(text)) {
                        pelangganModel.addElement(display);
                    }
                }

                if (pelangganModel.getSize() > 0) {
                    pelangganList.setSelectedIndex(0);
                    pelangganPopup.show(txtFieldIDPelanggan, 0, txtFieldIDPelanggan.getHeight());
                } else {
                    pelangganPopup.setVisible(false);
                }
            }

            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (pelangganPopup.isVisible()) {
                    if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN) {
                        int idx = pelangganList.getSelectedIndex();
                        if (idx < pelangganModel.getSize() - 1) {
                            pelangganList.setSelectedIndex(idx + 1);
                            pelangganList.ensureIndexIsVisible(idx + 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_UP) {
                        int idx = pelangganList.getSelectedIndex();
                        if (idx > 0) {
                            pelangganList.setSelectedIndex(idx - 1);
                            pelangganList.ensureIndexIsVisible(idx - 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                        String selected = pelangganList.getSelectedValue();
                        if (selected != null) {
                            String id = selected.split(" - ")[0];
                            txtFieldIDPelanggan.setText(id);
                            pelangganPopup.setVisible(false);
                            txtFieldTanggalTransaksi.requestFocus();
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                        pelangganPopup.setVisible(false);
                        evt.consume();
                    }
                }
            }
        });

        pelangganList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                String selected = pelangganList.getSelectedValue();
                if (selected != null) {
                    String id = selected.split(" - ")[0];
                    txtFieldIDPelanggan.setText(id);
                    pelangganPopup.setVisible(false);
                    txtFieldTanggalTransaksi.requestFocus();
                }
            }
        });

        System.out.println("✓ AutoComplete setup berhasil!");
    }
}
