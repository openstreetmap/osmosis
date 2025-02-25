// This software is released into the Public Domain. See copying.txt for details.
package org.openstreetmap.osmosis.apidb.v0_6.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.apidb.common.DatabaseContext;
import org.openstreetmap.osmosis.core.OsmosisRuntimeException;
import org.openstreetmap.osmosis.core.database.DatabaseLoginCredentials;
import org.openstreetmap.osmosis.core.database.DatabasePreferences;

/**
 * Reads the version number stored in the schema_info table and verifies that it matches the
 * expected version.
 * 
 * @author Brett Henderson
 */
public class SchemaVersionValidator {

    private static Logger log = Logger.getLogger(SchemaVersionValidator.class.getName());

    private static final String SELECT_SQL = "SELECT version FROM schema_migrations";

    private final DatabaseLoginCredentials credentials;
    private final DatabasePreferences preferences;

    private boolean validated;

    /**
     * Creates a new instance.
     *
     * @param credentials Contains all information required to connect to the database.
     * @param preferences The database preferences.
     */
    public SchemaVersionValidator(DatabaseLoginCredentials credentials, DatabasePreferences preferences) {
        this.credentials = credentials;
        this.preferences = preferences;
    }

    /**
     * Validates that the schema migrations match the expected list of migrations. This method
     * caches the result allowing it to be called multiple times without a performance penalty.
     *
     * @param expectedMigrations The expected schema migrations.
     */
    public void validateVersion(String[] expectedMigrations) {
        if (!validated) {
            validateDBVersion(expectedMigrations);
            validated = true;
        }
    }

    /**
     * Performs the database lookup and validates the expected version.
     *
     * @param expectedMigrations The expected schema migrations.
     */
    private void validateDBVersion(String[] expectedMigrations) {
        if (preferences.getValidateSchemaVersion()) {
            try (DatabaseContext dbCtx = new DatabaseContext(credentials)) {
                Set<String> actualMigrationSet = new HashSet<>();
                Set<String> expectedMigrationSet = new HashSet<>();
                List<String> matchingMigrations = new ArrayList<>();

                // Load expected migrations into a Set
                for (String expectedMigration : expectedMigrations) {
                    expectedMigrationSet.add(expectedMigration);
                }

                // Load actual migrations from the database into a Set
                try (ResultSet resultSet = dbCtx.executeQuery(SELECT_SQL)) {
                    while (resultSet.next()) {
                        actualMigrationSet.add(resultSet.getString("version"));
                    }
                } catch (SQLException e) {
                    throw new OsmosisRuntimeException("Unable to retrieve existing database migrations", e);
                }

                // Find matching migrations
                for (String migration : expectedMigrationSet) {
                    if (actualMigrationSet.contains(migration)) {
                        matchingMigrations.add(migration);
                    }
                }
                // Remove matched migrations from both sets
                for (String migration : matchingMigrations) {
                    expectedMigrationSet.remove(migration);
                    actualMigrationSet.remove(migration);
                }

                // Check for mismatches
                if (!expectedMigrationSet.isEmpty() || !actualMigrationSet.isEmpty()) {
                    StringBuilder errorMessage = new StringBuilder();
                    errorMessage.append("Database version mismatch detected.\n");

                    if (!expectedMigrationSet.isEmpty()) {
                        errorMessage.append("Missing migrations: ").append(expectedMigrationSet).append(".\n")
                            .append("To resolve:\n")
                            .append("1. Check your current database version:\n")
                            .append("   - Run: SELECT * FROM schema_migrations;\n")
                            .append("2. If outdated, apply the correct schema:\n")
                            .append("   - Use 'pgsimple_schema_0.6.sql' for version 5.\n")
                            .append("   - Use 'pgsnapshot_schema_0.6.sql' for version 6.\n");
                    }

                    if (!actualMigrationSet.isEmpty()) {
                        errorMessage.append("Unexpected migrations found: ").append(actualMigrationSet).append(".\n")
                            .append("Consider upgrading Osmosis or set 'validateSchemaVersion=no' if this is intentional.\n");
                    }

                    if (preferences.getAllowIncorrectSchemaVersion()) {
                        log.warning(errorMessage.toString());
                    } else {
                        throw new OsmosisRuntimeException(errorMessage.toString());
                    }
                }
            }
        }
    }
}
