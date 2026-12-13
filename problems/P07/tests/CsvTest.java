package javareview.p07;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvTest {
    static List<List<String>> parse(String s) throws Exception { return Csv.parse(new StringReader(s)); }

    /** A Reader that supports neither mark nor reset and records whether it was closed, like many real Readers. */
    static final class PlainReader extends FilterReader {
        boolean closed;
        PlainReader(String s) { super(new StringReader(s)); }
        @Override public boolean markSupported() { return false; }
        @Override public void mark(int limit) throws IOException { throw new IOException("mark not supported"); }
        @Override public void reset() throws IOException { throw new IOException("reset not supported"); }
        @Override public void close() throws IOException { closed = true; super.close(); }
    }

    @Test void simpleRecords() throws Exception {
        assertEquals(List.of(List.of("a", "b"), List.of("c", "d")), parse("a,b\nc,d\n"));
        assertEquals(List.of(List.of("a", "b"), List.of("c", "d")), parse("a,b\r\nc,d"));
    }

    @Test void quotedFields() throws Exception {
        assertEquals(List.of(List.of("x,y", "say \"hi\"", "two\nlines")), parse("\"x,y\",\"say \"\"hi\"\"\",\"two\nlines\"\n"));
    }

    @Test void emptyFieldsAndEmptyInput() throws Exception {
        assertEquals(List.of(List.of("", "", "")), parse(",,\n"));
        assertEquals(List.of(List.of("a", "")), parse("a,\n"));
        assertEquals(List.of(List.of("")), parse("\"\"\n"));
        assertEquals(List.of(), parse(""));
    }

    @Test void blankLineInTheMiddleIsAnEmptyRecord() throws Exception {
        assertEquals(List.of(List.of("a"), List.of(""), List.of("b")), parse("a\n\nb\n"));
    }

    @Test void unterminatedQuoteReportsTheLineWhereTheFieldStarted() {
        CsvException e = assertThrows(CsvException.class, () -> parse("a,b\nc,\"open\nstill open\nmore\n"));
        assertEquals(2, e.getLine());
    }

    @Test void malformedQuotes() {
        assertThrows(CsvException.class, () -> parse("\"closed\"x,y\n"));
        assertThrows(CsvException.class, () -> parse("ab\"c,d\n"));
    }

    @Test void lineNumbersCountLinesInsideQuotes() {
        CsvException e = assertThrows(CsvException.class, () -> parse("\"a\nb\",c\nd\"e\n"));
        assertEquals(3, e.getLine());
    }

    @Test void worksWithReadersWithoutMarkAndDoesNotCloseThem() throws Exception {
        PlainReader r = new PlainReader("\"a\"\"b\",c\r\nd,e\n");
        assertEquals(List.of(List.of("a\"b", "c"), List.of("d", "e")), Csv.parse(r));
        assertFalse(r.closed, "the caller owns the Reader");
    }
}
