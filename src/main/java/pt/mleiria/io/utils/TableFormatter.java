package pt.mleiria.io.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class TableFormatter {
    private static final String HORIZONTAL_SEP = "-";
    private static final String VERTICAL_SEP = "|";
    private static final String CROSS_SEP = "+";
    private static final int PADDING = 2;

    private final List<String> headers;
    private final List<List<String>> data;
    private final int[] columnWidths;
    private final ColumnFormat[] columnFormats;
    private final Alignment[] columnAlignments;

    public enum Alignment {
        LEFT, CENTER, RIGHT
    }

    // Column format configuration class
    public static class ColumnFormat {
        private final Function<String, String> formatter;

        // Predefined formats
        public static final ColumnFormat TEXT = new ColumnFormat(value -> value);
        public static final ColumnFormat DECIMAL = new ColumnFormat(value -> {
            try {
                return String.format("%.2f", Double.parseDouble(value));
            } catch (NumberFormatException e) {
                return value;
            }
        });
        public static final ColumnFormat INTEGER = new ColumnFormat(value -> {
            try {
                return String.format("%.0f", Double.parseDouble(value));
            } catch (NumberFormatException e) {
                return value;
            }
        });
        public static final ColumnFormat SCIENTIFIC = new ColumnFormat(value -> {
            try {
                return String.format("%.2e", Double.parseDouble(value));
            } catch (NumberFormatException e) {
                return value;
            }
        });
        public static final ColumnFormat PERCENTAGE = new ColumnFormat(value -> {
            try {
                double number = Double.parseDouble(value);
                return String.format("%.1f%%", number * 100);
            } catch (NumberFormatException e) {
                return value;
            }
        });

        public ColumnFormat(Function<String, String> formatter) {
            this.formatter = formatter;
        }

        public String format(String value) {
            return formatter.apply(value);
        }
    }

    // Builder class for fluent configuration
    public static class Builder {
        private final List<String> headers;
        private final List<List<String>> data;
        private ColumnFormat[] columnFormats;
        private Alignment[] columnAlignments;

        public Builder(List<String> headers, List<List<String>> data) {
            this.headers = headers;
            this.data = data;
            this.columnFormats = new ColumnFormat[headers.size()];
            this.columnAlignments = new Alignment[headers.size()];
            Arrays.fill(columnFormats, ColumnFormat.TEXT);
            Arrays.fill(columnAlignments, Alignment.LEFT);
        }

        public Builder setColumnFormat(int columnIndex, ColumnFormat format) {
            columnFormats[columnIndex] = format;
            return this;
        }

        public Builder setColumnFormats(ColumnFormat... formats) {
            if (formats.length != headers.size()) {
                throw new IllegalArgumentException("Number of formats must match number of columns");
            }
            this.columnFormats = formats;
            return this;
        }

        public Builder setColumnAlignment(int columnIndex, Alignment alignment) {
            columnAlignments[columnIndex] = alignment;
            return this;
        }

        public Builder setColumnAlignments(Alignment... alignments) {
            if (alignments.length != headers.size()) {
                throw new IllegalArgumentException("Number of alignments must match number of columns");
            }
            this.columnAlignments = alignments;
            return this;
        }

        public TableFormatter build() {
            return new TableFormatter(headers, data, columnFormats, columnAlignments);
        }
    }

    private TableFormatter(List<String> headers, List<List<String>> data,
                           ColumnFormat[] columnFormats, Alignment[] columnAlignments) {
        this.headers = headers;
        this.data = data;
        this.columnFormats = columnFormats;
        this.columnAlignments = columnAlignments;
        this.columnWidths = calculateColumnWidths();
    }

    public static Builder builder(List<String> headers, List<List<String>> data) {
        return new Builder(headers, data);
    }

    private int[] calculateColumnWidths() {
        int[] widths = new int[headers.size()];

        // Initialize with header lengths
        for (int i = 0; i < headers.size(); i++) {
            widths[i] = headers.get(i).length();
        }

        // Check data lengths
        for (List<String> row : data) {
            for (int i = 0; i < row.size(); i++) {
                String value = columnFormats[i].format(row.get(i));
                widths[i] = Math.max(widths[i], value.length());
            }
        }

        // Add padding
        for (int i = 0; i < widths.length; i++) {
            widths[i] += PADDING * 2;
        }

        return widths;
    }

    private String createSeparatorLine() {
        StringBuilder sb = new StringBuilder();
        sb.append(CROSS_SEP);

        for (int width : columnWidths) {
            sb.append(HORIZONTAL_SEP.repeat(width));
            sb.append(CROSS_SEP);
        }

        return sb.toString();
    }

    private String alignText(String text, int width, Alignment alignment) {
        int padding = width - text.length();

        return switch (alignment) {
            case LEFT -> text + " ".repeat(padding);
            case RIGHT -> " ".repeat(padding) + text;
            case CENTER -> {
                int leftPad = padding / 2;
                int rightPad = padding - leftPad;
                yield " ".repeat(leftPad) + text + " ".repeat(rightPad);
            }
        };
    }

    private void printRow(List<String> values, Alignment[] alignments) {
        StringBuilder sb = new StringBuilder();
        sb.append(VERTICAL_SEP);

        for (int i = 0; i < values.size(); i++) {
            String value = values.get(i);
            int width = columnWidths[i];
            Alignment alignment = alignments[i];

            sb.append(alignText(value, width, alignment));
            sb.append(VERTICAL_SEP);
        }

        System.out.println(sb);
    }

    private void printDataRow(List<String> row) {
        List<String> formattedValues = new ArrayList<>();
        for (int i = 0; i < row.size(); i++) {
            formattedValues.add(columnFormats[i].format(row.get(i)));
        }
        printRow(formattedValues, columnAlignments);
    }

    public void print() {
        System.out.println(createSeparatorLine());

        // Print headers with their own alignment (centered)
        Alignment[] headerAlignments = new Alignment[headers.size()];
        Arrays.fill(headerAlignments, Alignment.CENTER);
        printRow(headers, headerAlignments);

        System.out.println(createSeparatorLine());

        for (List<String> row : data) {
            printDataRow(row);
        }

        System.out.println(createSeparatorLine());
    }

    // Example usage
    public static void main(String[] args) {
        List<String> headers = Arrays.asList("Product", "Quantity", "Price", "Total");
        List<List<String>> data = Arrays.asList(
                Arrays.asList("Widget XL", "5", "123.45", "617.25"),
                Arrays.asList("Super Gadget 2000", "2", "499.99", "999.98"),
                Arrays.asList("Mini Tool", "10", "9.99", "99.90")
        );

        // Create formatter with different formats and alignments
        TableFormatter formatter = TableFormatter.builder(headers, data)
                .setColumnFormats(
                        ColumnFormat.TEXT,    // Product name
                        ColumnFormat.INTEGER, // Quantity
                        ColumnFormat.DECIMAL, // Price
                        ColumnFormat.DECIMAL  // Total
                )
                .setColumnAlignments(
                        Alignment.LEFT,    // Product name left-aligned
                        Alignment.CENTER,  // Quantity centered
                        Alignment.RIGHT,   // Price right-aligned
                        Alignment.RIGHT    // Total right-aligned
                )
                .build();

        formatter.print();
    }
}
