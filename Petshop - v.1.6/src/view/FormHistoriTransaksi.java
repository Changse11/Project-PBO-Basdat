package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.LayananDAO;
import dao.PelangganDAO;
import dao.HewanDAO;
import dao.ProdukDAO;
import model.Layanan;
import model.Pelanggan;
import model.Hewan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import util.IDGenerator;
import dao.TransaksiDAO;
import dao.TransaksiLayananDAO;
import dao.TransaksiProdukDAO;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import model.Produk;
import model.Transaksi;
import model.TransaksiLayanan;
import model.TransaksiProduk;
import util.TableIconUtils;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */
public class FormHistoriTransaksi extends javax.swing.JPanel {

    private TransaksiDAO transaksiDAO;
    private TransaksiProdukDAO transaksiProdukDAO;
    private TransaksiLayananDAO transaksiLayananDAO;
    private PelangganDAO pelangganDAO;
    private ProdukDAO produkDAO;
    private LayananDAO layananDAO;
    private HewanDAO hewanDAO;

    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat;

    public FormHistoriTransaksi() {
        initComponents();
        initializeComponents();
    }

    private void initializeComponents() {
        // Inisialisasi ke DAO
        transaksiDAO = new TransaksiDAO();
        transaksiProdukDAO = new TransaksiProdukDAO();
        transaksiLayananDAO = new TransaksiLayananDAO();
        pelangganDAO = new PelangganDAO();
        produkDAO = new ProdukDAO();
        layananDAO = new LayananDAO();
        hewanDAO = new HewanDAO();

        TableIconUtils.applyIconColumn(tableHistoriTransaksi, 11, "resources/images/icon_delete.svg", 16);

        
        // Date formatter
        dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        // Configure table
        setupTable();
        setupTableActions();

        // Load data
        loadAllTransaksi();
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) tableHistoriTransaksi.getModel();

        var header = tableHistoriTransaksi.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setOpaque(false);
        header.setBackground(new Color(230, 230, 230));
        header.setForeground(new Color(50, 50, 50));

        tableHistoriTransaksi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableHistoriTransaksi.setRowHeight(35);
        tableHistoriTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tableHistoriTransaksi.getColumnModel().getColumn(0).setPreferredWidth(100);  // ID Transaksi
        tableHistoriTransaksi.getColumnModel().getColumn(1).setPreferredWidth(120);  // Pelanggan
        tableHistoriTransaksi.getColumnModel().getColumn(2).setPreferredWidth(150);  // Produk
        tableHistoriTransaksi.getColumnModel().getColumn(3).setPreferredWidth(80);   // Jumlah
        tableHistoriTransaksi.getColumnModel().getColumn(4).setPreferredWidth(100);  // Hewan
        tableHistoriTransaksi.getColumnModel().getColumn(5).setPreferredWidth(150);  // Layanan
        tableHistoriTransaksi.getColumnModel().getColumn(6).setPreferredWidth(120);  // Tanggal Masuk
        tableHistoriTransaksi.getColumnModel().getColumn(7).setPreferredWidth(120);  // Tanggal Keluar
        tableHistoriTransaksi.getColumnModel().getColumn(8).setPreferredWidth(130);  // Subtotal Produk
        tableHistoriTransaksi.getColumnModel().getColumn(9).setPreferredWidth(130);  // Subtotal Layanan
        tableHistoriTransaksi.getColumnModel().getColumn(10).setPreferredWidth(130); // Total
        tableHistoriTransaksi.getColumnModel().getColumn(11).setPreferredWidth(80);  // Delete ← TAMBAH INI

        // Double-click listener aktifin dlu showdetailtransaksi
//    tableHistoriTransaksi.addMouseListener(new MouseAdapter() {
//        @Override
//        public void mouseClicked(MouseEvent evt) {
//            if (evt.getClickCount() == 2) {
//                int row = tableHistoriTransaksi.getSelectedRow();
//                if (row >= 0) showDetailTransaksi(row);
//            }
//        }
//    });
    }

    private void setupTableActions() {
        tableHistoriTransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableHistoriTransaksi.rowAtPoint(evt.getPoint());
                int col = tableHistoriTransaksi.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 11) { // Kolom Delete (index 11)
                    deleteTransaksi(row);
                }
            }
        });
    }

    private void deleteTransaksi(int row) {
        String idTransaksi = (String) tableModel.getValueAt(row, 0);
        String namaPelanggan = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus transaksi ini?\n\n"
                + "ID Transaksi: " + idTransaksi + "\n"
                + "Pelanggan: " + namaPelanggan + "\n\n"
                + "⚠️ Data transaksi produk dan layanan juga akan terhapus!",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Hapus TransaksiLayanan berdasarkan id_transaksi
                transaksiLayananDAO.deleteByIdTransaksi(idTransaksi);

                // Hapus TransaksiProduk berdasarkan id_transaksi
                transaksiProdukDAO.deleteByIdTransaksi(idTransaksi);

                // Hapus Transaksi utama
                if (transaksiDAO.deleteTransaksi(idTransaksi)) {
                    tableModel.removeRow(row);
                    labelShowData.setText(
                            "<html><b style='color:orange;'>⚠ Transaksi "
                            + idTransaksi + " berhasil dihapus</b></html>"
                    );

                    JOptionPane.showMessageDialog(this,
                            "✓ Transaksi berhasil dihapus!",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    throw new Exception("Gagal menghapus transaksi!");
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error menghapus transaksi: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void loadAllTransaksi() {
        try {
            tableModel.setRowCount(0);

            List<Transaksi> daftarTransaksi = transaksiDAO.getAllTransaksi();
            for (Transaksi t : daftarTransaksi) {
                addTransaksiToTable(t);
            }

            labelShowData.setText(
                    "<html><b style='color:black;'>"
                    + daftarTransaksi.size()
                    + " transaksi ditemukan</b></html>"
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error load data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void addTransaksiToTable(Transaksi t) {
        try {
            String idTransaksi = t.getIdTransaksi();

            // Pelanggan
            Pelanggan pelanggan = pelangganDAO.getPelangganById(t.getIdPelanggan());
            String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "-";

            // Produk
            List<TransaksiProduk> produkList = transaksiProdukDAO.getByIdTransaksi(idTransaksi);
            StringBuilder produkNames = new StringBuilder();
            int qtyProduk = 0;
            BigDecimal subtotalProduk = BigDecimal.ZERO;

            for (TransaksiProduk tp : produkList) {
                Produk p = produkDAO.getProdukById(tp.getIdProduk());
                if (p != null) {
                    if (produkNames.length() > 0) {
                        produkNames.append(", ");
                    }
                    produkNames.append(p.getNamaProduk());
                }
                qtyProduk += tp.getJumlah();
                subtotalProduk = subtotalProduk.add(tp.getSubtotal());
            }

            // Layanan & Hewan
            List<TransaksiLayanan> layananList = transaksiLayananDAO.getByIdTransaksi(idTransaksi);

            String namaHewan = "-";
            String namaLayanan = "-";
            String tglMasuk = "-";
            String tglKeluar = "-";
            BigDecimal subtotalLayanan = BigDecimal.ZERO;

            if (!layananList.isEmpty()) {
                TransaksiLayanan first = layananList.get(0);

                // Hewan
                Hewan h = hewanDAO.getHewanById(first.getIdHewan());
                namaHewan = h != null ? h.getNamaHewan() : "-";

                // Semua jenis layanan
                StringBuilder layananNames = new StringBuilder();
                for (TransaksiLayanan tl : layananList) {
                    Layanan l = layananDAO.getLayananById(tl.getIdLayanan());
                    if (l != null) {
                        if (layananNames.length() > 0) {
                            layananNames.append(", ");
                        }
                        layananNames.append(l.getJenisLayanan());
                    }
                    subtotalLayanan = subtotalLayanan.add(tl.getSubtotal());
                }
                namaLayanan = layananNames.toString();

                // Tanggal
                tglMasuk = dateFormat.format(first.getTanggalMasuk());
                tglKeluar = first.getTanggalKeluar() != null
                        ? dateFormat.format(first.getTanggalKeluar())
                        : "Masih di petshop";
            }

            // HITUNG TOTAL (Akumulasi dari subtotal produk dan subtotal layanan)
            BigDecimal totalBiaya = subtotalProduk.add(subtotalLayanan);

            tableModel.addRow(new Object[]{
                idTransaksi,
                namaPelanggan,
                produkNames.length() > 0 ? produkNames.toString() : "-",
                qtyProduk > 0 ? qtyProduk : "-",
                namaHewan,
                namaLayanan,
                tglMasuk,
                tglKeluar,
                subtotalProduk.compareTo(BigDecimal.ZERO) > 0 ? "Rp " + subtotalFormat(subtotalProduk) : "-",
                subtotalLayanan.compareTo(BigDecimal.ZERO) > 0 ? "Rp " + subtotalFormat(subtotalLayanan) : "-",
                totalBiaya.compareTo(BigDecimal.ZERO) > 0 ? "Rp " + subtotalFormat(totalBiaya) : "-",
                "Delete"
            });

        } catch (Exception e) {
            System.out.println("Error add transaksi to table: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String subtotalFormat(BigDecimal val) {
        return String.format("%,.0f", val);
    }

    private void searchTransaksi() {
        String keyword = searchBar.getText().trim().toLowerCase();

        if (keyword.isEmpty() || keyword.equals("search")) {
            loadAllTransaksi();
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<Transaksi> daftarTransaksi = transaksiDAO.getAllTransaksi();
            int count = 0;

            for (Transaksi t : daftarTransaksi) {
                boolean match = false;

                String id = t.getIdTransaksi().toLowerCase();

                Pelanggan p = pelangganDAO.getPelangganById(t.getIdPelanggan());
                String namaPelanggan = p != null ? p.getNamaPelanggan().toLowerCase() : "";

                // Produk
                StringBuilder produkNames = new StringBuilder();
                for (TransaksiProduk tp : transaksiProdukDAO.getByIdTransaksi(t.getIdTransaksi())) {
                    Produk prod = produkDAO.getProdukById(tp.getIdProduk());
                    if (prod != null) {
                        produkNames.append(prod.getNamaProduk().toLowerCase()).append(" ");
                    }
                }

                // Layanan dan Hewan
                StringBuilder layananNames = new StringBuilder();
                StringBuilder hewanNames = new StringBuilder();
                for (TransaksiLayanan tl
                        : transaksiLayananDAO.getByIdTransaksi(t.getIdTransaksi())) {

                    Layanan lay = layananDAO.getLayananById(tl.getIdLayanan());
                    Hewan h = hewanDAO.getHewanById(tl.getIdHewan());

                    if (lay != null) {
                        layananNames.append(lay.getJenisLayanan().toLowerCase()).append(" ");
                    }
                    if (h != null) {
                        hewanNames.append(h.getNamaHewan().toLowerCase()).append(" ");
                    }
                }

                match
                        = id.contains(keyword)
                        || namaPelanggan.contains(keyword)
                        || produkNames.toString().contains(keyword)
                        || layananNames.toString().contains(keyword)
                        || hewanNames.toString().contains(keyword);

                if (match) {
                    addTransaksiToTable(t);
                    count++;
                }
            }

            labelShowData.setText("<html><b style='color:black;'>" + count + " transaksi ditemukan</b></html>");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error search: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //untuk diklik dua kali muncul struk
//    private void showDetailTransaksi(int row) {
//        String idTransaksi = (String) tableModel.getValueAt(row, 0);
//
//        try {
//            Transaksi t = transaksiDAO.getTransaksiById(idTransaksi);
//            if (t == null) {
//                JOptionPane.showMessageDialog(this, "Transaksi tidak ditemukan!",
//                        "Error", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//
//            Pelanggan pelanggan = pelangganDAO.getPelangganById(t.getIdPelanggan());
//            String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "-";
//            String alamat = pelanggan != null ? pelanggan.getAlamat() : "-";
//            String noTelp = pelanggan != null ? pelanggan.getNoTelepon() : "-";
//
//            StringBuilder detail = new StringBuilder();
//            detail.append("═══════════════════════════════════════════════════════\n");
//            detail.append("                  DETAIL TRANSAKSI\n");
//            detail.append("═══════════════════════════════════════════════════════\n\n");
//            detail.append(String.format("%-20s: %s\n", "ID Transaksi", idTransaksi));
//            detail.append(String.format("%-20s: %s\n", "Tanggal", dateFormat.format(t.getTanggalTransaksi())));
//            detail.append(String.format("%-20s: %s\n", "Pelanggan", namaPelanggan));
//            detail.append(String.format("%-20s: %s\n", "Alamat", alamat));
//            detail.append(String.format("%-20s: %s\n\n", "No Telepon", noTelp));
//
//            // Detail Produk
//            List<TransaksiProduk> produkList = transaksiProdukDAO.getByIdTransaksi(idTransaksi);
//            if (!produkList.isEmpty()) {
//                detail.append("───────────────────────────────────────────────────────\n");
//                detail.append("PRODUK:\n");
//                detail.append("───────────────────────────────────────────────────────\n\n");
//                
//                BigDecimal totalProduk = BigDecimal.ZERO;
//                for (TransaksiProduk tp : produkList) {
//                    Produk p = produkDAO.getProdukById(tp.getIdProduk());
//                    if (p != null) {
//                        detail.append(String.format("• %-30s x%d\n", p.getNamaProduk(), tp.getJumlah()));
//                        detail.append(String.format("  @ Rp %-15s = Rp %s\n\n",
//                                String.format("%,d", p.getHarga().longValue()),
//                                String.format("%,d", tp.getSubtotal().longValue())));
//                        totalProduk = totalProduk.add(tp.getSubtotal());
//                    }
//                }
//                detail.append(String.format("%-35s   Rp %s\n\n", "SUBTOTAL PRODUK:",
//                        String.format("%,d", totalProduk.longValue())));
//            }
//
//            // Detail Layanan
//            List<TransaksiLayanan> layananList = transaksiLayananDAO.getByIdTransaksi(idTransaksi);
//            if (!layananList.isEmpty()) {
//                detail.append("───────────────────────────────────────────────────────\n");
//                detail.append("LAYANAN:\n");
//                detail.append("───────────────────────────────────────────────────────\n\n");
//                
//                BigDecimal totalLayanan = BigDecimal.ZERO;
//                for (TransaksiLayanan tl : layananList) {
//                    Layanan l = layananDAO.getLayananById(tl.getIdLayanan());
//                    Hewan h = hewanDAO.getHewanById(tl.getIdHewan());
//                    
//                    if (l != null) {
//                        String namaHewan = h != null ? h.getNamaHewan() : "-";
//                        detail.append(String.format("• %-30s\n", l.getJenisLayanan()));
//                        detail.append(String.format("  Hewan       : %s\n", namaHewan));
//                        detail.append(String.format("  Tgl Masuk   : %s\n", dateFormat.format(tl.getTanggalMasuk())));
//                        
//                        if (tl.getTanggalKeluar() != null) {
//                            detail.append(String.format("  Tgl Keluar  : %s\n", dateFormat.format(tl.getTanggalKeluar())));
//                        } else {
//                            detail.append("  Tgl Keluar  : Masih di petshop\n");
//                        }
//                        
//                        detail.append(String.format("  Biaya       : Rp %s\n\n",
//                                String.format("%,d", tl.getSubtotal().longValue())));
//                        totalLayanan = totalLayanan.add(tl.getSubtotal());
//                    }
//                }
//                detail.append(String.format("%-35s   Rp %s\n\n", "SUBTOTAL LAYANAN:",
//                        String.format("%,d", totalLayanan.longValue())));
//            }
//
//            detail.append("═══════════════════════════════════════════════════════\n");
//            detail.append(String.format("%-35s   Rp %s\n",
//                    "TOTAL BIAYA:",
//                    String.format("%,d", t.getTotalBiaya().longValue())));
//            detail.append("═══════════════════════════════════════════════════════\n");
//
//            // Show in dialog
//            JTextArea textArea = new JTextArea(detail.toString());
//            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
//            textArea.setEditable(false);
//            textArea.setBackground(new Color(250, 250, 250));
//            textArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
//
//            JScrollPane scrollPane = new JScrollPane(textArea);
//            scrollPane.setPreferredSize(new Dimension(600, 500));
//
//            JOptionPane.showMessageDialog(this, scrollPane,
//                    "Detail Transaksi - " + idTransaksi,
//                    JOptionPane.INFORMATION_MESSAGE);
//
//        } catch (Exception e) {
//            JOptionPane.showMessageDialog(this, "Error load detail: " + e.getMessage(),
//                    "Error", JOptionPane.ERROR_MESSAGE);
//            e.printStackTrace();
//        }
//    }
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
        tableHistoriTransaksi = new javax.swing.JTable();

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
        detailPanel.setText("HISTORI TRANSAKSI");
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

        tableHistoriTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Transaksi", "Pelanggan", "Produk", "Jumlah", "Hewan", "Layanan", "Tanggal Masuk", "Tanggal Keluar", "Subtotal Produk", "Subtotal Layanan", "Total", "Action"
            }
        ));
        tableHistoriTransaksi.setGridColor(new java.awt.Color(255, 255, 255));
        tableHistoriTransaksi.setMaximumSize(new java.awt.Dimension(1720, 900));
        tableHistoriTransaksi.setMinimumSize(new java.awt.Dimension(1720, 900));
        tableHistoriTransaksi.setPreferredSize(new java.awt.Dimension(1720, 900));
        tableHistoriTransaksi.setRowHeight(30);
        tableHistoriTransaksi.getTableHeader().setResizingAllowed(false);
        tableHistoriTransaksi.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableHistoriTransaksi);
        tableHistoriTransaksi.getAccessibleContext().setAccessibleName("");
        tableHistoriTransaksi.getAccessibleContext().setAccessibleDescription("");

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
    private javax.swing.JTable tableHistoriTransaksi;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
