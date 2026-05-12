package com.hotel.util;

import java.io.FileWriter;

public class ExportUtil {

    public static void exportCSV(
            String text,
            String fileName
    ) {

        try {

            FileWriter writer =
                    new FileWriter(fileName);

            writer.write(text);

            writer.close();

            System.out.println(
                    "Export CSV realizat!"
            );

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }

    public static void exportTXT(
            String text,
            String fileName
    ) {

        try {

            FileWriter writer =
                    new FileWriter(fileName);

            writer.write(text);

            writer.close();

            System.out.println(
                    "Export TXT realizat!"
            );

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }
}