package ui.helper;

import java.util.List;

public class TableDisplay {

    private static final int COLUMN_WIDTH = 20;

    public void displayTable(String[] headers, List<String[]> rows) {

        if (headers == null || headers.length == 0) {
            throw new IllegalArgumentException("Table headers cannot be empty.");
        }

        if (rows == null) {
            throw new IllegalArgumentException("Table rows cannot be null.");
        }

        displaySeparator(headers);

        //table column headings
        for (String header : headers) {

            if (header == null) {
                header = "";
            }

            System.out.printf("%-" + COLUMN_WIDTH + "s", header);
        }

        System.out.println();

        displaySeparator(headers);

        //table rows
        for (String[] row : rows) {

            for (int i = 0; i < headers.length; i++) {

                String value = "";

                if (row != null && i < row.length && row[i] != null) {
                    value = row[i];
                }

                System.out.printf("%-" + COLUMN_WIDTH + "s", value);
            }

            System.out.println();
        }

        displaySeparator(headers);
    }

    //table separator
    private void displaySeparator(String[] headers) {

        for (int i = 0; i < headers.length; i++) {
            System.out.print("-".repeat(COLUMN_WIDTH));
        }

        System.out.println();
    }
}
