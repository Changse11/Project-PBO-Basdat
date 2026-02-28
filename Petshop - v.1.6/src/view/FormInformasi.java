package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.TransaksiLayananDAO;
import dao.HewanDAO;
import dao.PelangganDAO;
import model.TransaksiLayanan;
import model.Hewan;
import model.Pelanggan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.util.List;
import util.TableIconUtils;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */
public class FormInformasi extends javax.swing.JPanel {

    private TransaksiLayananDAO transaksiLayananDAO;
    private HewanDAO hewanDAO;
    private PelangganDAO pelangganDAO;
    private DefaultTableModel tableModel;

    public FormInformasi() {
        initComponents();
        transaksiLayananDAO = new TransaksiLayananDAO();
        hewanDAO = new HewanDAO();
        pelangganDAO = new PelangganDAO();
        setupTable();
        setupTableActions();
        loadLayananData();
        TableIconUtils.applyIconColumn(tableInformasi, 8, "resources/images/icon_out.svg", 16);
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) tableInformasi.getModel();
        tableInformasi.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        tableInformasi.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));

        tableInformasi.getTableHeader().setOpaque(false);
        tableInformasi.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tableInformasi.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tableInformasi.setRowHeight(30);
        tableInformasi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void setupTableActions() {
        tableInformasi.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableInformasi.rowAtPoint(evt.getPoint());
                int col = tableInformasi.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 8) { // Kolom "Tombol Keluar"
                    checkoutPet(row);
                }
            }
        });
    }

    private void loadLayananData() {
        try {
            loadAllLayananHistory();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void loadAllLayananHistory() {
        try {
            tableModel.setRowCount(0);
            
            java.sql.Connection conn = koneksi.Koneksi.getKoneksi();

            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Gagal koneksi database!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "SELECT * FROM transaksi_layanan WHERE tanggal_keluar IS NULL ORDER BY tanggal_masuk DESC";
            java.sql.Statement stmt = conn.createStatement();
            java.sql.ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                String idTLayanan = rs.getString("id_tlayanan");
                String idTransaksi = rs.getString("id_transaksi");
                String idLayanan = rs.getString("id_layanan");
                String idHewan = rs.getString("id_hewan");
                java.sql.Timestamp tanggalMasuk = rs.getTimestamp("tanggal_masuk");
                java.sql.Timestamp tanggalKeluar = rs.getTimestamp("tanggal_keluar");

                // Get Hewan & Pelanggan info
                Hewan hewan = hewanDAO.getHewanById(idHewan);
                Pelanggan pelanggan = hewan != null
                        ? pelangganDAO.getPelangganById(hewan.getIdPelanggan()) : null;

                String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "-";
                String namaHewan = hewan != null ? hewan.getNamaHewan() : "-";

                tableModel.addRow(new Object[]{
                    idTLayanan,
                    idTransaksi,
                    idLayanan,
                    idHewan,
                    namaPelanggan,
                    namaHewan,
                    tanggalMasuk,
                    tanggalKeluar,
                    "Keluar"
                });
            }

            rs.close();
            stmt.close();
            conn.close();

            System.out.println("✓ Loaded " + tableModel.getRowCount() + " animals");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void searchLayanan() {
    String keyword = searchBar.getText().trim().toLowerCase();

    // Jika search kosong → tampilkan semua
    if (keyword.isEmpty()) {
        loadAllLayananHistory();
        labelShowData.setText("");
        return;
    }

    try {
        tableModel.setRowCount(0);

        java.sql.Connection conn = koneksi.Koneksi.getKoneksi();
        String sql = "SELECT * FROM transaksi_layanan WHERE tanggal_keluar IS NULL ORDER BY tanggal_masuk DESC";
        java.sql.Statement stmt = conn.createStatement();
        java.sql.ResultSet rs = stmt.executeQuery(sql);

        int count = 0;

        while (rs.next()) {
            String idTLayanan = rs.getString("id_tlayanan");
            String idTransaksi = rs.getString("id_transaksi");
            String idLayanan = rs.getString("id_layanan");
            String idHewan = rs.getString("id_hewan");
            java.sql.Timestamp tanggalMasuk = rs.getTimestamp("tanggal_masuk");
            java.sql.Timestamp tanggalKeluar = rs.getTimestamp("tanggal_keluar");

            Hewan hewan = hewanDAO.getHewanById(idHewan);
            Pelanggan pelanggan = hewan != null
                    ? pelangganDAO.getPelangganById(hewan.getIdPelanggan()) : null;

            String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "-";
            String namaHewan = hewan != null ? hewan.getNamaHewan() : "-";

            // Filter berdasarkan kolom: ID TLayanan, ID Transaksi, ID Hewan, Pelanggan, Hewan
            boolean match =
                    idTLayanan.toLowerCase().contains(keyword) ||
                    idTransaksi.toLowerCase().contains(keyword) ||
                    idHewan.toLowerCase().contains(keyword) ||
                    namaPelanggan.toLowerCase().contains(keyword) ||
                    namaHewan.toLowerCase().contains(keyword);

            if (match) {
                tableModel.addRow(new Object[]{
                        idTLayanan,
                        idTransaksi,
                        idLayanan,
                        idHewan,
                        namaPelanggan,
                        namaHewan,
                        tanggalMasuk,
                        tanggalKeluar,
                        "Keluar"
                });
                count++;
            }
        }

        labelShowData.setText("<html><b>" + count + " hasil ditemukan</b></html>");

        rs.close();
        stmt.close();
        conn.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error search: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}


    private void checkoutPet(int row) {
        String idTLayanan = (String) tableModel.getValueAt(row, 0);
        String namaHewan = (String) tableModel.getValueAt(row, 5);
        String namaPelanggan = (String) tableModel.getValueAt(row, 4);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Checkout " + namaHewan + " milik " + namaPelanggan + "?\n\n"
                + "Hewan akan dicatat keluar pada: " + new Timestamp(System.currentTimeMillis()),
                "Konfirmasi Checkout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Set tanggal keluar dengan timestamp saat ini
                Timestamp tanggalKeluar = new Timestamp(System.currentTimeMillis());

                // Update langsung ke database via DAO
                if (transaksiLayananDAO.updateTanggalKeluar(idTLayanan, tanggalKeluar)) {
                    JOptionPane.showMessageDialog(this,
                            "✓ Checkout Berhasil!\n\n"
                            + "Hewan: " + namaHewan + "\n"
                            + "Pelanggan: " + namaPelanggan + "\n"
                            + "Waktu Keluar: " + tanggalKeluar,
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);

                    // Hapus row dari table
                    tableModel.removeRow(row);

                    System.out.println("✓ " + namaHewan + " checkout pada " + tanggalKeluar);

                } else {
                    JOptionPane.showMessageDialog(this, "Gagal update database!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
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
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tableInformasi = new javax.swing.JTable();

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
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_Layanan.svg"));
        detailPanel.setText("INFORMASI LAYANAN");
        detailPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        detailPanel.setIconTextGap(10);
        detailPanel.setMaximumSize(new java.awt.Dimension(250, 50));
        detailPanel.setMinimumSize(new java.awt.Dimension(250, 50));
        detailPanel.setPreferredSize(new java.awt.Dimension(250, 50));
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

        containerTable.setMaximumSize(new java.awt.Dimension(1720, 780));
        containerTable.setMinimumSize(new java.awt.Dimension(1720, 780));
        containerTable.setPreferredSize(new java.awt.Dimension(1720, 780));
        containerTable.setLayout(new java.awt.BorderLayout());

        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0))));
        scrollPane.setMaximumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setMinimumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setPreferredSize(new java.awt.Dimension(1720, 980));

        tableInformasi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID TLayanan", "ID Transaksi", "ID Layanan", "ID Hewan", "Pelanggan", "Hewan", "Tanggal Masuk", "Tanggal Keluar", "Tombol Keluar"
            }
        ));
        tableInformasi.setGridColor(new java.awt.Color(255, 255, 255));
        tableInformasi.setRowHeight(30);
        tableInformasi.getTableHeader().setResizingAllowed(false);
        tableInformasi.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableInformasi);
        tableInformasi.getAccessibleContext().setAccessibleName("");
        tableInformasi.getAccessibleContext().setAccessibleDescription("");

        containerTable.add(scrollPane, java.awt.BorderLayout.CENTER);

        containerContent.add(containerTable, java.awt.BorderLayout.CENTER);

        add(containerContent, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void searchBarFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusGained
    if (searchBar.getText().equals("Search")) {
        searchBar.setText("");
    }
    }//GEN-LAST:event_searchBarFocusGained

    private void searchBarFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusLost
    if (searchBar.getText().trim().isEmpty()) {
        searchBar.setText("Search");
    
}

    }//GEN-LAST:event_searchBarFocusLost

    private void buttonSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSearchActionPerformed
    searchLayanan();
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
    searchLayanan();
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed
    searchLayanan();
    }//GEN-LAST:event_searchBarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buttonSearch;
    private javax.swing.JPanel containerContent;
    private javax.swing.JPanel containerDetailPanel;
    private javax.swing.JPanel containerSearch;
    private javax.swing.JPanel containerTable;
    private javax.swing.JPanel containerUltilites;
    private javax.swing.JLabel detailPanel;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tableInformasi;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
