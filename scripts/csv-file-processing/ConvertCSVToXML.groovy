import com.sap.gateway.ip.core.customdev.util.Message
import groovy.xml.MarkupBuilder
import java.io.StringWriter

/**
 * Script ID: 030
 * Script Name: ConvertCSVToXML
 * Category: CSV and File Processing
 *
 * Purpose:
 * Converts CSV payload into structured XML using
 * the first CSV record as element names.
 *
 * Supports:
 * Configurable delimiter, quoted fields,
 * escaped quotes and multiline values.
 *
 * Required Headers: None
 *
 * Optional Exchange Properties:
 * CSVDelimiter (String) - Default: Comma
 * RootElement (String) - Default: Records
 * RecordElement (String) - Default: Record
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'CSV message body must not be null or empty.'
        )
    }

    // Remove UTF-8 BOM character
    if (body.startsWith('\uFEFF')) {

        body = body.substring(1)
    }

    String delimiter = getOptionalProperty(
        message, 'CSVDelimiter', ','
    )

    String rootElement = getOptionalProperty(
        message, 'RootElement', 'Records'
    )

    String recordElement = getOptionalProperty(
        message, 'RecordElement', 'Record'
    )

    if (delimiter.length() != 1 ||
        ['"', '\r', '\n'].contains(delimiter)) {

        throw new IllegalArgumentException(
            'CSVDelimiter must be a valid single character.'
        )
    }

    validateElementName(rootElement)
    validateElementName(recordElement)

    List rows = parseCSV(body, delimiter)

    if (rows.isEmpty()) {

        throw new IllegalArgumentException(
            'CSV payload must contain a header record.'
        )
    }

    // Extract CSV column names
    List<String> headers = rows[0].collect { value ->

        value.trim()
    }

    // Validate XML element names
    headers.each { header ->

        validateElementName(header)
    }

    if (headers.toSet().size() != headers.size()) {

        throw new IllegalArgumentException(
            'Duplicate CSV header names are not allowed.'
        )
    }

    // Validate CSV records
    for (int i = 1; i < rows.size(); i++) {

        if (rows[i].size() != headers.size()) {

            throw new IllegalArgumentException(
                "Column count mismatch in CSV record ${i + 1}."
            )
        }

        rows[i].each { value ->

            validateXMLValue(value)
        }
    }

    // Generate XML payload
    StringWriter writer = new StringWriter()

    MarkupBuilder xml = new MarkupBuilder(writer)

    xml.invokeMethod(rootElement, {

        for (int i = 1; i < rows.size(); i++) {

            List row = rows[i]

            xml.invokeMethod(recordElement, {

                for (int j = 0; j < headers.size(); j++) {

                    xml.invokeMethod(
                        headers[j],
                        row[j]
                    )
                }
            })
        }
    })

    message.setBody(writer.toString())

    message.setHeader(
        'Content-Type',
        'application/xml'
    )

    return message
}

/**
 * Retrieves optional exchange properties.
 */
def String getOptionalProperty(
    Message message,
    String propertyName,
    String defaultValue
) {

    Object value = message.getProperty(propertyName)

    if (value == null) {

        return defaultValue
    }

    if (!(value instanceof String)) {

        throw new IllegalArgumentException(
            "${propertyName} must be a String."
        )
    }

    return value
}

/**
 * Validates XML element names using
 * a restricted ASCII naming convention.
 */
def void validateElementName(String name) {

    if (!(name ==~ /[A-Za-z_][A-Za-z0-9_.-]*/)) {

        throw new IllegalArgumentException(
            'Invalid XML element name.'
        )
    }
}

/**
 * Rejects characters unsupported by XML 1.0.
 */
def void validateXMLValue(String value) {

    for (int i = 0; i < value.length();) {

        int codePoint = value.codePointAt(i)

        boolean valid =
            codePoint == 0x09 ||
            codePoint == 0x0A ||
            codePoint == 0x0D ||
            (codePoint >= 0x20 && codePoint <= 0xD7FF) ||
            (codePoint >= 0xE000 && codePoint <= 0xFFFD) ||
            (codePoint >= 0x10000 && codePoint <= 0x10FFFF)

        if (!valid) {

            throw new IllegalArgumentException(
                'CSV value contains invalid XML characters.'
            )
        }

        i += Character.charCount(codePoint)
    }
}

/**
 * Parses CSV records including quoted fields,
 * escaped double quotes and embedded line breaks.
 */
def List parseCSV(String content, String delimiter) {

    List rows = []
    List row = []

    StringBuilder field = new StringBuilder()

    boolean inQuotes = false
    boolean quoteClosed = false
    boolean recordStarted = false

    for (int i = 0; i < content.length(); i++) {

        String current = content.substring(i, i + 1)

        String next = i + 1 < content.length() ?
            content.substring(i + 1, i + 2) : ''

        if (inQuotes) {

            if (current == '"') {

                if (next == '"') {

                    field.append('"')
                    i++

                } else {

                    inQuotes = false
                    quoteClosed = true
                }

            } else {

                field.append(current)
            }

            continue
        }

        if (quoteClosed &&
            current != delimiter &&
            current != '\r' &&
            current != '\n') {

            throw new IllegalArgumentException(
                'Invalid character after closing CSV quote.'
            )
        }

        if (current == '"') {

            if (field.length() != 0) {

                throw new IllegalArgumentException(
                    'Unexpected quote in CSV field.'
                )
            }

            inQuotes = true
            recordStarted = true

        } else if (current == delimiter) {

            row.add(field.toString())

            field = new StringBuilder()

            quoteClosed = false
            recordStarted = true

        } else if (current == '\r' || current == '\n') {

            if (recordStarted) {

                row.add(field.toString())
                rows.add(row)
            }

            row = []
            field = new StringBuilder()

            quoteClosed = false
            recordStarted = false

            if (current == '\r' && next == '\n') {

                i++
            }

        } else {

            field.append(current)
            recordStarted = true
        }
    }

    if (inQuotes) {

        throw new IllegalArgumentException(
            'Unclosed quoted field in CSV payload.'
        )
    }

    if (recordStarted) {

        row.add(field.toString())
        rows.add(row)
    }

    return rows
}