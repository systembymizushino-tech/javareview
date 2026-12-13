package javareview.p07;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class Csv {
    public static List<List<String>> parse(Reader in) throws IOException, CsvException {
        BufferedReader reader = new BufferedReader(in);
        List<List<String>> records = new ArrayList<>();
        List<String> currentRecord = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        
        boolean inQuotes = false;
        boolean fieldStarted = false;
        int startLine = 1;
        int currentLine = 1;
        boolean expectCommaOrNewline = false;
        
        int nextChar = reader.read();
        int prevChar = -1;
        
        while (nextChar != -1) {
            char c = (char) nextChar;
            
            if (prevChar == '\r' && c != '\n') {
                currentLine++;
            }
            if (c == '\n') {
                currentLine++;
            }
            
            if (!inQuotes && !fieldStarted && (c == '\r' || c == '\n')) {
                if (c == '\r') {
                    reader.mark(1);
                    int peek = reader.read();
                    if (peek != '\n' && peek != -1) {
                        reader.reset();
                    }
                }
                prevChar = c;
                nextChar = reader.read();
                continue;
            }
            
            if (!fieldStarted) {
                startLine = currentLine;
            }
            
            if (expectCommaOrNewline) {
                if (c == ',') {
                    expectCommaOrNewline = false;
                } else if (c == '\n' || c == '\r') {
                    if (c == '\r') {
                        reader.mark(1);
                        int peek = reader.read();
                        if (peek != '\n' && peek != -1) {
                            reader.reset();
                        }
                    }
                    expectCommaOrNewline = false;
                    records.add(currentRecord);
                    currentRecord = new ArrayList<>();
                } else {
                    throw new CsvException("Invalid character after closing quote", currentLine);
                }
            } else if (inQuotes) {
                fieldStarted = true;
                if (c == '"') {
                    reader.mark(1);
                    int peek = reader.read();
                    if (peek == '"') {
                        currentField.append('"');
                    } else {
                        if (peek != -1) {
                            reader.reset();
                        }
                        inQuotes = false;
                        expectCommaOrNewline = true;
                    }
                } else {
                    currentField.append(c);
                }
            } else {
                if (c == '"') {
                    if (fieldStarted) {
                        throw new CsvException("Quote inside unquoted field", currentLine);
                    }
                    inQuotes = true;
                    fieldStarted = true;
                } else if (c == ',') {
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStarted = false;
                } else if (c == '\n' || c == '\r') {
                    if (c == '\r') {
                        reader.mark(1);
                        int peek = reader.read();
                        if (peek != '\n' && peek != -1) {
                            reader.reset();
                        }
                    }
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    records.add(currentRecord);
                    currentRecord = new ArrayList<>();
                    fieldStarted = false;
                } else {
                    fieldStarted = true;
                    currentField.append(c);
                }
            }
            
            prevChar = c;
            nextChar = reader.read();
        }
        
        if (inQuotes) {
            throw new CsvException("Unterminated quoted field", startLine);
        }
        
        if (fieldStarted || !currentRecord.isEmpty()) {
            currentRecord.add(currentField.toString());
            records.add(currentRecord);
        }
        
        return records;
    }
}
