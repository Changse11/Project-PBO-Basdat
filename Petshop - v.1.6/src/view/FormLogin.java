/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.border.Border;
import javax.swing.JTextField;

/**
 *
 * @author dedefirdaus
 */

public class FormLogin extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormLogin.class.getName()); // Untuk cek kondisi pas debugging

//@param modal
    public FormLogin(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        setLocationRelativeTo(null); // ini yang buat muncul di tengah
        
        txtFieldUsername.setOpaque(false);
        txtFieldUsername.setBackground(new Color(0,0,0,0));

        txtFieldPassword.setOpaque(false);
        txtFieldPassword.setBackground(new Color(0,0,0,0));

      // Password placeholder awal
        txtFieldPassword.setEchoChar((char) 0); // placeholder tampil normal
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        txtFieldUsername = new javax.swing.JTextField();
        txtFieldPassword = new javax.swing.JPasswordField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        labelSelamatDatang = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Login");
        setMaximumSize(new java.awt.Dimension(500, 200));
        setResizable(false);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setMaximumSize(new java.awt.Dimension(200, 200));
        jPanel1.setMinimumSize(new java.awt.Dimension(200, 200));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setMaximumSize(new java.awt.Dimension(200, 200));
        jPanel2.setMinimumSize(new java.awt.Dimension(200, 200));
        jPanel2.setPreferredSize(new java.awt.Dimension(200, 200));
        jPanel2.setLayout(new java.awt.GridBagLayout());

        jLabel1.setBackground(new java.awt.Color(153, 51, 255));
        jLabel1.setIcon(new FlatSVGIcon("resources/images/logo_cat.svg"));
        jLabel1.setPreferredSize(new java.awt.Dimension(150, 150));
        jPanel2.add(jLabel1, new java.awt.GridBagConstraints());

        jPanel1.add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setMaximumSize(new java.awt.Dimension(300, 200));
        jPanel4.setMinimumSize(new java.awt.Dimension(300, 200));
        jPanel4.setPreferredSize(new java.awt.Dimension(300, 200));
        jPanel4.setLayout(null);

        txtFieldUsername.setForeground(new java.awt.Color(102, 102, 102));
        txtFieldUsername.setText("Username");
        txtFieldUsername.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1)));
        txtFieldUsername.setSelectionColor(new java.awt.Color(60, 131, 197));
        txtFieldUsername.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtFieldUsernameFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtFieldUsernameFocusLost(evt);
            }
        });
        txtFieldUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFieldUsernameActionPerformed(evt);
            }
        });
        jPanel4.add(txtFieldUsername);
        txtFieldUsername.setBounds(53, 82, 231, 25);

        txtFieldPassword.setForeground(new java.awt.Color(102, 102, 102));
        txtFieldPassword.setText("Password");
        txtFieldPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1)));
        txtFieldPassword.setSelectionColor(new java.awt.Color(60, 131, 197));
        txtFieldPassword.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtFieldPasswordFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtFieldPasswordFocusLost(evt);
            }
        });
        txtFieldPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFieldPasswordActionPerformed(evt);
            }
        });
        jPanel4.add(txtFieldPassword);
        txtFieldPassword.setBounds(53, 117, 231, 25);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/icon_username.png"))); // NOI18N
        jPanel4.add(jLabel2);
        jLabel2.setBounds(16, 82, 25, 25);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/icon_password.png"))); // NOI18N
        jLabel3.setText("jLabel3");
        jPanel4.add(jLabel3);
        jLabel3.setBounds(16, 117, 25, 25);

        labelSelamatDatang.setText("Selamat Datang!");
        jPanel4.add(labelSelamatDatang);
        labelSelamatDatang.setBounds(18, 52, 110, 20);

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/bg_login.png"))); // NOI18N
        jLabel5.setText("Background");
        jLabel5.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jPanel4.add(jLabel5);
        jLabel5.setBounds(0, 0, 300, 200);

        jPanel1.add(jPanel4, java.awt.BorderLayout.LINE_END);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtFieldUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFieldUsernameActionPerformed

    }//GEN-LAST:event_txtFieldUsernameActionPerformed

    private void txtFieldUsernameFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtFieldUsernameFocusGained
        if (txtFieldUsername.getText().equals("Username")) {
            txtFieldUsername.setText("");
            txtFieldUsername.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_txtFieldUsernameFocusGained

    private void txtFieldUsernameFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtFieldUsernameFocusLost
        if (txtFieldUsername.getText().isEmpty()) {
            txtFieldUsername.setText("Username");
            txtFieldUsername.setForeground(Color.GRAY);
        }
    }//GEN-LAST:event_txtFieldUsernameFocusLost

    private void txtFieldPasswordFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtFieldPasswordFocusGained
        String pwd = String.valueOf(txtFieldPassword.getPassword());
        if (pwd.equals("Password")) {
            txtFieldPassword.setText("");      // hapus placeholder
            txtFieldPassword.setForeground(Color.BLACK);
            txtFieldPassword.setEchoChar('*'); // sekarang input jadi bintang
        }
    }//GEN-LAST:event_txtFieldPasswordFocusGained

    private void txtFieldPasswordFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtFieldPasswordFocusLost
        String pwd = String.valueOf(txtFieldPassword.getPassword());
        if (pwd.isEmpty()) {
            txtFieldPassword.setText("Password");
            txtFieldPassword.setForeground(Color.GRAY);
            txtFieldPassword.setEchoChar((char) 0); // placeholder normal
        }
    }//GEN-LAST:event_txtFieldPasswordFocusLost

    private void txtFieldPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFieldPasswordActionPerformed
            //Logika untuk login
            String username = txtFieldUsername.getText();
            String password = String.valueOf(txtFieldPassword.getPassword());

            // Validasi input tidak boleh kosong
            if (username.isEmpty() || username.equals("Username")) {//kalau kosong atau text di textfield Username
                JOptionPane.showMessageDialog(this, "Username tidak boleh kosong!",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.isEmpty() || password.equals("Password")) {//kalau kosong atau text di textfield Password
                JOptionPane.showMessageDialog(this, "Password tidak boleh kosong!",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Logika untuk masuk ke MainFrame
            String USERNAME_BENAR = "Dede"; //Username
            String PASSWORD_BENAR = "123"; //Password

            // Mengecek kalau Username dan Password benar
            if (username.equals(USERNAME_BENAR) && password.equals(PASSWORD_BENAR)) {
                JOptionPane.showMessageDialog(this, "Login berhasil! Selamat datang, " + username,
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);

                // Buka MainFrame
                try {
                    new MainFrame().setVisible(true);
                    this.dispose(); // tutup form login
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error buka MainFrame: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah!",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);

                // Clear password
                txtFieldPassword.setText("Password");
                txtFieldPassword.setForeground(Color.GRAY);
                txtFieldPassword.setEchoChar((char) 0);
                txtFieldUsername.requestFocus();
            }
    }//GEN-LAST:event_txtFieldPasswordActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel labelSelamatDatang;
    private javax.swing.JPasswordField txtFieldPassword;
    private javax.swing.JTextField txtFieldUsername;
    // End of variables declaration//GEN-END:variables
}
