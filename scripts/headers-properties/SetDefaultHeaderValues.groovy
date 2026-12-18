
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 013
 * Script Name: SetDefaultHeaderValues
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Assigns default values to missing, null, empty
 * or whitespace-only message headers.
 *
 * Existing non-empty header values are preserved.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Exchange Property:
 * DefaultHeaderValues (JSON String)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the default header configuration
    Object configuration = message.getProperty('DefaultHeaderValues')

    // Validate the configuration
    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'DefaultHeaderValues must contain a non-empty JSON String.'
        )
    }

    // Parse the JSON configuration
    Object defaultHeaders

    try {
        defaultHeaders = new JsonSlurper().parseText(configuration)
    } catch (Exception ignored) {
        throw new IllegalArgumentException(
            'DefaultHeaderValues contains invalid JSON.'
        )
    }

    // Ensure the configuration is a JSON object
    if (!(defaultHeaders instanceof Map)) {
        throw new IllegalArgumentException(
            'DefaultHeaderValues must contain a JSON object.'
        )
    }

    // Validate all configured header names and values
    defaultHeaders.each { name, value ->

        if (!(name instanceof String) ||
            !(name ==~ /[A-Za-z][A-Za-z0-9_-]*/)) {

            throw new IllegalArgumentException(
                'Invalid default header name.'
            )
        }

        if (!(value instanceof String) ||
            value.trim().isEmpty() ||
            (value =~ /[\x00-\x1F\x7F]/).find()) {

            throw new IllegalArgumentException(
                'Default header values must be non-empty Strings without control characters.'
            )
        }
    }

    // Retrieve the existing message headers
    Map<String, Object> existingHeaders = message.getHeaders()

    // Assign defaults only where required
    defaultHeaders.each { name, defaultValue ->

        Object existingValue = existingHeaders.get(name)

        boolean requiresDefault =
            existingValue == null ||
            (existingValue instanceof CharSequence &&
             existingValue.toString().trim().isEmpty())

        if (requiresDefault) {
            message.setHeader(name, defaultValue)
        }
    }

    // Return the updated message
    return message
}
