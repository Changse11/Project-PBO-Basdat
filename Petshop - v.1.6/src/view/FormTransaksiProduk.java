package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.*;
import model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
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
public class FormTransaksiProduk extends javax.swing.JPanel {

    private javax.swing.JPopupMenu popupMenu;
    private javax.swing.JList<String> suggestionList;
    private javax.swing.DefaultListModel<String> listModel;

    private List<Produk> daftarProdukDb;
    private List<Pelanggan> daftarPelangganDb;

    private BigDecimal totalAmount;

    private void clearTextFields() {
        txtFieldIDTProduk.setText("");
        txtFieldIDTransaksi.setText("");
        txtFieldIDProduk.setText("");
        textFieldJumlah.setText("");
    }

    public FormTransaksiProduk() {
        initComponents();
        setupSuggestionPopup();
        setupAutoCompleteFields();
        setupTableColumns();
        setupTableActions();
        setupBayarListener();
        setupButtonListeners();
        totalAmount = BigDecimal.ZERO;
        loadAllData();
         String idTProdukAwal = IDGenerator.generateIdTransaksiProduk();
    if (idTProdukAwal != null) {
        txtFieldIDTProduk.setText(idTProdukAwal);
    } else {
        txtFieldIDTProduk.setText("Error: Cek koneksi DB");
    }
        TableIconUtils.applyIconColumn(tableTransaksiProduk, 6, "resources/images/icon_delete.svg", 16);
    }

    private void loadAllData() {
        loadProdukData();
        loadPelangganData();
    }
private void tambahProdukKeTable() {
    // AMBIL ID DARI TEXTFIELD
    String idTProduk = txtFieldIDTProduk.getText().trim();
    
    // Ambil input dari textfield
    String idTransaksi = txtFieldIDTransaksi.getText().trim();
    String idProduk = txtFieldIDProduk.getText().trim();
    String jumlahStr = textFieldJumlah.getText().trim();

    // Validasi input
    if (idTransaksi.isEmpty() || idProduk.isEmpty() || jumlahStr.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "ID Transaksi, ID Produk, dan Jumlah harus diisi!",
                "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Cek apakah ID TProduk sudah ada (jika kosong)
    if (idTProduk.isEmpty() || idTProduk.equals("Error: Cek koneksi DB")) {
        JOptionPane.showMessageDialog(this,
                "ID TProduk belum ter-generate! Refresh halaman atau cek koneksi database.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Validasi jumlah harus angka
    int jumlah;
    try {
        jumlah = Integer.parseInt(jumlahStr);
        if (jumlah <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah harus lebih dari 0!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
                "Jumlah harus berupa angka!",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Cek apakah ID Produk ada
    Produk produk = null;
    for (Produk p : daftarProdukDb) {
        if (p.getIdProduk().equalsIgnoreCase(idProduk)) {
            produk = p;
            break;
        }
    }

    if (produk == null) {
        JOptionPane.showMessageDialog(this,
                "ID Produk tidak ditemukan!",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Cek stok produk
    if (produk.getStok() < jumlah) {
        JOptionPane.showMessageDialog(this,
                "❌ STOK TIDAK CUKUP!\n\n"
                + "Produk: " + produk.getNamaProduk() + "\n"
                + "Stok tersedia: " + produk.getStok() + "\n"
                + "Jumlah diminta: " + jumlah,
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    DefaultTableModel model = (DefaultTableModel) tableTransaksiProduk.getModel();

    // Cek apakah sudah ada data di table
    if (model.getRowCount() > 0) {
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
    }

    // Cek duplikasi ID TProduk
    for (int i = 0; i < model.getRowCount(); i++) {
        String existingId = (String) model.getValueAt(i, 0);
        if (existingId.equals(idTProduk)) {
            JOptionPane.showMessageDialog(this,
                    "ID TProduk sudah ada di tabel!",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }

    // Hitung subtotal
    BigDecimal subtotal = produk.getHarga().multiply(new BigDecimal(jumlah));

    // Tambahkan ke table
    model.addRow(new Object[]{
        idTProduk,
        idTransaksi,
        idProduk,
        produk.getNamaProduk(),
        jumlah,
        subtotal,
        "Delete"
    });

    updateTotal();
    
    // ✅ GENERATE ID TPRODUK BARU UNTUK INPUT BERIKUTNYA
    String idTProdukBaru = IDGenerator.generateIdTransaksiProduk();
    if (idTProdukBaru != null) {
        txtFieldIDTProduk.setText(idTProdukBaru);
    }
    
    // Clear field lain
    txtFieldIDTransaksi.setText("");
    txtFieldIDProduk.setText("");
    textFieldJumlah.setText("");

    // Tampilkan info sukses
    labelShowData.setText("<html><b style='color:green;'>✓ "
            + produk.getNamaProduk() + " (Jumlah: " + jumlah + ", Subtotal: Rp "
            + String.format("%,.0f", subtotal) + ") ditambahkan</b></html>");
}

    private void setupButtonListeners() {
        btnTambahdaritextfieldketabel.addActionListener(e -> tambahProdukKeTable());
        btnBatalTextFieldHapus.addActionListener(e -> clearTextFields());
    }

    private void loadProdukData() {
        try {
            ProdukDAO dao = new ProdukDAO();
            daftarProdukDb = dao.getAllProduk();
            System.out.println("✓ Loaded " + daftarProdukDb.size() + " produk");
        } catch (Exception e) {
            System.out.println("✗ Error load produk: " + e.getMessage());
            daftarProdukDb = new java.util.ArrayList<>();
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
                if (text.startsWith("[P]")) {
                    label.setIcon(new FlatSVGIcon("resources/images/icon_box.svg", 16, 16));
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

        // Mouse listener
        suggestionList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                int index = suggestionList.locationToIndex(evt.getPoint());
                if (index >= 0) {
                    String selected = listModel.getElementAt(index);
                    String idProduk = "";
                    for (Produk p : daftarProdukDb) {
                        String namaProduk = selected.replaceFirst("^\\[P\\]\\s*", "").split(" - Rp")[0].trim();
                        if (p.getNamaProduk().equalsIgnoreCase(namaProduk)) {
                            idProduk = p.getIdProduk();
                            break;
                        }
                    }
                    popupMenu.setVisible(false);
                    txtFieldIDProduk.setText(idProduk);
                    searchBar.setText("");
                    textFieldJumlah.requestFocus();
                }
            }
        });

        // Keyboard listener
        suggestionList.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    int index = suggestionList.getSelectedIndex();
                    if (index >= 0) {
                        String selected = listModel.getElementAt(index);
                        String idProduk = "";
                        for (Produk p : daftarProdukDb) {
                            String namaProduk = selected.replaceFirst("^\\[P\\]\\s*", "").split(" - Rp")[0].trim();
                            if (p.getNamaProduk().equalsIgnoreCase(namaProduk)) {
                                idProduk = p.getIdProduk();
                                break;
                            }
                        }
                        popupMenu.setVisible(false);
                        txtFieldIDProduk.setText(idProduk);
                        searchBar.setText("");
                        textFieldJumlah.requestFocus();
                    }
                }
            }
        });
    }

    private void setupTableColumns() {
        tableTransaksiProduk.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        tableTransaksiProduk.getTableHeader().setOpaque(false);
        tableTransaksiProduk.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tableTransaksiProduk.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tableTransaksiProduk.setRowHeight(30);

        //SESUAIKAN DENGAN 7 KOLOM
        tableTransaksiProduk.getColumnModel().getColumn(0).setPreferredWidth(100); // ID TProduk
        tableTransaksiProduk.getColumnModel().getColumn(1).setPreferredWidth(100); // ID Transaksi
        tableTransaksiProduk.getColumnModel().getColumn(2).setPreferredWidth(100); // ID Produk
        tableTransaksiProduk.getColumnModel().getColumn(3).setPreferredWidth(200); // Nama Produk
        tableTransaksiProduk.getColumnModel().getColumn(4).setPreferredWidth(80);  // Jumlah
        tableTransaksiProduk.getColumnModel().getColumn(5).setPreferredWidth(120); // Subtotal (sekarang index 5, bukan 6)
        tableTransaksiProduk.getColumnModel().getColumn(6).setPreferredWidth(80);  // Delete (sekarang index 6, bukan 7)

        //(Jumlah) editable
        tableTransaksiProduk.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(new JTextField()));
    }

    private void setupTableActions() {
        tableTransaksiProduk.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableTransaksiProduk.rowAtPoint(evt.getPoint());
                int col = tableTransaksiProduk.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 6) { // Delete column
                    deleteProduk(row);
                }
            }
        });
    }

    private void deleteProduk(int row) {
        DefaultTableModel model = (DefaultTableModel) tableTransaksiProduk.getModel();
        String namaProduk = (String) model.getValueAt(row, 3);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus produk '" + namaProduk + "'?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            updateTotal();
            labelShowData.setText("<html><b style='color:orange;'>⚠ " + namaProduk + " dihapus</b></html>");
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
        DefaultTableModel model = (DefaultTableModel) tableTransaksiProduk.getModel();
        totalAmount = BigDecimal.ZERO;

        for (int i = 0; i < model.getRowCount(); i++) {

            BigDecimal subtotal = (BigDecimal) model.getValueAt(i, 5);
            if (subtotal != null) {
                totalAmount = totalAmount.add(subtotal);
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

    private void selesaiTransaksi() {
        DefaultTableModel model = (DefaultTableModel) tableTransaksiProduk.getModel();

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan produk terlebih dahulu!",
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

        // Validasi ID Pelanggan
        String idTransaksi = (String) model.getValueAt(0, 1);

        // Minta input ID Pelanggan
        String idPelanggan = null;

//    String idPelanggan = JOptionPane.showInputDialog(this, 
//        "Masukkan ID Pelanggan:", 
//        "ID Pelanggan", 
//        JOptionPane.QUESTION_MESSAGE);
//    
//    if (idPelanggan == null || idPelanggan.trim().isEmpty()) {
//        JOptionPane.showMessageDialog(this, "ID Pelanggan harus diisi!",
//                "Warning", JOptionPane.WARNING_MESSAGE);
//        return;
//    }
//    
//    if (!validatePelanggan(idPelanggan)) {
//        JOptionPane.showMessageDialog(this,
//                "ID Pelanggan '" + idPelanggan + "' tidak ditemukan!",
//                "Error", JOptionPane.ERROR_MESSAGE);
//        return;
//    }
        try {
            // Simpan transaksi utama
            TransaksiDAO transaksiDAO = new TransaksiDAO();
            Timestamp tanggalTransaksi = new Timestamp(System.currentTimeMillis());
            Transaksi transaksi = new Transaksi(idTransaksi, idPelanggan, tanggalTransaksi, totalAmount);

//        if (!transaksiDAO.tambahTransaksi(transaksi)) {
//            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi!",
//                    "Error", JOptionPane.ERROR_MESSAGE);
//            return;
//        }
            // Simpan semua detail produk & update stok
            TransaksiProdukDAO transaksiProdukDAO = new TransaksiProdukDAO();
            ProdukDAO produkDAO = new ProdukDAO();

            for (int i = 0; i < model.getRowCount(); i++) {
                String idTProduk = (String) model.getValueAt(i, 0);
                String idProduk = (String) model.getValueAt(i, 2);
                int jumlah = (int) model.getValueAt(i, 4);
                Object subtotalObj = model.getValueAt(i, 5); // PERHATIAN: index 5, bukan 6!
                BigDecimal subtotal;
                if (subtotalObj instanceof BigDecimal) {
                    subtotal = (BigDecimal) subtotalObj;
                } else if (subtotalObj instanceof String) {
                    subtotal = new BigDecimal((String) subtotalObj);
                } else if (subtotalObj instanceof Number) {
                    subtotal = new BigDecimal(((Number) subtotalObj).doubleValue());
                } else {
                    subtotal = BigDecimal.ZERO;
                }

                TransaksiProduk tp = new TransaksiProduk(
                        idTProduk, idTransaksi, idProduk, jumlah, subtotal
                );

                if (!transaksiProdukDAO.tambahTransaksiProduk(tp)) {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan detail produk!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update stok produk
                Produk produk = produkDAO.getProdukById(idProduk);
                if (produk != null) {
                    produk.setStok(produk.getStok() - jumlah);
                    produkDAO.updateProduk(produk);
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
            loadProdukData(); // Reload stok produk

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void batalkanTransaksi() {
        if (tableTransaksiProduk.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tabel sudah kosong!",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus semua data di tabel?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            DefaultTableModel model = (DefaultTableModel) tableTransaksiProduk.getModel();
            model.setRowCount(0);
            updateTotal();
            labelShowData.setText("<html><b style='color:orange;'>⚠ Semua data dihapus</b></html>");
        }
    }

    private void resetForm() {
        DefaultTableModel model = (DefaultTableModel) tableTransaksiProduk.getModel();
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
    // Empty method - dari GUI Builder
    // Empty method - dari GUI Builder
    // Empty method - dari GUI Builder
    // Empty method - dari GUI Builder
    // Event handler methods - jangan dihapus, ini dari GUI Builder

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        bungkusAtas = new javax.swing.JPanel();
        wrapperHeader = new javax.swing.JPanel();
        containerDetailPanel = new javax.swing.JPanel();
        detailPanel = new javax.swing.JLabel();
        containerUltilites = new javax.swing.JPanel();
        containerSearch = new javax.swing.JPanel();
        wrapperSearch = new javax.swing.JPanel();
        searchBar = new javax.swing.JTextField();
        buttonSearch = new javax.swing.JButton();
        labelShowData = new javax.swing.JLabel();
        containerDetail1 = new javax.swing.JPanel();
        body1 = new javax.swing.JPanel();
        labelIdProduk = new javax.swing.JLabel();
        txtFieldIDTProduk = new javax.swing.JTextField();
        labelIdTransaksi = new javax.swing.JLabel();
        txtFieldIDTransaksi = new javax.swing.JTextField();
        labelIDProduk = new javax.swing.JLabel();
        txtFieldIDProduk = new javax.swing.JTextField();
        labelJumlah = new javax.swing.JLabel();
        textFieldJumlah = new javax.swing.JTextField();
        btnTambahdaritextfieldketabel = new javax.swing.JButton();
        btnBatalTextFieldHapus = new javax.swing.JButton();
        containerContent = new javax.swing.JPanel();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tableTransaksiProduk = new javax.swing.JTable();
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
        wrapperHeader.setLayout(new java.awt.BorderLayout());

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
        detailPanel.setText("TRANSAKSI - PRODUK");
        detailPanel.setIconTextGap(10);
        detailPanel.setMaximumSize(new java.awt.Dimension(150, 50));
        detailPanel.setMinimumSize(new java.awt.Dimension(150, 50));
        detailPanel.setPreferredSize(new java.awt.Dimension(150, 50));
        containerDetailPanel.add(detailPanel, java.awt.BorderLayout.CENTER);

        wrapperHeader.add(containerDetailPanel, java.awt.BorderLayout.WEST);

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

        labelShowData.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        labelShowData.setMaximumSize(new java.awt.Dimension(680, 100));
        labelShowData.setMinimumSize(new java.awt.Dimension(680, 100));
        labelShowData.setPreferredSize(new java.awt.Dimension(680, 100));
        containerSearch.add(labelShowData, java.awt.BorderLayout.WEST);

        containerUltilites.add(containerSearch, java.awt.BorderLayout.NORTH);

        wrapperHeader.add(containerUltilites, java.awt.BorderLayout.EAST);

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

        labelIdProduk.setText("ID TProduk");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(labelIdProduk, gridBagConstraints);

        txtFieldIDTProduk.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldIDTProduk.setMaximumSize(new java.awt.Dimension(100, 30));
        txtFieldIDTProduk.setMinimumSize(new java.awt.Dimension(100, 30));
        txtFieldIDTProduk.setPreferredSize(new java.awt.Dimension(100, 30));
        txtFieldIDTProduk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFieldIDTProdukActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(txtFieldIDTProduk, gridBagConstraints);

        labelIdTransaksi.setText("ID Transaksi");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelIdTransaksi, gridBagConstraints);

        txtFieldIDTransaksi.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldIDTransaksi.setMaximumSize(new java.awt.Dimension(100, 30));
        txtFieldIDTransaksi.setMinimumSize(new java.awt.Dimension(100, 30));
        txtFieldIDTransaksi.setPreferredSize(new java.awt.Dimension(100, 30));
        txtFieldIDTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFieldIDTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(txtFieldIDTransaksi, gridBagConstraints);

        labelIDProduk.setText("ID Produk");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelIDProduk, gridBagConstraints);

        txtFieldIDProduk.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtFieldIDProduk.setMaximumSize(new java.awt.Dimension(100, 30));
        txtFieldIDProduk.setMinimumSize(new java.awt.Dimension(100, 30));
        txtFieldIDProduk.setPreferredSize(new java.awt.Dimension(300, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(txtFieldIDProduk, gridBagConstraints);

        labelJumlah.setText("Jumlah");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelJumlah, gridBagConstraints);

        textFieldJumlah.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldJumlah.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldJumlah.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldJumlah.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldJumlah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldJumlahActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFieldJumlah, gridBagConstraints);

        btnTambahdaritextfieldketabel.setBackground(new java.awt.Color(153, 255, 153));
        btnTambahdaritextfieldketabel.setText("Tambah");
        btnTambahdaritextfieldketabel.setBorder(null);
        btnTambahdaritextfieldketabel.setMaximumSize(new java.awt.Dimension(75, 30));
        btnTambahdaritextfieldketabel.setMinimumSize(new java.awt.Dimension(75, 30));
        btnTambahdaritextfieldketabel.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(btnTambahdaritextfieldketabel, gridBagConstraints);

        btnBatalTextFieldHapus.setBackground(new java.awt.Color(255, 102, 102));
        btnBatalTextFieldHapus.setText("Batal");
        btnBatalTextFieldHapus.setBorder(null);
        btnBatalTextFieldHapus.setMaximumSize(new java.awt.Dimension(75, 30));
        btnBatalTextFieldHapus.setMinimumSize(new java.awt.Dimension(75, 30));
        btnBatalTextFieldHapus.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(btnBatalTextFieldHapus, gridBagConstraints);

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

        tableTransaksiProduk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID TProduk", "ID Transaksi", "ID Produk", "Nama Produk", "Jumlah", "Subtotal", "Action"
            }
        ));
        tableTransaksiProduk.setGridColor(new java.awt.Color(255, 255, 255));
        tableTransaksiProduk.setRowHeight(30);
        tableTransaksiProduk.getTableHeader().setResizingAllowed(false);
        tableTransaksiProduk.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableTransaksiProduk);
        tableTransaksiProduk.getAccessibleContext().setAccessibleName("");
        tableTransaksiProduk.getAccessibleContext().setAccessibleDescription("");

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
        if (searchBar.getText().isEmpty()) {
            searchBar.setText("Search");
            searchBar.setForeground(Color.GRAY);
        }
        popupMenu.setVisible(false);
    }//GEN-LAST:event_searchBarFocusLost

    private void buttonSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSearchActionPerformed
        String keyword = searchBar.getText().trim();

        if (keyword == null || keyword.isEmpty() || keyword.equals("Search")) {
            labelShowData.setText("Masukkan nama produk");
            return;
        }

        keyword = keyword.toLowerCase();
        StringBuilder result = new StringBuilder();

        try {
            result.append("<html>");

            // Search di PRODUK
            int countProduk = 0;

            for (Produk p : daftarProdukDb) {
                if (p.getNamaProduk().toLowerCase().contains(keyword)) {
                    if (countProduk == 0) {
                        result.append("<b style='color:black;'>PRODUK:</b><br>");
                    }
                    result.append("ID: <b>").append(p.getIdProduk()).append("</b> | ")
                            .append("Nama: <b>").append(p.getNamaProduk()).append("</b> | ")
                            .append("Harga: <b>Rp ").append(String.format("%,.0f", p.getHarga()))
                            .append("</b> | Stok: <b>").append(p.getStok())
                            .append("</b><br>");
                    countProduk++;
                }
            }

            if (countProduk == 0) {
                result.append("<b style='color:black;'>PRODUK:</b> <i>Tidak ada produk ditemukan</i>");
            }

            result.append("</html>");
            labelShowData.setText(result.toString());

        } catch (Exception e) {
            labelShowData.setText("Error: " + e.getMessage());
            System.out.println("Error search: " + e.getMessage());
        }
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
        String keyword = searchBar.getText().trim();

        if (keyword == null || keyword.isEmpty() || keyword.equals("Search")) {
            popupMenu.setVisible(false);
            return;
        }

        keyword = keyword.toLowerCase();
        listModel.clear();

        try {
            for (Produk p : daftarProdukDb) {
                if (p.getNamaProduk().toLowerCase().contains(keyword)) {
                    String item = "[P] " + p.getNamaProduk() + " - Rp "
                            + String.format("%,.0f", p.getHarga())
                            + " (Stok: " + p.getStok() + ")";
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

    private void txtFieldIDTProdukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFieldIDTProdukActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFieldIDTProdukActionPerformed

    private void txtFieldIDTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFieldIDTransaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFieldIDTransaksiActionPerformed

    private void textFieldJumlahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldJumlahActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldJumlahActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bayarLabel;
    private javax.swing.JTextField bayarTextField;
    private javax.swing.JPanel body;
    private javax.swing.JPanel body1;
    private javax.swing.JButton btnBatalTextFieldHapus;
    private javax.swing.JButton btnBatalkanTransaksi;
    private javax.swing.JButton btnSelesaikanTransaksi;
    private javax.swing.JButton btnTambahdaritextfieldketabel;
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
    private javax.swing.JLabel labelIDProduk;
    private javax.swing.JLabel labelIdProduk;
    private javax.swing.JLabel labelIdTransaksi;
    private javax.swing.JLabel labelJumlah;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tableTransaksiProduk;
    private javax.swing.JTextField textFieldJumlah;
    private javax.swing.JLabel totalLabel;
    private javax.swing.JTextField totalTextField;
    private javax.swing.JTextField txtFieldIDProduk;
    private javax.swing.JTextField txtFieldIDTProduk;
    private javax.swing.JTextField txtFieldIDTransaksi;
    private javax.swing.JPanel wrapperDetail;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables

    private void setupAutoCompleteFields() {
        JPopupMenu transaksiPopup = new JPopupMenu();
        transaksiPopup.setFocusable(false);
        transaksiPopup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        DefaultListModel<String> transaksiModel = new DefaultListModel<>();
        JList<String> transaksiList = new JList<>(transaksiModel);
        transaksiList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transaksiList.setFont(new Font("Segoe UI", 0, 12));
        transaksiList.setFocusable(false);

        JScrollPane transaksiScroll = new JScrollPane(transaksiList);
        transaksiScroll.setPreferredSize(new Dimension(350, 150));
        transaksiScroll.setBorder(null);
        transaksiScroll.setFocusable(false);
        transaksiPopup.add(transaksiScroll);

        // ========== POPUP UNTUK ID PRODUK ==========
        JPopupMenu produkPopup = new JPopupMenu();
        produkPopup.setFocusable(false);
        produkPopup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        DefaultListModel<String> produkModel = new DefaultListModel<>();
        JList<String> produkList = new JList<>(produkModel);
        produkList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        produkList.setFont(new Font("Segoe UI", 0, 12));
        produkList.setFocusable(false);

        JScrollPane produkScroll = new JScrollPane(produkList);
        produkScroll.setPreferredSize(new Dimension(400, 150));
        produkScroll.setBorder(null);
        produkScroll.setFocusable(false);
        produkPopup.add(produkScroll);

        // ========== LOAD DATA TRANSAKSI ==========
        List<Transaksi> transaksiDbList = new java.util.ArrayList<>();
        try {
            TransaksiDAO transaksiDAO = new TransaksiDAO();
            transaksiDbList = transaksiDAO.getAllTransaksi();
            System.out.println("✓ Loaded " + transaksiDbList.size() + " transaksi");
        } catch (Exception e) {
            System.out.println("✗ Error load transaksi: " + e.getMessage());
        }

        final List<Transaksi> daftarTransaksiDbFinal = transaksiDbList;

        // ========== LISTENER UNTUK ID TRANSAKSI ==========
        txtFieldIDTransaksi.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = txtFieldIDTransaksi.getText().trim().toLowerCase();
                transaksiModel.clear();

                if (text.isEmpty()) {
                    transaksiPopup.setVisible(false);
                    return;
                }

                for (Transaksi t : daftarTransaksiDbFinal) {
                    // Cari nama pelanggan
                    String namaPelanggan = "";
                    for (Pelanggan p : daftarPelangganDb) {
                        if (p.getIdPelanggan().equalsIgnoreCase(t.getIdPelanggan())) {
                            namaPelanggan = p.getNamaPelanggan();
                            break;
                        }
                    }

                    String display = t.getIdTransaksi() + " - " + namaPelanggan
                            + " (Rp " + String.format("%,.0f", t.getTotalBiaya()) + ")";
                    if (display.toLowerCase().contains(text)) {
                        transaksiModel.addElement(display);
                    }
                }

                if (transaksiModel.getSize() > 0) {
                    transaksiList.setSelectedIndex(0);
                    transaksiPopup.show(txtFieldIDTransaksi, 0, txtFieldIDTransaksi.getHeight());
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
                            txtFieldIDTransaksi.setText(id);
                            transaksiPopup.setVisible(false);
                            txtFieldIDProduk.requestFocus();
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
                    txtFieldIDTransaksi.setText(id);
                    transaksiPopup.setVisible(false);
                    txtFieldIDProduk.requestFocus();
                }
            }
        });

        // ========== LISTENER UNTUK ID PRODUK ==========
        txtFieldIDProduk.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = txtFieldIDProduk.getText().trim().toLowerCase();
                produkModel.clear();

                if (text.isEmpty()) {
                    produkPopup.setVisible(false);
                    return;
                }

                for (Produk p : daftarProdukDb) {
                    String display = p.getIdProduk() + " - " + p.getNamaProduk()
                            + " (Rp " + String.format("%,.0f", p.getHarga())
                            + ", Stok: " + p.getStok() + ")";
                    if (display.toLowerCase().contains(text)) {
                        produkModel.addElement(display);
                    }
                }

                if (produkModel.getSize() > 0) {
                    produkList.setSelectedIndex(0);
                    produkPopup.show(txtFieldIDProduk, 0, txtFieldIDProduk.getHeight());
                } else {
                    produkPopup.setVisible(false);
                }
            }

            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (produkPopup.isVisible()) {
                    if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN) {
                        int idx = produkList.getSelectedIndex();
                        if (idx < produkModel.getSize() - 1) {
                            produkList.setSelectedIndex(idx + 1);
                            produkList.ensureIndexIsVisible(idx + 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_UP) {
                        int idx = produkList.getSelectedIndex();
                        if (idx > 0) {
                            produkList.setSelectedIndex(idx - 1);
                            produkList.ensureIndexIsVisible(idx - 1);
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                        String selected = produkList.getSelectedValue();
                        if (selected != null) {
                            String id = selected.split(" - ")[0];
                            txtFieldIDProduk.setText(id);
                            produkPopup.setVisible(false);
                            textFieldJumlah.requestFocus();
                        }
                        evt.consume();
                    } else if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                        produkPopup.setVisible(false);
                        evt.consume();
                    }
                }
            }
        });

        produkList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                String selected = produkList.getSelectedValue();
                if (selected != null) {
                    String id = selected.split(" - ")[0];
                    txtFieldIDProduk.setText(id);
                    produkPopup.setVisible(false);
                    textFieldJumlah.requestFocus();
                }
            }
        });

        System.out.println("✓ AutoComplete setup berhasil!");
    }
}
