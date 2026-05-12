package com.hotel.service;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExportService {

    private String getTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    }

    public void exportCSV(String content) {
        String filename = "raport_" + getTimestamp() + ".csv";
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(content);
            System.out.println("Exportat CSV: " + filename);
        } catch (IOException e) {
            System.err.println("Eroare export CSV: " + e.getMessage());
        }
    }

    public void exportTXT(String content) {
        String filename = "raport_" + getTimestamp() + ".txt";
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(content);
            System.out.println("Exportat TXT: " + filename);
        } catch (IOException e) {
            System.err.println("Eroare export TXT: " + e.getMessage());
        }
    }
}
