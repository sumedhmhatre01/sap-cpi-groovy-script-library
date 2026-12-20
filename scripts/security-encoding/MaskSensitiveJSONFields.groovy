import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput
import java.util.Locale

/**
 * Script ID: 046
 * Script Name: MaskSensitiveJSONFields
 * Category: Security and Encoding
 *
 * Purpose:
 * Masks configured sensitive fields in JSON
 * objects and nested arrays recursively.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * SensitiveFields (JSON Array String)
 *
 * Optional Exchange Properties:
 * MaskValue (String)
 * Default: ********
 *
 * Generated Exchange Properties:
 * MaskingCompleted (Boolean)
 * MaskedFieldCount (Integer)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve incoming JSON payload
    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'JSON message body must not be null or empty.'
        )
    }

    // Retrieve sensitive field configuration
    Object configuration = message.getProperty(
        'SensitiveFields'
    )

    if (!(configuration instanceof String) ||
        configuration.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'SensitiveFields must be a non-empty JSON array String.'
        )
    }

    def configuredFields

    // Parse sensitive field configuration
    try {

        configuredFields = new JsonSlurper().parseText(
            configuration
        )

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid SensitiveFields JSON configuration.'
        )
    }

    // Validate configuration structure
    if (!(configuredFields instanceof List) ||
        configuredFields.isEmpty()) {

        throw new IllegalArgumentException(
            'SensitiveFields must contain a non-empty JSON array.'
        )
    }

    Set<String> sensitiveFields = new HashSet<String>()

    // Normalize field names for case-insensitive matching
    configuredFields.each { field ->

        if (!(field instanceof String) ||
            field.trim().isEmpty()) {

            throw new IllegalArgumentException(
                'Sensitive field names must be non-empty Strings.'
            )
        }

        sensitiveFields.add(
            field.trim().toLowerCase(Locale.ROOT)
        )
    }

    // Retrieve optional masking value
    Object configuredMask = message.getProperty(
        'MaskValue'
    )

    String maskValue = '********'

    if (configuredMask != null) {

        if (!(configuredMask instanceof String) ||
            configuredMask.trim().isEmpty() ||
            configuredMask.length() > 100) {

            throw new IllegalArgumentException(
                'Invalid MaskValue exchange property.'
            )
        }

        maskValue = configuredMask
    }

    def payload

    // Parse incoming JSON
    try {

        payload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid JSON message body.'
        )
    }

    // Validate root JSON structure
    if (!(payload instanceof Map) &&
        !(payload instanceof List)) {

        throw new IllegalArgumentException(
            'JSON payload must be an object or array.'
        )
    }

    // Recursively mask sensitive fields
    int maskedFieldCount = maskSensitiveFields(
        payload,
        sensitiveFields,
        maskValue,
        0
    )

    // Convert masked payload to JSON
    String maskedPayload = JsonOutput.toJson(payload)

    // Replace original message body
    message.setBody(maskedPayload)

    // Store masking status
    message.setProperty(
        'MaskingCompleted',
        true
    )

    // Store number of masked fields
    message.setProperty(
        'MaskedFieldCount',
        maskedFieldCount
    )

    return message
}

/**
 * Recursively masks sensitive JSON fields.
 */
def int maskSensitiveFields(
    Object data,
    Set<String> sensitiveFields,
    String maskValue,
    int depth
) {

    final int MAX_DEPTH = 100

    if (depth > MAX_DEPTH) {

        throw new IllegalArgumentException(
            'Maximum JSON nesting depth exceeded.'
        )
    }

    int maskedCount = 0

    // Process JSON objects
    if (data instanceof Map) {

        data.each { key, value ->

            String normalizedKey = key
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT)

            // Mask matching fields
            if (sensitiveFields.contains(normalizedKey)) {

                data[key] = maskValue

                maskedCount++

            } else if (value instanceof Map ||
                       value instanceof List) {

                // Process nested objects and arrays
                maskedCount += maskSensitiveFields(
                    value,
                    sensitiveFields,
                    maskValue,
                    depth + 1
                )
            }
        }

    } else if (data instanceof List) {

        // Process JSON array elements
        data.each { item ->

            if (item instanceof Map ||
                item instanceof List) {

                maskedCount += maskSensitiveFields(
                    item,
                    sensitiveFields,
                    maskValue,
                    depth + 1
                )
            }
        }
    }

    return maskedCount
}