package view.Test;

import javax.swing.*;

public class InheritPopupTest {

    public static void main(String[] args) {
        JFrame frame = new JFrame("Test Inherit Popup Menu");
        frame.setSize(400, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        // Popup Menu yang akan diwariskan
        JPopupMenu popup = new JPopupMenu();
        popup.add(new JMenuItem("Copy"));
        popup.add(new JMenuItem("Paste"));
        popup.add(new JMenuItem("Delete"));

        // Panel sebagai parent
        JPanel panel = new JPanel();
        panel.setBounds(0, 0, 400, 200);
        panel.setComponentPopupMenu(popup); // Panel punya popup
        frame.add(panel);
        panel.setLayout(null);

        // TextField pertama – mewarisi popup (aktifkan inheritPopupMenu)
        JTextField t1 = new JTextField("Klik kanan di sini (inherit popup)");
        t1.setBounds(50, 30, 300, 30);
        t1.setInheritsPopupMenu(true);
        panel.add(t1);

        // TextField kedua – tidak mewarisi popup
        JTextField t2 = new JTextField("Klik kanan di sini (tidak inherit)");
        t2.setBounds(50, 80, 300, 30);
        // t2 inheritsPopupMenu default = false
        panel.add(t2);

        frame.setVisible(true);
    }
}
