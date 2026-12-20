import com.sap.gateway.ip.core.customdev.util.Message
import java.time.Instant
import java.util.IdentityHashMap

/**
 * Script ID: 041
 * Script Name: ExtractExceptionDetails
 * Category: Exception Handling
 *
 * Purpose:
 * Extracts exception details from the
 * CamelExceptionCaught exchange property.
 *
 * Intended Usage:
 * Exception Subprocess in SAP Cloud Integration.
 *
 * Required Headers: None
 *
 * Runtime Exchange Property:
 * CamelExceptionCaught
 *
 * Generated Exchange Properties:
 * ExceptionAvailable (Boolean)
 * ExceptionType (String)
 * ExceptionMessage (String)
 * RootCauseType (String)
 * RootCauseMessage (String)
 * ExceptionTimestamp (String)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    final int MAX_CAUSE_DEPTH = 20

    // Retrieve caught exception
    Object caughtException = message.getProperty(
        'CamelExceptionCaught'
    )

    // Handle unavailable exception
    if (!(caughtException instanceof Throwable)) {

        message.setProperty(
            'ExceptionAvailable',
            false
        )

        message.setProperty(
            'ExceptionType',
            'UNKNOWN'
        )

        message.setProperty(
            'ExceptionMessage',
            'No exception available.'
        )

        message.setProperty(
            'RootCauseType',
            'UNKNOWN'
        )

        message.setProperty(
            'RootCauseMessage',
            'No root cause available.'
        )

        message.setProperty(
            'ExceptionTimestamp',
            Instant.now().toString()
        )

        return message
    }

    Throwable exception = (Throwable) caughtException

    // Extract exception type
    String exceptionType = exception.getClass().getName()

    // Extract exception message
    String exceptionMessage = normalizeMessage(
        exception.getMessage()
    )

    // Initialize root cause
    Throwable rootCause = exception

    // Prevent circular exception references
    Set<Throwable> visited = Collections.newSetFromMap(
        new IdentityHashMap<Throwable, Boolean>()
    )

    visited.add(rootCause)

    int depth = 0

    // Traverse exception cause chain
    while (depth < MAX_CAUSE_DEPTH) {

        Throwable cause = rootCause.getCause()

        if (cause == null || !visited.add(cause)) {
            break
        }

        rootCause = cause
        depth++
    }

    // Extract root cause details
    String rootCauseType = rootCause.getClass().getName()

    String rootCauseMessage = normalizeMessage(
        rootCause.getMessage()
    )

    // Store exception availability
    message.setProperty(
        'ExceptionAvailable',
        true
    )

    // Store exception type
    message.setProperty(
        'ExceptionType',
        exceptionType
    )

    // Store exception message
    message.setProperty(
        'ExceptionMessage',
        exceptionMessage
    )

    // Store root cause type
    message.setProperty(
        'RootCauseType',
        rootCauseType
    )

    // Store root cause message
    message.setProperty(
        'RootCauseMessage',
        rootCauseMessage
    )

    // Store extraction timestamp in UTC
    message.setProperty(
        'ExceptionTimestamp',
        Instant.now().toString()
    )

    return message
}

/**
 * Normalizes exception messages and
 * limits their maximum length.
 */
def String normalizeMessage(String value) {

    final int MAX_MESSAGE_LENGTH = 500

    if (value == null || value.trim().isEmpty()) {

        return 'Exception message not available.'
    }

    String normalizedValue = value
        .replaceAll(/[\p{Cntrl}]+/, ' ')
        .trim()

    if (normalizedValue.length() > MAX_MESSAGE_LENGTH) {

        normalizedValue = normalizedValue.substring(
            0,
            MAX_MESSAGE_LENGTH
        )
    }

    return normalizedValue
}