/**
 * Main.java
 * @author Jodie Kwan, Ahaan Sinha
 * Console only main that creates, lists, updates and deletes records and prints the result of each
 */
package plantops;
import plantops.model.InMemoryItemRepository;
import plantops.model.Item;
import plantops.model.ItemRepository;

public class ConsoleMain {
    public static void main(String[] args) {
        System.out.println(System.getProperty("user.name"));
        System.out.println(java.time.LocalDateTime.now().toString());
        // repo is typed as the PlantRepository interface but holds an InMemoryPlantRepository
        ItemRepository repo = new InMemoryItemRepository();

        // Create a few plants, where id 0 means the repository assigns the id
        System.out.println("=== Create Plant ===");
        System.out.println("Created: " + repo.save(new Item(0, "Snake Plant", "Dracaena trifasciata", 18.50, true, false)));
        System.out.println("Created: " + repo.save(new Item(0, "Peace Lily", "Spathiphyllum", 12.00, true, false)));
        System.out.println("Created: " + repo.save(new Item(0, "Basil", "Ocimum basilicum", 4.25, true, true)));
        System.out.println("Created: " + repo.save(new Item(0, "Golden Pothos","Epipremnum aureum", 10.25, true, false)));
        System.out.println("Created: " + repo.save(new Item(0, "Parlor Palm","Chamaedorea elegans", 22.00, true, true)));
        System.out.println("Created: " + repo.save(new Item(0, "Rubber Plant","Ficus elastica", 19.95, true, false)));
        System.out.println("Created: " + repo.save(new Item(0, "Lavender","Lavandula angustifolia", 7.50, false, true)));
        System.out.println("Created: " + repo.save(new Item(0, "Spider Plant","Chlorophytum comosum", 9.75, true, true)));
        System.out.println("Created: " + repo.save(new Item(0, "Boston Fern","Nephrolepis exaltata", 14.00, true, true)));
        System.out.println("Created: " + repo.save(new Item(0, "Aloe Vera","Aloe vera", 8.50, true, false)));

        // Show all plants
        System.out.println("\n=== List All Plants ===");
        for (Item plant : repo.findAll()) {
            System.out.println(plant);
        }

        // Update one plant's price
        System.out.println("\n=== Update Existing Plant ===");
        Item toUpdate = repo.findById(2).get();
        toUpdate.setPrice(14.75);
        repo.save(toUpdate);
        System.out.println("Updated: " + toUpdate);

        // Delete one plant by ID number
        System.out.println("\n=== Delete Plant ===");
        repo.deleteById(3);
        System.out.println("Deleted plant with id 3");

        // Show the list again after the changes
        System.out.println("\n=== List After Changes ===");
        for (Item plant : repo.findAll()) {
            System.out.println(plant);
        }
    }
}