/**
 * PersistentItemRepository.java
 * @author Jodie Kwan, Ahaan Sinha
 */

package plantops.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class PersistentItemRepository implements ItemRepository {

    private static final String SETTINGS_FILE = "db.properties";

    // IF NOT EXISTS replaces Oracle's "does the table exist?" check.
    // SQLite has no boolean type, so indoor/pet safe are stored as 1 or 0.
    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS PLANT ("
                    + "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "COMMON_NAME TEXT NOT NULL, "
                    + "SPECIES TEXT NOT NULL, "
                    + "PRICE REAL NOT NULL, "
                    + "INDOOR_SAFE INTEGER NOT NULL, "
                    + "PET_SAFE INTEGER NOT NULL)";

    private static final String SELECT_COLUMNS =
            "SELECT ID, COMMON_NAME, SPECIES, PRICE, INDOOR_SAFE, PET_SAFE FROM PLANT";
    private static final String SELECT_ALL =
            SELECT_COLUMNS + " ORDER BY ID";
    private static final String SELECT_ONE =
            SELECT_COLUMNS + " WHERE ID = ?";
    private static final String SELECT_BY_COMMON_NAME =
            SELECT_COLUMNS + " WHERE LOWER(COMMON_NAME) = LOWER(?) ORDER BY ID";
    private static final String SELECT_BY_SPECIES =
            SELECT_COLUMNS + " WHERE LOWER(SPECIES) = LOWER(?) ORDER BY ID";
    private static final String SELECT_BY_PRICE =
            SELECT_COLUMNS + " WHERE PRICE = ? ORDER BY ID LIMIT 1";
    private static final String SELECT_BY_INDOOR_SAFE =
            SELECT_COLUMNS + " WHERE INDOOR_SAFE = ? ORDER BY ID";
    private static final String SELECT_BY_PET_SAFE =
            SELECT_COLUMNS + " WHERE PET_SAFE = ? ORDER BY ID";
    private static final String INSERT =
            "INSERT INTO PLANT (COMMON_NAME, SPECIES, PRICE, INDOOR_SAFE, PET_SAFE) "
                    + "VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE PLANT SET COMMON_NAME = ?, SPECIES = ?, PRICE = ?, "
                    + "INDOOR_SAFE = ?, PET_SAFE = ? WHERE ID = ?";
    private static final String DELETE =
            "DELETE FROM PLANT WHERE ID = ?";

    /** Fills the ? placeholders of a query. Lets the find methods share one helper. */
    private interface ParameterSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    private String url;                  // read from db.properties on first use
    private boolean tableReady = false;  // the table is created once per program run

    // ===== Create and Update =====

    @Override
    public Item save(Item plant) {
        if (plant == null) {
            throw new IllegalArgumentException("Cannot save a missing plant.");
        }
        return plant.getId() == 0 ? insert(plant) : update(plant);
    }

    private Item insert(Item plant) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            fillParameters(ps, plant);
            ps.executeUpdate();
            // Read back the id SQLite chose, so the plant is not left with id 0
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return an id.");
                }
                plant.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save " + plant.getCommonName() + ".", e);
        }
        return plant;
    }

    private Item update(Item plant) {
        int rowsChanged;
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            fillParameters(ps, plant);
            ps.setInt(6, plant.getId());
            rowsChanged = ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update " + plant.getCommonName() + ".", e);
        }
        if (rowsChanged == 0) {
            throw new IllegalArgumentException("No plant with id " + plant.getId() + " to update.");
        }
        return plant;
    }

    // ===== Read =====

    @Override
    public Optional<Item> findById(int id) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(SELECT_ONE)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toItem(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not look up plant #" + id + ".", e);
        }
    }

    @Override
    public List<Item> findAll() {
        return queryList(SELECT_ALL, ps -> { },
                "Could not read the plants from the database.");
    }

    @Override
    public List<Item> findByCommonName(String commonName) {
        return queryList(SELECT_BY_COMMON_NAME, ps -> ps.setString(1, commonName),
                "Could not search plants by common name.");
    }

    @Override
    public List<Item> findBySpecies(String species) {
        return queryList(SELECT_BY_SPECIES, ps -> ps.setString(1, species),
                "Could not search plants by species.");
    }

    @Override
    public Optional<Item> findByPrice(double price) {
        List<Item> found = queryList(SELECT_BY_PRICE, ps -> ps.setDouble(1, price),
                "Could not search plants by price.");
        return found.stream().findFirst();
    }

    @Override
    public List<Item> findByIndoorSafe(boolean indoorSafe) {
        return queryList(SELECT_BY_INDOOR_SAFE, ps -> ps.setInt(1, indoorSafe ? 1 : 0),
                "Could not search plants by indoor safety.");
    }

    @Override
    public List<Item> findByPetSafe(boolean petSafe) {
        return queryList(SELECT_BY_PET_SAFE, ps -> ps.setInt(1, petSafe ? 1 : 0),
                "Could not search plants by pet safety.");
    }

    // ===== Delete =====

    @Override
    public void deleteById(int id) {
        // Deleting an id that does not exist is not an error: 0 rows is fine.
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete plant #" + id + ".", e);
        }
    }

    // ===== Helpers =====

    /** Runs any SELECT that returns many rows and turns each row into an Item. */
    private List<Item> queryList(String sql, ParameterSetter setter, String errorMessage) {
        List<Item> plants = new ArrayList<>();
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    plants.add(toItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException(errorMessage, e);
        }
        return plants;
    }

    /** Parameters 1 to 5 are the same for INSERT and UPDATE. */
    private void fillParameters(PreparedStatement ps, Item plant) throws SQLException {
        ps.setString(1, plant.getCommonName());
        ps.setString(2, plant.getSpecies());
        ps.setDouble(3, plant.getPrice());
        ps.setInt(4, plant.getIndoorSafe() ? 1 : 0);
        ps.setInt(5, plant.getPetSafe() ? 1 : 0);
    }

    /** One row of the result becomes one Item. */
    private Item toItem(ResultSet rs) throws SQLException {
        return new Item(rs.getInt("ID"), rs.getString("COMMON_NAME"),
                rs.getString("SPECIES"), rs.getDouble("PRICE"),
                rs.getInt("INDOOR_SAFE") == 1, rs.getInt("PET_SAFE") == 1);
    }

    /**
     * Opens a connection. The first time, it also reads db.properties and
     * creates the PLANT table if it is missing, so the first run works.
     * SQLite creates the .db file itself if it does not exist yet.
     */
    private Connection connect() throws SQLException {
        if (url == null) {
            loadSettings();
        }
        Connection conn = DriverManager.getConnection(url);
        if (!tableReady) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(CREATE_TABLE);
            } catch (SQLException e) {
                conn.close();            // do not leak the connection
                throw e;
            }
            tableReady = true;
        }
        return conn;
    }

    private void loadSettings() throws SQLException {
        File file = new File(SETTINGS_FILE);
        if (!file.exists()) {
            throw new SQLException(SETTINGS_FILE + " not found in "
                    + file.getAbsoluteFile().getParent()
                    + ". Copy db.properties.example and fill it in.");
        }
        Properties settings = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            settings.load(in);
        } catch (IOException e) {
            throw new SQLException("Could not read " + SETTINGS_FILE + ".", e);
        }
        url = settings.getProperty("url");
        if (url == null) {
            throw new SQLException(SETTINGS_FILE + " must set url.");
        }
    }
}