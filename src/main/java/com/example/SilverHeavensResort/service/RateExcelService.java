package com.example.SilverHeavensResort.service;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.repo.RateRepo;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.LocalDate;
import java.util.List;

@Service
public class RateExcelService {

    @Autowired
    private RateRepo rateRepository;

    @Autowired
    private RateService rateService; // so createRate() logic (splitting/merging) is reused

    /**
     * Exports all rate records into an Excel spreadsheet.
     *
     * <p>The generated file contains a single sheet titled "Rates"
     * with columns matching the {@link Rates} entity fields. This
     * provides administrators a convenient snapshot of current and
     * historical pricing data for backup or audit tasks.</p>
     *
     * @return a {@link ByteArrayInputStream} representing the Excel file content
     * @throws IOException if an issue occurs during writing of file data
     */
    public ByteArrayInputStream exportRatesToExcel() throws IOException {
        List<Rates> rates = rateRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Rates");

        // Header row
        Row header = sheet.createRow(0);
        String[] columns = {
                "ID", "BungalowID", "StayDateFrom", "StayDateTo",
                "Nights", "Value", "BookDateFrom", "BookDateTo"
        };

        for (int i = 0; i < columns.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(columns[i]);
        }

        // Data rows
        int rowIdx = 1;
        for (Rates r : rates) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(r.getId() != null ? r.getId() : 0);
            row.createCell(1).setCellValue(r.getBungalowId());
            row.createCell(2).setCellValue(r.getStayDateFrom().toString());
            row.createCell(3).setCellValue(r.getStayDateTo() != null ? r.getStayDateTo().toString() : "");
            row.createCell(4).setCellValue(r.getNights());
            row.createCell(5).setCellValue(r.getValue());
            row.createCell(6).setCellValue(r.getBookDateFrom() != null ? r.getBookDateFrom().toString() : "");
            row.createCell(7).setCellValue(r.getBookDateTo() != null ? r.getBookDateTo().toString() : "");
        }

        // Auto-size columns for readability
        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        workbook.write(bos);
        workbook.close();

        return new ByteArrayInputStream(bos.toByteArray());
    }

    /**
     * Imports rate data from an uploaded Excel file.
     *
     * <p>Each row is converted into a {@link Rates} entity and inserted using the
     * existing {@link RateService#createRate(Rates)} workflow. This guarantees that rule
     * overlap handling, splitting, and merging are respected automatically during import.</p>
     *
     * <p>The first sheet of the file is processed and the first row is expected
     * to contain column headers. Numeric and string values are read according
     * to their column position.</p>
     *
     * @param file Excel upload that contains rate records
     * @throws IOException if the uploaded file cannot be read
     */
    public void importRatesFromExcel(MultipartFile file) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Rates rate = new Rates();
                rate.setBungalowId((long) row.getCell(1).getNumericCellValue());
                rate.setStayDateFrom(LocalDate.parse(row.getCell(2).getStringCellValue()));

                if (row.getCell(3) != null && !row.getCell(3).getStringCellValue().isBlank()) {
                    rate.setStayDateTo(LocalDate.parse(row.getCell(3).getStringCellValue()));
                }

                rate.setNights((int) row.getCell(4).getNumericCellValue());
                rate.setValue(row.getCell(5).getNumericCellValue());
                rate.setBookDateFrom(LocalDate.parse(row.getCell(6).getStringCellValue()));

                if (row.getCell(7) != null && !row.getCell(7).getStringCellValue().isBlank()) {
                    rate.setBookDateTo(LocalDate.parse(row.getCell(7).getStringCellValue()));
                }

                // Use main createRate method to ensure split/merge logic is respected
                rateService.createRate(rate);
            }
        }
    }
}
