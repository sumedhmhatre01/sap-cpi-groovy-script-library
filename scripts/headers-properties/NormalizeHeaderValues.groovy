
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import java.util.Locale

/**
 * Script ID: 014
 * Script Name: NormalizeHeaderValues
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Normalizes selected message header values using
 * configurable text transformation operations.
 *
 * Supported Operations:
 * TRIM, UPPERCASE, LOWERCASE.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Exchange Property:
 * HeaderNormalizationRules (JSON String)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the normalization configuration
    Object configuration =
        message.getProperty('HeaderNormalizationRules')

    // Validate the configuration
    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'HeaderNormalizationRules must contain a non-empty JSON String.'
        )
    }

    // Parse the JSON configuration
    Object rules

    try {
        rules = new JsonSlurper().parseText(configuration)
    } catch (Exception ignored) {
        throw new IllegalArgumentException(
            'HeaderNormalizationRules contains invalid JSON.'
        )
    }

    // Ensure the configuration is a JSON object
    if (!(rules instanceof Map)) {
        throw new IllegalArgumentException(
            'HeaderNormalizationRules must contain a JSON object.'
        )
    }

    // Define supported normalization operations
    List<String> supportedOperations = [
        'TRIM',
        'UPPERCASE',
        'LOWERCASE'
    ]

    // Validate all configured normalization rules
    rules.each { name, operations ->

        if (!(name instanceof String) ||
            !(name ==~ /[A-Za-z][A-Za-z0-9_-]*/)) {

            throw new IllegalArgumentException(
                'Invalid header name in normalization rules.'
            )
        }

        if (!(operations instanceof List) ||
            operations.isEmpty()) {

            throw new IllegalArgumentException(
                'Each header must contain a non-empty list of operations.'
            )
        }

        operations.each { operation ->

            if (!(operation instanceof String) ||
                !supportedOperations.contains(operation)) {

                throw new IllegalArgumentException(
                    'Unsupported header normalization operation.'
                )
            }
        }
    }

    // Retrieve the existing message headers
    Map<String, Object> existingHeaders = message.getHeaders()

    // Prepare normalized values before updating the message
    Map<String, String> normalizedHeaders = [:]

    rules.each { name, operations ->

        Object existingValue = existingHeaders.get(name)

        // Skip missing or null headers
        if (existingValue != null) {

            // Ensure the existing header is text-based
            if (!(existingValue instanceof CharSequence)) {
                throw new IllegalArgumentException(
                    'Configured header values must be text-based.'
                )
            }

            String normalizedValue = existingValue.toString()

            // Apply operations in the configured order
            operations.each { operation ->

                switch (operation) {

                    case 'TRIM':
                        normalizedValue = normalizedValue.trim()
                        break

                    case 'UPPERCASE':
                        normalizedValue =
                            normalizedValue.toUpperCase(Locale.ROOT)
                        break

                    case 'LOWERCASE':
                        normalizedValue =
                            normalizedValue.toLowerCase(Locale.ROOT)
                        break
                }
            }

            // Reject unsafe control characters
            if ((normalizedValue =~ /[\x00-\x1F\x7F]/).find()) {
                throw new IllegalArgumentException(
                    'Normalized header values must not contain control characters.'
                )
            }

            // Store the normalized header value
            normalizedHeaders.put(name, normalizedValue)
        }
    }

    // Update only the configured and available headers
    normalizedHeaders.each { name, value ->
        message.setHeader(name, value)
    }

    // Return the updated message
    return message
}
