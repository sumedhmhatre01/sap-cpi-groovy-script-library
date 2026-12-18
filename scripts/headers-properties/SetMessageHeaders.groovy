
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 008
 * Script Name: SetMessageHeaders
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Dynamically sets multiple custom message headers
 * using a JSON configuration exchange property.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Exchange Property:
 * HeadersToSet (JSON String)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the header configuration
    Object configuration = message.getProperty('HeadersToSet')

    // Validate the configuration
    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'HeadersToSet must contain a non-empty JSON String.'
        )
    }

    // Parse the JSON configuration
    Object headers

    try {
        headers = new JsonSlurper().parseText(configuration)
    } catch (Exception ignored) {
        throw new IllegalArgumentException(
            'HeadersToSet contains invalid JSON.'
        )
    }

    // Ensure the configuration is a JSON object
    if (!(headers instanceof Map)) {
        throw new IllegalArgumentException(
            'HeadersToSet must contain a JSON object.'
        )
    }

    // Validate all headers before modifying the message
    headers.each { name, value ->

        if (!(name instanceof String) ||
            !(name ==~ /[A-Za-z][A-Za-z0-9_-]*/)) {

            throw new IllegalArgumentException(
                'Invalid custom header name.'
            )
        }

        if (!(value instanceof String) ||
            (value =~ /[\x00-\x1F\x7F]/).find()) {

            throw new IllegalArgumentException(
                'Header values must be Strings without control characters.'
            )
        }
    }

    // Set the validated message headers
    headers.each { name, value ->
        message.setHeader(name, value)
    }

    // Return the updated message
    return message
}
