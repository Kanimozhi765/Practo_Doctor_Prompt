package com.parameters;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class DataProviders {
    private DataProviders() { }

    public static String resolve(Map<String, String> example, Map<String, String> excel, String column) {
        String value = example.get(column);
        if (value == null || value.isBlank()) {
            value = excel.get(column);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("No Examples or Excel value for: " + column);
        }
        return value;
    }

    public static Map<String, String> resolveExamples(Map<String, String> example) {
        boolean needsExcel = example.values().stream().anyMatch(String::isBlank);
        if (!needsExcel) {
            return Map.copyOf(example);
        }
        try {
            List<Map<String, String>> rows = ExcelReader.read(
                    Path.of("src", "test", "resources", "ExcelData", "TestData.xlsx"), "Booking");
            if (rows.size() != 1) {
                throw new IllegalArgumentException("Excel fallback requires exactly one Booking data row");
            }
            Map<String, String> resolved = new LinkedHashMap<>();
            for (String column : example.keySet()) {
                resolved.put(column, resolve(example, rows.get(0), column));
            }
            return Map.copyOf(resolved);
        } catch (IOException exception) {
            throw new java.io.UncheckedIOException("Cannot load Excel fallback data", exception);
        }
    }

    // Generates the optional workbook from the canonical feature Examples, never a second data source.
    public static void main(String[] args) throws IOException {
        Path resources = Path.of("src", "test", "resources");
        List<String> tables = Files.readAllLines(resources.resolve("Features")
                .resolve("DoctorConsultationBooking.feature")).stream()
                .map(String::trim).filter(line -> line.startsWith("|")).toList();
        String[] header = cells(tables.get(tables.size() - 2));
        String[] values = cells(tables.get(tables.size() - 1));
        Path destination = resources.resolve("ExcelData").resolve("TestData.xlsx");
        Files.createDirectories(destination.getParent());
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream output = Files.newOutputStream(destination)) {
            var sheet = workbook.createSheet("Booking");
            var headings = sheet.createRow(0);
            var row = sheet.createRow(1);
            for (int index = 0; index < header.length; index++) {
                headings.createCell(index).setCellValue(header[index]);
                row.createCell(index).setCellValue(values[index]);
                sheet.autoSizeColumn(index);
            }
            workbook.write(output);
        }
        System.out.println("Generated workbook: " + destination.toAbsolutePath());
    }

    private static String[] cells(String line) {
        return Arrays.stream(line.substring(1, line.length() - 1).split("\\|", -1))
                .map(String::trim).toArray(String[]::new);
    }
}
