import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonOutput
import java.time.Instant
import java.util.UUID

/**
 * Script ID: 042
 * Script Name: GenerateJSONErrorResponse
 * Category: Exception Handling
 *
 * Purpose:
 * Generates a standardized JSON error response
 * for failed integration messages.
 *
 * Intended Usage:
 * Exception Subprocess in SAP Cloud Integration.
 *
 * Optional Exchange Properties:
 * ErrorCode (String)
 * ErrorMessage (String)
 * HTTPStatusCode (Integer or String)
 *
 * Optional Message Headers:
 * CorrelationId (String)
 *
 * Generated Message Headers:
 * Content-Type
 * CamelHttpResponseCode
 * CorrelationId
 *
 * Generated Exchange Properties:
 * ErrorTimestamp (String)
 * ErrorResponseGenerated (Boolean)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Default error configuration
    String errorCode = 'INTERNAL_SERVER_ERROR'
    String errorMessage = 'An unexpected error occurred.'

    int httpStatusCode = 500

    // Retrieve configured error code
    Object configuredErrorCode = message.getProperty(
        'ErrorCode'
    )

    if (configuredErrorCode != null) {

        if (!(configuredErrorCode instanceof String) ||
            !(configuredErrorCode.trim() ==~
                /[A-Za-z0-9_-]{1,50}/)) {

            throw new IllegalArgumentException(
                'Invalid ErrorCode exchange property.'
            )
        }

        errorCode = configuredErrorCode.trim()
    }

    // Retrieve configured public error message
    Object configuredErrorMessage = message.getProperty(
        'ErrorMessage'
    )

    if (configuredErrorMessage != null) {

        if (!(configuredErrorMessage instanceof String) ||
            configuredErrorMessage.trim().isEmpty() ||
            configuredErrorMessage.length() > 500) {

            throw new IllegalArgumentException(
                'Invalid ErrorMessage exchange property.'
            )
        }

        errorMessage = configuredErrorMessage.trim()
    }

    // Retrieve HTTP response status
    Object configuredStatus = message.getProperty(
        'HTTPStatusCode'
    )

    if (configuredStatus != null) {

        if (!(configuredStatus instanceof Integer) &&
            !(configuredStatus instanceof String)) {

            throw new IllegalArgumentException(
                'HTTPStatusCode must be an Integer or String.'
            )
        }

        String statusValue = configuredStatus
            .toString()
            .trim()

        if (!(statusValue ==~ /[45][0-9]{2}/)) {

            throw new IllegalArgumentException(
                'HTTPStatusCode must be between 400 and 599.'
            )
        }

        httpStatusCode = Integer.parseInt(statusValue)
    }

    // Retrieve existing correlation ID
    Object existingCorrelationId = message
        .getHeaders()
        .get('CorrelationId')

    String correlationId

    // Reuse a valid correlation ID
    if (existingCorrelationId instanceof String &&
        existingCorrelationId.trim() ==~
            /[A-Za-z0-9._-]{1,100}/) {

        correlationId = existingCorrelationId.trim()

    } else {

        // Generate a new correlation ID
        correlationId = UUID.randomUUID().toString()
    }

    // Generate UTC timestamp
    String errorTimestamp = Instant.now().toString()

    // Construct standardized error response
    Map errorResponse = [

        success       : false,

        error         : [
            code       : errorCode,
            message    : errorMessage,
            httpStatus : httpStatusCode
        ],

        correlationId : correlationId,
        timestamp     : errorTimestamp
    ]

    // Convert error response to JSON
    String jsonResponse = JsonOutput.toJson(
        errorResponse
    )

    // Replace message body with JSON error response
    message.setBody(jsonResponse)

    // Set response content type
    message.setHeader(
        'Content-Type',
        'application/json; charset=UTF-8'
    )

    // Set HTTP response status code
    message.setHeader(
        'CamelHttpResponseCode',
        httpStatusCode
    )

    // Set correlation ID
    message.setHeader(
        'CorrelationId',
        correlationId
    )

    // Store error timestamp
    message.setProperty(
        'ErrorTimestamp',
        errorTimestamp
    )

    // Store response generation status
    message.setProperty(
        'ErrorResponseGenerated',
        true
    )

    return message
}