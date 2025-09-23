package com.nexuscore.common.db;

/**
 * Utility class for database schema operations and validation.
 * <p>
 * Provides safe schema name validation and sanitization utilities
 * to prevent SQL injection and ensure schema names conform to
 * database naming conventions.
 * </p>
 * 
 * <ul>
 *   <li>Schema name validation with regex patterns</li>
 *   <li>SQL injection prevention</li>
 *   <li>Database naming convention enforcement</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public final class SchemaUtils {
    
    /**
     * Regular expression pattern for safe schema names.
     * Allows only alphanumeric characters and underscores.
     */
    private static final String SAFE_SCHEMA_PATTERN = "^[a-zA-Z0-9_]+$";
    
    /**
     * Regular expression pattern for safe table names.
     * Allows only alphanumeric characters and underscores.
     */
    private static final String SAFE_TABLE_PATTERN = "^[a-zA-Z0-9_]+$";
    
    /**
     * Regular expression pattern for safe column names.
     * Allows only alphanumeric characters and underscores.
     */
    private static final String SAFE_COLUMN_PATTERN = "^[a-zA-Z0-9_]+$";
    
    /**
     * Maximum length for schema names.
     */
    private static final int MAX_SCHEMA_LENGTH = 63; // PostgreSQL limit
    
    /**
     * Maximum length for table names.
     */
    private static final int MAX_TABLE_LENGTH = 63; // PostgreSQL limit
    
    /**
     * Maximum length for column names.
     */
    private static final int MAX_COLUMN_LENGTH = 63; // PostgreSQL limit
    
    /**
     * Private constructor to prevent instantiation.
     */
    private SchemaUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Validates and returns a safe schema name.
     * <p>
     * Ensures the schema name contains only safe characters and
     * throws an exception if the name is invalid or potentially dangerous.
     * </p>
     *
     * @param schemaName the schema name to validate
     * @return the validated schema name
     * @throws IllegalArgumentException if the schema name is invalid
     */
    public static String requireSafeSchema(String schemaName) {
        if (schemaName == null) {
            throw new IllegalArgumentException("Schema name cannot be null");
        }
        
        if (schemaName.trim().isEmpty()) {
            throw new IllegalArgumentException("Schema name cannot be empty");
        }
        
        if (schemaName.length() > MAX_SCHEMA_LENGTH) {
            throw new IllegalArgumentException("Schema name exceeds maximum length of " + MAX_SCHEMA_LENGTH);
        }
        
        if (!schemaName.matches(SAFE_SCHEMA_PATTERN)) {
            throw new IllegalArgumentException("Schema name contains invalid characters. Only alphanumeric characters and underscores are allowed");
        }
        
        return schemaName;
    }
    
    /**
     * Validates and returns a safe table name.
     *
     * @param tableName the table name to validate
     * @return the validated table name
     * @throws IllegalArgumentException if the table name is invalid
     */
    public static String requireSafeTable(String tableName) {
        if (tableName == null) {
            throw new IllegalArgumentException("Table name cannot be null");
        }
        
        if (tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be empty");
        }
        
        if (tableName.length() > MAX_TABLE_LENGTH) {
            throw new IllegalArgumentException("Table name exceeds maximum length of " + MAX_TABLE_LENGTH);
        }
        
        if (!tableName.matches(SAFE_TABLE_PATTERN)) {
            throw new IllegalArgumentException("Table name contains invalid characters. Only alphanumeric characters and underscores are allowed");
        }
        
        return tableName;
    }
    
    /**
     * Validates and returns a safe column name.
     *
     * @param columnName the column name to validate
     * @return the validated column name
     * @throws IllegalArgumentException if the column name is invalid
     */
    public static String requireSafeColumn(String columnName) {
        if (columnName == null) {
            throw new IllegalArgumentException("Column name cannot be null");
        }
        
        if (columnName.trim().isEmpty()) {
            throw new IllegalArgumentException("Column name cannot be empty");
        }
        
        if (columnName.length() > MAX_COLUMN_LENGTH) {
            throw new IllegalArgumentException("Column name exceeds maximum length of " + MAX_COLUMN_LENGTH);
        }
        
        if (!columnName.matches(SAFE_COLUMN_PATTERN)) {
            throw new IllegalArgumentException("Column name contains invalid characters. Only alphanumeric characters and underscores are allowed");
        }
        
        return columnName;
    }
    
    /**
     * Validates a schema name without throwing an exception.
     *
     * @param schemaName the schema name to validate
     * @return true if the schema name is valid, false otherwise
     */
    public static boolean isValidSchema(String schemaName) {
        try {
            requireSafeSchema(schemaName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Validates a table name without throwing an exception.
     *
     * @param tableName the table name to validate
     * @return true if the table name is valid, false otherwise
     */
    public static boolean isValidTable(String tableName) {
        try {
            requireSafeTable(tableName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Validates a column name without throwing an exception.
     *
     * @param columnName the column name to validate
     * @return true if the column name is valid, false otherwise
     */
    public static boolean isValidColumn(String columnName) {
        try {
            requireSafeColumn(columnName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Sanitizes a schema name by removing or replacing invalid characters.
     * <p>
     * This method attempts to make an invalid schema name valid by
     * replacing invalid characters with underscores.
     * </p>
     *
     * @param schemaName the schema name to sanitize
     * @return the sanitized schema name
     */
    public static String sanitizeSchema(String schemaName) {
        if (schemaName == null || schemaName.trim().isEmpty()) {
            throw new IllegalArgumentException("Schema name cannot be null or empty");
        }
        
        String sanitized = schemaName.trim()
                .replaceAll("[^a-zA-Z0-9_]", "_")
                .replaceAll("_{2,}", "_")
                .replaceAll("^_|_$", "");
        
        if (sanitized.isEmpty()) {
            throw new IllegalArgumentException("Schema name becomes empty after sanitization");
        }
        
        if (sanitized.length() > MAX_SCHEMA_LENGTH) {
            sanitized = sanitized.substring(0, MAX_SCHEMA_LENGTH);
        }
        
        return sanitized;
    }
    
    /**
     * Builds a fully qualified table name with schema.
     *
     * @param schemaName the schema name
     * @param tableName the table name
     * @return the fully qualified table name (schema.table)
     * @throws IllegalArgumentException if either name is invalid
     */
    public static String buildQualifiedTableName(String schemaName, String tableName) {
        String safeSchema = requireSafeSchema(schemaName);
        String safeTable = requireSafeTable(tableName);
        return safeSchema + "." + safeTable;
    }
    
    /**
     * Extracts schema name from a fully qualified table name.
     *
     * @param qualifiedName the fully qualified table name (schema.table)
     * @return the schema name
     * @throws IllegalArgumentException if the qualified name is invalid
     */
    public static String extractSchemaName(String qualifiedName) {
        if (qualifiedName == null || !qualifiedName.contains(".")) {
            throw new IllegalArgumentException("Invalid qualified table name format");
        }
        
        String[] parts = qualifiedName.split("\\.", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid qualified table name format");
        }
        
        return requireSafeSchema(parts[0]);
    }
    
    /**
     * Extracts table name from a fully qualified table name.
     *
     * @param qualifiedName the fully qualified table name (schema.table)
     * @return the table name
     * @throws IllegalArgumentException if the qualified name is invalid
     */
    public static String extractTableName(String qualifiedName) {
        if (qualifiedName == null || !qualifiedName.contains(".")) {
            throw new IllegalArgumentException("Invalid qualified table name format");
        }
        
        String[] parts = qualifiedName.split("\\.", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid qualified table name format");
        }
        
        return requireSafeTable(parts[1]);
    }
}
