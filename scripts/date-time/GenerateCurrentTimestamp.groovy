import com.sap.gateway.ip.core.customdev.util.Message
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.DateTimeException
import java.util.Locale

/**
 * Script ID: 032
 * Script Name: GenerateCurrentTimestamp
 * Category: Date and Time Processing
 *
 * Purpose:
 * Generates the current timestamp using a
 * configurable date-time format and time zone.
 *
 * Required Headers: None
 *
 * Optional Exchange Properties:
 * TimestampFormat (String)
 * Default: yyyy-MM-dd'T'HH:mm:ss.SSSXXX
 *
 * TimeZone (String)
 * Default: UTC
 *
 * Generated Exchange Properties:
 * CurrentTimestamp (String)
 * CurrentEpochMillis (Long)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve timestamp format
    String timestampFormat = getOptionalProperty(
        message,
        'TimestampFormat',
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"
    )

    // Retrieve time zone
    String timeZone = getOptionalProperty(
        message,
        'TimeZone',
        'UTC'
    )

    ZoneId zoneId

    // Validate time zone
    try {

        zoneId = ZoneId.of(timeZone)

    } catch (DateTimeException ignored) {

        throw new IllegalArgumentException(
            'Invalid TimeZone exchange property.'
        )
    }

    DateTimeFormatter formatter

    // Validate timestamp format
    try {

        formatter = DateTimeFormatter
            .ofPattern(timestampFormat, Locale.ROOT)
            .withZone(zoneId)

    } catch (IllegalArgumentException ignored) {

        throw new IllegalArgumentException(
            'Invalid TimestampFormat exchange property.'
        )
    }

    // Capture current instant
    Instant currentInstant = Instant.now()

    String currentTimestamp

    try {

        currentTimestamp = formatter.format(
            currentInstant
        )

    } catch (DateTimeException ignored) {

        throw new IllegalArgumentException(
            'Unable to format the current timestamp.'
        )
    }

    // Generate epoch milliseconds
    long currentEpochMillis =
        currentInstant.toEpochMilli()

    // Store formatted timestamp
    message.setProperty(
        'CurrentTimestamp',
        currentTimestamp
    )

    // Store epoch milliseconds
    message.setProperty(
        'CurrentEpochMillis',
        currentEpochMillis
    )

    return message
}

/**
 * Retrieves and validates optional exchange properties.
 */
def String getOptionalProperty(
    Message message,
    String propertyName,
    String defaultValue
) {

    Object value = message.getProperty(propertyName)

    if (value == null) {

        return defaultValue
    }

    if (!(value instanceof String) ||
        value.trim().isEmpty()) {

        throw new IllegalArgumentException(
            "${propertyName} must be a non-empty String."
        )
    }

    return value.trim()
}