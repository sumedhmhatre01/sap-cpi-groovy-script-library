import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonOutput

/**
 * Script ID: 029
 * Script Name: ConvertCSVToJSON
 * Category: CSV and File Processing
 *
 * Purpose:
 * Converts CSV payload into a JSON array using
 * the first CSV record as field names.
 *
 * Supports:
 * Configurable delimiter, quoted fields,
 * escaped quotes and multiline values.
 *
 * Required Headers: None
 *
 * Optional Exchange Properties:
 * CSVDelimiter (String)
 * Default: Comma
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

    Object delimiterProperty = message.getProperty(
        'CSVDelimiter'
    )

    if (delimiterProperty == null) {

        delimiterProperty = ','
    }

    if (!(delimiterProperty instanceof String) ||
        delimiterProperty.length() != 1 ||
        ['"', '\r', '\n'].contains(delimiterProperty)) {

        throw new IllegalArgumentException(
            'CSVDelimiter must be a valid single character.'
        )
    }

    String delimiter = delimiterProperty

    List rows = parseCSV(body, delimiter)

    if (rows.isEmpty()) {

        throw new IllegalArgumentException(
            'CSV payload must contain a header record.'
        )
    }

    // Extract and validate column names
    List<String> headers = rows[0].collect { value ->

        value.trim()
    }

    if (headers.any { it.isEmpty() }) {

        throw new IllegalArgumentException(
            'CSV header names must not be empty.'
        )
    }

    if (headers.toSet().size() != headers.size()) {

        throw new IllegalArgumentException(
            'Duplicate CSV header names are not allowed.'
        )
    }

    List jsonRecords = []

    // Convert CSV records into JSON objects
    for (int i = 1; i < rows.size(); i++) {

        List row = rows[i]

        if (row.size() != headers.size()) {

            throw new IllegalArgumentException(
                "Column count mismatch in CSV record ${i + 1}."
            )
        }

        Map record = new LinkedHashMap()

        for (int j = 0; j < headers.size(); j++) {

            record[headers[j]] = row[j]
        }

        jsonRecords.add(record)
    }

    String outputJSON = JsonOutput.toJson(jsonRecords)

    message.setBody(outputJSON)

    message.setHeader(
        'Content-Type',
        'application/json'
    )

    return message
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

            // Handle Windows CRLF line endings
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

    // Add the final record
    if (recordStarted) {

        row.add(field.toString())
        rows.add(row)
    }

    return rows
}