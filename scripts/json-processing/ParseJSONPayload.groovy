
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

/**
 * Script ID: 016
 * Script Name: ParseJSONPayload
 * Category: JSON Processing
 *
 * Purpose:
 * Parses the incoming JSON message body and
 * stores the parsed data in an exchange property.
 *
 * Supported JSON Root Types:
 * JSON Object and JSON Array.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Headers:
 * None.
 *
 * Required Exchange Properties:
 * None.
 *
 * Generated Exchange Property:
 * ParsedJSONPayload (Map or List)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the message body as a String
    String body = message.getBody(String)

    // Validate the incoming message body
    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'JSON message body must not be null or empty.'
        )
    }

    // Parse the JSON payload
    Object parsedPayload

    try {

        parsedPayload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to parse the incoming JSON payload.'
        )
    }

    // Validate the supported JSON root types
    if (!(parsedPayload instanceof Map) &&
        !(parsedPayload instanceof List)) {

        throw new IllegalArgumentException(
            'JSON payload must contain an object or array.'
        )
    }

    // Store the parsed JSON in an exchange property
    message.setProperty(
        'ParsedJSONPayload',
        parsedPayload
    )

    // Retain the original JSON text for downstream processing
    message.setBody(body)

    // Return the updated message
    return message
}
