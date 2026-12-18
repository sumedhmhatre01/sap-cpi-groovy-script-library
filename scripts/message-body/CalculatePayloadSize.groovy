
import com.sap.gateway.ip.core.customdev.util.Message

/**
 * Script ID: 006
 * Script Name: CalculatePayloadSize
 * Category: Message Body Operations
 *
 * Purpose:
 * Calculates the message body size in bytes and
 * stores the result in an exchange property.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime and a supported body type.
 *
 * Required Headers:
 * None.
 *
 * Required Exchange Properties:
 * None.
 *
 * Output Property:
 * PayloadSizeBytes (Long)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Calculate the message body size in bytes
    long payloadSize = message.getBodySize()

    // Validate whether the payload size is available
    if (payloadSize < 0) {
        throw new IllegalStateException(
            'Unable to determine the message body size.'
        )
    }

    // Store the payload size in an exchange property
    message.setProperty('PayloadSizeBytes', payloadSize)

    // Return the message for further processing
    return message
}
