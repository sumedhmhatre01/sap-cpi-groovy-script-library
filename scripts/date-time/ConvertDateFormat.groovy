import com.sap.gateway.ip.core.customdev.util.Message
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.time.DateTimeException
import java.util.Locale

/**
 * Script ID: 033
 * Script Name: ConvertDateFormat
 * Category: Date and Time Processing
 *
 * Purpose:
 * Converts a date from one format to another
 * using configurable input and output patterns.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * InputDate (String)
 * InputDateFormat (String)
 * OutputDateFormat (String)
 *
 * Generated Exchange Property:
 * ConvertedDate (String)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve input date
    String inputDate = getRequiredProperty(
        message,
        'InputDate'
    )

    // Retrieve input date format
    String inputDateFormat = getRequiredProperty(
        message,
        'InputDateFormat'
    )

    // Retrieve output date format
    String outputDateFormat = getRequiredProperty(
        message,
        'OutputDateFormat'
    )

    DateTimeFormatter inputFormatter
    DateTimeFormatter outputFormatter

    // Validate input date format
    try {

        inputFormatter = DateTimeFormatter
            .ofPattern(inputDateFormat, Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT)

    } catch (IllegalArgumentException ignored) {

        throw new IllegalArgumentException(
            'Invalid InputDateFormat exchange property.'
        )
    }

    // Validate output date format
    try {

        outputFormatter = DateTimeFormatter
            .ofPattern(outputDateFormat, Locale.ENGLISH)

    } catch (IllegalArgumentException ignored) {

        throw new IllegalArgumentException(
            'Invalid OutputDateFormat exchange property.'
        )
    }

    LocalDate parsedDate

    // Parse and validate input date
    try {

        parsedDate = LocalDate.parse(
            inputDate,
            inputFormatter
        )

    } catch (DateTimeParseException ignored) {

        throw new IllegalArgumentException(
            'InputDate is invalid or does not match InputDateFormat.'
        )
    }

    String convertedDate

    // Convert date into the required format
    try {

        convertedDate = parsedDate.format(
            outputFormatter
        )

    } catch (DateTimeException ignored) {

        throw new IllegalArgumentException(
            'Unable to convert date using OutputDateFormat.'
        )
    }

    // Store converted date
    message.setProperty(
        'ConvertedDate',
        convertedDate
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