package com.example.SilverHeavensResort.controller;

import com.example.SilverHeavensResort.service.RateExcelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@RestController
@RequestMapping("/rates/excel")
public class RateExcelController {

    @Autowired
    private RateExcelService rateExcelService;

    /**
     * Exports all rates into an Excel file.
     *
     * Example: GET /rates/excel/export
     *
     * @return Excel file containing all rate data
     */
    @GetMapping("/export")
    public ResponseEntity<InputStreamResource> exportRatesToExcel() throws IOException {
        ByteArrayInputStream stream = rateExcelService.exportRatesToExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=rates.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(stream));
    }

    /**
     * Imports rates from an uploaded Excel file.
     *
     * Example: POST /rates/excel/import
     * Body (form-data): file = <your_excel_file.xlsx>
     *
     * @param file the uploaded Excel file
     * @return success message or error if file is invalid
     */
    @PostMapping("/import")
    public ResponseEntity<String> importRatesFromExcel(@RequestParam("file") MultipartFile file) {
        try {
            rateExcelService.importRatesFromExcel(file);
            return ResponseEntity.ok("Rates imported successfully!");
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("Error processing file: " + e.getMessage());
        }
    }
}
