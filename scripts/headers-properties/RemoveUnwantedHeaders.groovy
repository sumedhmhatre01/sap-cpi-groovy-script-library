
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import java.util.LinkedHashMap

/**
 * Script ID: 012
 * Script Name: RemoveUnwantedHeaders
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Dynamically removes specified unwanted message
 * headers using a JSON configuration.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Exchange Property:
 * HeadersToRemove (JSON Array String)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the header removal configuration
    Object configuration = message.getProperty('HeadersToRemove')

    // Validate the configuration
    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'HeadersToRemove must contain a non-empty JSON String.'
        )
    }

    // Parse the JSON configuration
    Object headersToRemove

    try {
        headersToRemove = new JsonSlurper().parseText(configuration)
    } catch (Exception ignored) {
        throw new IllegalArgumentException(
            'HeadersToRemove contains invalid JSON.'
        )
    }

    // Ensure the configuration is a JSON array
    if (!(headersToRemove instanceof List)) {
        throw new IllegalArgumentException(
            'HeadersToRemove must contain a JSON array.'
        )
    }

    // Validate all configured header names
    headersToRemove.each { name ->

        if (!(name instanceof String) ||
            !(name ==~ /[A-Za-z][A-Za-z0-9_-]*/)) {

            throw new IllegalArgumentException(
                'Invalid header name in HeadersToRemove.'
            )
        }
    }

    // Return unchanged if no headers are configured
    if (headersToRemove.isEmpty()) {
        return message
    }

    // Create a copy of the existing message headers
    Map<String, Object> headers =
        new LinkedHashMap<String, Object>(message.getHeaders())

    // Remove the configured unwanted headers
    headersToRemove.each { name ->
        headers.remove(name)
    }

    // Update the message with the remaining headers
    message.setHeaders(headers)

    // Return the updated message
    return message
}
