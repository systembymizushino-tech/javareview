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
        int fieldStartLine = 1;
        int currentLine = 1;
        
        // We need to keep track of characters including line breaks.
        // BufferedReader.read() reads one character at a time.
        int prevChar = -1;
        int c;
        
        // To accurately track lines when \r\n or standalone \r or \n occur:
        // We can read line by line or character by character. Character by character handles literal newlines inside quotes.
        
        while (true) {
            c = reader.read();
            if (c == -1) {
                break;
            }
            
            if (c == '\r') {
                int next = reader.read();
                if (next != '\n') {
                    // push back if possible, but Reader doesn't support pushback easily unless we use PushbackReader or handle it.
                    // Instead, let's use a PushbackReader or read into a custom loop, or just handle \r as newline.
                    // Actually, Reader doesn't have unread. But we can wrap `in` in a PushbackReader or just track characters.
                }
            }
            
            // To make newline handling robust with \r, \n, and \r\n:
            // Let's implement a small helper or use a PushbackReader.
            // Since we only need one-character pushback for \r\n, we can wrap the Reader or just consume carefully.
        }
        
        // Let's rewrite using a PushbackReader to handle \r\n cleanly.
        return parseWithPushback(new java.io.PushbackReader(in));
    }

    private static List<List<String>> parseWithPushback(java.io.PushbackReader reader) throws IOException, CsvException {
        List<List<String>> records = new ArrayList<>();
        List<String> currentRecord = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();

        boolean inQuotes = false;
        int fieldStartLine = 1;
        int currentLine = 1;
        
        boolean recordStarted = false; // whether we have at least one field or comma in the current record
        
        int c;
        while ((c = reader.read()) != -1) {
            char ch = (char) c;
            
            if (ch == '\r') {
                int next = reader.read();
                if (next != '\n' && next != -1) {
                    reader.unread(next);
                }
                ch = '\n'; // normalize line break to \n
            }
            
            if (ch == '\n') {
                if (inQuotes) {
                    currentField.append('\n');
                    currentLine++;
                } else {
                    // End of record
                    currentRecord.add(currentField.toString());
                    records.add(currentRecord);
                    currentRecord = new ArrayList<>();
                    currentField.setLength(0);
                    currentLine++;
                    recordStarted = false;
                }
            } else if (ch == ',') {
                if (inQuotes) {
                    currentField.append(',');
                } else {
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStartLine = currentLine;
                    recordStarted = true;
                }
            } else if (ch == '"') {
                if (inQuotes) {
                    int next = reader.read();
                    if (next == '"') {
                        currentField.append('"');
                    } else {
                        if (next != -1) {
                            reader.unread(next);
                        }
                        inQuotes = false;
                        // Text after closing quote other than comma or line break is an error
                        int peek = reader.read();
                        if (peek != -1) {
                            reader.unread(peek);
                            if (peek != ',' && peek != '\r' && peek != '\n') {
                                throw new CsvException("Invalid character after closing quote", currentLine);
                            }
                        }
                    }
                } else {
                    if (currentField.length() > 0) {
                        throw new CsvException("Quote inside unquoted field", currentLine);
                    }
                    inQuotes = true;
                    fieldStartLine = currentLine;
                }
                recordStarted = true;
            } else {
                if (!inQuotes && currentField.length() > 0 && currentField.toString().indexOf('"') >= 0) {
                    // Should not happen if well-formed, but unquoted field check:
                }
                currentField.append(ch);
                recordStarted = true;
            }
        }
        
        if (inQuotes) {
            throw new CsvException("Unterminated quoted field", fieldStartLine);
        }
        
        if (recordStarted || currentField.length() > 0 || !currentRecord.isEmpty()) {
            currentRecord.add(currentField.toString());
            records.add(currentRecord);
        }
        
        return records;
    }
}
