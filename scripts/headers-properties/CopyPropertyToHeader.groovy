
import com.sap.gateway.ip.core.customdev.util.Message

/**
 * Script ID: 011
 * Script Name: CopyPropertyToHeader
 * Category: Headers and Exchange Properties
 *
 * Purpose:
 * Copies a specified exchange property value
 * into a configurable message header.
 *
 * Prerequisites:
 * SAP Cloud Integration runtime.
 *
 * Required Exchange Properties:
 * SourcePropertyName (String)
 * TargetHeaderName (String)
 *
 * Supported Source Value Types:
 * String, Number and Boolean.
 *
 * Runtime Testing:
 * Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve configuration properties
    Object sourceProperty = message.getProperty('SourcePropertyName')
    Object targetHeader = message.getProperty('TargetHeaderName')

    // Validate the source property name
    if (!(sourceProperty instanceof String) ||
        !(sourceProperty ==~ /[A-Za-z][A-Za-z0-9_]*/)) {

        throw new IllegalArgumentException(
            'SourcePropertyName must contain a valid property name.'
        )
    }

    // Validate the target header name
    if (!(targetHeader instanceof String) ||
        !(targetHeader ==~ /[A-Za-z][A-Za-z0-9_-]*/)) {

        throw new IllegalArgumentException(
            'TargetHeaderName must contain a valid header name.'
        )
    }

    // Retrieve the source property value
    Object propertyValue = message.getProperty(sourceProperty)

    // Validate that the source property exists
    if (propertyValue == null) {
        throw new IllegalArgumentException(
            'The configured source property is missing or null.'
        )
    }

    // Validate supported property value types
    if (!(propertyValue instanceof String ||
          propertyValue instanceof Number ||
          propertyValue instanceof Boolean)) {

        throw new IllegalArgumentException(
            'Source property must be a String, Number or Boolean.'
        )
    }

    // Convert the property value into a String
    String headerValue = propertyValue.toString()

    // Reject control characters in the header value
    if ((headerValue =~ /[\x00-\x1F\x7F]/).find()) {
        throw new IllegalArgumentException(
            'Header value must not contain control characters.'
        )
    }

    // Copy the property value into the target header
    message.setHeader(targetHeader, headerValue)

    // Return the updated message
    return message
}
