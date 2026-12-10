/**
 * ItemController.java
 * @author Jodie Kwan, Ahaan Sinha
 */

package plantops.controller;

import plantops.model.Item;
import plantops.model.ItemRepository;
import plantops.view.ItemView;
import java.util.ArrayList;
import java.util.List;

public class ItemController {
    // Declared as the interface, never the concrete class
    private final ItemRepository repository;
    private final ItemView view;

    public ItemController(ItemRepository repository, ItemView view) {
        this.repository = repository;
        this.view = view;

        view.addCreateListener(e -> createItem());
        view.addUpdateListener(e -> updateItem());
        view.addDeleteListener(e -> deleteItem());
        view.addClearListener(e -> clearForm());
        view.addSelectionListener(this::showSelectedItem);

        try {
            loadSampleItemsIfEmpty();
            refreshTable();
            view.showMessage("Ready. " + repository.findAll().size() + " plants loaded.");
        } catch (IllegalStateException e) {
            // Say plainly what failed; do not pretend the data loaded.
            reportFailure(e);
            view.showError(e.getMessage()
                    + "\nThe window will open, but nothing can be saved until"
                    + "\nthe database can be reached.");
        }
    }

    // ===== The four operations, plus Clear =====

    private void createItem() {
        Item item = readForm(0); // 0 = new, so save() creates
        if (item == null) {
            return; // readForm already told the user
        }
        try {
            Item saved = repository.save(item);
            refreshTable();
            view.clearForm();
            view.showMessage("Saved " + saved.getCommonName() + " as #" + saved.getId() + ".");
        } catch (IllegalStateException e) {
            reportFailure(e); // the form keeps what was typed
        }
    }

    private void updateItem() {
        Item selected = view.getSelectedPlant();
        if (selected == null) {
            view.showError("Nothing selected. Click a plant in the table first.");
            return;
        }
        // Reuse the selected plant's id so save() updates instead of creating
        Item changed = readForm(selected.getId());
        if (changed == null) {
            return;
        }
        try {
            Item saved = repository.save(changed);
            refreshTable();
            view.clearForm();
            view.showMessage("Updated #" + saved.getId() + " " + saved.getCommonName() + ".");
        } catch (IllegalStateException e) {
            reportFailure(e);
        }
    }

    private void deleteItem() {
        Item selected = view.getSelectedPlant();
        if (selected == null) {
            view.showError("Nothing selected. Click a plant in the table first.");
            return;
        }
        boolean confirmed = view.confirm(
                "Delete #" + selected.getId() + " " + selected.getCommonName() + "?");
        if (!confirmed) {
            view.showMessage("Delete cancelled. Nothing was changed.");
            return;
        }
        try {
            repository.deleteById(selected.getId());
            refreshTable();
            view.clearForm();
            view.showMessage("Deleted " + selected.getCommonName() + ".");
        } catch (IllegalStateException e) {
            reportFailure(e);
        }
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage("Form cleared. Nothing stored was changed.");
    }

    /** Runs when the user clicks a row: copy that plant into the form. */
    private void showSelectedItem() {
        Item selected = view.getSelectedPlant();
        if (selected == null) {
            return; // clearForm deselects the table, which also runs this method
        }
        view.fillForm(selected);
        view.showMessage("Selected #" + selected.getId() + ". Edit, then Update or Delete.");
    }

    // ===== Helpers =====

    /**
     * Turns the form's text into an Item, or returns null after telling
     * the user what is wrong. The form is left as it is so the user keeps
     * everything they typed.
     */
    private Item readForm(int id) {
        String priceText = view.getPriceInput().trim();
        if (priceText.isEmpty()) {
            view.showError("Price is required.");
            return null;
        }
        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            view.showError("Price must be a number, for example 12.50.");
            return null;
        }

        try {
            // The entity's setters check the names and negative price.
            return new Item(id, view.getCommonNameInput(), view.getSpeciesInput(),
                    price, view.isIndoorSafeInput(), view.isPetSafeInput());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return null;
        }
    }

    /**
     * The user gets the plain message in the status line; the programmer
     * gets the technical cause in the Output window.
     */
    private void reportFailure(IllegalStateException e) {
        view.showError(e.getMessage() + " Nothing was changed.");
        System.err.println("Storage problem: " + e.getMessage() + " Cause: " + e.getCause());
    }

    private void refreshTable() {
        view.showPlants(repository.findAll());
    }

    /** An empty store gets sample plants, so the table is never blank. */
    private void loadSampleItemsIfEmpty() {
        if (repository.findAll().isEmpty()) {
            for (Item item : sampleItems()) {
                repository.save(item);
            }
        }
    }

    private List<Item> sampleItems() {
        List<Item> list = new ArrayList<>();
        list.add(new Item(0, "Snake Plant",
                "Dracaena trifasciata", 18.50, true, false));
        list.add(new Item(0, "Peace Lily",
                "Spathiphyllum", 12.00, true, false));
        list.add(new Item(0, "Basil",
                "Ocimum basilicum", 4.25, true, true));
        list.add(new Item(0, "Golden Pothos",
                "Epipremnum aureum", 10.25, true, false));
        list.add(new Item(0, "Parlor Palm",
                "Chamaedorea elegans", 22.00, true, true));
        list.add(new Item(0, "Rubber Plant",
                "Ficus elastica", 19.95, true, false));
        list.add(new Item(0, "Lavender",
                "Lavandula angustifolia", 7.50, false, true));
        list.add(new Item(0, "Spider Plant",
                "Chlorophytum comosum", 9.75, true, true));
        list.add(new Item(0, "Boston Fern",
                "Nephrolepis exaltata", 14.00, true, true));
        list.add(new Item(0, "Aloe Vera",
                "Aloe vera", 8.50, true, false));
        return list;
    }
}
