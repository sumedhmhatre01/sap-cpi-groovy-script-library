# Getting started with SAP CPI Groovy scripts

[Repository overview](../README.md) · [Script library](../scripts/) · [Sample inputs](../examples/input/) · [Expected outputs](../examples/expected-output/)

Start with a small JSON filter in a non-production SAP Integration Suite, Cloud Integration tenant. This walkthrough shows how a Content Modifier supplies configuration to a Groovy Script step and how to check the resulting message body.

## Before you begin

You need permission to edit and test an integration flow (iFlow). Use an isolated test flow with an authenticated HTTPS sender and a synchronous response. Do not connect this exercise to a production receiver. No local Groovy installation is required.

## 1. Choose the script

Open [019 · FilterJSONArray.groovy](../scripts/json-processing/FilterJSONArray.groovy). It accepts a JSON array of objects and keeps records whose top-level field matches the configured value. The comparison is case-sensitive.

```text
HTTPS sender → Start → Content Modifier → Groovy Script → End
```

The sender receives the filtered body as the response. The script does not call an external service.

## 2. Configure the Content Modifier

Under **Exchange Property**, create these two entries before the script step:

| Name | Source type | Value | Data type |
|---|---|---|---|
| `FilterField` | Constant | `Department` | `java.lang.String` |
| `FilterValue` | Constant | `IT` | `java.lang.String` |

Enter the values without quotation marks. The [configuration example](../examples/configuration/019-filter-json-array.json) documents the settings; the script does not read that file automatically.

## 3. Add the script

Add the `.groovy` file as an iFlow script resource. Select it in the Groovy Script step and use `processData` as the entry point. Save the flow, resolve any validation errors and deploy it to the test tenant. Confirm that the endpoint is active before sending a request.

## 4. Send a test request

Use an authorized client such as Postman. Send `POST` to the deployed HTTPS endpoint with `Content-Type: application/json` and this synthetic request body:

```json
[
  {"EmployeeID":"EMP001","Department":"IT"},
  {"EmployeeID":"EMP002","Department":"HR"},
  {"EmployeeID":"EMP003","Department":"IT"}
]
```

### Expected response

```json
[
  {"EmployeeID":"EMP001","Department":"IT"},
  {"EmployeeID":"EMP003","Department":"IT"}
]
```

Check that both IT records remain in their original order and the HR record is absent. Compare parsed JSON rather than whitespace or object key order.

## 5. Check edge cases

| Change one thing at a time | Expected result |
|---|---|
| Send an empty array `[]` | An empty array |
| Change `IT` to `it` in the filter | No matches in the sample |
| Omit `Department` from one record | That record is skipped |
| Send a single object instead of an array | The script rejects the input |

If a request fails, inspect the Message Processing Log. For authentication errors, check the sender endpoint and client permissions first. For an unexpected empty result, check property names, capitalization and the position of the Content Modifier. An exception subprocess may change the HTTP error returned to the client.

## Using other scripts

Match the three-digit script ID to its examples. Review the source header for required properties, output types and dependencies before adding another step.

- [035 · Validate mandatory JSON fields](../scripts/data-validation/ValidateMandatoryJSONFields.groovy): route on `IsValidationSuccessful` before another validator overwrites the result.
- [047 · Execute value mapping](../scripts/integration-utilities/ExecuteValueMapping.groovy): deploy the matching Value Mapping artifact first.
- [049 · Extract an OData V2 response](../scripts/integration-utilities/ExtractODataV2Response.groovy): use JSON, not Atom/XML. Pagination links are exposed but not followed.

## Before production use

This walkthrough describes expected behavior, not a completed tenant test. Verify runtime compatibility, receiver contracts, error handling and memory use with representative payloads. Keep credentials out of scripts and examples. Use synthetic data when tracing, and disable temporary tracing after diagnosis.
