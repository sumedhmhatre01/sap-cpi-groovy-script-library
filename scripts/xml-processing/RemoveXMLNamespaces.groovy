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
 * Script ID: 024
 * Script Name: RemoveXMLNamespaces
 * Category: XML Processing
 *
 * Purpose:
 * Removes XML namespace declarations and prefixes
 * from elements and attributes.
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

        removeNamespaces(
            document,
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
            'Unable to securely remove XML namespaces.'
        )
    }

    message.setBody(outputXML)

    return message
}

/**
 * Recursively removes namespaces from XML elements
 * and attributes.
 */
def void removeNamespaces(def document, Node element) {

    String elementName = element.getLocalName() ?:
        element.getNodeName()

    Node renamedElement = document.renameNode(
        element,
        null,
        elementName
    )

    def attributes = renamedElement.getAttributes()

    List attributeList = []

    for (int i = 0; i < attributes.getLength(); i++) {

        attributeList.add(attributes.item(i))
    }

    Set<String> attributeNames = new HashSet<String>()

    attributeList.each { attribute ->

        if (attribute.getNamespaceURI() ==
            XMLConstants.XMLNS_ATTRIBUTE_NS_URI) {

            renamedElement.removeAttributeNode(attribute)

        } else {

            String attributeName = attribute.getLocalName() ?:
                attribute.getNodeName()

            if (!attributeNames.add(attributeName)) {

                throw new IllegalArgumentException(
                    'Duplicate attribute after namespace removal.'
                )
            }

            document.renameNode(
                attribute,
                null,
                attributeName
            )
        }
    }

    def children = renamedElement.getChildNodes()

    for (int i = 0; i < children.getLength(); i++) {

        Node child = children.item(i)

        if (child.getNodeType() == Node.ELEMENT_NODE) {

            removeNamespaces(document, child)
        }
    }
}