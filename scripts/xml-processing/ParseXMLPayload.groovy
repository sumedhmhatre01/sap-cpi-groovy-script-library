import com.sap.gateway.ip.core.customdev.util.Message
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.XMLConstants
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler
import java.io.StringReader

/**
 * Script ID: 023
 * Script Name: ParseXMLPayload
 * Category: XML Processing
 *
 * Purpose:
 * Securely parses an incoming XML payload and
 * stores the parsed document in an exchange property.
 *
 * Required Headers: None
 * Required Exchange Properties: None
 *
 * Generated Exchange Property:
 * ParsedXMLPayload
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'XML message body must not be null or empty.'
        )
    }

    def parsedPayload

    try {

        DocumentBuilderFactory factory =
            DocumentBuilderFactory.newInstance()

        factory.setNamespaceAware(true)

        factory.setFeature(
            XMLConstants.FEATURE_SECURE_PROCESSING,
            true
        )

        factory.setFeature(
            'http://apache.org/xml/features/disallow-doctype-decl',
            true
        )

        factory.setFeature(
            'http://xml.org/sax/features/external-general-entities',
            false
        )

        factory.setFeature(
            'http://xml.org/sax/features/external-parameter-entities',
            false
        )

        factory.setAttribute(
            XMLConstants.ACCESS_EXTERNAL_DTD,
            ''
        )

        factory.setAttribute(
            XMLConstants.ACCESS_EXTERNAL_SCHEMA,
            ''
        )

        factory.setXIncludeAware(false)
        factory.setExpandEntityReferences(false)

        def builder = factory.newDocumentBuilder()

        builder.setErrorHandler(new DefaultHandler())

        InputSource inputSource = new InputSource(
            new StringReader(body)
        )

        parsedPayload = builder.parse(inputSource)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to securely parse the incoming XML payload.'
        )
    }

    message.setProperty(
        'ParsedXMLPayload',
        parsedPayload
    )

    message.setBody(body)

    return message
}