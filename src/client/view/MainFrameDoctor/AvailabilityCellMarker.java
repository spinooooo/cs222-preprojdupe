package client.view.MainFrameDoctor;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.Set;


public class AvailabilityCellMarker extends DefaultTableCellRenderer {

    private final Set<String> days;

    public AvailabilityCellMarker(Set<String> days) {
        this.days = days;
        setHorizontalAlignment(CENTER);
        setOpaque(true); // important so background shows
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Optional: gray out weekends
        if (column == 0 || column == 6) {
            setBackground(new Color(240, 240, 240));
            setForeground(Color.DARK_GRAY);
            return this;
        }

        String day = (value == null) ? "" : value.toString().trim();

        if (!day.isEmpty() && days.contains(day)) {
            setBackground(new Color(144, 238, 144));
            setForeground(Color.BLACK);
        } else {
            setBackground(Color.WHITE);
            setForeground(Color.BLACK);
        }

        return this;
    }
}

