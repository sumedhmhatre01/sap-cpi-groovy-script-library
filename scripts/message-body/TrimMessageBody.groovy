
import com.sap.gateway.ip.core.customdev.util.Message

/**
 * Script ID: 003
 * Script Name: TrimMessageBody
 * Category: Message Body Operations
 *
 * Purpose:
 * Removes leading and trailing whitespace from
 * the incoming text-based message body.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime and a text-based payload.
 *
 * Required Headers:
 * None.
 *
 * Required Exchange Properties:
 * None.
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Read the incoming message body
    String body = message.getBody(String)

    // Preserve a null message body
    if (body == null) {
        return message
    }

    // Remove leading and trailing whitespace
    String trimmedBody = body.trim()

    // Update the message body
    message.setBody(trimmedBody)

    // Return the updated message
    return message
}
