package by.bseu.pp.lab07;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
public final class JdbcOrderDao implements OrderDao {
    private final ConnectionProvider provider;

    public JdbcOrderDao(ConnectionProvider provider) {
        if (provider == null) throw new IllegalArgumentException("provider не задан");
        this.provider = provider;
    }

    /**
     * TODO 2. Только mapping текущей строки; next() и close() здесь не нужны.
     */
    private Order mapRow(ResultSet rs) throws SQLException {
        // TODO 2: реализуйте по методическим указаниям.
        return new Order(
                rs.getLong("id"),
                rs.getLong("customer_id"),
                rs.getObject("order_date", LocalDate.class),
                rs.getString("description"),
                rs.getDouble("total_amount")
        );
    }

    /**
     * TODO 3. INSERT с параметрами; получить identity через RETURN_GENERATED_KEYS.
     * Закрыть Connection, PreparedStatement и ResultSet ключей.
     */
    @Override
    public Order create(long customerId, LocalDate date, String description, double amount)
            throws SQLException {
        Checks.order(customerId, date, description, amount);
        // TODO 3: реализуйте по методическим указаниям.
        String sql = "INSERT INTO orders (customer_id, order_date, description, total_amount) VALUES (?, ?, ?, ?)";

        try (Connection conn = provider.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, customerId);
            stmt.setObject(2, date);
            stmt.setString(3, description);
            stmt.setDouble(4, amount);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected != 1) {
                throw new SQLException("Не удалось создать заказ: ожидалась 1 вставленная строка, получено " + rowsAffected);
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Не удалось получить сгенерированный id для нового заказа");
                }
                long id = keys.getLong(1);
                return new Order(id, customerId, date, description, amount);
            }
        }
    }

    /**
     * TODO 4. SELECT WHERE id = ?; пустой Optional при отсутствии. Используйте mapRow.
     */
    @Override
    public Optional<Order> findById(long id) throws SQLException {
        Checks.id(id);
        // TODO 4: реализуйте по методическим указаниям.
        String sql = "SELECT id, customer_id, order_date, description, total_amount FROM orders WHERE id = ?";

        try (Connection conn = provider.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * TODO 5. Все заказы ORDER BY id. Используйте while(rs.next()) и mapRow.
     */
    @Override
    public List<Order> findAll() throws SQLException {
        // TODO 5: реализуйте по методическим указаниям.
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, customer_id, order_date, description, total_amount FROM orders ORDER BY id";

        try (Connection conn = provider.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
        }
        return orders;
    }

    /**
     * TODO 6. Меняются только description и total_amount. true при обновлении одной строки.
     */
    @Override
    public boolean update(long id, String description, double amount) throws SQLException {
        Checks.id(id);
        Checks.values(description, amount);
        // TODO 6: реализуйте по методическим указаниям.
        String sql = "UPDATE orders SET description = ?, total_amount = ? WHERE id =?";

        try (Connection conn = provider.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, description);
            stmt.setDouble(2, amount);
            stmt.setLong(3, id);

            return stmt.executeUpdate() == 1;
        }

    }

    /**
     * TODO 7. DELETE WHERE id = ?; false при отсутствии. Не трогать другие заказы и клиентов.
     */
    @Override
    public boolean deleteById(long id) throws SQLException {
        Checks.id(id);
        // TODO 7: реализуйте по методическим указаниям.
        String sql = "DELETE FROM orders WHERE id =?";

        try (Connection conn = provider.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            return stmt.executeUpdate() == 1;
        }
    }

    /**
     * TODO 8. SELECT WHERE customer_id = ? ORDER BY id. Пустой список при отсутствии.
     */
    @Override
    public List<Order> findByCustomer(long customerId) throws SQLException {
        Checks.id(customerId);
        // TODO 8: реализуйте по методическим указаниям.
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, customer_id, order_date, description, total_amount FROM orders WHERE customer_id = ? ORDER BY id";

        try (Connection conn = provider.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, customerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        }
        return orders;
    }

    /**
     * TODO 9. Один INNER JOIN orders и customers. Псевдоним имени: customer_name.
     * Вернуть OrderDetails по возрастанию id; не выполнять запрос клиента для каждого заказа.
     */
    @Override
    public List<OrderDetails> findAllDetails() throws SQLException {
        // TODO 9: реализуйте по методическим указаниям.
        List<OrderDetails> details = new ArrayList<>();
        String sql = "SELECT o.id, c.name AS customer_name, " +
                "o.order_date, o.description, o.total_amount " +
                "FROM orders o " +
                "INNER JOIN customers c ON c.id = o.customer_id " +
                "ORDER BY o.id";

        try (Connection conn = provider.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                details.add(new OrderDetails(
                        rs.getLong("id"),
                        rs.getString("customer_name"),
                        rs.getObject("order_date", LocalDate.class),
                        rs.getString("description"),
                        rs.getDouble("total_amount")
                ));
            }
        }
        return details;
    }
}
