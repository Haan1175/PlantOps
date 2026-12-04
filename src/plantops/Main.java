package plantops;
import plantops.controller.ItemController;
import plantops.model.ItemRepository;
import plantops.model.InMemoryItemRepository;
import plantops.view.ItemView;
import javax.swing.SwingUtilities;

/**
 * Main.java
 * Launcher: Main is responsible for creating the repository, View, and Controller and starting the GUI.
 *
 * @author Jodie Kwan, Ahaan Sinha
 */
public class Main {

    public static void main(String[] args) {
        System.out.println(System.getProperty("user.name"));
        System.out.println(java.time.LocalDateTime.now().toString());

        // Built GUI in the Swing event thread
        SwingUtilities.invokeLater(() -> {
            ItemRepository repo = new InMemoryItemRepository();
            ItemView view = new ItemView();
            //Controller connects window to repository
            new ItemController(repo, view);
            //shows window after table is filled
            view.setVisible(true);
        });
    }
}