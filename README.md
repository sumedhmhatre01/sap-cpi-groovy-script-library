# SAP CPI Groovy Script Library

![Development Status](https://img.shields.io/badge/Development-In%20Progress-orange)
![Groovy](https://img.shields.io/badge/Language-Groovy-4298B8)
![SAP](https://img.shields.io/badge/Platform-SAP%20Cloud%20Integration-0070F2)
![Target](https://img.shields.io/badge/Target-100%20Scripts-blue)

A comprehensive collection of reusable Groovy scripts for SAP Integration Suite – Cloud Integration, covering message processing, data transformation, validation, logging, exception handling, security and enterprise integration scenarios.

> **Repository updates are in progress.** This repository is under active development. New scripts, sample payloads, configuration examples and technical documentation will be added progressively until the planned collection of 100 scripts is complete.

## Objectives

- Provide reusable Groovy reference implementations for SAP Cloud Integration.
- Demonstrate common enterprise integration scenarios.
- Include sample inputs, expected outputs and configuration examples where applicable.
- Support learning, development and technical interview preparation.
- Encourage maintainable and security-conscious integration scripting.

## Development Progress

| Phase | Focus | Planned | Confirmed completed | Status |
|---|---|---:|---:|---|
| 1 | Message Fundamentals | 15 | 15 | Completed |
| 2 | JSON and XML Processing | 21 | 0 | In Progress |
| 3 | CSV, File and Date-Time Processing | 14 | 0 | Planned |
| 4 | Validation, Logging and Monitoring | 16 | 0 | Planned |
| 5 | Exception Handling and Security | 15 | 0 | Planned |
| 6 | Integration Utilities and Business Processing | 19 | 0 | Planned |
| **Total** | | **100** | **15** | **In Progress** |

Progress reflects confirmed file creation, not successful runtime testing. Script 016 (ParseJSONPayload) is the current implementation step.

## Script Categories

| Category | Planned scripts |
|---|---:|
| Message Body Operations | 7 |
| Headers and Exchange Properties | 8 |
| JSON Processing | 10 |
| XML Processing | 11 |
| CSV and File Processing | 7 |
| Date and Time Processing | 7 |
| Data Validation | 8 |
| Logging and Monitoring | 8 |
| Exception Handling | 7 |
| Security and Encoding | 8 |
| Integration Utilities | 9 |
| Business Processing | 10 |

## Repository Structure

```text
sap-cpi-groovy-script-library/
├── scripts/                  # Groovy source files by category
├── examples/
│   ├── input/                # Sample input payloads
│   ├── expected-output/      # Illustrative expected results
│   └── configuration/        # Sample header and property settings
├── docs/                     # Planned technical documentation
│   └── categories/
└── README.md
```

Empty directories may not appear on GitHub until files are added.

## Completed Script Catalog

| ID | Script | Purpose |
|---|---|---|
| 001 | [ReadMessageBody](scripts/message-body/ReadMessageBody.groovy) | Read message text into an exchange property |
| 002 | [ReplaceMessageBody](scripts/message-body/ReplaceMessageBody.groovy) | Replace message body with configured text |
| 003 | [TrimMessageBody](scripts/message-body/TrimMessageBody.groovy) | Trim message text |
| 004 | [CheckEmptyMessageBody](scripts/message-body/CheckEmptyMessageBody.groovy) | Identify empty message bodies |
| 005 | [ConvertBodyToUpperCase](scripts/message-body/ConvertBodyToUpperCase.groovy) | Convert message text to uppercase |
| 006 | [CalculatePayloadSize](scripts/message-body/CalculatePayloadSize.groovy) | Calculate payload size in bytes |
| 007 | [RemoveUTF8BOM](scripts/message-body/RemoveUTF8BOM.groovy) | Remove a UTF-8 byte order mark |
| 008 | [SetMessageHeaders](scripts/headers-properties/SetMessageHeaders.groovy) | Assign configured message headers |
| 009 | [SetExchangeProperties](scripts/headers-properties/SetExchangeProperties.groovy) | Assign configured exchange properties |
| 010 | [CopyHeaderToProperty](scripts/headers-properties/CopyHeaderToProperty.groovy) | Copy a header to an exchange property |
| 011 | [CopyPropertyToHeader](scripts/headers-properties/CopyPropertyToHeader.groovy) | Copy a property to a message header |
| 012 | [RemoveUnwantedHeaders](scripts/headers-properties/RemoveUnwantedHeaders.groovy) | Remove selected message headers |
| 013 | [SetDefaultHeaderValues](scripts/headers-properties/SetDefaultHeaderValues.groovy) | Assign fallback header values |
| 014 | [NormalizeHeaderValues](scripts/headers-properties/NormalizeHeaderValues.groovy) | Normalize selected header values |
| 015 | [GenerateCorrelationId](scripts/headers-properties/GenerateCorrelationId.groovy) | Generate a correlation ID when missing or blank |

## Technologies

- Groovy
- SAP Integration Suite – Cloud Integration (SAP CPI)
- SAP Cloud Integration Message API
- Standard Java and Groovy libraries
- JSON, XML and CSV
- Git and GitHub

## How to Use

1. Select the required Groovy script from the appropriate category.
2. Review its source code, prerequisites and sample files.
3. Add a Groovy Script step to an SAP Cloud Integration iFlow.
4. Upload and assign the selected script and configure its required headers or exchange properties.
5. Validate the behavior using representative payloads in the target runtime before production use.

Configuration JSON files are reference examples and are not automatically loaded by SAP Cloud Integration.

## Runtime Compatibility and Testing

Scripts are intended for SAP Cloud Integration. Compatibility with the target Groovy Script step version must be verified before use. No local build environment is required for browsing or editing the library.

The scripts are reference implementations. Expected outputs are illustrative, and SAP CPI runtime execution has not yet been performed. Production readiness, adapter behavior, performance and security must be validated independently.

## Security Considerations

Use trusted configuration, avoid committing credentials or confidential payloads, and review header handling, logging, input validation and resource consumption before production use.

## References

- [SAP Integration Suite Documentation](https://help.sap.com/docs/integration-suite)
- [SAP Cloud Integration Message API](https://help.sap.com/doc/a56f52e1a58e4e2bac7f7adbf45b2e26/Cloud/en-US/com/sap/gateway/ip/core/customdev/util/Message.html)
- [Apache Groovy Documentation](https://groovy-lang.org/documentation.html)

## Repository Status

**Development and repository updates are in progress.** The script catalog, examples and documentation will be expanded in subsequent updates.
