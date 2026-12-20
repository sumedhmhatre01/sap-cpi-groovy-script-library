import com.sap.gateway.ip.core.customdev.util.Message
import java.util.Base64

/**
 * Script ID: 045
 * Script Name: DecodeBase64Payload
 * Category: Security and Encoding
 *
 * Purpose:
 * Decodes a standard Base64 encoded message
 * payload into its original binary content.
 *
 * Supported Payloads:
 * Standard Base64 encoded text.
 *
 * Required Headers: None
 *
 * Required Exchange Properties: None
 *
 * Generated Message Headers:
 * Content-Type (String)
 *
 * Generated Exchange Properties:
 * Base64Decoded (Boolean)
 * EncodedPayloadSize (Long)
 * DecodedPayloadSize (Long)
 *
 * Security:
 * Base64 decoding is not decryption.
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve Base64 encoded message body
    String encodedPayload = message.getBody(String)

    // Validate message body
    if (encodedPayload == null ||
        encodedPayload.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'Base64 payload must not be null or empty.'
        )
    }

    // Remove surrounding whitespace
    encodedPayload = encodedPayload.trim()

    // Calculate encoded payload size
    long encodedPayloadSize = encodedPayload.length()

    byte[] decodedPayload

    // Decode standard Base64 payload
    try {

        decodedPayload = Base64
            .getDecoder()
            .decode(encodedPayload)

    } catch (IllegalArgumentException ignored) {

        throw new IllegalArgumentException(
            'Invalid Base64 encoded payload.'
        )
    }

    // Validate decoded payload
    if (decodedPayload.length == 0) {

        throw new IllegalArgumentException(
            'Decoded payload must not be empty.'
        )
    }

    // Calculate decoded payload size
    long decodedPayloadSize = decodedPayload.length

    // Replace message body with decoded bytes
    message.setBody(decodedPayload)

    // Set generic binary content type
    message.setHeader(
        'Content-Type',
        'application/octet-stream'
    )

    // Store decoding status
    message.setProperty(
        'Base64Decoded',
        true
    )

    // Store encoded payload size in bytes
    message.setProperty(
        'EncodedPayloadSize',
        encodedPayloadSize
    )

    // Store decoded payload size in bytes
    message.setProperty(
        'DecodedPayloadSize',
        decodedPayloadSize
    )

    return message
}