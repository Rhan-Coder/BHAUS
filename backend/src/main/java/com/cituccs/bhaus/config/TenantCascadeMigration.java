package com.cituccs.bhaus.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

@Component
public class TenantCascadeMigration implements ApplicationRunner {
    private static final Logger LOGGER = Logger.getLogger(TenantCascadeMigration.class.getName());
    private static final List<ForeignKey> FOREIGN_KEYS = List.of(
            new ForeignKey("maintenance_requests", "tenant_id", "users", "id"),
            new ForeignKey("visitor_requests", "tenant_id", "users", "id"),
            new ForeignKey("payments", "tenant_id", "users", "id"),
            new ForeignKey("payment_receipts", "payment_id", "payments", "id")
    );

    private final DataSource dataSource;

    public TenantCascadeMigration(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            if (!"PostgreSQL".equalsIgnoreCase(metadata.getDatabaseProductName())) return;

            String schema = connection.getSchema();
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                for (ForeignKey foreignKey : FOREIGN_KEYS) {
                    migrateForeignKey(connection, metadata, schema, foreignKey);
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not enable cascading tenant deletion", e);
        }
    }

    private void migrateForeignKey(Connection connection, DatabaseMetaData metadata, String schema,
                                   ForeignKey expected) throws SQLException {
        List<ForeignKeyInfo> keys = new ArrayList<>();
        try (ResultSet importedKeys = metadata.getImportedKeys(
                connection.getCatalog(), schema, expected.table())) {
            while (importedKeys.next()) {
                if (expected.column().equalsIgnoreCase(importedKeys.getString("FKCOLUMN_NAME"))
                        && expected.referencedTable().equalsIgnoreCase(importedKeys.getString("PKTABLE_NAME"))
                        && expected.referencedColumn().equalsIgnoreCase(importedKeys.getString("PKCOLUMN_NAME"))) {
                    keys.add(new ForeignKeyInfo(importedKeys.getString("FK_NAME"),
                            importedKeys.getShort("DELETE_RULE"),
                            importedKeys.getShort("UPDATE_RULE"),
                            importedKeys.getShort("DEFERRABILITY")));
                }
            }
        }

        for (ForeignKeyInfo key : keys) {
            if (key.name() == null) throw new SQLException("Found an unnamed foreign key on " + expected.table());
            if (key.deleteRule() == DatabaseMetaData.importedKeyCascade) continue;

            String table = qualifiedName(metadata, schema, expected.table());
            String referencedTable = qualifiedName(metadata, schema, expected.referencedTable());
            String constraint = quote(metadata, key.name());
            try (Statement statement = connection.createStatement()) {
                statement.execute("ALTER TABLE " + table + " DROP CONSTRAINT " + constraint);
                statement.execute("ALTER TABLE " + table + " ADD CONSTRAINT " + constraint
                        + " FOREIGN KEY (" + quote(metadata, expected.column()) + ") REFERENCES "
                        + referencedTable + " (" + quote(metadata, expected.referencedColumn()) + ")"
                        + updateRule(key.updateRule()) + " ON DELETE CASCADE" + deferrability(key.deferrability()));
            }
            LOGGER.info(() -> "Enabled cascading deletion for " + expected.table() + "." + expected.column());
        }
    }

    private String qualifiedName(DatabaseMetaData metadata, String schema, String table) throws SQLException {
        return quote(metadata, schema) + "." + quote(metadata, table);
    }

    private String quote(DatabaseMetaData metadata, String identifier) throws SQLException {
        String quote = metadata.getIdentifierQuoteString();
        if (quote == null || quote.trim().isEmpty()) return identifier;
        return quote + identifier.replace(quote, quote + quote) + quote;
    }

    private String updateRule(short rule) throws SQLException {
        return switch (rule) {
            case DatabaseMetaData.importedKeyCascade -> " ON UPDATE CASCADE";
            case DatabaseMetaData.importedKeyRestrict -> " ON UPDATE RESTRICT";
            case DatabaseMetaData.importedKeySetNull -> " ON UPDATE SET NULL";
            case DatabaseMetaData.importedKeySetDefault -> " ON UPDATE SET DEFAULT";
            case DatabaseMetaData.importedKeyNoAction -> "";
            default -> throw new SQLException("Unsupported foreign key update rule: " + rule);
        };
    }

    private String deferrability(short value) throws SQLException {
        return switch (value) {
            case DatabaseMetaData.importedKeyInitiallyDeferred -> " DEFERRABLE INITIALLY DEFERRED";
            case DatabaseMetaData.importedKeyInitiallyImmediate -> " DEFERRABLE INITIALLY IMMEDIATE";
            case DatabaseMetaData.importedKeyNotDeferrable -> "";
            default -> throw new SQLException("Unsupported foreign key deferrability: " + value);
        };
    }

    private record ForeignKey(String table, String column, String referencedTable, String referencedColumn) {}

    private record ForeignKeyInfo(String name, short deleteRule, short updateRule, short deferrability) {}
}
