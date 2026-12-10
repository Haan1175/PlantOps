/**
 * Main.java
 * Launcher: Main is responsible for creating the repository, View, and Controller and starting the GUI.
 *
 * @author Jodie Kwan, Ahaan Sinha
 */
package plantops;

import plantops.controller.ItemController;
import plantops.model.InMemoryItemRepository;
import plantops.model.ItemRepository;
import plantops.model.PersistentItemRepository;
import plantops.view.ItemView;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ItemRepository repo = new PersistentItemRepository();
            // ItemRepository repo = new InMemoryItemRepository();
            // ^ the only line that changes. Swap them back for the demo
            //   fallback if the database will not open.
            ItemView view = new ItemView();
            new ItemController(repo, view);
            view.setVisible(true);
        });
    }
}
