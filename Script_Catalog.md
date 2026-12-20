# SAP CPI Groovy Script Catalog

[Repository overview](../README.md) · [Getting started](Getting_Started.md) · [Inputs](../examples/input/) · [Expected results](../examples/expected-output/) · [Configuration](../examples/configuration/)

Find a script by task, then open its source to check the message contract. Each three-digit ID matches the prefix of its example files. Paths assume this document is saved in `docs/`.

**Reading the tables:** Named settings are exchange properties unless marked as headers. Supply JSON configuration values as strings in a Content Modifier; the scripts do not load the example files. Results describe intended behavior, not verified SAP tenant executions.

## Choose a workflow

| Task | Script sequence | Check before continuing |
|---|---|---|
| Filter an OData V2 collection | 049 → 019 → 020 | Use JSON `d.results`, not a single entity. Deduplication applies to one page only. |
| Validate a CSV import | 029 → 035 → 037 | Route or save the first validation result before the next validator overwrites it. |
| Return a public HTTP error | 041 → 043 → 042 | Keep raw exception details out of the response. |
| Translate a plant code | 047 | Check `ValueMappingSuccessful` before using `MappedValue`. |

## Browse by category

- [Message Body](#message-body)
- [Headers and Properties](#headers-and-properties)
- [JSON Processing](#json-processing)
- [XML Processing](#xml-processing)
- [CSV and File Processing](#csv-and-file-processing)
- [Date and time](#date-and-time)
- [Data Validation](#data-validation)
- [Logging and Monitoring](#logging-and-monitoring)
- [Exception handling](#exception-handling)
- [Security & Encoding](#security--encoding)
- [Integration Utilities](#integration-utilities)
- [Business Processing](#business-processing)



## Message Body

| ID | Source | Input and settings | Result |
|---|---|---|---|
| 001 | [ReadMessageBody.groovy](../scripts/message-body/ReadMessageBody.groovy) | Text body | Copy text to `OriginalMessageBody`; null becomes an empty string. |
| 002 | [ReplaceMessageBody.groovy](../scripts/message-body/ReplaceMessageBody.groovy) | Any body; `ReplacementBody` | Replace the body with the configured string, including an empty string. |
| 003 | [TrimMessageBody.groovy](../scripts/message-body/TrimMessageBody.groovy) | Text body | Trim leading and trailing whitespace; leave null unchanged. |
| 004 | [CheckEmptyMessageBody.groovy](../scripts/message-body/CheckEmptyMessageBody.groovy) | Text body | Set `IsBodyEmpty` for null, empty or whitespace-only text. |
| 005 | [ConvertBodyToUpperCase.groovy](../scripts/message-body/ConvertBodyToUpperCase.groovy) | Text body | Convert to uppercase using `Locale.ROOT`. |
| 006 | [CalculatePayloadSize.groovy](../scripts/message-body/CalculatePayloadSize.groovy) | Message body | Set `PayloadSizeBytes`; fail if size is unavailable. |
| 007 | [RemoveUTF8BOM.groovy](../scripts/message-body/RemoveUTF8BOM.groovy) | Bytes | Remove a leading UTF-8 BOM; return bytes. |

## Headers and Properties

| ID | Source | Input and settings | Result |
|---|---|---|---|
| 008 | [SetMessageHeaders.groovy](../scripts/headers-properties/SetMessageHeaders.groovy) | `HeadersToSet` (JSON object string) | Set named headers using string values. |
| 009 | [SetExchangeProperties.groovy](../scripts/headers-properties/SetExchangeProperties.groovy) | `PropertiesToSet` (JSON object string) | Set scalar exchange properties. |
| 010 | [CopyHeaderToProperty.groovy](../scripts/headers-properties/CopyHeaderToProperty.groovy) | `SourceHeaderName`, `TargetPropertyName` | Copy a header into a property without changing its type. |
| 011 | [CopyPropertyToHeader.groovy](../scripts/headers-properties/CopyPropertyToHeader.groovy) | `SourcePropertyName`, `TargetHeaderName` | Copy a scalar property to a text header. |
| 012 | [RemoveUnwantedHeaders.groovy](../scripts/headers-properties/RemoveUnwantedHeaders.groovy) | `HeadersToRemove` (JSON array string) | Remove listed headers; verify removal in the target runtime. |
| 013 | [SetDefaultHeaderValues.groovy](../scripts/headers-properties/SetDefaultHeaderValues.groovy) | `DefaultHeaderValues` (JSON object string) | Fill missing, null or blank headers. |
| 014 | [NormalizeHeaderValues.groovy](../scripts/headers-properties/NormalizeHeaderValues.groovy) | `HeaderNormalizationRules` (JSON object string) | Apply ordered TRIM, UPPERCASE or LOWERCASE rules. |
| 015 | [GenerateCorrelationId.groovy](../scripts/headers-properties/GenerateCorrelationId.groovy) | Optional `CorrelationId` header | Keep a valid ID or generate a UUID in the header. |

## JSON Processing

| ID | Source | Input and settings | Result |
|---|---|---|---|
| 016 | [ParseJSONPayload.groovy](../scripts/json-processing/ParseJSONPayload.groovy) | JSON object or array | Store parsed data in `ParsedJSONPayload` and retain the original text. |
| 017 | [PrettyPrintJSON.groovy](../scripts/json-processing/PrettyPrintJSON.groovy) | JSON text | Return indented JSON. |
| 018 | [MinifyJSON.groovy](../scripts/json-processing/MinifyJSON.groovy) | JSON text | Return compact JSON. |
| 019 | [FilterJSONArray.groovy](../scripts/json-processing/FilterJSONArray.groovy) | Object array; `FilterField`, `FilterValue` | Keep exact, case-sensitive top-level matches. |
| 020 | [RemoveDuplicateJSONRecords.groovy](../scripts/json-processing/RemoveDuplicateJSONRecords.groovy) | Object array; `UniqueField` | Keep the first record per ID; reject missing or blank IDs. |
| 021 | [RemoveNullJSONFields.groovy](../scripts/json-processing/RemoveNullJSONFields.groovy) | JSON object or array | Remove null object fields recursively; preserve null array positions. |
| 022 | [MergeJSONPayloads.groovy](../scripts/json-processing/MergeJSONPayloads.groovy) | JSON body; `AdditionalJSONPayload` (JSON string) | Merge objects shallowly, with incoming keys winning, or concatenate arrays. Reject mixed root types. |

## XML Processing

| ID | Source | Input and settings | Result |
|---|---|---|---|
| 023 | [ParseXMLPayload.groovy](../scripts/xml-processing/ParseXMLPayload.groovy) | XML document | Store a DOM document in `ParsedXMLPayload`; retain original text. |
| 024 | [RemoveXMLNamespaces.groovy](../scripts/xml-processing/RemoveXMLNamespaces.groovy) | XML document | Strip namespace declarations and prefixes. Check for local-name collisions. |
| 025 | [ExtractXMLNodeValues.groovy](../scripts/xml-processing/ExtractXMLNodeValues.groovy) | XML; `NodeName` | Set `ExtractedNodeValues` and `ExtractedNodeCount` using local names. |
| 026 | [FilterXMLRecords.groovy](../scripts/xml-processing/FilterXMLRecords.groovy) | XML; `RecordName`, `FilterField`, `FilterValue` | Keep matching records based on direct child text. |
| 027 | [RemoveDuplicateXMLRecords.groovy](../scripts/xml-processing/RemoveDuplicateXMLRecords.groovy) | XML; `RecordName`, `UniqueField` | Keep the first record per ID. |
| 028 | [RemoveEmptyXMLElements.groovy](../scripts/xml-processing/RemoveEmptyXMLElements.groovy) | XML document | Remove empty or whitespace-only elements while preserving the root and attributed elements. |

## CSV and File Processing

| ID | Source | Input and settings | Result |
|---|---|---|---|
| 029 | [ConvertCSVToJSON.groovy](../scripts/csv-file-processing/ConvertCSVToJSON.groovy) | CSV with header; optional `CSVDelimiter` | Return a JSON array with string values. |
| 030 | [ConvertCSVToXML.groovy](../scripts/csv-file-processing/ConvertCSVToXML.groovy) | CSV with header; optional `CSVDelimiter`, `RootElement`, `RecordElement` | Return XML; default elements are `Records` and `Record`. |
| 031 | [GenerateDynamicFileName.groovy](../scripts/csv-file-processing/GenerateDynamicFileName.groovy) | `FilePrefix`, `FileExtension` | Set `CamelFileName` and `GeneratedFileName` using UTC and a UUID. No file is written. |


## Date and time

| ID | Script | Exchange properties |
|---|---|---|
| 032 | [GenerateCurrentTimestamp.groovy](../scripts/date-time/GenerateCurrentTimestamp.groovy) | Optional `TimestampFormat`, `TimeZone` (default UTC). Sets `CurrentTimestamp` and `CurrentEpochMillis`. |
| 033 | [ConvertDateFormat.groovy](../scripts/date-time/ConvertDateFormat.groovy) | Required `InputDate`, `InputDateFormat`, `OutputDateFormat`. Sets `ConvertedDate`. Use `uuuu` for strict year parsing. |
| 034 | [ConvertTimeZone.groovy](../scripts/date-time/ConvertTimeZone.groovy) | Required `InputDateTime`, `SourceTimeZone`, `TargetTimeZone`. Optional `InputDateTimeFormat`, `OutputDateTimeFormat`. Sets `ConvertedDateTime`. |

These scripts leave the message body unchanged. Script 034 expects a local date-time without an offset and rejects ambiguous or nonexistent local times during daylight saving transitions.

## Data Validation

| ID | Script | Required exchange properties and behavior |
|---|---|---|
| 035 | [ValidateMandatoryJSONFields.groovy](../scripts/data-validation/ValidateMandatoryJSONFields.groovy) | `MandatoryFields` (JSON array string). Checks top-level fields in a JSON object or array of objects. |
| 036 | [ValidateMandatoryXMLFields.groovy](../scripts/data-validation/ValidateMandatoryXMLFields.groovy) | `RecordName` and `MandatoryFields` (JSON array string). Checks direct child fields by local name. |
| 037 | [ValidateFieldLength.groovy](../scripts/data-validation/ValidateFieldLength.groovy) | `FieldLengthRules` (JSON object string with integer `min` and `max` per field). Checks non-null JSON strings, counting spaces and skipping missing fields. |

Each validator preserves the message text and sets `IsValidationSuccessful` and `ValidationErrors`. Route or save results before running another validator because it overwrites both properties.

## Logging and Monitoring

| ID | Script | Configuration and behavior |
|---|---|---|
| 038 | [LogMessagePayload.groovy](../scripts/logging-monitoring/LogMessagePayload.groovy) | Set `EnablePayloadLogging` to `true` to attach text to the Message Processing Log (MPL). Optional `AttachmentName` defaults to `MessagePayload`. Sets `PayloadLoggingStatus`. |
| 039 | [SetCustomMPLProperties.groovy](../scripts/logging-monitoring/SetCustomMPLProperties.groovy) | `CustomMPLProperties` (JSON object string) supplies searchable MPL custom headers. Sets `MPLPropertyStatus` and `MPLPropertyCount`. |
| 040 | [LogBusinessIdentifiers.groovy](../scripts/logging-monitoring/LogBusinessIdentifiers.groovy) | `BusinessIdentifierFields` (JSON array string) selects top-level fields from one JSON object. Check `BusinessIdentifierStatus` and `BusinessIdentifierCount` for partial or missing results. |

Payload logging is off by default. Script 038 skips payloads larger than 100 KiB or of unknown size. Scripts 039 and 040 allow up to 10 entries with values up to 100 characters each. These are script limits, not SAP quotas. Use only approved non-sensitive data: field-name checks do not redact values.

## Exception handling

| ID | Script | Usage |
|---|---|---|
| 041 | [ExtractExceptionDetails.groovy](../scripts/exception-handling/ExtractExceptionDetails.groovy) | Reads `CamelExceptionCaught` and records exception and root cause details in exchange properties. Keep raw messages internal. |
| 042 | [GenerateJSONErrorResponse.groovy](../scripts/exception-handling/GenerateJSONErrorResponse.groovy) | Builds a JSON response from `HTTPStatusCode`, `ErrorCode` and `ErrorMessage`. Reuses a valid `CorrelationId` or generates a UUID. |
| 043 | [MapExceptionToHTTPStatus.groovy](../scripts/exception-handling/MapExceptionToHTTPStatus.groovy) | Maps selected receiver timeouts to 504 and connection failures to 502. Defaults to 500. Sets `CamelHttpResponseCode` and the properties used by 042. |

In a synchronous exception subprocess, run **041 → 043 → 042**. Use only approved public error messages. Verify the response status and body with your sender adapter; these mappings are library conventions, not SAP defaults.

## Security & Encoding

| ID | Script | Behavior and configuration |
|---|---|---|
| 044 | [EncodeBase64Payload.groovy](../scripts/security-encoding/EncodeBase64Payload.groovy) | Encodes bytes or UTF-8 text as standard Base64. No configuration required. |
| 045 | [DecodeBase64Payload.groovy](../scripts/security-encoding/DecodeBase64Payload.groovy) | Decodes standard Base64 to bytes with `application/octet-stream`. Set the actual MIME type downstream if known. |
| 046 | [MaskSensitiveJSONFields.groovy](../scripts/security-encoding/MaskSensitiveJSONFields.groovy) | Requires `SensitiveFields` as a JSON array string. Recursively replaces matching fields without regard to case. Optional `MaskValue` defaults to `********`. |

Base64 is not encryption. Both conversion scripts process the full payload in memory. Script 046 replaces the message body and masks only configured keys. Review the [masking configuration](../examples/configuration/046-mask-sensitive-json-fields.json) before logging any output.

## Integration Utilities

| ID | Script | Configuration and behavior |
|---|---|---|
| 047 | [ExecuteValueMapping.groovy](../scripts/integration-utilities/ExecuteValueMapping.groovy) | Requires a deployed Value Mapping artifact and `SourceAgency`, `SourceIdentifier`, `SourceValue`, `TargetAgency`, `TargetIdentifier`. Check `ValueMappingSuccessful` before using `MappedValue`. |
| 048 | [BuildODataQueryOptions.groovy](../scripts/integration-utilities/BuildODataQueryOptions.groovy) | Optional string properties: `ODataSelect`, `ODataFilter`, `ODataOrderBy`, `ODataTop`, `ODataSkip`, `ODataExpand`, `ODataInlineCount`, `ODataFormat`. Use trusted filters. Choose `ODataQueryOptions` or `ODataEncodedQueryOptions` to avoid double encoding. |
| 049 | [ExtractODataV2Response.groovy](../scripts/integration-utilities/ExtractODataV2Response.groovy) | Extracts JSON entities from `d` or collections from `d.results`. `RemoveODataMetadata` defaults to true. `ODataRecordCount` counts returned records; `ODataTotalCount` reflects the optional inline count. The script exposes `ODataNextLink` without fetching another page. |

## Business Processing

| ID | Source | Purpose |
|---|---|---|
| 050 | [CalculatePurchaseOrderTotal.groovy](../scripts/business-processing/CalculatePurchaseOrderTotal.groovy) | Computes line amounts, discounts, tax and the order total. No configuration properties are required. |

[Sample input](../examples/input/business-processing/050-calculate-purchase-order-total.json) · [Expected output](../examples/expected-output/business-processing/050-calculate-purchase-order-total.json)

The sample order totals INR 121,540.00: subtotal 110,000.00 minus discounts of 7,000.00 plus tax of 18,540.00. The script applies tax after discounts and rounds each line to two decimal places using `HALF_UP`. It replaces existing calculated fields and `Summary`. These illustrative rules do not reproduce SAP MM pricing or currency-specific precision.

**Input contract:** Supply `PurchaseOrderID`, `Currency` and a nonempty `Items` array. Each item needs `MaterialID`, positive `Quantity` and nonnegative `UnitPrice`. Missing `DiscountPercentage` and `TaxPercentage` default to zero.

**Result:** The JSON body contains calculated item amounts and `Summary`. Exchange properties expose `PurchaseOrderItemCount`, `PurchaseOrderSubtotal`, `TotalDiscountAmount`, `TotalTaxAmount`, `PurchaseOrderTotal` and `PurchaseOrderCurrency`.

## Before deployment

Test with synthetic data, malformed input and representative payload sizes. Check receiver headers and content types. Verify XML parser restrictions, trusted OData filters and logging permissions in the target tenant. Do not use the masking script on the live outbound body unless the receiver should receive masked values.
