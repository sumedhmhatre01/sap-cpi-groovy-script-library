import com.sap.gateway.ip.core.customdev.util.Message
import java.nio.charset.StandardCharsets

/**
 * Script ID: 038
 * Script Name: LogMessagePayload
 * Category: Logging and Monitoring
 *
 * Purpose:
 * Logs a text message payload as an attachment
 * in the Message Processing Log (MPL).
 *
 * Required Headers: None
 *
 * Optional Exchange Properties:
 * EnablePayloadLogging (String or Boolean)
 * Default: false
 *
 * AttachmentName (String)
 * Default: MessagePayload
 *
 * Generated Exchange Property:
 * PayloadLoggingStatus (String)
 *
 * Maximum Payload Size: 100 KB
 *
 * Security:
 * Logging is disabled by default.
 * Do not enable for confidential payloads.
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    final int MAX_PAYLOAD_BYTES = 100 * 1024

    // Retrieve logging configuration
    Object loggingProperty = message.getProperty(
        'EnablePayloadLogging'
    )

    boolean loggingEnabled =
        loggingProperty == Boolean.TRUE ||
        (loggingProperty instanceof String &&
         loggingProperty.trim().equalsIgnoreCase('true'))

    // Skip logging when disabled
    if (!loggingEnabled) {

        message.setProperty(
            'PayloadLoggingStatus',
            'DISABLED'
        )

        return message
    }

    // Retrieve attachment name
    Object attachmentProperty = message.getProperty(
        'AttachmentName'
    )

    String attachmentName = 'MessagePayload'

    if (attachmentProperty != null) {

        if (!(attachmentProperty instanceof String) ||
            !(attachmentProperty.trim() ==~
                /[A-Za-z0-9_-]{1,100}/)) {

            throw new IllegalArgumentException(
                'Invalid AttachmentName exchange property.'
            )
        }

        attachmentName = attachmentProperty.trim()
    }

    // Check payload size before conversion
    long bodySize = message.getBodySize()

    if (bodySize < 0) {

        message.setProperty(
            'PayloadLoggingStatus',
            'SKIPPED_UNKNOWN_SIZE'
        )

        return message
    }

    if (bodySize > MAX_PAYLOAD_BYTES) {

        message.setProperty(
            'PayloadLoggingStatus',
            'SKIPPED_SIZE_LIMIT'
        )

        return message
    }

    // Retrieve message processing log
    def messageLog = messageLogFactory.getMessageLog(
        message
    )

    if (messageLog == null) {

        message.setProperty(
            'PayloadLoggingStatus',
            'MPL_UNAVAILABLE'
        )

        return message
    }

    // Retrieve text payload
    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        message.setProperty(
            'PayloadLoggingStatus',
            'SKIPPED_EMPTY_BODY'
        )

        return message
    }

    // Preserve original text content
    message.setBody(body)

    // Validate actual UTF-8 payload size
    int payloadSize = body.getBytes(
        StandardCharsets.UTF_8
    ).length

    if (payloadSize > MAX_PAYLOAD_BYTES) {

        message.setProperty(
            'PayloadLoggingStatus',
            'SKIPPED_SIZE_LIMIT'
        )

        return message
    }

    // Attach payload to MPL
    messageLog.addAttachmentAsString(
        attachmentName,
        body,
        'text/plain'
    )

    // Store logging status
    message.setProperty(
        'PayloadLoggingStatus',
        'LOGGED'
    )

    return message
}