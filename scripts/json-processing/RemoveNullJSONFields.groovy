import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

/**
 * Script ID: 021
 * Script Name: RemoveNullJSONFields
 * Category: JSON Processing
 *
 * Purpose:
 * Recursively removes null-valued JSON object fields.
 *
 * Required Headers: None
 * Required Exchange Properties: None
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

    Object parsedPayload

    try {

        parsedPayload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to parse the incoming JSON payload.'
        )
    }

    if (!(parsedPayload instanceof Map) &&
        !(parsedPayload instanceof List)) {

        throw new IllegalArgumentException(
            'JSON payload must contain an object or array.'
        )
    }

    Object cleanedPayload = removeNullFields(parsedPayload)

    String outputJSON = JsonOutput.toJson(cleanedPayload)

    message.setBody(outputJSON)

    return message
}

/**
 * Recursively removes null-valued object fields.
 * Preserves array positions and non-null values.
 */
def Object removeNullFields(Object data) {

    if (data instanceof Map) {

        Map cleanedMap = [:]

        data.each { key, value ->

            if (value != null) {

                cleanedMap[key] = removeNullFields(value)
            }
        }

        return cleanedMap
    }

    if (data instanceof List) {

        return data.collect { item ->

            removeNullFields(item)
        }
    }

    return data
}