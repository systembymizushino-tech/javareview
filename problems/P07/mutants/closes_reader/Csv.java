package javareview.p07;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/**
 * A small state machine over characters with its own one-character lookahead, so it works with any Reader
 * (mark/reset is not supported by every Reader). The Reader belongs to the caller and is not closed.
 */
public final class Csv {
    private Csv() {}

    private static final class Source {
        private final Reader in;
        private int pushed = -2;                       // -2 = nothing pushed back
        Source(Reader in) { this.in = in; }
        int read() throws IOException {
            if (pushed != -2) { int c = pushed; pushed = -2; return c; }
            return in.read();
        }
        void unread(int c) { pushed = c; }
    }

    public static List<List<String>> parse(Reader reader) throws IOException, CsvException {
        Source in = new Source(reader);
        List<List<String>> records = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false, afterQuote = false, recordStarted = false;
        int line = 1, quoteStartLine = 0;
        int c;
        while ((c = in.read()) != -1) {
            if (inQuotes) {
                if (c == '"') {
                    int next = in.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        inQuotes = false;
                        afterQuote = true;
                        if (next != -1) in.unread(next);
                    }
                } else {
                    if (c == '\n') line++;
                    field.append((char) c);
                }
                continue;
            }
            if (c == ',') {
                record.add(field.toString());
                field.setLength(0);
                afterQuote = false;
                recordStarted = true;
            } else if (c == '\n' || c == '\r') {
                if (c == '\r') {
                    int next = in.read();
                    if (next != '\n' && next != -1) throw new CsvException("carriage return without line feed", line);
                }
                record.add(field.toString());
                records.add(record);
                record = new ArrayList<>();
                field.setLength(0);
                afterQuote = false;
                recordStarted = false;
                line++;
            } else if (afterQuote) {
                throw new CsvException("text after closing quote", line);
            } else if (c == '"') {
                if (field.length() > 0) throw new CsvException("quote inside unquoted field", line);
                inQuotes = true;
                quoteStartLine = line;
                recordStarted = true;
            } else {
                field.append((char) c);
                recordStarted = true;
            }
        }
        if (inQuotes) throw new CsvException("unterminated quoted field", quoteStartLine);
        if (recordStarted) {
            record.add(field.toString());
            records.add(record);
        }
        reader.close();
        return records;
    }
}
