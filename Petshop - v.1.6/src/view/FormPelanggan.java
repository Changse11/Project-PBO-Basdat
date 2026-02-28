package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.PelangganDAO;
import model.Pelanggan;
import util.IDGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import util.TableIconUtils;

public class FormPelanggan extends javax.swing.JPanel {

    private PelangganDAO pelangganDAO;
    private DefaultTableModel tableModel;
    private boolean isEditMode = false;

    public FormPelanggan() {
        initComponents();
        btnBatal.putClientProperty("JButton.disabledText", Color.BLACK);

        pelangganDAO = new PelangganDAO();
        setupTable();
        setupButtonActions();
        loadPelangganData();
        btnBatal.setEnabled(false);
        TableIconUtils.applyIconColumn(tablePelanggan, 4, "resources/images/icon_delete.svg", 16);

        String idPelangganAwal = IDGenerator.generateIdPelanggan();
        if (textFieldIDPelanggan != null) {
            textFieldIDPelanggan.setText(idPelangganAwal );
        } else {
            textFieldIDPelanggan.setText("Error: Cek koneksi DB");
        }
    }

    
    
    private void setupTable() {
        tableModel = (DefaultTableModel) tablePelanggan.getModel();
        tablePelanggan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        tablePelanggan.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        tablePelanggan.getTableHeader().setOpaque(false);
        tablePelanggan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tablePelanggan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tablePelanggan.setRowHeight(30);
        tablePelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tablePelanggan.getColumnModel().getColumn(0).setPreferredWidth(120); // ID Produk
        tablePelanggan.getColumnModel().getColumn(1).setPreferredWidth(250); // Nama Pelanggan
        tablePelanggan.getColumnModel().getColumn(2).setPreferredWidth(200); // Alamat
        tablePelanggan.getColumnModel().getColumn(3).setPreferredWidth(120); // No Telp
        
        // Listener untuk select row
        tablePelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tablePelanggan.getSelectedRow();
                if (row >= 0) {
                    loadFormData(row);
                }
            }
        });

        // Tambah kolom Action (Edit & Delete)
        if (tableModel.getColumnCount() == 4) {
            tableModel.addColumn("Action");
        }
    }

    private void setupButtonActions() {
        // Action untuk button Tambah/Update
        btnTambah.addActionListener(evt -> {
            if (isEditMode) {
                updatePelanggan();
            } else {
                tambahPelanggan();
            }
        });

        // Action untuk button Batal
        btnBatal.addActionListener(evt -> clearForm());

        // Mouse listener untuk table (Delete button)
        tablePelanggan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tablePelanggan.rowAtPoint(evt.getPoint());
                int col = tablePelanggan.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 4) { // Kolom Action
                    deletePelanggan(row);
                }
            }
        });
    }

   private void loadPelangganData() {
        try {
            tableModel.setRowCount(0);
            List<Pelanggan> daftar = pelangganDAO.getAllPelanggan();
            for (Pelanggan p : daftar) {
                tableModel.addRow(new Object[]{
                    p.getIdPelanggan(),
                    p.getNamaPelanggan(),
                    p.getAlamat(),
                    p.getNoTelepon(),
                    "Delete"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFormData(int row) {
        textFieldIDPelanggan.setText((String) tableModel.getValueAt(row, 0));
        textFieldNama.setText((String) tableModel.getValueAt(row, 1));
        textFieldAlamat.setText((String) tableModel.getValueAt(row, 2));
        textFieldNoTelp.setText((String) tableModel.getValueAt(row, 3));

        textFieldIDPelanggan.setEditable(false); // ID tidak bisa diedit
        btnTambah.setText("Update");
        btnBatal.setEnabled(true);
        isEditMode = true;
    }

    private void clearForm() {
        textFieldIDPelanggan.setText("");
        textFieldNama.setText("");
        textFieldAlamat.setText("");
        textFieldNoTelp.setText("");
        textFieldIDPelanggan.setEditable(true);
        btnTambah.setText("Tambah");
        btnBatal.setEnabled(false);
        isEditMode = false;
        tablePelanggan.clearSelection();
        labelShowData.setText("");
    }

    private void tambahPelanggan() {
        // Ambil data dari form
        String id = textFieldIDPelanggan.getText().trim();
        String nama = textFieldNama.getText().trim();
        String alamat = textFieldAlamat.getText().trim();
        String noTelp = textFieldNoTelp.getText().trim();
        
        // Validasi input
        if (id.isEmpty() || nama.isEmpty() || alamat.isEmpty() || noTelp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi nomor telepon (hanya angka)
        if (!noTelp.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Nomor telepon harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek apakah ID sudah ada
        Pelanggan existing = pelangganDAO.getPelangganById(id);
        if (existing != null) {
            JOptionPane.showMessageDialog(this, "ID Pelanggan sudah ada! Gunakan ID lain.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Buat object Pelanggan
        Pelanggan p = new Pelanggan(id, nama, alamat, noTelp);

        // Simpan ke database
        if (pelangganDAO.tambahPelanggan(p)) {
            JOptionPane.showMessageDialog(this, "✓ Pelanggan berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadPelangganData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan pelanggan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePelanggan() {
        String id = textFieldIDPelanggan.getText().trim();
        String nama = textFieldNama.getText().trim();
        String alamat = textFieldAlamat.getText().trim();
        String noTelp = textFieldNoTelp.getText().trim();

        // Validasi input
        if (id.isEmpty() || nama.isEmpty() || alamat.isEmpty() || noTelp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi nomor telepon
        if (!noTelp.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Nomor telepon harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pelanggan p = new Pelanggan(id, nama, alamat, noTelp);

        if (pelangganDAO.updatePelanggan(p)) {
            JOptionPane.showMessageDialog(this, "✓ Pelanggan berhasil diupdate!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadPelangganData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate pelanggan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePelanggan(int row) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus pelanggan ini?\nPeringatan: Data transaksi terkait juga akan terpengaruh!",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String id = (String) tableModel.getValueAt(row, 0);

            if (pelangganDAO.deletePelanggan(id)) {
                JOptionPane.showMessageDialog(this, "✓ Pelanggan berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadPelangganData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus pelanggan!\nMungkin ada data transaksi yang terkait.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchPelanggan() {
        String keyword = searchBar.getText().trim();

        if (keyword.isEmpty() || keyword.equals("Search")) {
            loadPelangganData();
            labelShowData.setText("");
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<Pelanggan> daftar = pelangganDAO.getAllPelanggan();
            keyword = keyword.toLowerCase();
            int count = 0;

            for (Pelanggan p : daftar) {
                if (p.getNamaPelanggan().toLowerCase().contains(keyword)
                        || p.getIdPelanggan().toLowerCase().contains(keyword)
                        || p.getAlamat().toLowerCase().contains(keyword)
                        || p.getNoTelepon().contains(keyword)) {
                    tableModel.addRow(new Object[]{
                        p.getIdPelanggan(),
                        p.getNamaPelanggan(),
                        p.getAlamat(),
                        p.getNoTelepon(),
                        "Delete"
                    });
                    count++;
                }
            }

            labelShowData.setText("<html><b style='color:black;'>" + count + " pelanggan ditemukan</b></html>");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error search: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // AUTO-GENERATE ID (BONUS FEATURE)
    // Uncomment method ini dan tambahkan button "Generate ID" di GUI jika mau
    /*
    private void generateID() {
        String newId = IDGenerator.generateIdPelanggan();
        if (newId != null) {
            textFieldID.setText(newId);
        } else {
            JOptionPane.showMessageDialog(this, "Gagal generate ID!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    */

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
        labelIDPelanggan = new javax.swing.JLabel();
        textFieldIDPelanggan = new javax.swing.JTextField();
        labelNama = new javax.swing.JLabel();
        textFieldNama = new javax.swing.JTextField();
        labelAlamat = new javax.swing.JLabel();
        textFieldAlamat = new javax.swing.JTextField();
        labelNoTelp = new javax.swing.JLabel();
        textFieldNoTelp = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tablePelanggan = new javax.swing.JTable();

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
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_person.svg"));
        detailPanel.setText("PELANGGAN");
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

        body.setMaximumSize(new java.awt.Dimension(1600, 60));
        body.setMinimumSize(new java.awt.Dimension(1600, 60));
        body.setPreferredSize(new java.awt.Dimension(1600, 60));
        body.setRequestFocusEnabled(false);
        body.setLayout(new java.awt.GridBagLayout());

        labelIDPelanggan.setText("ID Pelanggan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(labelIDPelanggan, gridBagConstraints);

        textFieldIDPelanggan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldIDPelanggan.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldIDPelanggan.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldIDPelanggan.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldIDPelanggan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDPelangganActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldIDPelanggan, gridBagConstraints);

        labelNama.setText("Nama Pelanggan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelNama, gridBagConstraints);

        textFieldNama.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldNama.setMaximumSize(new java.awt.Dimension(200, 30));
        textFieldNama.setMinimumSize(new java.awt.Dimension(200, 30));
        textFieldNama.setPreferredSize(new java.awt.Dimension(200, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldNama, gridBagConstraints);

        labelAlamat.setText("Alamat");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelAlamat, gridBagConstraints);

        textFieldAlamat.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldAlamat.setMaximumSize(new java.awt.Dimension(300, 30));
        textFieldAlamat.setMinimumSize(new java.awt.Dimension(300, 30));
        textFieldAlamat.setPreferredSize(new java.awt.Dimension(300, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldAlamat, gridBagConstraints);

        labelNoTelp.setText("No Telepon");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelNoTelp, gridBagConstraints);

        textFieldNoTelp.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldNoTelp.setMaximumSize(new java.awt.Dimension(200, 30));
        textFieldNoTelp.setMinimumSize(new java.awt.Dimension(200, 30));
        textFieldNoTelp.setPreferredSize(new java.awt.Dimension(200, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldNoTelp, gridBagConstraints);

        btnTambah.setBackground(new java.awt.Color(153, 255, 153));
        btnTambah.setText("Tambah");
        btnTambah.setBorder(null);
        btnTambah.setMaximumSize(new java.awt.Dimension(75, 30));
        btnTambah.setMinimumSize(new java.awt.Dimension(75, 30));
        btnTambah.setPreferredSize(new java.awt.Dimension(75, 30));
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

        tablePelanggan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Pelanggan", "Nama Pelanggan", "Alamat", "No Telepon", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, true, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablePelanggan.setGridColor(new java.awt.Color(255, 255, 255));
        tablePelanggan.setRowHeight(30);
        tablePelanggan.getTableHeader().setResizingAllowed(false);
        tablePelanggan.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tablePelanggan);
        tablePelanggan.getAccessibleContext().setAccessibleName("");
        tablePelanggan.getAccessibleContext().setAccessibleDescription("");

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
searchPelanggan();
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
searchPelanggan();
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed

    }//GEN-LAST:event_searchBarActionPerformed

    private void textFieldIDPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldIDPelangganActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldIDPelangganActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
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
    private javax.swing.JLabel labelAlamat;
    private javax.swing.JLabel labelIDPelanggan;
    private javax.swing.JLabel labelNama;
    private javax.swing.JLabel labelNoTelp;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tablePelanggan;
    private javax.swing.JTextField textFieldAlamat;
    private javax.swing.JTextField textFieldIDPelanggan;
    private javax.swing.JTextField textFieldNama;
    private javax.swing.JTextField textFieldNoTelp;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
