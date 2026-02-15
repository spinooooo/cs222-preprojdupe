package client.view.MainFrameDoctor;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.Set;

public class AvailabilityCellMarker extends DefaultTableCellRenderer {

    private static Set<String> availableDays;

    public static void setAvailableDays(Set<String> days) {
        availableDays = days;
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        if (value != null && availableDays != null &&
                availableDays.contains(value.toString())) {

            c.setBackground(new Color(144, 238, 144));
        } else {
            c.setBackground(Color.WHITE);
        }

        setHorizontalAlignment(CENTER);
        return c;
    }
}
