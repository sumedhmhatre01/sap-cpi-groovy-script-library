import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 039
 * Script Name: SetCustomMPLProperties
 * Category: Logging and Monitoring
 *
 * Purpose:
 * Adds dynamically configured custom header
 * properties to the Message Processing Log (MPL).
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * CustomMPLProperties (JSON Object String)
 *
 * Generated Exchange Properties:
 * MPLPropertyStatus (String)
 * MPLPropertyCount (Integer)
 *
 * Security:
 * Do not log confidential or sensitive information.
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    final int MAX_PROPERTIES = 10
    final int MAX_VALUE_LENGTH = 100

    // Retrieve MPL property configuration
    Object configuration = message.getProperty(
        'CustomMPLProperties'
    )

    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'CustomMPLProperties must be a non-empty JSON object String.'
        )
    }

    def properties

    // Parse configuration
    try {

        properties = new JsonSlurper().parseText(
            configuration
        )

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid CustomMPLProperties JSON configuration.'
        )
    }

    // Validate configuration structure
    if (!(properties instanceof Map) ||
        properties.isEmpty()) {

        throw new IllegalArgumentException(
            'CustomMPLProperties must contain a non-empty JSON object.'
        )
    }

    // Validate maximum property count
    if (properties.size() > MAX_PROPERTIES) {

        throw new IllegalArgumentException(
            "Maximum ${MAX_PROPERTIES} MPL properties are allowed."
        )
    }

    Map<String, String> validatedProperties =
        new LinkedHashMap<String, String>()

    // Validate all properties before logging
    properties.each { key, value ->

        if (!(key ==~ /[A-Za-z][A-Za-z0-9_-]{0,49}/)) {

            throw new IllegalArgumentException(
                'Invalid MPL property name.'
            )
        }

        // Reject potentially sensitive property names
        if (key ==~ /(?i).*(password|secret|token|authorization|api[_-]?key|credential|cookie).*/) {

            throw new IllegalArgumentException(
                'Sensitive MPL property names are not allowed.'
            )
        }

        // Allow only simple scalar values
        if (!(value instanceof String) &&
            !(value instanceof Number) &&
            !(value instanceof Boolean)) {

            throw new IllegalArgumentException(
                "Invalid value type for MPL property '${key}'."
            )
        }

        String propertyValue = value.toString()

        // Reject control characters
        if (propertyValue =~ /[\p{Cntrl}]/) {

            throw new IllegalArgumentException(
                "Control characters are not allowed in '${key}'."
            )
        }

        propertyValue = propertyValue.trim()

        // Validate property value
        if (propertyValue.isEmpty()) {

            throw new IllegalArgumentException(
                "MPL property '${key}' must not be empty."
            )
        }

        if (propertyValue.length() > MAX_VALUE_LENGTH) {

            throw new IllegalArgumentException(
                "MPL property '${key}' exceeds the maximum length."
            )
        }

        validatedProperties.put(
            key,
            propertyValue
        )
    }

    // Retrieve message processing log
    def messageLog = messageLogFactory.getMessageLog(
        message
    )

    if (messageLog == null) {

        message.setProperty(
            'MPLPropertyStatus',
            'MPL_UNAVAILABLE'
        )

        message.setProperty(
            'MPLPropertyCount',
            0
        )

        return message
    }

    // Add custom header properties to MPL
    validatedProperties.each { key, value ->

        messageLog.addCustomHeaderProperty(
            key,
            value
        )
    }

    // Store execution status
    message.setProperty(
        'MPLPropertyStatus',
        'SUCCESS'
    )

    // Store property count
    message.setProperty(
        'MPLPropertyCount',
        validatedProperties.size()
    )

    return message
}