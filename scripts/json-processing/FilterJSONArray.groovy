
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

/**
 * Script ID: 019
 * Script Name: FilterJSONArray
 * Category: JSON Processing
 *
 * Purpose:
 * Filters records from a JSON array using a
 * dynamically configured field name and value.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Headers:
 * None.
 *
 * Required Exchange Properties:
 * FilterField (String)
 * FilterValue (String)
 *
 * Supported Input:
 * JSON array containing JSON objects.
 *
 * Comparison:
 * Exact, case-sensitive textual comparison.
 *
 * Output:
 * JSON array containing matching records.
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the incoming message body
    String body = message.getBody(String)

    // Validate the incoming message body
    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'JSON message body must not be null or empty.'
        )
    }

    // Retrieve filtering configuration
    Object fieldProperty = message.getProperty(
        'FilterField'
    )

    Object valueProperty = message.getProperty(
        'FilterValue'
    )

    // Validate the filter field
    if (!(fieldProperty instanceof String) ||
        fieldProperty.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'FilterField must be a non-empty String.'
        )
    }

    // Validate the filter value
    if (!(valueProperty instanceof String) ||
        valueProperty.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'FilterValue must be a non-empty String.'
        )
    }

    // Prepare the filtering configuration
    String filterField = fieldProperty.trim()
    String filterValue = valueProperty

    // Parse the incoming JSON payload
    Object parsedPayload

    try {

        parsedPayload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to parse the incoming JSON payload.'
        )
    }

    // Ensure the root element is a JSON array
    if (!(parsedPayload instanceof List)) {

        throw new IllegalArgumentException(
            'JSON payload must contain a root-level array.'
        )
    }

    // Ensure every array element is a JSON object
    if (!parsedPayload.every { record ->
        record instanceof Map
    }) {

        throw new IllegalArgumentException(
            'Every JSON array element must be an object.'
        )
    }

    // Filter records using the configured field and value
    List filteredRecords = parsedPayload.findAll { record ->

        Object fieldValue = record.get(filterField)

        boolean supportedValue =
            fieldValue instanceof String ||
            fieldValue instanceof Number ||
            fieldValue instanceof Boolean

        supportedValue &&
            fieldValue.toString() == filterValue
    }

    // Serialize the filtered records into JSON
    String outputJSON = JsonOutput.toJson(filteredRecords)

    // Update the message body
    message.setBody(outputJSON)

    // Return the updated message
    return message
}
