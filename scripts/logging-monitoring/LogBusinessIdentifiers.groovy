import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 040
 * Script Name: LogBusinessIdentifiers
 * Category: Logging and Monitoring
 *
 * Purpose:
 * Extracts configured business identifiers from
 * a JSON payload and adds them as searchable
 * custom header properties in the MPL.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * BusinessIdentifierFields (JSON Array String)
 *
 * Generated Exchange Properties:
 * BusinessIdentifierStatus (String)
 * BusinessIdentifierCount (Integer)
 *
 * Security:
 * Configure only approved non-sensitive identifiers.
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    final int MAX_IDENTIFIERS = 10
    final int MAX_IDENTIFIER_LENGTH = 100

    // Retrieve identifier configuration
    Object configuration = message.getProperty(
        'BusinessIdentifierFields'
    )

    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'BusinessIdentifierFields must be a non-empty JSON array String.'
        )
    }

    def identifierFields

    // Parse identifier configuration
    try {

        identifierFields = new JsonSlurper().parseText(
            configuration
        )

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid BusinessIdentifierFields configuration.'
        )
    }

    // Validate configuration structure
    if (!(identifierFields instanceof List) ||
        identifierFields.isEmpty()) {

        throw new IllegalArgumentException(
            'BusinessIdentifierFields must contain a non-empty JSON array.'
        )
    }

    // Validate identifier field names
    identifierFields.each { field ->

        if (!(field instanceof String) ||
            !(field ==~ /[A-Za-z][A-Za-z0-9_-]{0,49}/)) {

            throw new IllegalArgumentException(
                'Invalid business identifier field name.'
            )
        }

        // Reject potentially sensitive field names
        if (field ==~ /(?i).*(password|secret|token|authorization|api[_-]?key|credential|cookie).*/) {

            throw new IllegalArgumentException(
                'Sensitive identifier fields are not allowed.'
            )
        }
    }

    // Remove duplicate field names
    identifierFields = identifierFields.unique()

    // Validate identifier count
    if (identifierFields.size() > MAX_IDENTIFIERS) {

        throw new IllegalArgumentException(
            "Maximum ${MAX_IDENTIFIERS} identifiers are allowed."
        )
    }

    // Retrieve incoming JSON payload
    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'JSON message body must not be null or empty.'
        )
    }

    // Preserve original JSON content
    message.setBody(body)

    def payload

    // Parse JSON payload
    try {

        payload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid JSON message body.'
        )
    }

    // Validate root JSON structure
    if (!(payload instanceof Map)) {

        throw new IllegalArgumentException(
            'JSON payload must contain a root object.'
        )
    }

    Map<String, String> identifiers =
        new LinkedHashMap<String, String>()

    // Extract configured business identifiers
    identifierFields.each { field ->

        if (payload.containsKey(field) &&
            payload[field] != null) {

            def value = payload[field]

            // Accept only String and Number values
            if (!(value instanceof String) &&
                !(value instanceof Number)) {

                throw new IllegalArgumentException(
                    "Invalid identifier type for '${field}'."
                )
            }

            String identifierValue = value.toString()

            // Reject control characters
            if (identifierValue =~ /[\p{Cntrl}]/) {

                throw new IllegalArgumentException(
                    "Invalid control characters in '${field}'."
                )
            }

            identifierValue = identifierValue.trim()

            // Validate identifier length
            if (identifierValue.length() >
                MAX_IDENTIFIER_LENGTH) {

                throw new IllegalArgumentException(
                    "Identifier '${field}' exceeds the maximum length."
                )
            }

            // Store non-empty identifiers
            if (!identifierValue.isEmpty()) {

                identifiers.put(
                    field,
                    identifierValue
                )
            }
        }
    }

    // Handle missing business identifiers
    if (identifiers.isEmpty()) {

        message.setProperty(
            'BusinessIdentifierStatus',
            'NO_IDENTIFIERS_FOUND'
        )

        message.setProperty(
            'BusinessIdentifierCount',
            0
        )

        return message
    }

    // Retrieve message processing log
    def messageLog = messageLogFactory.getMessageLog(
        message
    )

    if (messageLog == null) {

        message.setProperty(
            'BusinessIdentifierStatus',
            'MPL_UNAVAILABLE'
        )

        message.setProperty(
            'BusinessIdentifierCount',
            0
        )

        return message
    }

    // Log business identifiers as MPL custom headers
    identifiers.each { key, value ->

        messageLog.addCustomHeaderProperty(
            key,
            value
        )
    }

    // Determine logging status
    String loggingStatus =
        identifiers.size() == identifierFields.size()
        ? 'SUCCESS'
        : 'PARTIAL_SUCCESS'

    // Store logging status
    message.setProperty(
        'BusinessIdentifierStatus',
        loggingStatus
    )

    // Store logged identifier count
    message.setProperty(
        'BusinessIdentifierCount',
        identifiers.size()
    )

    return message
}