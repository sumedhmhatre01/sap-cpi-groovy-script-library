import com.sap.gateway.ip.core.customdev.util.Message
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.XMLConstants
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler
import java.io.StringReader

/**
 * Script ID: 025
 * Script Name: ExtractXMLNodeValues
 * Category: XML Processing
 *
 * Purpose:
 * Extracts values from matching XML elements and
 * stores them in an exchange property.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * NodeName (String)
 *
 * Generated Exchange Properties:
 * ExtractedNodeValues (List)
 * ExtractedNodeCount (Integer)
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

    Object nodeProperty = message.getProperty('NodeName')

    if (!(nodeProperty instanceof String) ||
        nodeProperty.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'NodeName must be a non-empty String.'
        )
    }

    String nodeName = nodeProperty.trim()

    if (nodeName == '*') {

        throw new IllegalArgumentException(
            'Wildcard node names are not supported.'
        )
    }

    def document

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

        document = builder.parse(
            new InputSource(new StringReader(body))
        )

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to securely parse the XML payload.'
        )
    }

    // Retrieve matching elements across namespaces
    def nodes = document.getElementsByTagNameNS(
        '*',
        nodeName
    )

    List<String> extractedValues = []

    // Extract values in document order
    for (int i = 0; i < nodes.getLength(); i++) {

        String value = nodes.item(i).getTextContent()

        extractedValues.add(value.trim())
    }

    // Store extracted values
    message.setProperty(
        'ExtractedNodeValues',
        extractedValues
    )

    // Store matching node count
    message.setProperty(
        'ExtractedNodeCount',
        extractedValues.size()
    )

    // Preserve original XML content
    message.setBody(body)

    return message
}