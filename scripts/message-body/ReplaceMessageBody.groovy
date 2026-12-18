
import com.sap.gateway.ip.core.customdev.util.Message

/**
 * Script ID: 002
 * Script Name: ReplaceMessageBody
 * Category: Message Body Operations
 *
 * Purpose:
 * Replaces the incoming message body with a String
 * supplied through an exchange property.
 *
 * Required Property:
 * ReplacementBody
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve the replacement body
    Object replacementBody = message.getProperty('ReplacementBody')

    // Validate that the property exists
    if (replacementBody == null) {
        throw new IllegalArgumentException(
            'Required exchange property ReplacementBody is missing or null.'
        )
    }

    // Validate the property data type
    if (!(replacementBody instanceof String)) {
        throw new IllegalArgumentException(
            'Exchange property ReplacementBody must be a String.'
        )
    }

    // Replace the existing message body
    message.setBody(replacementBody)

    // Return the updated message
    return message
}