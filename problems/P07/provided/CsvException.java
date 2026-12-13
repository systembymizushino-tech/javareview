package javareview.p07;

public class CsvException extends Exception {
    private final int line;

    public CsvException(String message, int line) {
        super(message + " (line " + line + ")");
        this.line = line;
    }

    public int getLine() { return line; }
}
