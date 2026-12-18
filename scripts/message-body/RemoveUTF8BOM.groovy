
import com.sap.gateway.ip.core.customdev.util.Message
import java.util.Arrays

/**
 * Script ID: 007
 * Script Name: RemoveUTF8BOM
 * Category: Message Body Operations
 *
 * Purpose:
 * Detects and removes the UTF-8 Byte Order Mark
 * (EF BB BF) from the beginning of a message body.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime and a UTF-8 text payload.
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

    // Read the incoming message body as a byte array
    byte[] body = message.getBody(byte[].class)

    // Preserve a null message body
    if (body == null) {
        return message
    }

    // Check for the UTF-8 BOM at the beginning
    boolean hasBOM = body.length >= 3 &&
                     (body[0] & 0xFF) == 0xEF &&
                     (body[1] & 0xFF) == 0xBB &&
                     (body[2] & 0xFF) == 0xBF

    // Remove the first three bytes if a BOM exists
    if (hasBOM) {
        body = Arrays.copyOfRange(body, 3, body.length)
    }

    // Set the resulting bytes as the message body
    message.setBody(body)

    // Return the message for further processing
    return message
}
