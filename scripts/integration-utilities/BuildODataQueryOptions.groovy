import com.sap.gateway.ip.core.customdev.util.Message
import java.net.URLEncoder

/**
 * Script ID: 048
 * Script Name: BuildODataQueryOptions
 * Category: Integration Utilities
 *
 * Purpose:
 * Dynamically constructs OData V2 query options
 * using configured exchange properties.
 *
 * Supported Query Options:
 * $select
 * $filter
 * $orderby
 * $top
 * $skip
 * $expand
 * $inlinecount
 * $format
 *
 * Required Headers: None
 *
 * Optional Exchange Properties:
 * ODataSelect
 * ODataFilter
 * ODataOrderBy
 * ODataTop
 * ODataSkip
 * ODataExpand
 * ODataInlineCount
 * ODataFormat
 *
 * Generated Exchange Properties:
 * ODataQueryOptions (String)
 * ODataEncodedQueryOptions (String)
 * ODataQueryOptionCount (Integer)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    Map<String, String> queryOptions =
        new LinkedHashMap<String, String>()

    // Retrieve select fields
    String select = getOptionalProperty(
        message,
        'ODataSelect'
    )

    if (select != null) {

        validateFieldList(select, 'ODataSelect')

        queryOptions.put('$select', select)
    }

    // Retrieve filter expression
    String filter = getOptionalProperty(
        message,
        'ODataFilter'
    )

    if (filter != null) {

        queryOptions.put('$filter', filter)
    }

    // Retrieve sorting configuration
    String orderBy = getOptionalProperty(
        message,
        'ODataOrderBy'
    )

    if (orderBy != null) {

        orderBy.split(',', -1).each { expression ->

            if (!(expression.trim() ==~
                /[A-Za-z_][A-Za-z0-9_]*(\/[A-Za-z_][A-Za-z0-9_]*)*( +(asc|desc))?/)) {

                throw new IllegalArgumentException(
                    'Invalid ODataOrderBy expression.'
                )
            }
        }

        queryOptions.put('$orderby', orderBy)
    }

    // Retrieve maximum record count
    String top = getOptionalProperty(
        message,
        'ODataTop'
    )

    if (top != null) {

        validateNonNegativeInteger(
            top,
            'ODataTop'
        )

        queryOptions.put('$top', top)
    }

    // Retrieve number of records to skip
    String skip = getOptionalProperty(
        message,
        'ODataSkip'
    )

    if (skip != null) {

        validateNonNegativeInteger(
            skip,
            'ODataSkip'
        )

        queryOptions.put('$skip', skip)
    }

    // Retrieve navigation properties
    String expand = getOptionalProperty(
        message,
        'ODataExpand'
    )

    if (expand != null) {

        validateFieldList(expand, 'ODataExpand')

        queryOptions.put('$expand', expand)
    }

    // Retrieve inline count configuration
    String inlineCount = getOptionalProperty(
        message,
        'ODataInlineCount'
    )

    if (inlineCount != null) {

        if (!(inlineCount in ['allpages', 'none'])) {

            throw new IllegalArgumentException(
                'ODataInlineCount must be allpages or none.'
            )
        }

        queryOptions.put('$inlinecount', inlineCount)
    }

    // Retrieve response format
    String format = getOptionalProperty(
        message,
        'ODataFormat'
    )

    if (format != null) {

        if (!(format in ['json', 'xml', 'atom'])) {

            throw new IllegalArgumentException(
                'ODataFormat must be json, xml or atom.'
            )
        }

        queryOptions.put('$format', format)
    }

    // Build readable query options
    String rawQuery = queryOptions.collect { key, value ->

        "${key}=${value}"

    }.join('&')

    // Build URL-encoded query options
    String encodedQuery = queryOptions.collect { key, value ->

        String encodedValue = URLEncoder
            .encode(value, 'UTF-8')
            .replace('+', '%20')

        "${key}=${encodedValue}"

    }.join('&')

    // Store readable query options
    message.setProperty(
        'ODataQueryOptions',
        rawQuery
    )

    // Store encoded query options
    message.setProperty(
        'ODataEncodedQueryOptions',
        encodedQuery
    )

    // Store query option count
    message.setProperty(
        'ODataQueryOptionCount',
        queryOptions.size()
    )

    return message
}

/**
 * Retrieves optional exchange properties.
 */
def String getOptionalProperty(
    Message message,
    String propertyName
) {

    Object value = message.getProperty(propertyName)

    if (value == null) {
        return null
    }

    if (!(value instanceof String)) {

        throw new IllegalArgumentException(
            "${propertyName} must be a String."
        )
    }

    if (value =~ /[\p{Cntrl}]/) {

        throw new IllegalArgumentException(
            "Invalid control characters in ${propertyName}."
        )
    }

    String normalizedValue = value.trim()

    return normalizedValue.isEmpty()
        ? null
        : normalizedValue
}

/**
 * Validates comma-separated OData field paths.
 */
def void validateFieldList(
    String value,
    String propertyName
) {

    value.split(',', -1).each { field ->

        if (!(field.trim() ==~
            /[A-Za-z_][A-Za-z0-9_]*(\/[A-Za-z_][A-Za-z0-9_]*)*/)) {

            throw new IllegalArgumentException(
                "Invalid field name in ${propertyName}."
            )
        }
    }
}

/**
 * Validates non-negative integer values.
 */
def void validateNonNegativeInteger(
    String value,
    String propertyName
) {

    if (!(value ==~ /[0-9]+/)) {

        throw new IllegalArgumentException(
            "${propertyName} must be a non-negative integer."
        )
    }

    try {

        Integer.parseInt(value)

    } catch (NumberFormatException ignored) {

        throw new IllegalArgumentException(
            "${propertyName} exceeds the supported integer range."
        )
    }
}