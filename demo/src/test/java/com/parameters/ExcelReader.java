package com.parameters;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public final class ExcelReader {
    private ExcelReader() { }

    public static List<Map<String, String>> read(Path path, String sheetName) throws IOException {
        try (InputStream stream = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(stream)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null || sheet.getRow(0) == null) {
                throw new IllegalArgumentException("Missing sheet/header: " + sheetName);
            }
            DataFormatter formatter = new DataFormatter();
            Row header = sheet.getRow(0);
            List<String> columns = new ArrayList<>();
            for (int column = 0; column < header.getLastCellNum(); column++) {
                String name = formatter.formatCellValue(header.getCell(column)).trim();
                if (name.isEmpty() || columns.contains(name)) {
                    throw new IllegalArgumentException("Empty or duplicate Excel column: " + name);
                }
                columns.add(name);
            }
            List<Map<String, String>> results = new ArrayList<>();
            for (int index = 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null) {
                    continue;
                }
                Map<String, String> data = new LinkedHashMap<>();
                for (int column = 0; column < columns.size(); column++) {
                    data.put(columns.get(column), formatter.formatCellValue(row.getCell(column)).trim());
                }
                if (data.values().stream().anyMatch(value -> !value.isEmpty())) {
                    results.add(Map.copyOf(data));
                }
            }
            return List.copyOf(results);
        }
    }
}
