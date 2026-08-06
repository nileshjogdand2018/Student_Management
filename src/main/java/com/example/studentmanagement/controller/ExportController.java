package com.example.studentmanagement.controller;

import com.example.studentmanagement.service.StudentService;
import com.example.studentmanagement.util.ExcelExporter;
import com.example.studentmanagement.util.PdfExporter;
import com.itextpdf.text.DocumentException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class ExportController {

    private final StudentService studentService;
    private final ExcelExporter excelExporter;
    private final PdfExporter pdfExporter;

    @GetMapping("/students/export/excel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportExcel() throws IOException {
        byte[] content = excelExporter.exportStudents(studentService.getAllStudents(org.springframework.data.domain.PageRequest.of(0, 1000)).getContent());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(content);
    }

    @GetMapping("/students/export/pdf")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportPdf() throws IOException, DocumentException {
        byte[] content = pdfExporter.exportStudents(studentService.getAllStudents(org.springframework.data.domain.PageRequest.of(0, 1000)).getContent());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(content);
    }
}
