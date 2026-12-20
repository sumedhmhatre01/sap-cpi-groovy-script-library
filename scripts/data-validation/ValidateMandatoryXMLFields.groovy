import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.XMLConstants
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler
import org.w3c.dom.Node
import java.io.StringReader

/**
 * Script ID: 036
 * Script Name: ValidateMandatoryXMLFields
 * Category: Data Validation
 *
 * Purpose:
 * Validates mandatory XML elements using
 * dynamically configured field names.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * RecordName (String)
 * MandatoryFields (JSON Array String)
 *
 * Generated Exchange Properties:
 * IsValidationSuccessful (Boolean)
 * ValidationErrors (List)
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

    // Retrieve record name
    String recordName = getRequiredProperty(
        message,
        'RecordName'
    )

    // Retrieve mandatory field configuration
    String mandatoryProperty = getRequiredProperty(
        message,
        'MandatoryFields'
    )

    def mandatoryFields

    // Parse mandatory field configuration
    try {

        mandatoryFields = new JsonSlurper()
            .parseText(mandatoryProperty)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid MandatoryFields JSON configuration.'
        )
    }

    // Validate configuration structure
    if (!(mandatoryFields instanceof List) ||
        mandatoryFields.isEmpty()) {

        throw new IllegalArgumentException(
            'MandatoryFields must contain a non-empty JSON array.'
        )
    }

    // Validate mandatory field names
    mandatoryFields.each { field ->

        if (!(field instanceof String) ||
            field.trim().isEmpty()) {

            throw new IllegalArgumentException(
                'Mandatory field names must be non-empty Strings.'
            )
        }
    }

    // Normalize and remove duplicate field names
    mandatoryFields = mandatoryFields.collect { field ->

        field.trim()

    }.unique()

    def document

    // Securely parse XML payload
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

    Node root = document.getDocumentElement()

    List<Node> records = []

    // Support a single record as the root element
    if (root.getLocalName() == recordName) {

        records.add(root)

    } else {

        // Retrieve direct child records
        def children = root.getChildNodes()

        for (int i = 0; i < children.getLength(); i++) {

            Node child = children.item(i)

            if (child.getNodeType() == Node.ELEMENT_NODE &&
                child.getLocalName() == recordName) {

                records.add(child)
            }
        }
    }

    List<String> validationErrors = []

    // Validate record availability
    if (records.isEmpty()) {

        validationErrors.add(
            'No matching XML records found.'
        )
    }

    // Validate mandatory fields in each record
    records.eachWithIndex { record, index ->

        int recordNumber = index + 1

        def children = record.getChildNodes()

        mandatoryFields.each { field ->

            boolean fieldFound = false
            boolean hasValue = false

            for (int i = 0; i < children.getLength(); i++) {

                Node child = children.item(i)

                if (child.getNodeType() == Node.ELEMENT_NODE &&
                    child.getLocalName() == field) {

                    fieldFound = true

                    String value = child.getTextContent()

                    if (value != null &&
                        !value.trim().isEmpty()) {

                        hasValue = true
                        break
                    }
                }
            }

            // Identify missing mandatory elements
            if (!fieldFound) {

                validationErrors.add(
                    "Record ${recordNumber}: Missing field '${field}'."
                        .toString()
                )

            } else if (!hasValue) {

                // Identify empty mandatory elements
                validationErrors.add(
                    "Record ${recordNumber}: Empty field '${field}'."
                        .toString()
                )
            }
        }
    }

    // Store validation results
    message.setProperty(
        'IsValidationSuccessful',
        validationErrors.isEmpty()
    )

    message.setProperty(
        'ValidationErrors',
        validationErrors
    )

    // Preserve original XML content
    message.setBody(body)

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