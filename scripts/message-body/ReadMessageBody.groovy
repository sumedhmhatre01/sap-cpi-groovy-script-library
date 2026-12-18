import com.sap.gateway.ip.core.customdev.util.Message

/**
 * Script ID: 001
 * Script Name: ReadMessageBody
 * Category: Message Body Operations
 *
 * Purpose:
 * Reads the incoming message body as a String and stores
 * it in the OriginalMessageBody exchange property.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime and a text-based payload.
 *
 * Output Property:
 * OriginalMessageBody
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Read the incoming message body
    String body = message.getBody(String)

    // Handle a null message body
    if (body == null) {
        body = ''
    }

    // Store the body in an exchange property
    message.setProperty('OriginalMessageBody', body)

    return message
}