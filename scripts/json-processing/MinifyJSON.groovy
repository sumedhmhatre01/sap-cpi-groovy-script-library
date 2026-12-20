
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

/**
 * Script ID: 018
 * Script Name: MinifyJSON
 * Category: JSON Processing
 *
 * Purpose:
 * Converts formatted JSON payloads into compact
 * JSON by removing unnecessary formatting whitespace.
 *
 * Preserves whitespace inside JSON string values.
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
 * Output:
 * Minified JSON message body.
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

    // Parse the incoming JSON payload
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

    // Convert the parsed payload into compact JSON
    String minifiedJSON

    try {

        minifiedJSON = JsonOutput.toJson(parsedPayload)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to serialize the JSON payload.'
        )
    }

    // Replace the message body with minified JSON
    message.setBody(minifiedJSON)

    // Return the updated message
    return message
}
