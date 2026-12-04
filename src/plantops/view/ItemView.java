package plantops.view;

import plantops.model.Item;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * ItemView.java
 * @author Jodie Kwan, Ahaan Sinha
 */
public class ItemView extends JFrame {

    //fields that the user types plant details
    private final JTextField commonNameField = new JTextField(20);
    private final JTextField speciesField = new JTextField(20);
    private final JTextField priceField = new JTextField(8);
    private final JCheckBox indoorSafeBox = new JCheckBox("Indoor safe");
    private final JCheckBox petSafeBox = new JCheckBox("Pet safe");

   // the four crud buttons
    private final JButton createButton = new JButton("Create");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");

    //table of plants and status lines
    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel(" ");

    public ItemView() {
        super("PlantOps");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        //table in the center, one row can be selected at a time
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setMaxWidth(80);
        table.getColumnModel().getColumn(4).setMaxWidth(90);
        add(new JScrollPane(table), BorderLayout.CENTER);

        //form on the right with labels
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBorder(BorderFactory.createTitledBorder("Plant details"));
        form.add(new JLabel("Common name:"));
        form.add(commonNameField);
        form.add(new JLabel("Species:"));
        form.add(speciesField);
        form.add(new JLabel("Price, e.g. 12.50:"));
        form.add(priceField);
        form.add(indoorSafeBox);
        form.add(petSafeBox);

        //buttons in 2x2 grid
        JPanel buttons = new JPanel(new GridLayout(2, 2, 4, 4));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel east = new JPanel(new BorderLayout(4, 4));
        east.add(form, BorderLayout.NORTH);
        east.add(buttons, BorderLayout.SOUTH);
        add(east, BorderLayout.EAST);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(statusLabel);
        add(south, BorderLayout.SOUTH);

        getRootPane().setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setSize(900, 450);
        setLocationRelativeTo(null);
    }

    //Lets controller attach code to the buttons
    public void addCreateListener(ActionListener listener) {
        createButton.addActionListener(listener);
    }

    public void addUpdateListener(ActionListener listener) {
        updateButton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void addSelectionListener(Runnable listener) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                listener.run();
            }
        });
    }

    //Returns the form value as typed, which the controller then checks and converts
    public String getCommonNameInput() {
        return commonNameField.getText();
    }

    public String getSpeciesInput() {
        return speciesField.getText();
    }

    public String getPriceInput() {
        return priceField.getText();
    }

    public boolean isIndoorSafeInput() {
        return indoorSafeBox.isSelected();
    }

    public boolean isPetSafeInput() {
        return petSafeBox.isSelected();
    }

    public void showPlants(List<Item> plants) {
        tableModel.setPlants(plants);
    }

    public Item getSelectedPlant() {
        return tableModel.getPlantRow(table.getSelectedRow());
    }

    //Copies a plant's vlaues into the form so it can be edited
    public void fillForm(Item plant) {
        commonNameField.setText(plant.getCommonName());
        speciesField.setText(plant.getSpecies());
        priceField.setText(String.format("%.2f", plant.getPrice()));
        indoorSafeBox.setSelected(plant.getIndoorSafe());
        petSafeBox.setSelected(plant.getPetSafe());
    }

    //empties the form and deselects the table
    public void clearForm() {
        table.clearSelection();
        commonNameField.setText("");
        speciesField.setText("");
        priceField.setText("");
        indoorSafeBox.setSelected(false);
        petSafeBox.setSelected(false);
        commonNameField.requestFocusInWindow();
    }

    // Success messages in green, errors in red
    public void showMessage(String message) {
        statusLabel.setForeground(new Color(0, 110, 0));
        statusLabel.setText(message);
    }

    public void showError(String message) {
        statusLabel.setForeground(Color.RED.darker());
        statusLabel.setText(message);
    }

    //Creates a yes/no dialogue and returns true if yes is clicked
    public boolean confirm(String question) {
        int answer = JOptionPane.showConfirmDialog(this, question,
                "Please confirm", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }
}
