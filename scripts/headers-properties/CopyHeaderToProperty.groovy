
import com.sap.gateway.ip.core.customdev.util.Message

/**
 * Script ID: 010
 * Script Name: CopyHeaderToProperty
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Copies a specified message header value into
 * a configurable exchange property.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Exchange Properties:
 * SourceHeaderName (String)
 * TargetPropertyName (String)
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve configuration properties
    Object sourceHeader = message.getProperty('SourceHeaderName')
    Object targetProperty = message.getProperty('TargetPropertyName')

    // Validate the source header name
    if (!(sourceHeader instanceof String) ||
        !(sourceHeader ==~ /[A-Za-z][A-Za-z0-9_-]*/)) {

        throw new IllegalArgumentException(
            'SourceHeaderName must contain a valid header name.'
        )
    }

    // Validate the target property name
    if (!(targetProperty instanceof String) ||
        !(targetProperty ==~ /[A-Za-z][A-Za-z0-9_]*/)) {

        throw new IllegalArgumentException(
            'TargetPropertyName must contain a valid property name.'
        )
    }

    // Protect the configuration properties
    if (targetProperty in ['SourceHeaderName', 'TargetPropertyName']) {
        throw new IllegalArgumentException(
            'Configuration properties cannot be overwritten.'
        )
    }

    // Retrieve the source header value
    Object headerValue = message.getHeaders().get(sourceHeader)

    // Validate that the source header value exists
    if (headerValue == null) {
        throw new IllegalArgumentException(
            'The configured source header is missing or null.'
        )
    }

    // Copy the header value into the target property
    message.setProperty(targetProperty, headerValue)

    // Return the updated message
    return message
}
