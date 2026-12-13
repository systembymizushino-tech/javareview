package javareview.p07;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class Csv {

    public static List<List<String>> parse(Reader in) throws IOException, CsvException {
        BufferedReader reader = in instanceof BufferedReader ? (BufferedReader) in : new BufferedReader(in);
        
        List<List<String>> records = new ArrayList<>();
        List<String> currentRecord = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();

        boolean inQuotes = false;
        boolean fieldStarted = false;
        int startLine = 1;
        int currentLine = 1;
        
        boolean expectDelimiterOrEnd = false; // flag when we just closed a quote

        // We will read character by character to maintain precise line numbering and state checks.
        // reader.read() returns -1 at EOF.
        
        int prevChar = -1;
        
        // To handle \r\n properly, let's track the last read character or peek ahead.
        // Actually, reading char by char:
        
        while (true) {
            int c = reader.read();
            
            // Handle \r\n vs \n
            if (prevChar == '\r' && c == '\n') {
                prevChar = -1;
                continue; // \n immediately following \r is part of the same line break
            }
            
            if (c == '\r' || c == '\n') {
                currentLine++;
            }
            
            boolean isEof = (c == -1);
            boolean isNewLine = (c == '\n' || c == '\r');
            boolean isComma = (c == ',');
            boolean isQuote = (c == '"');
            
            if (isEof) {
                if (inQuotes) {
                    throw new CsvException("Unterminated quoted field", startLine);
                }
                
                // End of input
                // If we have a field in progress, or records, or we started a record
                if (fieldStarted || !currentRecord.isEmpty() || currentField.length() > 0) {
                    currentRecord.add(currentField.toString());
                    records.add(currentRecord);
                }
                break;
            }
            
            if (expectDelimiterOrEnd) {
                // We just finished a quoted field. The next char MUST be ',' or newline or EOF.
                if (isComma) {
                    expectDelimiterOrEnd = false;
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStarted = false;
                    prevChar = c;
                    continue;
                } else if (isNewLine) {
                    expectDelimiterOrEnd = false;
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    records.add(currentRecord);
                    currentRecord = new ArrayList<>();
                    fieldStarted = false;
                    prevChar = c;
                    continue;
                } else {
                    throw new CsvException("Invalid character after closing quote", currentLine);
                }
            }
            
            if (inQuotes) {
                if (isQuote) {
                    // Check next char for escaped quote ""
                    reader.mark(1);
                    int next = reader.read();
                    if (next == '"') {
                        // Escaped quote
                        currentField.append('"');
                    } else {
                        // Reset and close quote
                        reader.reset();
                        inQuotes = false;
                        expectDelimiterOrEnd = true;
                    }
                } else {
                    // Inside quotes, everything (including commas and line breaks) is literal
                    currentField.append((char) c);
                }
            } else {
                // Not in quotes
                if (!fieldStarted) {
                    startLine = currentLine;
                    fieldStarted = true;
                }
                
                if (isQuote) {
                    // Quote can only appear at the start of a field
                    if (currentField.length() > 0) {
                        throw new CsvException("Quote inside unquoted field", currentLine);
                    }
                    inQuotes = true;
                } else if (isComma) {
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStarted = false;
                } else if (isNewLine) {
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    records.add(currentRecord);
                    currentRecord = new ArrayList<>();
                    fieldStarted = false;
                } else {
                    currentField.append((char) c);
                }
            }
            
            prevChar = c;
        }
        
        return records;
    }
}
