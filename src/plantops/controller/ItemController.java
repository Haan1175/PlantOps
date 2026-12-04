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

        loadSampleItemsIfEmpty();
        refreshTable();
        view.showMessage("Ready. " + repository.findAll().size() + " plants loaded.");
    }

    // Defining create operation
    private void createItem() {
        Item item = readForm(0);
        if (item == null) {
            return;
        }
        Item saved = repository.save(item);
        refreshTable();
        view.clearForm();
        view.showMessage("Saved " + saved.getCommonName() + " as #" + saved.getId() + ".");
    }

    // Defining update operation
    private void updateItem() {
        Item selected = view.getSelectedPlant();
        if (selected == null) {
            view.showError("Nothing selected. Select a plant in the table.");
            return;
        }
        Item changed = readForm(selected.getId());
        if (changed == null) {
            return;
        }
        Item saved = repository.save(changed);
        refreshTable();
        view.clearForm();
        view.showMessage("Updated #" + saved.getId() + " " + saved.getCommonName() + ".");
    }

    // Defining delete operation
    private void deleteItem() {
        Item selected = view.getSelectedPlant();
        if (selected == null) {
            view.showError("Nothing selected. Select a plant in the tbale.");
            return;
        }
        boolean confirmed = view.confirm("Delete #" + selected.getId() + " " + selected.getCommonName() + "?");
        if (!confirmed) {
            view.showMessage("Delete cancelled.");
            return;
        }
        repository.deleteById(selected.getId());
        refreshTable();
        view.clearForm();
        view.showMessage("Deleted " + selected.getCommonName() + ".");
    }

    // Clearing form
    private void clearForm() {
        view.clearForm();
        view.showMessage("Form cleared. Nothing stored was changed.");
    }

    // When user clicks a row
    private void showSelectedItem() {
        Item selected = view.getSelectedPlant();
        if (selected == null) {
            return;
        }
        view.fillForm(selected);
        view.showMessage("Selected #" + selected.getId() + ". Update or Delete.");
    }

    // Helpers

    // Defining read operation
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
            view.showError("Price must be a number, for example 4.50.");
            return null;
        }
        try {
            // Check names and negative price
            return new Item(id, view.getCommonNameInput(), view.getSpeciesInput(), price, view.isIndoorSafeInput(), view.isPetSafeInput());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return null;
        }
    }

    private void refreshTable() {
        view.showPlants(repository.findAll());
    }

    // Empty store has sample plants, never empty
    private void loadSampleItemsIfEmpty() {
        if (repository.findAll().isEmpty()) {
            for (Item item : sampleItems()) {
                repository.save(item);
            }
        }
    }

    // Same sample plants in Main console
    private List<Item> sampleItems() {
        List<Item> list = new ArrayList<>();
        list.add(new Item(0, "Snake Plant", "Dracaema trifasciata", 18.50, true, false));
        list.add(new Item(0, "Peace Lily", "Spathiphyllum", 12.00, true, false));
        list.add(new Item(0, "Basil", "Ocimum basilicum", 4.25, true, true));
        list.add(new Item(0, "Golden Pothos", "Epipremnum aureum", 10.25, true, false));
        list.add(new Item(0, "Parlor Palm", "Chamaedorea elegans", 22.00, true, true));
        list.add(new Item(0, "Rubber Plant", "Ficus elastica", 19.95, true, false));
        list.add(new Item(0, "Lavender", "Lavandula angustifolia", 7.50, false, true));
        list.add(new Item(0, "Spider Plant", "Chlorophytum comosum", 9.75, true, true));
        list.add(new Item(0, "Boston Fern", "Nephrolepis exaltata", 14.00, true, true));
        list.add(new Item(0, "Aloe Vera", "Aloe vera", 8.50, true, false));
        return list;
    }
}