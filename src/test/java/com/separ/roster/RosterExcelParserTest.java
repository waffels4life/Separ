package com.separ.roster;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RosterExcelParserTest {

    private final RosterExcelParser parser = new RosterExcelParser();

    @Test
    void parsesAndNormalizesStudentData() throws IOException {
        MockMultipartFile file = workbookFile(workbook -> {
            Row row = workbook.getSheetAt(0).createRow(1);
            row.createCell(0).setCellValue("  Arsam  ");
            row.createCell(1).setCellValue("۰۰۱۲۳");
            row.createCell(2).setCellValue("۰۹۱۲۱۲۳۴۵۶۷");
        });

        List<RosterExcelParser.ParsedStudent> students = parser.parse(file);

        assertEquals(1, students.size());
        assertEquals("Arsam", students.getFirst().name());
        assertEquals("00123", students.getFirst().studentNumber());
        assertEquals("989121234567", students.getFirst().phoneNumber());
    }

    @Test
    void acceptsInternationalPhoneFormat() throws IOException {
        MockMultipartFile file = workbookFile(workbook -> {
            Row row = workbook.getSheetAt(0).createRow(1);
            row.createCell(0).setCellValue("Student");
            row.createCell(1).setCellValue("123");
            row.createCell(2).setCellValue("+989121234567");
        });

        assertEquals("989121234567", parser.parse(file).getFirst().phoneNumber());
    }

    @Test
    void collectsAllRowErrorsWithoutReturningPartialData() throws IOException {
        MockMultipartFile file = workbookFile(workbook -> {
            Row first = workbook.getSheetAt(0).createRow(1);
            first.createCell(0).setCellValue("Student A");
            first.createCell(1).setCellValue("123");
            first.createCell(2).setCellValue("09121234567");

            Row second = workbook.getSheetAt(0).createRow(2);
            second.createCell(0).setCellValue("Student B");
            second.createCell(1).setCellValue("۱۲۳");
            second.createCell(2).setCellValue("invalid");
        });

        RosterValidationException exception = assertThrows(
                RosterValidationException.class,
                () -> parser.parse(file)
        );

        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.row() == 3
                        && error.column().equals("student_number")
                        && error.code().equals("DUPLICATE")));
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.row() == 3
                        && error.column().equals("phone")
                        && error.code().equals("INVALID_PHONE")));
    }

    @Test
    void rejectsFormulaCells() throws IOException {
        MockMultipartFile file = workbookFile(workbook -> {
            Row row = workbook.getSheetAt(0).createRow(1);
            row.createCell(0).setCellValue("Student");
            row.createCell(1).setCellFormula("1+2");
            row.createCell(2).setCellValue("09121234567");
        });

        RosterValidationException exception = assertThrows(
                RosterValidationException.class,
                () -> parser.parse(file)
        );

        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.code().equals("FORMULA_NOT_ALLOWED")
                        && error.column().equals("student_number")));
    }

    @Test
    void ignoresCompletelyBlankRows() throws IOException {
        MockMultipartFile file = workbookFile(workbook -> {
            workbook.getSheetAt(0).createRow(1);
            Row row = workbook.getSheetAt(0).createRow(3);
            row.createCell(0).setCellValue("Student");
            row.createCell(1).setCellValue("123");
            row.createCell(2).setCellValue("9121234567");
        });

        assertEquals(1, parser.parse(file).size());
    }

    @Test
    void rejectsMoreThanFiveHundredNonEmptyRows() throws IOException {
        MockMultipartFile file = workbookFile(workbook -> {
            for (int index = 1; index <= 501; index++) {
                Row row = workbook.getSheetAt(0).createRow(index);
                row.createCell(0).setCellValue("Student " + index);
                row.createCell(1).setCellValue(Integer.toString(index));
                row.createCell(2).setCellValue("9" + String.format("%09d", index));
            }
        });

        assertThrows(RosterFileException.class, () -> parser.parse(file));
    }

    @Test
    void rejectsWrongHeader() throws IOException {
        MockMultipartFile file = workbookFile(workbook -> {
            Row header = workbook.getSheetAt(0).getRow(0);
            header.getCell(1).setCellValue("student_id");
        });

        assertThrows(RosterFileException.class, () -> parser.parse(file));
    }

    @Test
    void rejectsNonXlsxFiles() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "roster.csv",
                "text/csv",
                "name,student_number,phone".getBytes()
        );

        assertThrows(RosterFileException.class, () -> parser.parse(file));
    }

    private static MockMultipartFile workbookFile(WorkbookWriter writer) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Roster");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("name");
            header.createCell(1).setCellValue("student_number");
            header.createCell(2).setCellValue("phone");
            writer.write(workbook);
            workbook.write(output);
            return new MockMultipartFile(
                    "file",
                    "roster.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    output.toByteArray()
            );
        }
    }

    @FunctionalInterface
    private interface WorkbookWriter {
        void write(XSSFWorkbook workbook);
    }
}
