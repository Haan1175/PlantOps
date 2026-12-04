/**
 * PlantRepository.java
 * @author Jodie Kwan, Ahaan Sinha
 * contract to store/get plant objects
 */

package plantops.model;

import java.util.List;
import java.util.Optional;

public interface ItemRepository {
    // Create and update operations
    Item save(Item plant);

    // Read operation
    Optional<Item> findById(int id);
    List<Item> findAll();
    List<Item> findByCommonName(String commonName);
    List<Item> findBySpecies(String species);
    Optional<Item> findByPrice(double price);
    List<Item> findByIndoorSafe(boolean indoorSafe);
    List<Item> findByPetSafe(boolean petSafe);

    // Delete operation
    void deleteById(int id);
}