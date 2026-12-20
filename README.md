# SAP CPI Groovy Script Library

![Groovy](https://img.shields.io/badge/language-Groovy-4169A1) ![Scripts](https://img.shields.io/badge/scripts-50-007C83) ![Categories](https://img.shields.io/badge/categories-12-485B78) 

**50 Groovy scripts for SAP Integration Suite – Cloud Integration (SAP CPI).** Choose a script by task, configure its exchange properties, and compare the result with a sample message before using it in an integration flow.

[Quick start](#quick-start) · [Worked example](#worked-example) · [Script catalog](#script-catalog) · 

## Find a script by task

| I need to… | Start here |
|---|---|
| Inspect a payload or pass values between steps | [Message body](#message-body) · [Headers and properties](#headers-and-properties) |
| Transform records or prepare a file | [JSON](#json-processing) · [XML](#xml-processing) · [CSV and files](#csv-and-file-processing) |
| Normalize timestamps or check required fields | [Date and time](#date-and-time) · [Validation](#data-validation) |
| Trace a message or return a controlled error | [Logging](#logging-and-monitoring) · [Exception handling](#exception-handling) |
| Mask sensitive fields or encode binary content | [Security and encoding](#security-and-encoding) |
| Look up a mapped value or process OData V2 JSON | [Integration utilities](#integration-utilities) |
| Calculate discounts, taxes and order totals | [Business processing](#business-processing) |

## Quick start

1. Choose a script from the catalog and review its required headers and exchange properties.
2. Add the `.groovy` file as a script resource in your integration flow and assign it to a Groovy Script step. Use `processData` as the entry point.
3. Set required exchange properties or headers before the script step, for example with a Content Modifier. Configuration JSON files are examples, not automatically loaded resources.
4. In a non-production tenant, submit the sample input and compare the resulting body, headers and properties with the expected output. Compare JSON structurally rather than by whitespace or key order.

## Worked example

**Keep only IT employees in a JSON array.** Add [019 · FilterJSONArray](scripts/json-processing/FilterJSONArray.groovy) after a Content Modifier. Set `FilterField` to `Department` and `FilterValue` to `IT` as constant string exchange properties.

```mermaid
flowchart LR
    A[JSON array] --> B[Content Modifier] --> C[FilterJSONArray] --> D[Matching records]
```

**Input**

```json
[
  {"EmployeeID": "EMP1001", "Department": "IT"},
  {"EmployeeID": "EMP1002", "Department": "HR"}
]
```

**Expected body**

```json
[{"EmployeeID": "EMP1001", "Department": "IT"}]
```

Matching is case-sensitive. Change `FilterValue` to `it` and expect `[]` for this input. A missing or null field does not match.

## Repository layout

- `scripts/<category>/` — Groovy source files
- `examples/input/<category>/` — sample messages
- `examples/expected-output/<category>/` — illustrative results
- `examples/configuration/` — configuration examples where required
- `docs/` — reserved for implementation and category guides

## Script catalog

### Message Body

| ID | Source | What it does |
|---|---|---|
| 001 | [ReadMessageBody.groovy](scripts/message-body/ReadMessageBody.groovy) | Store the original text in `OriginalMessageBody`. |
| 002 | [ReplaceMessageBody.groovy](scripts/message-body/ReplaceMessageBody.groovy) | Replace the body with `ReplacementBody`. |
| 003 | [TrimMessageBody.groovy](scripts/message-body/TrimMessageBody.groovy) | Trim surrounding whitespace. |
| 004 | [CheckEmptyMessageBody.groovy](scripts/message-body/CheckEmptyMessageBody.groovy) | Set `IsBodyEmpty` for null or blank text. |
| 005 | [ConvertBodyToUpperCase.groovy](scripts/message-body/ConvertBodyToUpperCase.groovy) | Convert text using locale-independent casing. |
| 006 | [CalculatePayloadSize.groovy](scripts/message-body/CalculatePayloadSize.groovy) | Store the reported size in `PayloadSizeBytes`. |
| 007 | [RemoveUTF8BOM.groovy](scripts/message-body/RemoveUTF8BOM.groovy) | Strip a leading UTF-8 byte order mark. |

### Headers and Properties

| ID | Source | What it does |
|---|---|---|
| 008 | [SetMessageHeaders.groovy](scripts/headers-properties/SetMessageHeaders.groovy) | Apply a JSON object supplied in `HeadersToSet`. |
| 009 | [SetExchangeProperties.groovy](scripts/headers-properties/SetExchangeProperties.groovy) | Set scalar properties from `PropertiesToSet`. |
| 010 | [CopyHeaderToProperty.groovy](scripts/headers-properties/CopyHeaderToProperty.groovy) | Copy `SourceHeaderName` to `TargetPropertyName`. |
| 011 | [CopyPropertyToHeader.groovy](scripts/headers-properties/CopyPropertyToHeader.groovy) | Copy `SourcePropertyName` to `TargetHeaderName` as text. |
| 012 | [RemoveUnwantedHeaders.groovy](scripts/headers-properties/RemoveUnwantedHeaders.groovy) | Remove names listed in `HeadersToRemove`; verify removal in your tenant. |
| 013 | [SetDefaultHeaderValues.groovy](scripts/headers-properties/SetDefaultHeaderValues.groovy) | Fill missing or blank headers from `DefaultHeaderValues`. |
| 014 | [NormalizeHeaderValues.groovy](scripts/headers-properties/NormalizeHeaderValues.groovy) | Apply `HeaderNormalizationRules` in sequence. |
| 015 | [GenerateCorrelationId.groovy](scripts/headers-properties/GenerateCorrelationId.groovy) | Preserve an existing `CorrelationId` or generate a UUID. |

### JSON Processing

| ID | Source | What it does |
|---|---|---|
| 016 | [ParseJSONPayload.groovy](scripts/json-processing/ParseJSONPayload.groovy) | Expose a parsed object or array as `ParsedJSONPayload`. |
| 017 | [PrettyPrintJSON.groovy](scripts/json-processing/PrettyPrintJSON.groovy) | Indent JSON for inspection. |
| 018 | [MinifyJSON.groovy](scripts/json-processing/MinifyJSON.groovy) | Serialize JSON without formatting whitespace. |
| 019 | [FilterJSONArray.groovy](scripts/json-processing/FilterJSONArray.groovy) | Match a top-level `FilterField` against `FilterValue`. |
| 020 | [RemoveDuplicateJSONRecords.groovy](scripts/json-processing/RemoveDuplicateJSONRecords.groovy) | Keep the first record for each `UniqueField` value. |
| 021 | [RemoveNullJSONFields.groovy](scripts/json-processing/RemoveNullJSONFields.groovy) | Remove null object fields without changing array positions. |
| 022 | [MergeJSONPayloads.groovy](scripts/json-processing/MergeJSONPayloads.groovy) | Merge objects or concatenate arrays using `AdditionalJSONPayload`. |

### XML Processing

| ID | Source | Required exchange properties |
|---|---|---|
| 023 | [ParseXMLPayload.groovy](scripts/xml-processing/ParseXMLPayload.groovy) | None |
| 024 | [RemoveXMLNamespaces.groovy](scripts/xml-processing/RemoveXMLNamespaces.groovy) | None |
| 025 | [ExtractXMLNodeValues.groovy](scripts/xml-processing/ExtractXMLNodeValues.groovy) | `NodeName` |
| 026 | [FilterXMLRecords.groovy](scripts/xml-processing/FilterXMLRecords.groovy) | `RecordName`, `FilterField`, `FilterValue` |
| 027 | [RemoveDuplicateXMLRecords.groovy](scripts/xml-processing/RemoveDuplicateXMLRecords.groovy) | `RecordName`, `UniqueField` |
| 028 | [RemoveEmptyXMLElements.groovy](scripts/xml-processing/RemoveEmptyXMLElements.groovy) | None |

### CSV and File Processing

| ID | Source | Exchange properties |
|---|---|---|
| 029 | [ConvertCSVToJSON.groovy](scripts/csv-file-processing/ConvertCSVToJSON.groovy) | Optional `CSVDelimiter` |
| 030 | [ConvertCSVToXML.groovy](scripts/csv-file-processing/ConvertCSVToXML.groovy) | Optional `CSVDelimiter`, `RootElement`, `RecordElement` |
| 031 | [GenerateDynamicFileName.groovy](scripts/csv-file-processing/GenerateDynamicFileName.groovy) | Required `FilePrefix`, `FileExtension` |


### Date and time

| ID | Script | Exchange properties |
|---|---|---|
| 032 | [GenerateCurrentTimestamp.groovy](scripts/date-time/GenerateCurrentTimestamp.groovy) | Optional `TimestampFormat`, `TimeZone` (default UTC). Sets `CurrentTimestamp` and `CurrentEpochMillis`. |
| 033 | [ConvertDateFormat.groovy](scripts/date-time/ConvertDateFormat.groovy) | Required `InputDate`, `InputDateFormat`, `OutputDateFormat`. Sets `ConvertedDate`. Use `uuuu` for strict year parsing. |
| 034 | [ConvertTimeZone.groovy](scripts/date-time/ConvertTimeZone.groovy) | Required `InputDateTime`, `SourceTimeZone`, `TargetTimeZone`. Optional `InputDateTimeFormat`, `OutputDateTimeFormat`. Sets `ConvertedDateTime`. |

These scripts leave the message body unchanged. Script 034 expects a local date-time without an offset and rejects ambiguous or nonexistent local times during daylight saving transitions.

### Data Validation

| ID | Script | Required exchange properties and behavior |
|---|---|---|
| 035 | [ValidateMandatoryJSONFields.groovy](scripts/data-validation/ValidateMandatoryJSONFields.groovy) | `MandatoryFields` (JSON array string). Checks top-level fields in a JSON object or array of objects. |
| 036 | [ValidateMandatoryXMLFields.groovy](scripts/data-validation/ValidateMandatoryXMLFields.groovy) | `RecordName` and `MandatoryFields` (JSON array string). Checks direct child fields by local name. |
| 037 | [ValidateFieldLength.groovy](scripts/data-validation/ValidateFieldLength.groovy) | `FieldLengthRules` (JSON object string with integer `min` and `max` per field). Checks non-null JSON strings, counting spaces and skipping missing fields. |

Each validator preserves the message text and sets `IsValidationSuccessful` and `ValidationErrors`. Route or save results before running another validator because it overwrites both properties.

### Logging and Monitoring

| ID | Script | Configuration and behavior |
|---|---|---|
| 038 | [LogMessagePayload.groovy](scripts/logging-monitoring/LogMessagePayload.groovy) | Set `EnablePayloadLogging` to `true` to attach text to the Message Processing Log (MPL). Optional `AttachmentName` defaults to `MessagePayload`. Sets `PayloadLoggingStatus`. |
| 039 | [SetCustomMPLProperties.groovy](scripts/logging-monitoring/SetCustomMPLProperties.groovy) | `CustomMPLProperties` (JSON object string) supplies searchable MPL custom headers. Sets `MPLPropertyStatus` and `MPLPropertyCount`. |
| 040 | [LogBusinessIdentifiers.groovy](scripts/logging-monitoring/LogBusinessIdentifiers.groovy) | `BusinessIdentifierFields` (JSON array string) selects top-level fields from one JSON object. Check `BusinessIdentifierStatus` and `BusinessIdentifierCount` for partial or missing results. |

Payload logging is off by default. Script 038 skips payloads larger than 100 KiB or of unknown size. Scripts 039 and 040 allow up to 10 entries with values up to 100 characters each. These are script limits, not SAP quotas. Use only approved non-sensitive data: field-name checks do not redact values.

### Exception handling

| ID | Script | Usage |
|---|---|---|
| 041 | [ExtractExceptionDetails.groovy](scripts/exception-handling/ExtractExceptionDetails.groovy) | Reads `CamelExceptionCaught` and records exception and root cause details in exchange properties. Keep raw messages internal. |
| 042 | [GenerateJSONErrorResponse.groovy](scripts/exception-handling/GenerateJSONErrorResponse.groovy) | Builds a JSON response from `HTTPStatusCode`, `ErrorCode` and `ErrorMessage`. Reuses a valid `CorrelationId` or generates a UUID. |
| 043 | [MapExceptionToHTTPStatus.groovy](scripts/exception-handling/MapExceptionToHTTPStatus.groovy) | Maps selected receiver timeouts to 504 and connection failures to 502. Defaults to 500. Sets `CamelHttpResponseCode` and the properties used by 042. |

In a synchronous exception subprocess, run **041 → 043 → 042**. Use only approved public error messages. Verify the response status and body with your sender adapter; these mappings are library conventions, not SAP defaults.

### Security and Encoding

| ID | Script | Behavior and configuration |
|---|---|---|
| 044 | [EncodeBase64Payload.groovy](scripts/security-encoding/EncodeBase64Payload.groovy) | Encodes bytes or UTF-8 text as standard Base64. No configuration required. |
| 045 | [DecodeBase64Payload.groovy](scripts/security-encoding/DecodeBase64Payload.groovy) | Decodes standard Base64 to bytes with `application/octet-stream`. Set the actual MIME type downstream if known. |
| 046 | [MaskSensitiveJSONFields.groovy](scripts/security-encoding/MaskSensitiveJSONFields.groovy) | Requires `SensitiveFields` as a JSON array string. Recursively replaces matching fields without regard to case. Optional `MaskValue` defaults to `********`. |

Base64 is not encryption. Both conversion scripts process the full payload in memory. Script 046 replaces the message body and masks only configured keys. Review the [masking configuration](examples/configuration/046-mask-sensitive-json-fields.json) before logging any output.

### Integration Utilities

| ID | Script | Configuration and behavior |
|---|---|---|
| 047 | [ExecuteValueMapping.groovy](scripts/integration-utilities/ExecuteValueMapping.groovy) | Requires a deployed Value Mapping artifact and `SourceAgency`, `SourceIdentifier`, `SourceValue`, `TargetAgency`, `TargetIdentifier`. Check `ValueMappingSuccessful` before using `MappedValue`. |
| 048 | [BuildODataQueryOptions.groovy](scripts/integration-utilities/BuildODataQueryOptions.groovy) | Optional string properties: `ODataSelect`, `ODataFilter`, `ODataOrderBy`, `ODataTop`, `ODataSkip`, `ODataExpand`, `ODataInlineCount`, `ODataFormat`. Use trusted filters. Choose `ODataQueryOptions` or `ODataEncodedQueryOptions` to avoid double encoding. |
| 049 | [ExtractODataV2Response.groovy](scripts/integration-utilities/ExtractODataV2Response.groovy) | Extracts JSON entities from `d` or collections from `d.results`. `RemoveODataMetadata` defaults to true. `ODataRecordCount` counts returned records; `ODataTotalCount` reflects the optional inline count. The script exposes `ODataNextLink` without fetching another page. |

### Business Processing

| ID | Source | Purpose |
|---|---|---|
| 050 | [CalculatePurchaseOrderTotal.groovy](scripts/business-processing/CalculatePurchaseOrderTotal.groovy) | Computes line amounts, discounts, tax and the order total. No configuration properties are required. |

[Sample input](examples/input/business-processing/050-calculate-purchase-order-total.json) · [Expected output](examples/expected-output/business-processing/050-calculate-purchase-order-total.json)

The sample order totals INR 121,540.00: subtotal 110,000.00 minus discounts of 7,000.00 plus tax of 18,540.00. The script applies tax after discounts and rounds each line to two decimal places using `HALF_UP`. It replaces existing calculated fields and `Summary`. These illustrative rules do not reproduce SAP MM pricing or currency-specific precision.

## Development milestones

| Phase | Scope | IDs | Prepared |
|---|---|---|---:|
| 1 | Message body and headers/properties | 001–015 | 15/15 |
| 2 | JSON and XML processing | 016–028 | 13/13 |
| 3 | CSV, files, dates and time zones | 029–034 | 6/6 |
| 4 | Validation, logging and monitoring | 035–040 | 6/6 |
| 5 | Exception handling, security and encoding | 041–046 | 6/6 |
| 6 | Integration utilities and business processing | 047–050 | 4/4 |


