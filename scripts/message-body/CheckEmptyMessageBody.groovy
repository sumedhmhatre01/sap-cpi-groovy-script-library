
import com.sap.gateway.ip.core.customdev.util.Message

/**
 * Script ID: 004
 * Script Name: CheckEmptyMessageBody
 * Category: Message Body Operations
 *
 * Purpose:
 * Checks whether the incoming text-based message body
 * is null, empty or contains only whitespace.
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
 * Output Property:
 * IsBodyEmpty (Boolean)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Read the incoming message body
    String body = message.getBody(String)

    // Check whether the body is null, empty or whitespace-only
    boolean isBodyEmpty = (body == null) ||
                          body.trim().isEmpty()

    // Store the validation result
    message.setProperty('IsBodyEmpty', isBodyEmpty)

    // Return the message for further processing
    return message
}
