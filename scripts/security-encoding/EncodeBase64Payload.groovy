import com.sap.gateway.ip.core.customdev.util.Message
import java.util.Base64
import java.nio.charset.StandardCharsets

/**
 * Script ID: 044
 * Script Name: EncodeBase64Payload
 * Category: Security and Encoding
 *
 * Purpose:
 * Encodes incoming message payloads into
 * standard Base64 format.
 *
 * Supported Payloads:
 * Text and binary payloads.
 *
 * Required Headers: None
 *
 * Required Exchange Properties: None
 *
 * Generated Message Headers:
 * Content-Type (String)
 *
 * Generated Exchange Properties:
 * Base64Encoded (Boolean)
 * OriginalPayloadSize (Long)
 * EncodedPayloadSize (Long)
 *
 * Security:
 * Base64 is encoding, not encryption.
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve original message body
    Object body = message.getBody()

    // Validate message body
    if (body == null) {

        throw new IllegalArgumentException(
            'Message body must not be null.'
        )
    }

    byte[] originalBytes

    // Convert String payload using UTF-8
    if (body instanceof String) {

        originalBytes = body.getBytes(
            StandardCharsets.UTF_8
        )

    } else {

        // Retrieve binary payload
        originalBytes = message.getBody(byte[].class)
    }

    // Validate payload content
    if (originalBytes == null ||
        originalBytes.length == 0) {

        throw new IllegalArgumentException(
            'Message payload must not be empty.'
        )
    }

    // Calculate original payload size
    long originalPayloadSize = originalBytes.length

    // Encode payload using standard Base64
    String encodedPayload = Base64
        .getEncoder()
        .encodeToString(originalBytes)

    // Calculate encoded payload size
    long encodedPayloadSize = encodedPayload.length()

    // Replace message body with Base64 content
    message.setBody(encodedPayload)

    // Set content type
    message.setHeader(
        'Content-Type',
        'text/plain; charset=UTF-8'
    )

    // Store encoding status
    message.setProperty(
        'Base64Encoded',
        true
    )

    // Store original payload size in bytes
    message.setProperty(
        'OriginalPayloadSize',
        originalPayloadSize
    )

    // Store encoded payload size in bytes
    message.setProperty(
        'EncodedPayloadSize',
        encodedPayloadSize
    )

    return message
}