
import com.sap.gateway.ip.core.customdev.util.Message
import java.util.UUID

/**
 * Script ID: 015
 * Script Name: GenerateCorrelationId
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Generates a UUID-based correlation identifier
 * when the CorrelationId header is missing,
 * null or blank.
 *
 * Existing non-blank correlation identifiers
 * are preserved.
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
 * Generated Header:
 * CorrelationId (String)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the existing correlation identifier
    Object existingId =
        message.getHeaders().get('CorrelationId')

    // Validate the existing identifier type
    if (existingId != null &&
        !(existingId instanceof String)) {

        throw new IllegalArgumentException(
            'CorrelationId must be a String.'
        )
    }

    // Check whether a correlation identifier is required
    boolean requiresCorrelationId =
        existingId == null ||
        existingId.trim().isEmpty()

    if (requiresCorrelationId) {

        // Generate a random UUID
        String correlationId =
            UUID.randomUUID().toString()

        // Set the generated correlation identifier
        message.setHeader('CorrelationId', correlationId)

    } else {

        // Reject control characters in existing identifiers
        if ((existingId =~ /[\x00-\x1F\x7F]/).find()) {

            throw new IllegalArgumentException(
                'CorrelationId must not contain control characters.'
            )
        }
    }

    // Return the updated message
    return message
}
