package util;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class TableIconUtils {

    public static void applyIconColumn(JTable table, int columnIndex, String svgPath, int size) {

        table.getColumnModel().getColumn(columnIndex).setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus,
                    int row, int column) {

                JLabel label = new JLabel();
                label.setHorizontalAlignment(SwingConstants.CENTER);

                FlatSVGIcon icon = new FlatSVGIcon(svgPath, size, size);
                label.setIcon(icon);

                if (isSelected) {
                    label.setOpaque(true);
                    label.setBackground(table.getSelectionBackground());
                }

                return label;
            }
        });
    }
}
