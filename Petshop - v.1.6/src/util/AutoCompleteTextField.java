package util;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class AutoCompleteTextField extends JTextField {
    private JPopupMenu suggestionPopup;
    private JList<String> suggestionList;
    private DefaultListModel<String> listModel;
    private List<String> allSuggestions;
    
    public AutoCompleteTextField(int columns) {
        super(columns);
        allSuggestions = new ArrayList<>();
        listModel = new DefaultListModel<>();
        suggestionList = new JList<>(listModel);
        suggestionPopup = new JPopupMenu();
        
        JScrollPane scrollPane = new JScrollPane(suggestionList);
        scrollPane.setPreferredSize(new java.awt.Dimension(getPreferredSize().width, 100));
        suggestionPopup.add(scrollPane);
        
        setupListeners();
    }
    
    private void setupListeners() {
        // Listener untuk mendeteksi perubahan text
        getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
        });
        
        // Listener untuk memilih suggestion dengan mouse
        suggestionList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    selectSuggestion();
                }
            }
        });
        
        // Listener untuk keyboard navigation
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (suggestionPopup.isVisible()) {
                    if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                        int index = suggestionList.getSelectedIndex();
                        if (index < listModel.getSize() - 1) {
                            suggestionList.setSelectedIndex(index + 1);
                            suggestionList.ensureIndexIsVisible(index + 1);
                        }
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                        int index = suggestionList.getSelectedIndex();
                        if (index > 0) {
                            suggestionList.setSelectedIndex(index - 1);
                            suggestionList.ensureIndexIsVisible(index - 1);
                        }
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        selectSuggestion();
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        suggestionPopup.setVisible(false);
                        e.consume();
                    }
                }
            }
        });
        
        // Hide popup ketika focus hilang
        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                SwingUtilities.invokeLater(() -> suggestionPopup.setVisible(false));
            }
        });
    }
    
    private void updateSuggestions() {
        String text = getText().trim().toLowerCase();
        listModel.clear();
        
        if (text.isEmpty()) {
            suggestionPopup.setVisible(false);
            return;
        }
        
        // Filter suggestions
        for (String suggestion : allSuggestions) {
            if (suggestion.toLowerCase().contains(text)) {
                listModel.addElement(suggestion);
            }
        }
        
        // Show popup jika ada hasil
        if (listModel.getSize() > 0) {
            suggestionList.setSelectedIndex(0);
            suggestionPopup.show(this, 0, getHeight());
        } else {
            suggestionPopup.setVisible(false);
        }
    }
    
    private void selectSuggestion() {
        String selected = suggestionList.getSelectedValue();
        if (selected != null) {
            // Ambil hanya ID (bagian sebelum " - ")
            String id = selected.split(" - ")[0];
            setText(id);
            suggestionPopup.setVisible(false);
            transferFocus(); // Pindah ke field berikutnya
        }
    }
    
    public void setSuggestions(List<String> suggestions) {
        this.allSuggestions = new ArrayList<>(suggestions);
    }
}