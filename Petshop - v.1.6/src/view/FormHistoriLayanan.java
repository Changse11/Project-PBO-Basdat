package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.LayananDAO;
import dao.PelangganDAO;
import dao.HewanDAO;
import dao.TransaksiDAO;
import dao.TransaksiLayananDAO;
import model.Layanan;
import model.Pelanggan;
import model.Hewan;
import model.Transaksi;
import model.TransaksiLayanan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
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
public class FormHistoriLayanan extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TransaksiLayananDAO transaksiLayananDAO;
    private TransaksiDAO transaksiDAO;
    private PelangganDAO pelangganDAO;
    private HewanDAO hewanDAO;
    private LayananDAO layananDAO;
    private SimpleDateFormat dateFormat;

    public FormHistoriLayanan() {
        initComponents();

        // Inisialisasi DAO
        transaksiLayananDAO = new TransaksiLayananDAO();
        transaksiDAO = new TransaksiDAO();
        pelangganDAO = new PelangganDAO();
        hewanDAO = new HewanDAO();
        layananDAO = new LayananDAO();
        dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");

        // Setup table
        setupTable();
        setupButtonActions(); 
        TableIconUtils.applyIconColumn(tableHistoriLayanan, 9, "resources/images/icon_delete.svg", 16);

        // Load data
        loadHistoriLayanan();
    }

private void setupTable() {
    tableModel = (DefaultTableModel) tableHistoriLayanan.getModel();

    // Setup table appearance
    tableHistoriLayanan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
    tableHistoriLayanan.getTableHeader().setOpaque(false);
    tableHistoriLayanan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
    tableHistoriLayanan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
    tableHistoriLayanan.setRowHeight(30);
    tableHistoriLayanan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    // Set column widths
    tableHistoriLayanan.getColumnModel().getColumn(0).setPreferredWidth(100); // ID Transaksi
    tableHistoriLayanan.getColumnModel().getColumn(1).setPreferredWidth(100); // ID TLayanan
    tableHistoriLayanan.getColumnModel().getColumn(2).setPreferredWidth(120); // Tanggal Transaksi
    tableHistoriLayanan.getColumnModel().getColumn(3).setPreferredWidth(150); // Nama Pelanggan
    tableHistoriLayanan.getColumnModel().getColumn(4).setPreferredWidth(120); // Nama Hewan
    tableHistoriLayanan.getColumnModel().getColumn(5).setPreferredWidth(150); // Layanan
    tableHistoriLayanan.getColumnModel().getColumn(6).setPreferredWidth(120); // Tanggal Masuk
    tableHistoriLayanan.getColumnModel().getColumn(7).setPreferredWidth(120); // Tanggal Keluar
    tableHistoriLayanan.getColumnModel().getColumn(8).setPreferredWidth(100); // Subtotal

    // TAMBAHKAN KOLOM ACTION
    if (tableModel.getColumnCount() == 9) {
        tableModel.addColumn("Action");
        tableHistoriLayanan.getColumnModel().getColumn(9).setPreferredWidth(80); // Action
    }
}

    private void setupButtonActions() {
    tableHistoriLayanan.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            int row = tableHistoriLayanan.rowAtPoint(evt.getPoint());
            int col = tableHistoriLayanan.columnAtPoint(evt.getPoint());

            // Kolom 9 adalah kolom "Action" (Delete)
            if (row >= 0 && col == 9) {
                deleteTransaksiLayanan(row);
            }
        }
    });
}
    
    private void deleteTransaksiLayanan(int row) {
    int confirm = JOptionPane.showConfirmDialog(this,
            "Hapus data transaksi layanan ini?",
            "Konfirmasi", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);

    if (confirm == JOptionPane.YES_OPTION) {
        String idTLayanan = (String) tableModel.getValueAt(row, 1); // ID TLayanan di kolom 1

        if (transaksiLayananDAO.deleteTransaksiLayanan(idTLayanan)) {
            JOptionPane.showMessageDialog(this, 
                    "✓ Transaksi layanan berhasil dihapus!",
                    "Sukses", 
                    JOptionPane.INFORMATION_MESSAGE);
            loadHistoriLayanan();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus transaksi layanan!",
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
    
private void loadHistoriLayanan() {
    try {
        tableModel.setRowCount(0);

        List<Transaksi> daftarTransaksi = transaksiDAO.getAllTransaksi();
        int totalRows = 0;

        for (Transaksi transaksi : daftarTransaksi) {
            if (transaksi.getTanggalTransaksi() == null) {
                continue;
            }

            Pelanggan pelanggan = pelangganDAO.getPelangganById(transaksi.getIdPelanggan());
            String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "N/A";

            List<TransaksiLayanan> daftarLayanan = transaksiLayananDAO.getByIdTransaksi(transaksi.getIdTransaksi());

            if (daftarLayanan == null || daftarLayanan.isEmpty()) {
                continue;
            }

            for (TransaksiLayanan tl : daftarLayanan) {
                if (tl.getTanggalMasuk() == null || tl.getSubtotal() == null) {
                    continue;
                }

                Hewan hewan = hewanDAO.getHewanById(tl.getIdHewan());
                String namaHewan = hewan != null ? hewan.getNamaHewan() : "N/A";

                Layanan layanan = layananDAO.getLayananById(tl.getIdLayanan());
                String jenisLayanan = layanan != null ? layanan.getJenisLayanan() : "N/A";

                String tanggalTransaksi = dateFormat.format(transaksi.getTanggalTransaksi());
                String tanggalMasuk = dateFormat.format(tl.getTanggalMasuk());
                String tanggalKeluar = tl.getTanggalKeluar() != null
                        ? dateFormat.format(tl.getTanggalKeluar()) : "Belum Keluar";

                String subtotalStr = String.format("Rp %,.2f", tl.getSubtotal());

                // TAMBAHKAN "Delete" di akhir
                tableModel.addRow(new Object[]{
                    transaksi.getIdTransaksi(),
                    tl.getIdTLayanan(),
                    tanggalTransaksi,
                    namaPelanggan,
                    namaHewan,
                    jenisLayanan,
                    tanggalMasuk,
                    tanggalKeluar,
                    subtotalStr,
                    "Delete"
                });

                totalRows++;
            }
        }

        labelShowData.setText("<html><b style='color:black;'>" + totalRows + " transaksi layanan</b></html>");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Error loading histori layanan: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}

    private void searchTransaksi() {
        String keyword = searchBar.getText().trim();

        if (keyword.isEmpty() || keyword.equals("Search")) {
            loadHistoriLayanan();
            return;
        }

        try {
            tableModel.setRowCount(0);
            keyword = keyword.toLowerCase();
            int count = 0;

            // Ambil semua transaksi
            List<Transaksi> daftarTransaksi = transaksiDAO.getAllTransaksi();

            for (Transaksi transaksi : daftarTransaksi) {
                // Ambil data pelanggan
                Pelanggan pelanggan = pelangganDAO.getPelangganById(transaksi.getIdPelanggan());
                String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "N/A";

                // Ambil detail transaksi layanan
                List<TransaksiLayanan> daftarLayanan = transaksiLayananDAO.getByIdTransaksi(transaksi.getIdTransaksi());

                for (TransaksiLayanan tl : daftarLayanan) {
                    // Ambil data hewan
                    Hewan hewan = hewanDAO.getHewanById(tl.getIdHewan());
                    String namaHewan = hewan != null ? hewan.getNamaHewan() : "N/A";

                    // Ambil data layanan
                    Layanan layanan = layananDAO.getLayananById(tl.getIdLayanan());
                    String jenisLayanan = layanan != null ? layanan.getJenisLayanan() : "N/A";

                    // Filter berdasarkan keyword
                    if (transaksi.getIdTransaksi().toLowerCase().contains(keyword)
                            || tl.getIdTLayanan().toLowerCase().contains(keyword)
                            || namaPelanggan.toLowerCase().contains(keyword)
                            || namaHewan.toLowerCase().contains(keyword)
                            || jenisLayanan.toLowerCase().contains(keyword)) {

                        String tanggalTransaksi = dateFormat.format(transaksi.getTanggalTransaksi());
                        String tanggalMasuk = dateFormat.format(tl.getTanggalMasuk());
                        String tanggalKeluar = tl.getTanggalKeluar() != null
                                ? dateFormat.format(tl.getTanggalKeluar()) : "Belum Keluar";
                        String subtotalStr = String.format("Rp %,.2f", tl.getSubtotal());

                        tableModel.addRow(new Object[]{
                            transaksi.getIdTransaksi(),
                            tl.getIdTLayanan(),
                            tanggalTransaksi,
                            namaPelanggan,
                            namaHewan,
                            jenisLayanan,
                            tanggalMasuk,
                            tanggalKeluar,
                            "Delete",
                            subtotalStr
                        });

                        count++;
                    }
                }
            }

            labelShowData.setText("<html><b style='color:black;'>" + count + " transaksi ditemukan</b></html>");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error searching: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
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
        tableHistoriLayanan = new javax.swing.JTable();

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
        detailPanel.setText("HISTORI LAYANAN");
        detailPanel.setIconTextGap(10);
        detailPanel.setMaximumSize(new java.awt.Dimension(250, 50));
        detailPanel.setMinimumSize(new java.awt.Dimension(250, 50));
        detailPanel.setPreferredSize(new java.awt.Dimension(250, 50));
        containerDetailPanel.add(detailPanel, java.awt.BorderLayout.WEST);

        wrapperHeader.add(containerDetailPanel);

        labelShowData.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelShowData.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        labelShowData.setMaximumSize(new java.awt.Dimension(620, 100));
        labelShowData.setMinimumSize(new java.awt.Dimension(620, 100));
        labelShowData.setPreferredSize(new java.awt.Dimension(620, 100));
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

        tableHistoriLayanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Transaksi", "ID TLayanan", "Tanggal Transaksi", "Nama Pelanggan", "Nama hewan", "Layanan", "Tanggal Masuk", "Tanggal Keluar", "Sub Total", "Action"
            }
        ));
        tableHistoriLayanan.setGridColor(new java.awt.Color(255, 255, 255));
        tableHistoriLayanan.setRowHeight(30);
        tableHistoriLayanan.getTableHeader().setResizingAllowed(false);
        tableHistoriLayanan.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableHistoriLayanan);
        tableHistoriLayanan.getAccessibleContext().setAccessibleName("");
        tableHistoriLayanan.getAccessibleContext().setAccessibleDescription("");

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
        searchTransaksi();
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
        searchTransaksi();
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed
        searchTransaksi();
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
    private javax.swing.JTable tableHistoriLayanan;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
