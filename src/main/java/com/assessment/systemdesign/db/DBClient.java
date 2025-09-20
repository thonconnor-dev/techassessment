package com.assessment.systemdesign.db;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import com.assessment.systemdesign.dto.Product;
import com.assessment.systemdesign.dto.Sale;
import com.assessment.systemdesign.dto.SellingProduct;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DBClient {
    private DataSource dataSource;

    private static final String CREATE_PRODUCT_TB_SQL = """
            CREATE TABLE IF NOT EXISTS products (
                          product_id INTEGER PRIMARY KEY,
                          name TEXT NOT NULL,
                          price REAL NOT NULL,
                          stock INTEGER NOT NULL
                        )
            """;
    private static final String CREATE_SALE_TB_SQL = """
            CREATE TABLE IF NOT EXISTS sales (
                          sale_id INTEGER PRIMARY KEY AUTOINCREMENT,
                          product_id INTEGER NOT NULL,
                          quantity_sold INTEGER NOT NULL
                        )
            """;
    private static final String INSERT_PRODUCT_SQL = """
            INSERT INTO products(product_id, name, price, stock)
            VALUES(?,?,?,?)
            """;
    private static final String INSERT_SALE_SQL = """
            INSERT INTO sales(product_id, quantity_sold)
                        VALUES(?,?)
                        """;
    private static final String UPDATE_PRODUCT_STOCK = """
            UPDATE products SET stock = stock - ? WHERE product_id = ?
                        """;
    private static final String FIND_PRODUCT_BY_ID_SQL = """
            SELECT product_id, stock FROM products WHERE product_id = ?
            """;
    private static final String FIND_TOP_SELLING_PRODUCT_SQL = """
            SELECT pd.name as product_name, SUM(sl.quantity_sold) as quantity_sold
            FROM products pd INNER JOIN sales sl ON pd.product_id == sl.product_id
            GROUP BY sl.product_id
            ORDER BY quantity_sold DESC
            LIMIT ?
            """;

    public DBClient() {
        if (dataSource == null) {
            init();
        }
    }

    public void init() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl("jdbc:sqlite::memory:");
        cfg.setDriverClassName("org.sqlite.JDBC");

        cfg.setMaximumPoolSize(5);
        cfg.setMinimumIdle(1);
        cfg.setIdleTimeout(60000);
        cfg.setConnectionTimeout(30000);

        dataSource = new HikariDataSource(cfg);
        try {
            createTables();
        } catch (SQLException e) {
            throw new RuntimeException("exception during init tables", e);
        }
    }

    private void createTables() throws SQLException {
        try (var conn = dataSource.getConnection(); var st = conn.createStatement()) {
            st.executeUpdate(CREATE_PRODUCT_TB_SQL);
            st.executeUpdate(CREATE_SALE_TB_SQL);
        }
    }

    public void insertProduct(Product product) throws SQLException {
        try (var conn = dataSource.getConnection();
                var ps = conn.prepareStatement(INSERT_PRODUCT_SQL)) {
            ps.setInt(1, product.id());
            ps.setString(2, product.name());
            ps.setDouble(3, product.price());
            ps.setInt(4, product.stock());
            ps.executeUpdate();
        }
    }

    public void insertSale(Sale sale) throws SQLException {
        try (var conn = dataSource.getConnection()) {
            Savepoint savepoint = null;
            try {
                conn.setAutoCommit(false);
                savepoint = conn.setSavepoint();
                try (var ps = conn.prepareStatement(INSERT_SALE_SQL)) {
                    ps.setInt(1, sale.productId());
                    ps.setInt(2, sale.quantitySold());
                    ps.executeUpdate();
                }
                try (var ps = conn.prepareStatement(UPDATE_PRODUCT_STOCK)) {
                    ps.setInt(1, sale.quantitySold());
                    ps.setInt(2, sale.productId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (Exception ex) {
                if (savepoint != null) {
                    conn.rollback(savepoint);
                }
                conn.commit();
                throw new RuntimeException("exception during record sale transaction", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<SellingProduct> getTopSellingProducts(int top) throws SQLException {
        try (var conn = dataSource.getConnection();
                var ps = conn.prepareStatement(FIND_TOP_SELLING_PRODUCT_SQL)) {
            ps.setInt(1, top);
            try (ResultSet rs = ps.executeQuery()) {
                List<SellingProduct> resultList = new ArrayList<>();
                while (rs.next()) {
                    SellingProduct sellingProduct = new SellingProduct(rs.getString("product_name"),
                            rs.getInt("quantity_sold"));
                    resultList.add(sellingProduct);
                }
                return resultList;
            }
        }
    }

    public Optional<Product> findProduct(int productId) throws SQLException {
        try (var conn = dataSource.getConnection();
                var ps = conn.prepareStatement(FIND_PRODUCT_BY_ID_SQL)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    return Optional.ofNullable(new Product(productId, null, 0, rs.getInt("stock")));
                }
            }
        }
        return Optional.empty();
    }

}
