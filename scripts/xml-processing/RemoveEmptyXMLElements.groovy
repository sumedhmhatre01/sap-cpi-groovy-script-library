import com.sap.gateway.ip.core.customdev.util.Message
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import javax.xml.XMLConstants
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler
import org.w3c.dom.Node
import java.io.StringReader
import java.io.StringWriter

/**
 * Script ID: 028
 * Script Name: RemoveEmptyXMLElements
 * Category: XML Processing
 *
 * Purpose:
 * Recursively removes empty and whitespace-only
 * XML elements without attributes.
 *
 * Preserves:
 * Root element, attributes and non-empty elements.
 *
 * Required Headers: None
 * Required Exchange Properties: None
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

    String outputXML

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

        def document = builder.parse(
            new InputSource(new StringReader(body))
        )

        // Recursively remove empty elements
        removeEmptyElements(
            document.getDocumentElement()
        )

        TransformerFactory transformerFactory =
            TransformerFactory.newInstance()

        transformerFactory.setFeature(
            XMLConstants.FEATURE_SECURE_PROCESSING,
            true
        )

        transformerFactory.setAttribute(
            XMLConstants.ACCESS_EXTERNAL_DTD,
            ''
        )

        transformerFactory.setAttribute(
            XMLConstants.ACCESS_EXTERNAL_STYLESHEET,
            ''
        )

        def transformer = transformerFactory.newTransformer()

        transformer.setOutputProperty(
            OutputKeys.OMIT_XML_DECLARATION,
            'yes'
        )

        transformer.setOutputProperty(
            OutputKeys.INDENT,
            'no'
        )

        StringWriter writer = new StringWriter()

        transformer.transform(
            new DOMSource(document),
            new StreamResult(writer)
        )

        outputXML = writer.toString()

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Unable to securely remove empty XML elements.'
        )
    }

    message.setBody(outputXML)

    return message
}

/**
 * Recursively processes child elements.
 */
def void removeEmptyElements(Node parent) {

    def children = parent.getChildNodes()

    for (int i = children.getLength() - 1; i >= 0; i--) {

        Node child = children.item(i)

        if (child.getNodeType() != Node.ELEMENT_NODE) {

            continue
        }

        // Process nested elements first
        removeEmptyElements(child)

        // Remove empty elements
        if (isEmptyElement(child)) {

            parent.removeChild(child)
        }
    }
}

/**
 * Checks whether an XML element is empty.
 */
def boolean isEmptyElement(Node element) {

    // Preserve elements containing attributes
    if (element.hasAttributes()) {

        return false
    }

    def children = element.getChildNodes()

    for (int i = 0; i < children.getLength(); i++) {

        Node child = children.item(i)

        if (child.getNodeType() == Node.TEXT_NODE ||
            child.getNodeType() == Node.CDATA_SECTION_NODE) {

            if (!child.getNodeValue().trim().isEmpty()) {

                return false
            }

        } else {

            // Preserve child elements, comments
            // and processing instructions
            return false
        }
    }

    return true
}