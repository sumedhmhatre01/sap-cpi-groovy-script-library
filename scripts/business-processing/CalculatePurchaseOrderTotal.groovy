import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Script ID: 050
 * Script Name: CalculatePurchaseOrderTotal
 * Category: Business Processing
 *
 * Purpose:
 * Calculates purchase order item totals,
 * discounts, taxes and final payable amount.
 *
 * Required Headers: None
 *
 * Required Exchange Properties: None
 *
 * Generated Exchange Properties:
 * PurchaseOrderItemCount (Integer)
 * PurchaseOrderSubtotal (BigDecimal)
 * TotalDiscountAmount (BigDecimal)
 * TotalTaxAmount (BigDecimal)
 * PurchaseOrderTotal (BigDecimal)
 * PurchaseOrderCurrency (String)
 *
 * Generated Message Headers:
 * Content-Type (String)
 *
 * Runtime Testing: Not runtime tested.
 */
def Message processData(Message message) {

    // Retrieve purchase order payload
    String body = message.getBody(String)

    if (body == null || body.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'Purchase order payload must not be empty.'
        )
    }

    def payload

    // Parse incoming JSON
    try {

        payload = new JsonSlurper().parseText(body)

    } catch (Exception ignored) {

        throw new IllegalArgumentException(
            'Invalid purchase order JSON payload.'
        )
    }

    // Validate root structure
    if (!(payload instanceof Map)) {

        throw new IllegalArgumentException(
            'Purchase order must be a JSON object.'
        )
    }

    // Validate purchase order ID
    if (!(payload.PurchaseOrderID instanceof String) ||
        payload.PurchaseOrderID.trim().isEmpty()) {

        throw new IllegalArgumentException(
            'PurchaseOrderID is required.'
        )
    }

    // Validate currency format
    if (!(payload.Currency instanceof String) ||
        !(payload.Currency ==~ /[A-Z]{3}/)) {

        throw new IllegalArgumentException(
            'Currency must be a three-letter uppercase code.'
        )
    }

    // Validate purchase order items
    if (!(payload.Items instanceof List) ||
        payload.Items.isEmpty()) {

        throw new IllegalArgumentException(
            'Purchase order must contain at least one item.'
        )
    }

    // Initialize purchase order totals
    BigDecimal subtotal = BigDecimal.ZERO

    BigDecimal totalDiscount = BigDecimal.ZERO

    BigDecimal totalTax = BigDecimal.ZERO

    BigDecimal grandTotal = BigDecimal.ZERO

    BigDecimal hundred = new BigDecimal('100')

    // Process purchase order items
    payload.Items.eachWithIndex { item, index ->

        int itemNumber = index + 1

        // Validate item structure
        if (!(item instanceof Map)) {

            throw new IllegalArgumentException(
                "Item ${itemNumber} must be a JSON object."
            )
        }

        // Validate material ID
        if (!(item.MaterialID instanceof String) ||
            item.MaterialID.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Item ${itemNumber}: MaterialID is required."
            )
        }

        // Retrieve quantity
        BigDecimal quantity = getDecimalValue(
            item.Quantity,
            'Quantity',
            itemNumber
        )

        // Retrieve unit price
        BigDecimal unitPrice = getDecimalValue(
            item.UnitPrice,
            'UnitPrice',
            itemNumber
        )

        // Retrieve optional discount percentage
        BigDecimal discountPercentage = getDecimalValue(
            item.containsKey('DiscountPercentage')
                ? item.DiscountPercentage
                : 0,
            'DiscountPercentage',
            itemNumber
        )

        // Retrieve optional tax percentage
        BigDecimal taxPercentage = getDecimalValue(
            item.containsKey('TaxPercentage')
                ? item.TaxPercentage
                : 0,
            'TaxPercentage',
            itemNumber
        )

        // Validate quantity
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Item ${itemNumber}: Quantity must be greater than zero."
            )
        }

        // Validate unit price
        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                "Item ${itemNumber}: UnitPrice must not be negative."
            )
        }

        // Validate discount percentage
        if (discountPercentage.compareTo(BigDecimal.ZERO) < 0 ||
            discountPercentage.compareTo(hundred) > 0) {

            throw new IllegalArgumentException(
                "Item ${itemNumber}: Discount must be between 0 and 100."
            )
        }

        // Validate tax percentage
        if (taxPercentage.compareTo(BigDecimal.ZERO) < 0 ||
            taxPercentage.compareTo(hundred) > 0) {

            throw new IllegalArgumentException(
                "Item ${itemNumber}: Tax must be between 0 and 100."
            )
        }

        // Calculate gross item amount
        BigDecimal grossAmount = quantity
            .multiply(unitPrice)
            .setScale(2, RoundingMode.HALF_UP)

        // Calculate discount amount
        BigDecimal discountAmount = grossAmount
            .multiply(discountPercentage)
            .divide(hundred, 2, RoundingMode.HALF_UP)

        // Calculate taxable amount
        BigDecimal taxableAmount = grossAmount
            .subtract(discountAmount)
            .setScale(2, RoundingMode.HALF_UP)

        // Calculate tax amount
        BigDecimal taxAmount = taxableAmount
            .multiply(taxPercentage)
            .divide(hundred, 2, RoundingMode.HALF_UP)

        // Calculate final item amount
        BigDecimal itemTotal = taxableAmount
            .add(taxAmount)
            .setScale(2, RoundingMode.HALF_UP)

        // Add calculated values to item
        item.GrossAmount = grossAmount

        item.DiscountAmount = discountAmount

        item.TaxableAmount = taxableAmount

        item.TaxAmount = taxAmount

        item.ItemTotal = itemTotal

        // Accumulate purchase order totals
        subtotal = subtotal.add(grossAmount)

        totalDiscount = totalDiscount.add(discountAmount)

        totalTax = totalTax.add(taxAmount)

        grandTotal = grandTotal.add(itemTotal)
    }

    // Construct purchase order summary
    payload.Summary = [

        ItemCount           : payload.Items.size(),

        Subtotal            : subtotal,

        TotalDiscountAmount : totalDiscount,

        TotalTaxableAmount  : subtotal.subtract(
            totalDiscount
        ),

        TotalTaxAmount      : totalTax,

        GrandTotal          : grandTotal,

        Currency            : payload.Currency
    ]

    // Convert calculated payload to JSON
    String outputJson = JsonOutput.toJson(payload)

    // Update message body
    message.setBody(outputJson)

    // Set JSON content type
    message.setHeader(
        'Content-Type',
        'application/json; charset=UTF-8'
    )

    // Store purchase order item count
    message.setProperty(
        'PurchaseOrderItemCount',
        payload.Items.size()
    )

    // Store purchase order subtotal
    message.setProperty(
        'PurchaseOrderSubtotal',
        subtotal
    )

    // Store total discount
    message.setProperty(
        'TotalDiscountAmount',
        totalDiscount
    )

    // Store total tax
    message.setProperty(
        'TotalTaxAmount',
        totalTax
    )

    // Store final purchase order amount
    message.setProperty(
        'PurchaseOrderTotal',
        grandTotal
    )

    // Store purchase order currency
    message.setProperty(
        'PurchaseOrderCurrency',
        payload.Currency
    )

    return message
}

/**
 * Validates and converts numeric values
 * into BigDecimal.
 */
def BigDecimal getDecimalValue(
    Object value,
    String fieldName,
    int itemNumber
) {

    if (!(value instanceof Number) &&
        !(value instanceof String)) {

        throw new IllegalArgumentException(
            "Item ${itemNumber}: Invalid ${fieldName}."
        )
    }

    try {

        return new BigDecimal(
            value.toString().trim()
        )

    } catch (NumberFormatException ignored) {

        throw new IllegalArgumentException(
            "Item ${itemNumber}: ${fieldName} must be numeric."
        )
    }
}