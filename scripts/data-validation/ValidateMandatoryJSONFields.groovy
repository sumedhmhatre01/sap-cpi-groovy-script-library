import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 035
 * Script Name: ValidateMandatoryJSONFields
 * Category: Data Validation
 *
 * Purpose:
 * Validates mandatory fields in a JSON payload
 * using dynamically configured field names.
 *
 * Supports:
 * JSON objects and arrays of JSON objects.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * MandatoryFields (JSON Array String)
 *
 * Generated Exchange Properties:
 * IsValidationSuccessful (Boolean)
 * ValidationErrors (List)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'JSON message body must not be null or empty.'
        )
    }

    // Retrieve mandatory field configuration
    Object mandatoryProperty = message.getProperty(
        'MandatoryFields'
    )

    if (!(mandatoryProperty instanceof String) ||
        mandatoryProperty.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'MandatoryFields must be a non-empty JSON array String.'
        )
    }

    def mandatoryFields

    // Parse mandatory field configuration
    try {

        mandatoryFields = new JsonSlurper()
            .parseText(mandatoryProperty)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid MandatoryFields JSON configuration.'
        )
    }

    // Validate configuration structure
    if (!(mandatoryFields instanceof List) ||
        mandatoryFields.isEmpty()) {

        throw new IllegalArgumentException(
            'MandatoryFields must contain a non-empty JSON array.'
        )
    }

    // Validate configured field names
    mandatoryFields.each { field ->

        if (!(field instanceof String) ||
            field.trim().isEmpty()) {

            throw new IllegalArgumentException(
                'Mandatory field names must be non-empty Strings.'
            )
        }
    }

    // Normalize and remove duplicate field names
    mandatoryFields = mandatoryFields.collect { field ->

        field.trim()

    }.unique()

    def payload

    // Parse incoming JSON payload
    try {

        payload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid JSON message body.'
        )
    }

    List records = []

    // Support JSON object and JSON array
    if (payload instanceof Map) {

        records.add(payload)

    } else if (payload instanceof List) {

        records = payload

    } else {

        throw new IllegalArgumentException(
            'JSON payload must be an object or array of objects.'
        )
    }

    List<String> validationErrors = []

    // Validate empty array
    if (records.isEmpty()) {

        validationErrors.add(
            'JSON array must contain at least one record.'
        )
    }

    // Validate mandatory fields in each record
    records.eachWithIndex { record, index ->

        int recordNumber = index + 1

        if (!(record instanceof Map)) {

            validationErrors.add(
                "Record ${recordNumber}: Expected a JSON object."
                    .toString()
            )

        } else {

            mandatoryFields.each { field ->

                if (!record.containsKey(field)) {

                    validationErrors.add(
                        "Record ${recordNumber}: Missing field '${field}'."
                            .toString()
                    )

                } else {

                    def value = record[field]

                    if (isEmptyValue(value)) {

                        validationErrors.add(
                            "Record ${recordNumber}: Empty field '${field}'."
                                .toString()
                        )
                    }
                }
            }
        }
    }

    // Store validation results
    message.setProperty(
        'IsValidationSuccessful',
        validationErrors.isEmpty()
    )

    message.setProperty(
        'ValidationErrors',
        validationErrors
    )

    // Preserve original JSON content
    message.setBody(body)

    return message
}

/**
 * Checks whether a mandatory field value is empty.
 */
def boolean isEmptyValue(Object value) {

    if (value == null) {

        return true
    }

    if (value instanceof String) {

        return value.trim().isEmpty()
    }

    if (value instanceof Collection) {

        return value.isEmpty()
    }

    if (value instanceof Map) {

        return value.isEmpty()
    }

    return false
}