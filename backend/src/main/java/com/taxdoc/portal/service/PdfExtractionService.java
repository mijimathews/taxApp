package com.taxdoc.portal.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PdfExtractionService {

    private static final Logger log = LoggerFactory.getLogger(PdfExtractionService.class);

    public record ExtractionResult(String documentType, Map<String, String> extractedFields, String status) {}

    public ExtractionResult extractFromPdf(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            String documentType = detectDocumentType(text);
            Map<String, String> fields = extractFields(text, documentType);

            String status = fields.isEmpty() ? "FAILED" : "EXTRACTED";
            return new ExtractionResult(documentType, fields, status);
        } catch (Exception e) {
            log.error("PDF extraction failed for file: {}", file.getOriginalFilename(), e);
            Map<String, String> errorFields = new HashMap<>();
            errorFields.put("error", "Failed to extract: " + e.getMessage());
            return new ExtractionResult("OTHER", errorFields, "FAILED");
        }
    }

    private String detectDocumentType(String text) {
        String upper = text.toUpperCase();

        if (upper.contains("FORM 1040") || upper.contains("U.S. INDIVIDUAL INCOME TAX RETURN")) {
            return "FORM_1040";
        }
        if (upper.contains("WAGE AND TAX STATEMENT") || upper.contains("FORM W-2")) {
            return "W2";
        }
        if (upper.contains("MISCELLANEOUS INCOME") || upper.contains("1099-MISC")) {
            return "1099_MISC";
        }
        if (upper.contains("NONEMPLOYEE COMPENSATION") || upper.contains("1099-NEC")) {
            return "1099_NEC";
        }
        if (upper.contains("INTEREST INCOME") || upper.contains("1099-INT")) {
            return "1099_INT";
        }
        if (upper.contains("DIVIDENDS AND DISTRIBUTIONS") || upper.contains("1099-DIV")) {
            return "1099_DIV";
        }

        return "OTHER";
    }

    private Map<String, String> extractFields(String text, String documentType) {
        return switch (documentType) {
            case "FORM_1040" -> extract1040Fields(text);
            case "W2" -> extractW2Fields(text);
            case "1099_MISC" -> extract1099MiscFields(text);
            case "1099_NEC" -> extract1099NecFields(text);
            case "1099_INT" -> extract1099IntFields(text);
            case "1099_DIV" -> extract1099DivFields(text);
            default -> extractGenericFields(text);
        };
    }

    private Map<String, String> extract1040Fields(String text) {
        Map<String, String> fields = new HashMap<>();

        extractField(text, "(?i)filing\\s*status[:\\s]*(\\w[\\w\\s]*)", "Filing Status", fields);
        extractField(text, "(?i)(?:line\\s*11|adjusted\\s*gross\\s*income)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "AGI (Line 11)", fields);
        extractField(text, "(?i)(?:line\\s*15|taxable\\s*income)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Taxable Income (Line 15)", fields);
        extractField(text, "(?i)(?:line\\s*24|total\\s*tax)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Total Tax (Line 24)", fields);
        extractField(text, "(?i)(?:line\\s*33|federal\\s*(?:income\\s*)?tax\\s*withheld)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Federal Tax Withheld (Line 33)", fields);
        extractField(text, "(?i)(?:line\\s*35a?|refund)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Refund (Line 35a)", fields);
        extractField(text, "(?i)(?:line\\s*37|amount\\s*(?:you\\s*)?owe)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Amount Owed (Line 37)", fields);

        return fields;
    }

    private Map<String, String> extractW2Fields(String text) {
        Map<String, String> fields = new HashMap<>();

        extractField(text, "(?i)employer['\u2019s]*\\s*name[:\\s]*([\\w\\s&.,]+)", "Employer Name", fields);
        extractField(text, "(?i)(?:employer['\u2019s]*\\s*)?(?:EIN|identification\\s*number)[:\\s]*(\\d{2}-\\d{7})", "Employer EIN", fields);
        extractField(text, "(?i)(?:box\\s*1|wages[,\\s]*tips)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Wages (Box 1)", fields);
        extractField(text, "(?i)(?:box\\s*2|federal\\s*(?:income\\s*)?tax\\s*withheld)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Federal Tax Withheld (Box 2)", fields);
        extractField(text, "(?i)(?:box\\s*3|social\\s*security\\s*wages)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Social Security Wages (Box 3)", fields);
        extractField(text, "(?i)(?:box\\s*5|medicare\\s*wages)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Medicare Wages (Box 5)", fields);
        extractField(text, "(?i)(?:box\\s*15|state)[:\\s]*([A-Z]{2})", "State (Box 15)", fields);
        extractField(text, "(?i)(?:box\\s*16|state\\s*wages)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "State Wages (Box 16)", fields);

        return fields;
    }

    private Map<String, String> extract1099MiscFields(String text) {
        Map<String, String> fields = new HashMap<>();
        extract1099CommonFields(text, fields);
        extractField(text, "(?i)(?:box\\s*3|other\\s*income)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Other Income (Box 3)", fields);
        extractField(text, "(?i)(?:box\\s*7|nonemployee\\s*compensation)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Nonemployee Compensation (Box 7)", fields);
        extractField(text, "(?i)rents[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Rents (Box 1)", fields);
        return fields;
    }

    private Map<String, String> extract1099NecFields(String text) {
        Map<String, String> fields = new HashMap<>();
        extract1099CommonFields(text, fields);
        extractField(text, "(?i)(?:box\\s*1|nonemployee\\s*compensation)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Nonemployee Compensation (Box 1)", fields);
        extractField(text, "(?i)(?:box\\s*4|federal\\s*(?:income\\s*)?tax\\s*withheld)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Federal Tax Withheld (Box 4)", fields);
        return fields;
    }

    private Map<String, String> extract1099IntFields(String text) {
        Map<String, String> fields = new HashMap<>();
        extract1099CommonFields(text, fields);
        extractField(text, "(?i)(?:box\\s*1|interest\\s*income)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Interest Income (Box 1)", fields);
        extractField(text, "(?i)(?:box\\s*3|interest\\s*on.*savings\\s*bonds)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Savings Bond Interest (Box 3)", fields);
        extractField(text, "(?i)(?:box\\s*4|federal\\s*(?:income\\s*)?tax\\s*withheld)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Federal Tax Withheld (Box 4)", fields);
        return fields;
    }

    private Map<String, String> extract1099DivFields(String text) {
        Map<String, String> fields = new HashMap<>();
        extract1099CommonFields(text, fields);
        extractField(text, "(?i)(?:box\\s*1a|total\\s*ordinary\\s*dividends)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Total Ordinary Dividends (Box 1a)", fields);
        extractField(text, "(?i)(?:box\\s*1b|qualified\\s*dividends)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Qualified Dividends (Box 1b)", fields);
        extractField(text, "(?i)(?:box\\s*2a|total\\s*capital\\s*gain)[:\\s]*\\$?([\\d,]+\\.?\\d*)", "Total Capital Gain (Box 2a)", fields);
        return fields;
    }

    private void extract1099CommonFields(String text, Map<String, String> fields) {
        extractField(text, "(?i)payer['\u2019s]*\\s*name[:\\s]*([\\w\\s&.,]+)", "Payer Name", fields);
        extractField(text, "(?i)payer['\u2019s]*\\s*(?:TIN|(?:federal\\s*)?identification)[:\\s]*(\\d{2}-\\d{7}|[X*]+\\d{4})", "Payer TIN", fields);
        extractField(text, "(?i)recipient['\u2019s]*\\s*(?:TIN|identification)[:\\s]*(\\d{2}-\\d{7}|[X*]+\\d{4})", "Recipient TIN (Last 4)", fields);
    }

    private Map<String, String> extractGenericFields(String text) {
        Map<String, String> fields = new HashMap<>();
        // Extract any dollar amounts found
        Pattern dollarPattern = Pattern.compile("\\$([\\d,]+\\.\\d{2})");
        Matcher matcher = dollarPattern.matcher(text);
        int count = 0;
        while (matcher.find() && count < 10) {
            fields.put("Amount " + (++count), "$" + matcher.group(1));
        }
        // Extract any TINs
        extractField(text, "(\\d{2}-\\d{7})", "TIN Found", fields);
        return fields;
    }

    private void extractField(String text, String regex, String fieldName, Map<String, String> fields) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            fields.put(fieldName, matcher.group(1).trim());
        }
    }
}
