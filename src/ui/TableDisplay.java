package ui;

import java.util.List;

public class TableDisplay {

    public void displayTable(String[] headers, List<String[]> rows) {

        displaySeparator(headers);

        //table column headings
        for (String header : headers) {
            System.out.printf("%-20s", header);
        }

        System.out.println();

        displaySeparator(headers);

        //table rows
        for (String[] row : rows) {
            for (int i = 0; i < headers.length; i++) {
                String value = "";

                if (i < row.length && row[i] != null) {
                    value = row[i];
                }
                System.out.printf("%-20s", value);
            }
            System.out.println();
        }
        displaySeparator(headers);
    }

    //table separator
    private void displaySeparator(String[] headers) {
        for (int i = 0; i < headers.length; i++) {
            System.out.print("--------------------");
        }
        System.out.println();
    }
}