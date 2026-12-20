import com.sap.gateway.ip.core.customdev.util.Message
import com.sap.it.api.ITApiFactory
import com.sap.it.api.mapping.ValueMappingApi

/**
 * Script ID: 047
 * Script Name: ExecuteValueMapping
 * Category: Integration Utilities
 *
 * Purpose:
 * Retrieves mapped values from a deployed
 * SAP Cloud Integration Value Mapping artifact.
 *
 * Required Headers: None
 *
 * Required Exchange Properties:
 * SourceAgency (String)
 * SourceIdentifier (String)
 * SourceValue (String)
 * TargetAgency (String)
 * TargetIdentifier (String)
 *
 * Generated Exchange Properties:
 * MappedValue (String)
 * ValueMappingSuccessful (Boolean)
 *
 * Runtime Dependency:
 * Deployed Value Mapping artifact.
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve source agency
    String sourceAgency = getRequiredProperty(
        message,
        'SourceAgency'
    )

    // Retrieve source identifier
    String sourceIdentifier = getRequiredProperty(
        message,
        'SourceIdentifier'
    )

    // Retrieve source value
    String sourceValue = getRequiredProperty(
        message,
        'SourceValue'
    )

    // Retrieve target agency
    String targetAgency = getRequiredProperty(
        message,
        'TargetAgency'
    )

    // Retrieve target identifier
    String targetIdentifier = getRequiredProperty(
        message,
        'TargetIdentifier'
    )

    // Initialize mapping status
    message.setProperty(
        'ValueMappingSuccessful',
        false
    )

    message.setProperty(
        'MappedValue',
        ''
    )

    // Retrieve SAP Value Mapping API
    ValueMappingApi valueMappingApi =
        ITApiFactory.getService(
            ValueMappingApi.class,
            null
        )

    // Validate API availability
    if (valueMappingApi == null) {

        throw new IllegalStateException(
            'SAP Value Mapping API is unavailable.'
        )
    }

    // Execute value mapping lookup
    String mappedValue = valueMappingApi.getMappedValue(
        sourceAgency,
        sourceIdentifier,
        sourceValue,
        targetAgency,
        targetIdentifier
    )

    // Handle unavailable mapping
    if (mappedValue == null ||
        mappedValue.trim().isEmpty()) {

        return message
    }

    // Store mapped value
    message.setProperty(
        'MappedValue',
        mappedValue
    )

    // Update mapping status
    message.setProperty(
        'ValueMappingSuccessful',
        true
    )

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