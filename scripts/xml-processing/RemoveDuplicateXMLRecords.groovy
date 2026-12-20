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
import java.util.HashSet

/**
 * Script ID: 027
 * Script Name: RemoveDuplicateXMLRecords
 * Category: XML Processing
 *
 * Purpose:
 * Removes duplicate XML records based on a
 * dynamically configured unique field.
 *
 * Duplicate Handling:
 * Retains the first occurrence.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * RecordName (String)
 * UniqueField (String)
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

    String recordName = getRequiredProperty(
        message, 'RecordName'
    )

    String uniqueField = getRequiredProperty(
        message, 'UniqueField'
    )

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

        def root = document.getDocumentElement()

        def records = root.getChildNodes()

        Set<String> seenIdentifiers = new HashSet<String>()

        List<Node> duplicateRecords = []

        // Process records in document order
        for (int i = 0; i < records.getLength(); i++) {

            Node record = records.item(i)

            if (record.getNodeType() != Node.ELEMENT_NODE ||
                record.getLocalName() != recordName) {

                continue
            }

            String identifier = null

            def fields = record.getChildNodes()

            for (int j = 0; j < fields.getLength(); j++) {

                Node field = fields.item(j)

                if (field.getNodeType() == Node.ELEMENT_NODE &&
                    field.getLocalName() == uniqueField) {

                    if (identifier != null) {

                        throw new IllegalArgumentException(
                            'Multiple unique fields found in a record.'
                        )
                    }

                    identifier = field.getTextContent().trim()
                }
            }

            // Validate the unique identifier
            if (identifier == null || identifier.isEmpty()) {

                throw new IllegalArgumentException(
                    'Missing or empty unique identifier.'
                )
            }

            // Identify duplicate records
            if (!seenIdentifiers.add(identifier)) {

                duplicateRecords.add(record)
            }
        }

        // Remove duplicates after traversal
        duplicateRecords.each { record ->

            root.removeChild(record)
        }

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
            'Unable to securely process XML or validate unique identifiers.'
        )
    }

    message.setBody(outputXML)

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