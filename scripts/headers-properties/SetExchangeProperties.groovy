
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 009
 * Script Name: SetExchangeProperties
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Dynamically creates or updates multiple exchange
 * properties using a JSON configuration.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Exchange Property:
 * PropertiesToSet (JSON String)
 *
 * Supported Value Types:
 * String, Number and Boolean.
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the exchange property configuration
    Object configuration = message.getProperty('PropertiesToSet')

    // Validate the configuration
    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'PropertiesToSet must contain a non-empty JSON String.'
        )
    }

    // Parse the JSON configuration
    Object properties

    try {
        properties = new JsonSlurper().parseText(configuration)
    } catch (Exception ignored) {
        throw new IllegalArgumentException(
            'PropertiesToSet contains invalid JSON.'
        )
    }

    // Ensure the configuration is a JSON object
    if (!(properties instanceof Map)) {
        throw new IllegalArgumentException(
            'PropertiesToSet must contain a JSON object.'
        )
    }

    // Validate all property names and values
    properties.each { name, value ->

        if (!(name instanceof String) ||
            !(name ==~ /[A-Za-z][A-Za-z0-9_]*/)) {

            throw new IllegalArgumentException(
                'Invalid exchange property name.'
            )
        }

        // Prevent overwriting the configuration property
        if (name == 'PropertiesToSet') {
            throw new IllegalArgumentException(
                'PropertiesToSet cannot overwrite itself.'
            )
        }

        // Validate supported property value types
        if (!(value instanceof String ||
              value instanceof Number ||
              value instanceof Boolean)) {

            throw new IllegalArgumentException(
                'Property values must be Strings, Numbers or Booleans.'
            )
        }
    }

    // Create or update the validated exchange properties
    properties.each { name, value ->
        message.setProperty(name, value)
    }

    // Return the updated message
    return message
}
