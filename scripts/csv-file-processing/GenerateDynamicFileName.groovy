import com.sap.gateway.ip.core.customdev.util.Message
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.Locale

/**
 * Script ID: 031
 * Script Name: GenerateDynamicFileName
 * Category: CSV and File Processing
 *
 * Purpose:
 * Generates a dynamic file name using a configurable
 * prefix, UTC timestamp, UUID and file extension.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * FilePrefix (String)
 * FileExtension (String)
 *
 * Generated Header:
 * CamelFileName (String)
 *
 * Generated Exchange Property:
 * GeneratedFileName (String)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve required exchange properties
    String filePrefix = getRequiredProperty(
        message,
        'FilePrefix'
    )

    String fileExtension = getRequiredProperty(
        message,
        'FileExtension'
    )

    // Validate file prefix
    if (!(filePrefix ==~ /[A-Za-z0-9_-]{1,100}/)) {

        throw new IllegalArgumentException(
            'FilePrefix must contain only letters, numbers, underscores or hyphens and be 1 to 100 characters long.'
        )
    }

    // Remove optional leading period
    if (fileExtension.startsWith('.')) {

        fileExtension = fileExtension.substring(1)
    }

    // Validate file extension
    if (!(fileExtension ==~ /[A-Za-z0-9]{1,10}/)) {

        throw new IllegalArgumentException(
            'FileExtension must contain 1 to 10 alphanumeric characters.'
        )
    }

    // Normalize file extension
    fileExtension = fileExtension.toLowerCase(
        Locale.ROOT
    )

    // Configure UTC timestamp format
    DateTimeFormatter formatter =
        DateTimeFormatter
            .ofPattern(
                'yyyyMMdd_HHmmss_SSS',
                Locale.ROOT
            )
            .withZone(ZoneOffset.UTC)

    // Generate current UTC timestamp
    String timestamp = formatter.format(
        Instant.now()
    )

    // Generate unique identifier
    String uniqueId = UUID.randomUUID()
        .toString()
        .replace('-', '')

    // Construct dynamic file name
    String generatedFileName =
        "${filePrefix}_${timestamp}_${uniqueId}.${fileExtension}"

    // Set file name header
    message.setHeader(
        'CamelFileName',
        generatedFileName
    )

    // Store generated file name
    message.setProperty(
        'GeneratedFileName',
        generatedFileName
    )

    return message
}

/**
 * Retrieves and validates required exchange properties.
 */
def String getRequiredProperty(
    Message message,
    String propertyName
) {

    Object value = message.getProperty(propertyName)

    if (!(value instanceof String) ||
        value.trim().isEmpty()) {

        throw new IllegalArgumentException(
            "${propertyName} must be a non-empty String."
        )
    }

    return value.trim()
}