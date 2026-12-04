/**
 * ItemTableModel.java
 * @author Jodie Kwan, Ahaan Sinha
 */
package plantops.view;

import plantops.model.Item;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ItemTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Common Name", "Species", "Price", "Indoor Safe"};
    private List<Item> items = new ArrayList<>();

    public void setPlants(List<Item> newPlants) {
        this.items = new ArrayList<>(newPlants);
        fireTableDataChanged();
    }

    public Item getPlantRow(int row) {
        if (row < 0 || row >= items.size()) {
            return null;
        }
        return items.get(row);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int col) {
        return columns[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Item p = items.get(row);
        switch (col) {
            case 0: return p.getId();
            case 1: return p.getCommonName();
            case 2: return p.getSpecies();
            case 3: return String.format("$%.2f", p.getPrice());
            case 4: return p.getIndoorSafe();
            default: return null;
        }
    }
    @Override
    public Class<?> getColumnClass(int col) {
        switch (col) {
            case 0: return Integer.class;
            case 4: return Boolean.class;
            default: return String.class;
        }
    }
}
