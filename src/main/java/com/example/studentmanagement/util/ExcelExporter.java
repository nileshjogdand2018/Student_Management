package com.example.studentmanagement.util;

import com.example.studentmanagement.dto.StudentDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class ExcelExporter {

    public byte[] exportStudents(List<StudentDto> students) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Students");

        String[] headers = {"ID", "Name", "Email", "Mobile", "Gender", "Course", "City", "State", "Country", "Status", "Created Date"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }

        int rowIndex = 1;
        for (StudentDto student : students) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(student.getId() != null ? student.getId() : 0L);
            row.createCell(1).setCellValue(student.getFirstName() + " " + student.getLastName());
            row.createCell(2).setCellValue(student.getEmail());
            row.createCell(3).setCellValue(student.getMobile());
            row.createCell(4).setCellValue(student.getGender());
            row.createCell(5).setCellValue(student.getCourse());
            row.createCell(6).setCellValue(student.getCity());
            row.createCell(7).setCellValue(student.getState());
            row.createCell(8).setCellValue(student.getCountry());
            row.createCell(9).setCellValue(student.getStatus());
            row.createCell(10).setCellValue(student.getCreatedDate() != null ? student.getCreatedDate().toString() : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }
}
