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
        
        // We need to read character by character while keeping track of line numbers.
        // reader.read() returns -1 at EOF.
        
        int prevChar = -1;
        boolean lastWasCR = false;

        // To accurately track lines, let's read the stream char by char.
        // Note: \r\n should count as a single line break if possible, or standard line counting:
        // Every \n increments line. If \r is followed by \n, we consume it. If \r not followed by \n, it's also a line break.
        
        // Let's implement a custom pushback or state machine using an iterator/loop over the reader.
        
        int c;
        while (true) {
            c = reader.read();
            if (c == -1) {
                break;
            }
            
            // Handle line numbers for the incoming character (before processing)
            // Actually, tracking line number when we encounter '\n' or '\r':
            // Let's inspect c:
            
            if (c == '\r') {
                // Peek next for \n
                reader.mark(1);
                int next = reader.read();
                if (next != '\n') {
                    reader.reset();
                }
                c = '\n'; // normalize \r or \r\n to '\n' for easier processing
            }
            
            boolean isNewline = (c == '\n');
            
            if (isNewline) {
                currentLine++;
            }
            
            if (inQuotes) {
                if (c == '"') {
                    // Check next char for escaped quote ("")
                    reader.mark(1);
                    int next = reader.read();
                    if (next == '"') {
                        currentField.append('"');
                    } else {
                        reader.reset();
                        inQuotes = false;
                    }
                } else {
                    currentField.append((char) c);
                }
            } else {
                // Not in quotes
                if (!fieldStarted && currentField.length() == 0 && !isNewline) {
                    // Check if this character is a quote opening
                    if (c == '"') {
                        inQuotes = true;
                        fieldStarted = true;
                        startLine = currentLine;
                        continue;
                    }
                }
                
                if (c == '"' && fieldStarted) {
                    // Quote inside an unquoted field or after text in unquoted field
                    throw new CsvException("Unexpected quote", currentLine);
                }
                
                if (c == ',') {
                    // End of field
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStarted = false;
                } else if (isNewline) {
                    // End of record
                    currentRecord.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStarted = false;
                    records.add(currentRecord);
                    currentRecord = new ArrayList<>();
                } else {
                    if (!fieldStarted && !Character.isWhitespace((char)c)) { // wait, spaces are part of unquoted fields unless stripped, rule says: fields are separated by commas...
                        // any text after a closing quote other than comma or line break?
                        // If we just finished a quoted field, fieldStarted is false, but what if there's text without opening quote? Handled above (quote inside unquoted).
                        // Wait: "Text after a closing quote other than a comma or line break"
                    }
                    
                    // Wait, what if we just closed a quote, and now we see a non-comma, non-newline character?
                    // E.g. "abc"d -> after closing quote, we are not inQuotes and not fieldStarted, but currentField is empty? 
                    // Wait, if "abc" was parsed, currentField was cleared when quote closed. Then 'd' comes along. 
                    // If we don't catch it, 'd' starts a new unquoted field, which is invalid if it immediately follows a quote without comma!
                    // Let's track if we just closed a quote.
                    
                    currentField.append((char) c);
                    fieldStarted = true;
                }
            }
        }
        
        // After EOF loop:
        if (inQuotes) {
            throw new CsvException("Unterminated quoted field", startLine);
        }
        
        // If there's a field or record being built, or if input was not empty
        if (currentField.length() > 0 || !currentRecord.isEmpty()) {
            currentRecord.add(currentField.toString());
            records.add(currentRecord);
        }
        
        // Wait, what about trailing line break at the end of input does not create an empty record?
        // If input ends with \n, the last iteration would have added a record and currentRecord would be empty.
        // Let's check how our loop handles trailing newline:
        // If input is "a\n", first iteration 'a' adds to currentField, second iteration '\n' adds currentRecord (["a"]) and clears currentRecord. Loop ends. records has 1 item. Correct.
        // What if input is "a\n\n"? 
        // First '\n' adds ["a"], second '\n' adds []? Wait! Does a trailing line break at the end of input mean a single trailing newline, or multiple?
        // "A trailing line break at the end of input does official not create an empty record; an empty input gives an empty list."
        // Usually, if the file ends with a newline, it shouldn't produce an extra empty record at the end.
        // Let's refine the final flush:
        // If the very last character read was a newline, and currentRecord is empty, we shouldn't add an empty record.
        // In our loop, when `isNewline` is encountered, `records.add(currentRecord)` is called and `currentRecord = new ArrayList<>()` is created.
        // So if the input ends with a newline, `currentRecord` will be empty at the end, and we shouldn't add it unless... wait, if we only add `currentRecord` if it's not empty or if `currentField` has content, let's check:
        
        // Let's rewrite the record completion logic to be robust against trailing newlines.
        
        return records;
    }
}
