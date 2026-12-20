import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 037
 * Script Name: ValidateFieldLength
 * Category: Data Validation
 *
 * Purpose:
 * Validates minimum and maximum field lengths
 * using dynamically configured validation rules.
 *
 * Supports:
 * JSON objects and arrays of JSON objects.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * FieldLengthRules (JSON Object String)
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

    // Retrieve field length configuration
    Object rulesProperty = message.getProperty(
        'FieldLengthRules'
    )

    if (!(rulesProperty instanceof String) ||
        rulesProperty.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'FieldLengthRules must be a non-empty JSON object String.'
        )
    }

    def rules

    // Parse validation rules
    try {

        rules = new JsonSlurper().parseText(
            rulesProperty
        )

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid FieldLengthRules JSON configuration.'
        )
    }

    // Validate configuration structure
    if (!(rules instanceof Map) || rules.isEmpty()) {

        throw new IllegalArgumentException(
            'FieldLengthRules must contain a non-empty JSON object.'
        )
    }

    // Validate individual field rules
    rules.each { field, rule ->

        if (field.trim().isEmpty()) {

            throw new IllegalArgumentException(
                'Field names must not be empty.'
            )
        }

        if (!(rule instanceof Map)) {

            throw new IllegalArgumentException(
                "Invalid validation rule for '${field}'."
            )
        }

        if (!(rule.min instanceof Integer) ||
            !(rule.max instanceof Integer)) {

            throw new IllegalArgumentException(
                "Minimum and maximum lengths for '${field}' must be integers."
            )
        }

        if (rule.min < 0 ||
            rule.max < 0 ||
            rule.min > rule.max) {

            throw new IllegalArgumentException(
                "Invalid length range for '${field}'."
            )
        }
    }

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

    // Validate record availability
    if (records.isEmpty()) {

        validationErrors.add(
            'JSON array must contain at least one record.'
        )
    }

    // Validate field lengths
    records.eachWithIndex { record, index ->

        int recordNumber = index + 1

        if (!(record instanceof Map)) {

            validationErrors.add(
                "Record ${recordNumber}: Expected a JSON object."
                    .toString()
            )

        } else {

            rules.each { field, rule ->

                if (record.containsKey(field) &&
                    record[field] != null) {

                    def value = record[field]

                    if (!(value instanceof String)) {

                        validationErrors.add(
                            "Record ${recordNumber}: Field '${field}' must be a String."
                                .toString()
                        )

                    } else {

                        int actualLength = value.codePointCount(
                            0,
                            value.length()
                        )

                        int minLength = rule.min
                        int maxLength = rule.max

                        // Validate minimum length
                        if (actualLength < minLength) {

                            validationErrors.add(
                                "Record ${recordNumber}: Field '${field}' must contain at least ${minLength} characters."
                                    .toString()
                            )
                        }

                        // Validate maximum length
                        if (actualLength > maxLength) {

                            validationErrors.add(
                                "Record ${recordNumber}: Field '${field}' must not exceed ${maxLength} characters."
                                    .toString()
                            )
                        }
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