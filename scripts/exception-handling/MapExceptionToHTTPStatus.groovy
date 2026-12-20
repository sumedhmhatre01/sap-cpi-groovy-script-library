import com.sap.gateway.ip.core.customdev.util.Message
import java.net.SocketTimeoutException
import java.net.ConnectException
import java.net.UnknownHostException
import java.net.NoRouteToHostException
import java.util.concurrent.TimeoutException
import java.util.IdentityHashMap
import javax.net.ssl.SSLException

/**
 * Script ID: 043
 * Script Name: MapExceptionToHTTPStatus
 * Category: Exception Handling
 *
 * Purpose:
 * Maps runtime exceptions to HTTP status codes,
 * standardized error codes and public error messages.
 *
 * Intended Usage:
 * Exception Subprocess in SAP Cloud Integration.
 *
 * Runtime Exchange Property:
 * CamelExceptionCaught
 *
 * Generated Exchange Properties:
 * HTTPStatusCode (Integer)
 * ErrorCode (String)
 * ErrorMessage (String)
 * ExceptionMapped (Boolean)
 *
 * Generated Message Header:
 * CamelHttpResponseCode (Integer)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    final int MAX_CAUSE_DEPTH = 20

    // Retrieve caught exception
    Object caughtException = message.getProperty(
        'CamelExceptionCaught'
    )

    // Default error mapping
    int httpStatusCode = 500

    String errorCode = 'INTERNAL_SERVER_ERROR'

    String errorMessage =
        'An unexpected error occurred.'

    boolean exceptionMapped = false

    // Process available exception
    if (caughtException instanceof Throwable) {

        Throwable currentException =
            (Throwable) caughtException

        // Prevent circular exception references
        Set<Throwable> visited = Collections.newSetFromMap(
            new IdentityHashMap<Throwable, Boolean>()
        )

        int depth = 0

        // Traverse exception cause chain
        while (currentException != null &&
               depth <= MAX_CAUSE_DEPTH &&
               visited.add(currentException)) {

            // Handle receiver timeout
            if (currentException instanceof
                    SocketTimeoutException ||
                currentException instanceof
                    TimeoutException) {

                httpStatusCode = 504

                errorCode = 'RECEIVER_TIMEOUT'

                errorMessage =
                    'The receiver system did not respond in time.'

                exceptionMapped = true

                break
            }

            // Handle connection failure
            if (currentException instanceof
                    ConnectException) {

                httpStatusCode = 502

                errorCode = 'RECEIVER_CONNECTION_FAILED'

                errorMessage =
                    'Unable to connect to the receiver system.'

                exceptionMapped = true

                break
            }

            // Handle unknown receiver host
            if (currentException instanceof
                    UnknownHostException) {

                httpStatusCode = 502

                errorCode = 'RECEIVER_HOST_UNRESOLVED'

                errorMessage =
                    'The receiver system could not be reached.'

                exceptionMapped = true

                break
            }

            // Handle network routing failure
            if (currentException instanceof
                    NoRouteToHostException) {

                httpStatusCode = 502

                errorCode = 'RECEIVER_UNREACHABLE'

                errorMessage =
                    'The receiver system is unreachable.'

                exceptionMapped = true

                break
            }

            // Handle SSL or TLS communication failure
            if (currentException instanceof
                    SSLException) {

                httpStatusCode = 502

                errorCode = 'SECURE_CONNECTION_FAILED'

                errorMessage =
                    'A secure connection to the receiver could not be established.'

                exceptionMapped = true

                break
            }

            // Retrieve underlying exception
            currentException = currentException.getCause()

            depth++
        }
    }

    // Store HTTP status code
    message.setProperty(
        'HTTPStatusCode',
        httpStatusCode
    )

    // Store standardized error code
    message.setProperty(
        'ErrorCode',
        errorCode
    )

    // Store public error message
    message.setProperty(
        'ErrorMessage',
        errorMessage
    )

    // Store exception mapping status
    message.setProperty(
        'ExceptionMapped',
        exceptionMapped
    )

    // Set HTTP response status header
    message.setHeader(
        'CamelHttpResponseCode',
        httpStatusCode
    )

    return message
}