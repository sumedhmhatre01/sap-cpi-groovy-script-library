
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput
import java.util.HashSet

/**
 * Script ID: 020
 * Script Name: RemoveDuplicateJSONRecords
 * Category: JSON Processing
 *
 * Purpose:
 * Removes duplicate records from a JSON array
 * based on a dynamically configured unique field.
 *
 * Duplicate Handling:
 * Retains the first occurrence of each unique value.
 * Preserves the original order of retained records.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Headers:
 * None.
 *
 * Required Exchange Properties:
 * UniqueField (String)
 *
 * Supported Input:
 * JSON array containing JSON objects.
 *
 * Supported Identifier Types:
 * String and Number.
 *
 * Output:
 * JSON array containing unique records.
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

    // Retrieve the unique field configuration
    Object uniqueFieldProperty = message.getProperty(
        'UniqueField'
    )

    // Validate the unique field configuration
    if (!(uniqueFieldProperty instanceof String) ||
        uniqueFieldProperty.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'UniqueField must be a non-empty String.'
        )
    }

    // Prepare the unique field name
    String uniqueField = uniqueFieldProperty.trim()

    // Parse the incoming JSON payload
    Object parsedPayload

    try {

        parsedPayload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to parse the incoming JSON payload.'
        )
    }

    // Validate the JSON root structure
    if (!(parsedPayload instanceof List)) {

        throw new IllegalArgumentException(
            'JSON payload must contain a root-level array.'
        )
    }

    // Store previously encountered identifiers
    Set<String> seenIdentifiers = new HashSet<String>()

    // Store records containing unique identifiers
    List uniqueRecords = []

    // Process each incoming record
    parsedPayload.eachWithIndex { record, index ->

        // Validate the record structure
        if (!(record instanceof Map)) {

            throw new IllegalArgumentException(
                "Record ${index + 1} must be a JSON object."
            )
        }

        // Validate the presence of the unique field
        if (!record.containsKey(uniqueField)) {

            throw new IllegalArgumentException(
                "Unique field missing in record ${index + 1}."
            )
        }

        // Retrieve the identifier
        Object identifier = record.get(uniqueField)

        // Validate supported identifier types
        if (!(identifier instanceof String) &&
            !(identifier instanceof Number)) {

            throw new IllegalArgumentException(
                "Invalid identifier in record ${index + 1}."
            )
        }

        // Convert the identifier into a String
        String identifierValue = identifier.toString()

        // Reject empty or blank identifiers
        if (identifierValue.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Empty identifier in record ${index + 1}."
            )
        }

        // Retain only the first occurrence
        if (seenIdentifiers.add(identifierValue)) {

            uniqueRecords.add(record)
        }
    }

    // Serialize unique records into JSON
    String outputJSON = JsonOutput.toJson(uniqueRecords)

    // Update the message body
    message.setBody(outputJSON)

    // Return the updated message
    return message
}
