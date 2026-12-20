import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

/**
 * Script ID: 022
 * Script Name: MergeJSONPayloads
 * Category: JSON Processing
 *
 * Purpose:
 * Merges two JSON objects or two JSON arrays.
 *
 * Required Headers: None
 * Required Exchange Properties:
 * AdditionalJSONPayload (String)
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

    Object additionalProperty = message.getProperty(
        'AdditionalJSONPayload'
    )

    if (!(additionalProperty instanceof String) ||
        additionalProperty.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'AdditionalJSONPayload must be a non-empty String.'
        )
    }

    Object primaryPayload
    Object additionalPayload

    try {

        primaryPayload = new JsonSlurper().parseText(body)

        additionalPayload = new JsonSlurper().parseText(
            additionalProperty
        )

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to parse the JSON payloads.'
        )
    }

    Object mergedPayload

    // Merge JSON objects
    if (primaryPayload instanceof Map &&
        additionalPayload instanceof Map) {

        Map mergedMap = new LinkedHashMap(primaryPayload)

        mergedMap.putAll(additionalPayload)

        mergedPayload = mergedMap

    // Merge JSON arrays
    } else if (primaryPayload instanceof List &&
               additionalPayload instanceof List) {

        List mergedList = new ArrayList(primaryPayload)

        mergedList.addAll(additionalPayload)

        mergedPayload = mergedList

    } else {

        throw new IllegalArgumentException(
            'Both payloads must be JSON objects or both must be JSON arrays.'
        )
    }

    String outputJSON = JsonOutput.toJson(mergedPayload)

    message.setBody(outputJSON)

    return message
}