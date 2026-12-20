import com.sap.gateway.ip.core.customdev.util.Message
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.ZoneId
import java.time.DateTimeException
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

/**
 * Script ID: 034
 * Script Name: ConvertTimeZone
 * Category: Date and Time Processing
 *
 * Purpose:
 * Converts a date-time value from a source time zone
 * to a target time zone while preserving the instant.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * InputDateTime (String)
 * SourceTimeZone (String)
 * TargetTimeZone (String)
 *
 * Optional Exchange Properties:
 * InputDateTimeFormat (String)
 * OutputDateTimeFormat (String)
 *
 * Generated Exchange Property:
 * ConvertedDateTime (String)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve input date-time
    String inputDateTime = getRequiredProperty(
        message,
        'InputDateTime'
    )

    // Retrieve source time zone
    String sourceTimeZone = getRequiredProperty(
        message,
        'SourceTimeZone'
    )

    // Retrieve target time zone
    String targetTimeZone = getRequiredProperty(
        message,
        'TargetTimeZone'
    )

    // Retrieve input date-time format
    String inputFormat = getOptionalProperty(
        message,
        'InputDateTimeFormat',
        'uuuu-MM-dd HH:mm:ss'
    )

    // Retrieve output date-time format
    String outputFormat = getOptionalProperty(
        message,
        'OutputDateTimeFormat',
        "uuuu-MM-dd'T'HH:mm:ssXXX"
    )

    ZoneId sourceZone
    ZoneId targetZone

    // Validate source time zone
    try {

        sourceZone = ZoneId.of(sourceTimeZone)

    } catch (DateTimeException ignored) {

        throw new IllegalArgumentException(
            'Invalid SourceTimeZone exchange property.'
        )
    }

    // Validate target time zone
    try {

        targetZone = ZoneId.of(targetTimeZone)

    } catch (DateTimeException ignored) {

        throw new IllegalArgumentException(
            'Invalid TargetTimeZone exchange property.'
        )
    }

    DateTimeFormatter inputFormatter
    DateTimeFormatter outputFormatter

    // Validate date-time formats
    try {

        inputFormatter = DateTimeFormatter
            .ofPattern(inputFormat, Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT)

        outputFormatter = DateTimeFormatter
            .ofPattern(outputFormat, Locale.ENGLISH)

    } catch (IllegalArgumentException ignored) {

        throw new IllegalArgumentException(
            'Invalid input or output date-time format.'
        )
    }

    LocalDateTime localDateTime

    // Parse input date-time
    try {

        localDateTime = LocalDateTime.parse(
            inputDateTime,
            inputFormatter
        )

    } catch (DateTimeParseException ignored) {

        throw new IllegalArgumentException(
            'InputDateTime is invalid or does not match the input format.'
        )
    }

    // Check daylight saving time transitions
    def validOffsets = sourceZone.getRules()
        .getValidOffsets(localDateTime)

    if (validOffsets.isEmpty()) {

        throw new IllegalArgumentException(
            'Input date-time does not exist in the source time zone.'
        )
    }

    if (validOffsets.size() > 1) {

        throw new IllegalArgumentException(
            'Input date-time is ambiguous in the source time zone.'
        )
    }

    String convertedDateTime

    try {

        // Assign source time zone
        ZonedDateTime sourceDateTime =
            localDateTime.atZone(sourceZone)

        // Convert to target time zone
        ZonedDateTime targetDateTime =
            sourceDateTime.withZoneSameInstant(targetZone)

        // Format converted date-time
        convertedDateTime = targetDateTime.format(
            outputFormatter
        )

    } catch (DateTimeException ignored) {

        throw new IllegalArgumentException(
            'Unable to convert the input date-time.'
        )
    }

    // Store converted date-time
    message.setProperty(
        'ConvertedDateTime',
        convertedDateTime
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