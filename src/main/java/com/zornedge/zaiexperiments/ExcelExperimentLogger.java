package com.zornedge.zaiexperiments;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

public final class ExcelExperimentLogger implements Closeable {

    private final Path path;
    private final Workbook workbook;
    private final Sheet sheet;
    private int currentRow;
    private final CellStyle headerStyle;
    private final CellStyle wrapStyle;
    private final CellStyle timestampStyle;
    private final CellStyle metadataStyle;

    public ExcelExperimentLogger(Path path) throws IOException {
        this.path = path;

        // Load existing workbook or create new one
        if (Files.exists(path)) {
            try (var in = Files.newInputStream(path)) {
                this.workbook = new XSSFWorkbook(in);
                this.sheet = workbook.getSheetAt(0);
                this.currentRow = sheet.getLastRowNum() + 1;
            }
        } else {
            this.workbook = new XSSFWorkbook();
            this.sheet = workbook.createSheet("Experiments");
            this.currentRow = 0;
            createHeader();
        }

        // Create reusable cell styles
        this.headerStyle = createHeaderStyle();
        this.wrapStyle = createWrapStyle();
        this.timestampStyle = createTimestampStyle();
        this.metadataStyle = createMetadataStyle();  // Add this line



        // Auto-size columns on first creation
        if (currentRow == 1) {
            autoSizeColumns();
        }
    }

    private CellStyle createHeaderStyle() {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        // Headers will default to left-aligned now
        return style;
    }

    private CellStyle createMetadataStyle() {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.TOP);
        return style;
    }

    private CellStyle createWrapStyle() {
        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true);
        style.setVerticalAlignment(VerticalAlignment.TOP);
        return style;
    }

    private CellStyle createTimestampStyle() {
        CellStyle style = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        style.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
        return style;
    }

    private void createHeader() {
        Row headerRow = sheet.createRow(currentRow++);
        String[] headers = {
                "Timestamp", "Model", "Temperature", "Top-P", "Top-K",
                "Rep Penalty", "Max Tokens", "Input", "Output",
                "JSON Request", "JSON Response"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Freeze the header row
        sheet.createFreezePane(0, 1);
    }

    public void logRow(
            String model,
            GenerationConfig config,
            String inputText,
            String outputText,
            String jsonInput,
            String jsonOutput
    ) throws IOException {
        Row row = sheet.createRow(currentRow++);

        int col = 0;

        // Timestamp
        Cell tsCell = row.createCell(col++);
        tsCell.setCellValue(Instant.now().toString());
        tsCell.setCellStyle(metadataStyle);  // Add style

        // Model
        Cell modelCell = row.createCell(col++);
        modelCell.setCellValue(model);
        modelCell.setCellStyle(metadataStyle);  // Add style

        // Numeric parameters with metadata style
        Cell tempCell = row.createCell(col++);
        tempCell.setCellValue(config.temperature());
        tempCell.setCellStyle(metadataStyle);  // Add style

        Cell topPCell = row.createCell(col++);
        topPCell.setCellValue(config.topP());
        topPCell.setCellStyle(metadataStyle);  // Add style

        Cell topKCell = row.createCell(col++);
        topKCell.setCellValue(config.topK());
        topKCell.setCellStyle(metadataStyle);  // Add style

        Cell repPenCell = row.createCell(col++);
        repPenCell.setCellValue(config.repetitionPenalty());
        repPenCell.setCellStyle(metadataStyle);  // Add style

        Cell maxTokCell = row.createCell(col++);
        maxTokCell.setCellValue(config.maxTokens());
        maxTokCell.setCellStyle(metadataStyle);  // Add style

        // Text fields with wrapping (these stay the same)
        createWrappedCell(row, col++, inputText);
        createWrappedCell(row, col++, outputText);
        createWrappedCell(row, col++, jsonInput);
        createWrappedCell(row, col++, jsonOutput);

        // Auto-adjust row height for wrapped content
        row.setHeightInPoints(-1);
    }

    private void createWrappedCell(Row row, int col, String text) {
        Cell cell = row.createCell(col);
        cell.setCellValue(text != null ? text : "");
        cell.setCellStyle(wrapStyle);
    }

    private void autoSizeColumns() {
        // Set specific widths for different column types
        sheet.setColumnWidth(0, 20 * 256);  // Timestamp
        sheet.setColumnWidth(1, 30 * 256);  // Model
        sheet.setColumnWidth(2, 12 * 256);  // Temperature
        sheet.setColumnWidth(3, 10 * 256);  // Top-P
        sheet.setColumnWidth(4, 10 * 256);  // Top-K
        sheet.setColumnWidth(5, 12 * 256);  // Rep Penalty
        sheet.setColumnWidth(6, 12 * 256);  // Max Tokens
        sheet.setColumnWidth(7, 50 * 256);  // Input (wider)
        sheet.setColumnWidth(8, 80 * 256);  // Output (widest)
        sheet.setColumnWidth(9, 40 * 256);  // JSON Request
        sheet.setColumnWidth(10, 40 * 256); // JSON Response
    }

    @Override
    public void close() throws IOException {
        // Write workbook to file
        try (OutputStream out = Files.newOutputStream(path,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            workbook.write(out);
        }
        workbook.close();
    }
}
