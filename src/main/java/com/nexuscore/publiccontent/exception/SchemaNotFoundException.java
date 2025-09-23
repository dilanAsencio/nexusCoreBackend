package com.nexuscore.publiccontent.exception;

/**
 * Exception thrown when a requested schema is not found or inaccessible.
 * <p>
 * This exception is typically thrown during cross-schema operations when
 * attempting to access tenant-specific data but the schema doesn't exist
 * or is not accessible for public operations.
 * </p>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class SchemaNotFoundException extends PublicApiException {
    
    /**
     * Constructs a new SchemaNotFoundException with the specified schema name.
     *
     * @param schema the name of the schema that was not found
     */
    public SchemaNotFoundException(String schema) {
        super("Schema not found or inaccessible: " + schema);
    }
    
    /**
     * Constructs a new SchemaNotFoundException with the specified schema name and cause.
     *
     * @param schema the name of the schema that was not found
     * @param cause the cause of the exception
     */
    public SchemaNotFoundException(String schema, Throwable cause) {
        super("Schema not found or inaccessible: " + schema, cause);
    }
}
