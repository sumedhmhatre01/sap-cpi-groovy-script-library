
import com.sap.gateway.ip.core.customdev.util.Message
import java.util.Locale

/**
 * Script ID: 005
 * Script Name: ConvertBodyToUpperCase
 * Category: Message Body Operations
 *
 * Purpose:
 * Converts the incoming text-based message body
 * to uppercase using locale-independent conversion.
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

    // Convert the message body to uppercase
    String upperCaseBody = body.toUpperCase(Locale.ROOT)

    // Update the message body
    message.setBody(upperCaseBody)

    // Return the updated message
    return message
}
