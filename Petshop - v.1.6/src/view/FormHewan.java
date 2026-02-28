package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.HewanDAO;
import dao.PelangganDAO;
import model.Hewan;
import model.Pelanggan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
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
public class FormHewan extends javax.swing.JPanel {

    private HewanDAO hewanDAO;
    private PelangganDAO pelangganDAO;
    private DefaultTableModel tableModel;
    private boolean isEditMode = false;
    private List<Pelanggan> daftarPelangganDb;

    public FormHewan() {
        initComponents();
        btnBatal.putClientProperty("JButton.disabledText", Color.BLACK);
        
        hewanDAO = new HewanDAO();
        pelangganDAO = new PelangganDAO();
        setupTable();
        setupButtonActions();
        loadPelangganData();
        loadHewanData();
        btnBatal.setEnabled(false);
        setupAutoCompleteIDPelanggan(); 
        TableIconUtils.applyIconColumn(tableHewan, 5, "resources/images/icon_delete.svg", 16);        
        String idHewanAwal = IDGenerator.generateIdHewan();
        if (txtFieldIDHewan != null) {
           txtFieldIDHewan.setText(idHewanAwal);
        } else {
            txtFieldIDHewan.setText("Error: Cek koneksi DB");
        }
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) tableHewan.getModel();
        tableHewan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        tableHewan.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        tableHewan.getTableHeader().setOpaque(false);
        tableHewan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tableHewan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tableHewan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Listener untuk select row
        tableHewan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tableHewan.getSelectedRow();
                if (row >= 0) {
                    loadFormData(row);
                }
            }
        });

        // Tambah kolom Action (Edit & Delete)
        if (tableModel.getColumnCount() == 5) {
            tableModel.addColumn("Action");
        }
    }

    private void setupButtonActions() {
        // Mouse listener untuk table (Delete button)
        tableHewan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableHewan.rowAtPoint(evt.getPoint());
                int col = tableHewan.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 5) { // Kolom Action
                    deleteHewan(row);
                }
            }
        });
    }

    private void loadPelangganData() {
    try {
        daftarPelangganDb = pelangganDAO.getAllPelanggan();
        System.out.println("✓ Loaded " + daftarPelangganDb.size() + " pelanggan");
    } catch (Exception e) {
        daftarPelangganDb = new java.util.ArrayList<>();
        System.out.println("✗ Error load pelanggan: " + e.getMessage());
    }
}
    
    private void loadHewanData() {
        try {
            tableModel.setRowCount(0);
            List<Hewan> daftar = hewanDAO.getAllHewan();
            for (Hewan h : daftar) {
                tableModel.addRow(new Object[]{
                    h.getIdHewan(),
                    h.getIdPelanggan(),
                    h.getNamaHewan(),
                    h.getJenisHewan(),
                    h.getUmur(),
                    "Delete"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFormData(int row) {
        txtFieldIDHewan.setText((String) tableModel.getValueAt(row, 0));
        txtFieldIDPelanggan.setText((String) tableModel.getValueAt(row, 1));
        txtFieldNamaHewan.setText((String) tableModel.getValueAt(row, 2));
        txtFieldJenisHewan.setText((String) tableModel.getValueAt(row, 3));
        txtFieldUmur.setText(String.valueOf(tableModel.getValueAt(row, 4)));

        txtFieldIDHewan.setEditable(false); // ID tidak bisa diedit
        btnTambah.setText("Update");
        btnBatal.setEnabled(true);
        isEditMode = true;
    }

    private void clearForm() {
        txtFieldIDHewan.setText("");
        txtFieldIDPelanggan.setText("");
        txtFieldNamaHewan.setText("");
        txtFieldJenisHewan.setText("");
        txtFieldUmur.setText("");
        txtFieldIDHewan.setEditable(true);
        btnTambah.setText("Tambah");
        btnBatal.setEnabled(false);
        isEditMode = false;
        tableHewan.clearSelection();
        labelShowData.setText("");
    }

    //Operasi CRUD 
    private void tambahHewan() {
        // Ambil data dari form
        String idHewan = txtFieldIDHewan.getText().trim();
        String idPelanggan = txtFieldIDPelanggan.getText().trim();
        String namaHewan = txtFieldNamaHewan.getText().trim();
        String jenisHewan = txtFieldJenisHewan.getText().trim();
        String umurStr = txtFieldUmur.getText().trim();

        // Validasi input
        if (idHewan.isEmpty() || idPelanggan.isEmpty() || namaHewan.isEmpty()
                || jenisHewan.isEmpty() || umurStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi umur (hanya angka)
        int umur;
        try {
            umur = Integer.parseInt(umurStr);
            if (umur < 0) {
                JOptionPane.showMessageDialog(this, "Umur harus angka positif!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Umur harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek apakah ID Hewan sudah ada
        Hewan existing = hewanDAO.getHewanById(idHewan);
        if (existing != null) {
            JOptionPane.showMessageDialog(this, "ID Hewan sudah ada! Gunakan ID lain.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek apakah ID Pelanggan ada
        Pelanggan pelanggan = pelangganDAO.getPelangganById(idPelanggan);
        if (pelanggan == null) {
            JOptionPane.showMessageDialog(this, "ID Pelanggan tidak ditemukan!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Buat object Hewan
        Hewan h = new Hewan(idHewan, idPelanggan, namaHewan, jenisHewan, umur);

        // Simpan ke database
        if (hewanDAO.tambahHewan(h)) {
            JOptionPane.showMessageDialog(this, "✓ Hewan berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadHewanData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan hewan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateHewan() {
        String idHewan = txtFieldIDHewan.getText().trim();
        String idPelanggan = txtFieldIDPelanggan.getText().trim();
        String namaHewan = txtFieldNamaHewan.getText().trim();
        String jenisHewan = txtFieldJenisHewan.getText().trim();
        String umurStr = txtFieldUmur.getText().trim();

        // Validasi input
        if (idHewan.isEmpty() || idPelanggan.isEmpty() || namaHewan.isEmpty()
                || jenisHewan.isEmpty() || umurStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi umur
        int umur;
        try {
            umur = Integer.parseInt(umurStr);
            if (umur < 0) {
                JOptionPane.showMessageDialog(this, "Umur harus angka positif!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Umur harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek apakah ID Pelanggan ada
        Pelanggan pelanggan = pelangganDAO.getPelangganById(idPelanggan);
        if (pelanggan == null) {
            JOptionPane.showMessageDialog(this, "ID Pelanggan tidak ditemukan!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Hewan h = new Hewan(idHewan, idPelanggan, namaHewan, jenisHewan, umur);

        if (hewanDAO.updateHewan(h)) {
            JOptionPane.showMessageDialog(this, "✓ Hewan berhasil diupdate!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadHewanData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate hewan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteHewan(int row) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus hewan ini?\nPeringatan: Data transaksi terkait juga akan terpengaruh!",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String idHewan = (String) tableModel.getValueAt(row, 0);

            if (hewanDAO.deleteHewan(idHewan)) {
                JOptionPane.showMessageDialog(this, "✓ Hewan berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadHewanData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus hewan!\nMungkin ada data transaksi yang terkait.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchHewan() {
        String keyword = searchBar.getText().trim();

        if (keyword.isEmpty() || keyword.equals("Search")) {
            loadHewanData();
            labelShowData.setText("");
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<Hewan> daftar = hewanDAO.getAllHewan();
            keyword = keyword.toLowerCase();
            int count = 0;

            //Untuk check kondisi
            for (Hewan h : daftar) {
                if (h.getNamaHewan().toLowerCase().contains(keyword)
                        || h.getIdHewan().toLowerCase().contains(keyword)
                        || h.getIdPelanggan().toLowerCase().contains(keyword)
                        || h.getJenisHewan().toLowerCase().contains(keyword)
                        || String.valueOf(h.getUmur()).contains(keyword)) {
                    tableModel.addRow(new Object[]{
                        h.getIdHewan(),
                        h.getIdPelanggan(),
                        h.getNamaHewan(),
                        h.getJenisHewan(),
                        h.getUmur(),
                        "Delete"
                    });
                    count++;
                }
            }

            labelShowData.setText("<html><b style='color:black;'>" + count + " hewan ditemukan</b></html>");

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
        labelIDHewan = new javax.swing.JLabel();
        txtFieldIDHewan = new javax.swing.JTextField();
        labelIDPelanggan = new javax.swing.JLabel();
        txtFieldIDPelanggan = new javax.swing.JTextField();
        labelNamaHewan = new javax.swing.JLabel();
        txtFieldNamaHewan = new javax.swing.JTextField();
        labelJenisHewan = new javax.swing.JLabel();
        txtFieldJenisHewan = new javax.swing.JTextField();
        labelUmur = new javax.swing.JLabel();
        txtFieldUmur = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tableHewan = new javax.swing.JTable();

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
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_hewan.svg"));
        detailPanel.setText("HEWAN");
        detailPanel.setIconTextGap(10);
        detailPanel.setMaximumSize(new java.awt.Dimension(150, 50));
        detailPanel.setMinimumSize(new java.awt.Dimension(150, 50));
        detailPanel.setPreferredSize(new java.awt.Dimension(150, 50));
        containerDetailPanel.add(detailPanel, java.awt.BorderLayout.WEST);

        wrapperHeader.add(containerDetailPanel);

        labelShowData.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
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
        body.setPreferredSize(new java.awt.Dimension(1720, 60));
        body.setRequestFocusEnabled(false);
        body.setLayout(new java.awt.GridBagLayout());

        labelIDHewan.setText("ID Hewan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(labelIDHewan, gridBagConstraints);

        txtFieldIDHewan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldIDHewan.setMaximumSize(new java.awt.Dimension(150, 30));
        txtFieldIDHewan.setMinimumSize(new java.awt.Dimension(150, 30));
        txtFieldIDHewan.setPreferredSize(new java.awt.Dimension(150, 30));
        txtFieldIDHewan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFieldIDHewanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtFieldIDHewan, gridBagConstraints);

        labelIDPelanggan.setText("ID Pelanggan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelIDPelanggan, gridBagConstraints);

        txtFieldIDPelanggan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldIDPelanggan.setMaximumSize(new java.awt.Dimension(150, 30));
        txtFieldIDPelanggan.setMinimumSize(new java.awt.Dimension(150, 30));
        txtFieldIDPelanggan.setPreferredSize(new java.awt.Dimension(150, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtFieldIDPelanggan, gridBagConstraints);

        labelNamaHewan.setText("Nama Hewan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelNamaHewan, gridBagConstraints);

        txtFieldNamaHewan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldNamaHewan.setMaximumSize(new java.awt.Dimension(150, 30));
        txtFieldNamaHewan.setMinimumSize(new java.awt.Dimension(150, 30));
        txtFieldNamaHewan.setPreferredSize(new java.awt.Dimension(150, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtFieldNamaHewan, gridBagConstraints);

        labelJenisHewan.setText("Jenis Hewan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelJenisHewan, gridBagConstraints);

        txtFieldJenisHewan.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1))));
        txtFieldJenisHewan.setMaximumSize(new java.awt.Dimension(150, 30));
        txtFieldJenisHewan.setMinimumSize(new java.awt.Dimension(150, 30));
        txtFieldJenisHewan.setPreferredSize(new java.awt.Dimension(150, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtFieldJenisHewan, gridBagConstraints);

        labelUmur.setText("Umur");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelUmur, gridBagConstraints);

        txtFieldUmur.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldUmur.setMaximumSize(new java.awt.Dimension(150, 30));
        txtFieldUmur.setMinimumSize(new java.awt.Dimension(150, 30));
        txtFieldUmur.setPreferredSize(new java.awt.Dimension(150, 30));
        txtFieldUmur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFieldUmurActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(txtFieldUmur, gridBagConstraints);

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

        containerDetail.add(body, java.awt.BorderLayout.WEST);

        containerContent.add(containerDetail, java.awt.BorderLayout.NORTH);

        containerTable.setMaximumSize(new java.awt.Dimension(1720, 780));
        containerTable.setMinimumSize(new java.awt.Dimension(1720, 780));
        containerTable.setPreferredSize(new java.awt.Dimension(1720, 780));
        containerTable.setLayout(new java.awt.BorderLayout());

        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0))));

        tableHewan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Hewan", "ID Pelanggan", "Nama Hewan", "Jenis Hewan", "Umur"
            }
        ));
        tableHewan.setGridColor(new java.awt.Color(255, 255, 255));
        tableHewan.setRowHeight(30);
        tableHewan.getTableHeader().setResizingAllowed(false);
        tableHewan.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableHewan);
        tableHewan.getAccessibleContext().setAccessibleName("");
        tableHewan.getAccessibleContext().setAccessibleDescription("");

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
        searchHewan();
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
        searchHewan();
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed

    }//GEN-LAST:event_searchBarActionPerformed

    private void txtFieldIDHewanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFieldIDHewanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFieldIDHewanActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        if (isEditMode) {
            updateHewan();
        } else {
            tambahHewan();
        }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        clearForm();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void txtFieldUmurActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFieldUmurActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFieldUmurActionPerformed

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
    private javax.swing.JLabel labelIDHewan;
    private javax.swing.JLabel labelIDPelanggan;
    private javax.swing.JLabel labelJenisHewan;
    private javax.swing.JLabel labelNamaHewan;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JLabel labelUmur;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tableHewan;
    private javax.swing.JTextField txtFieldIDHewan;
    private javax.swing.JTextField txtFieldIDPelanggan;
    private javax.swing.JTextField txtFieldJenisHewan;
    private javax.swing.JTextField txtFieldNamaHewan;
    private javax.swing.JTextField txtFieldUmur;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables

    private void setupAutoCompleteIDPelanggan() {
    // Buat popup untuk ID Pelanggan
    JPopupMenu pelangganPopup = new JPopupMenu();
    pelangganPopup.setFocusable(false);
    DefaultListModel<String> pelangganModel = new DefaultListModel<>();
    JList<String> pelangganList = new JList<>(pelangganModel);
    
    pelangganList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    pelangganList.setFont(new Font("Segoe UI", 0, 12));
    pelangganList.setFocusable(false);
    
    JScrollPane pelangganScroll = new JScrollPane(pelangganList);
    pelangganScroll.setPreferredSize(new Dimension(400, 150));
    pelangganScroll.setFocusable(false);
    pelangganPopup.add(pelangganScroll);
    
    // ===== KEY LISTENER UNTUK txtFieldIDPelanggan =====
    txtFieldIDPelanggan.addKeyListener(new java.awt.event.KeyAdapter() {
        @Override
        public void keyReleased(java.awt.event.KeyEvent evt) {
            String text = txtFieldIDPelanggan.getText().trim().toLowerCase();
            pelangganModel.clear();
            
            if (text.isEmpty()) {
                pelangganPopup.setVisible(false);
                return;
            }
            
            // Cari pelanggan yang cocok dengan keyword
            for (Pelanggan p : daftarPelangganDb) {
                String display = p.getIdPelanggan() + " - " + 
                                p.getNamaPelanggan() + " - " + 
                                p.getAlamat();
                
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
                        String idPelanggan = selected.split(" - ")[0];
                        txtFieldIDPelanggan.setText(idPelanggan);
                        
                        // Tampilkan info pelanggan di label
                        for (Pelanggan p : daftarPelangganDb) {
                            if (p.getIdPelanggan().equals(idPelanggan)) {
                                labelShowData.setText("<html><b>Pelanggan: </b>" + 
                                    p.getNamaPelanggan() + " | " +
                                    "<b>ID:</b> " + p.getIdPelanggan() + " | " +
                                    "<b>Alamat:</b> " + p.getAlamat() + " | " +
                                    "<b>No. Telp:</b> " + p.getNoTelepon() + "</html>");
                                break;
                            }
                        }
                        
                        pelangganPopup.setVisible(false);
                        txtFieldNamaHewan.requestFocus();
                    }
                    evt.consume();
                    
                } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    pelangganPopup.setVisible(false);
                    evt.consume();
                }
            }
        }
    });
    
    // ===== MOUSE LISTENER =====
    pelangganList.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            String selected = pelangganList.getSelectedValue();
            if (selected != null) {
                String idPelanggan = selected.split(" - ")[0];
                txtFieldIDPelanggan.setText(idPelanggan);
                
                for (Pelanggan p : daftarPelangganDb) {
                    if (p.getIdPelanggan().equals(idPelanggan)) {
                        labelShowData.setText("<html><b>Pelanggan: </b>" + 
                            p.getNamaPelanggan() + " | " +
                            "<b>ID:</b> " + p.getIdPelanggan() + " | " +
                            "<b>Alamat:</b> " + p.getAlamat() + " | " +
                            "<b>No. Telp:</b> " + p.getNoTelepon() + "</html>");
                        break;
                    }
                }
                
                pelangganPopup.setVisible(false);
                txtFieldNamaHewan.requestFocus();
            }
        }
    });
    
    // ===== FOCUS LISTENER =====
    txtFieldIDPelanggan.addFocusListener(new java.awt.event.FocusAdapter() {
        @Override
        public void focusLost(java.awt.event.FocusEvent evt) {
            SwingUtilities.invokeLater(() -> {
                if (!pelangganList.hasFocus()) {
                    pelangganPopup.setVisible(false);
                }
            });
        }
    });
    
    System.out.println("✓ AutoComplete ID Pelanggan setup berhasil!");
}
}
