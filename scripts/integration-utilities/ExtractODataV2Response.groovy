import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

/**
 * Script ID: 049
 * Script Name: ExtractODataV2Response
 * Category: Integration Utilities
 *
 * Purpose:
 * Extracts business data from standard OData V2
 * JSON collection and single entity responses.
 *
 * Supported Response Structures:
 * d.results
 * d
 *
 * Required Headers: None
 *
 * Optional Exchange Properties:
 * RemoveODataMetadata (String or Boolean)
 * Default: true
 *
 * Generated Exchange Properties:
 * ODataResponseType (String)
 * ODataRecordCount (Integer)
 * ODataTotalCount (String)
 * ODataNextLink (String)
 * ODataHasNextPage (Boolean)
 *
 * Generated Message Headers:
 * Content-Type (String)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve OData V2 JSON response
    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'OData response must not be null or empty.'
        )
    }

    // Retrieve metadata removal configuration
    Object metadataProperty = message.getProperty(
        'RemoveODataMetadata'
    )

    boolean removeMetadata = true

    if (metadataProperty != null) {

        if (metadataProperty instanceof Boolean) {

            removeMetadata = metadataProperty

        } else if (metadataProperty instanceof String &&
                   metadataProperty.trim().equalsIgnoreCase('true')) {

            removeMetadata = true

        } else if (metadataProperty instanceof String &&
                   metadataProperty.trim().equalsIgnoreCase('false')) {

            removeMetadata = false

        } else {

            throw new IllegalArgumentException(
                'RemoveODataMetadata must be true or false.'
            )
        }
    }

    def payload

    // Parse incoming JSON response
    try {

        payload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid OData JSON response.'
        )
    }

    // Validate root JSON structure
    if (!(payload instanceof Map)) {

        throw new IllegalArgumentException(
            'OData response must contain a JSON object.'
        )
    }

    // Detect OData error response
    if (payload.containsKey('error')) {

        throw new IllegalArgumentException(
            'An OData error response was received.'
        )
    }

    // Validate OData V2 response wrapper
    if (!(payload.d instanceof Map)) {

        throw new IllegalArgumentException(
            'Missing or invalid OData V2 response wrapper.'
        )
    }

    def data = payload.d

    def extractedData

    String responseType

    int recordCount = 0

    String totalCount = ''

    String nextLink = ''

    // Process OData collection response
    if (data.containsKey('results')) {

        if (!(data.results instanceof List)) {

            throw new IllegalArgumentException(
                'OData results must contain an array.'
            )
        }

        // Validate collection records
        data.results.each { record ->

            if (!(record instanceof Map)) {

                throw new IllegalArgumentException(
                    'OData collection must contain JSON objects.'
                )
            }
        }

        extractedData = data.results

        responseType = 'COLLECTION'

        recordCount = data.results.size()

        // Extract total record count
        if (data.__count != null) {

            String countValue = data.__count
                .toString()
                .trim()

            if (!(countValue ==~ /[0-9]+/)) {

                throw new IllegalArgumentException(
                    'Invalid OData total count.'
                )
            }

            totalCount = countValue
        }

        // Extract pagination link
        if (data.__next != null) {

            if (!(data.__next instanceof String)) {

                throw new IllegalArgumentException(
                    'Invalid OData pagination link.'
                )
            }

            nextLink = data.__next.trim()
        }

    } else {

        // Process single entity response
        extractedData = data

        responseType = 'SINGLE_ENTITY'

        recordCount = 1
    }

    // Remove OData metadata when enabled
    if (removeMetadata) {

        removeMetadataFields(
            extractedData,
            0
        )
    }

    // Convert extracted data to JSON
    String outputJson = JsonOutput.toJson(
        extractedData
    )

    // Replace message body
    message.setBody(outputJson)

    // Set JSON content type
    message.setHeader(
        'Content-Type',
        'application/json; charset=UTF-8'
    )

    // Store response type
    message.setProperty(
        'ODataResponseType',
        responseType
    )

    // Store returned record count
    message.setProperty(
        'ODataRecordCount',
        recordCount
    )

    // Store total matching record count
    message.setProperty(
        'ODataTotalCount',
        totalCount
    )

    // Store pagination link
    message.setProperty(
        'ODataNextLink',
        nextLink
    )

    // Store pagination availability
    message.setProperty(
        'ODataHasNextPage',
        !nextLink.isEmpty()
    )

    return message
}

/**
 * Recursively removes OData metadata fields.
 */
def void removeMetadataFields(
    Object data,
    int depth
) {

    final int MAX_DEPTH = 100

    if (depth > MAX_DEPTH) {

        throw new IllegalArgumentException(
            'Maximum JSON nesting depth exceeded.'
        )
    }

    // Process JSON objects
    if (data instanceof Map) {

        data.remove('__metadata')

        data.values().each { value ->

            if (value instanceof Map ||
                value instanceof List) {

                removeMetadataFields(
                    value,
                    depth + 1
                )
            }
        }

    } else if (data instanceof List) {

        // Process JSON arrays
        data.each { item ->

            if (item instanceof Map ||
                item instanceof List) {

                removeMetadataFields(
                    item,
                    depth + 1
                )
            }
        }
    }
}