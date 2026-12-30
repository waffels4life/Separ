package com.separ.roster;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class RosterExcelParser {

    private static final long MAX_FILE_SIZE = 2L * 1024 * 1024;
    private static final int MAX_STUDENTS = 500;
    private static final Pattern STUDENT_NUMBER_PATTERN = Pattern.compile("[0-9]{1,50}");
    private static final Pattern PHONE_PATTERN = Pattern.compile("989[0-9]{9}");
    private static final String[] HEADERS = {"name", "student_number", "phone"};

    public List<ParsedStudent> parse(MultipartFile file) {
        validateFile(file);

        try (XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream())) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new RosterFileException("The workbook has no worksheets.");
            }

            var sheet = workbook.getSheetAt(0);
            validateHeader(sheet.getRow(0));

            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            List<ParsedStudent> students = new ArrayList<>();
            int nonEmptyRows = 0;
            List<RowError> errors = new ArrayList<>();
            Set<String> studentNumbers = new HashSet<>();
            Set<String> phoneNumbers = new HashSet<>();

            for (Row row : sheet) {
                if (row.getRowNum() == 0) {
                    continue;
                }

                boolean blank = isBlank(row);
                if (blank) {
                    continue;
                }

                nonEmptyRows++;
                if (nonEmptyRows > MAX_STUDENTS) {
                    throw new RosterFileException("The roster cannot contain more than 500 students.");
                }

                String[] values = new String[3];
                boolean[] formulas = new boolean[3];

                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.FORMULA) {
                        String column = cell.getColumnIndex() < 3
                                ? HEADERS[cell.getColumnIndex()]
                                : "unknown";
                        errors.add(new RowError(row.getRowNum() + 1, column, "FORMULA_NOT_ALLOWED"));
                        if (cell.getColumnIndex() < 3) {
                            formulas[cell.getColumnIndex()] = true;
                        }
                    }
                }

                for (int column = 0; column < 3; column++) {
                    Cell cell = row.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    if (cell != null && cell.getCellType() != CellType.FORMULA) {
                        values[column] = formatter.formatCellValue(cell).trim();
                    }
                }

                String name = values[0];
                String studentNumber = normalizeDigits(values[1]);
                String phone = normalizePhone(values[2]);
                int excelRow = row.getRowNum() + 1;

                if (!formulas[0]) {
                    if (name == null || name.isBlank()) {
                        errors.add(new RowError(excelRow, "name", "REQUIRED"));
                    } else if (name.codePointCount(0, name.length()) > 150) {
                        errors.add(new RowError(excelRow, "name", "TOO_LONG"));
                    }
                }

                if (!formulas[1]) {
                    if (studentNumber == null || studentNumber.isBlank()) {
                        errors.add(new RowError(excelRow, "student_number", "REQUIRED"));
                    } else if (!STUDENT_NUMBER_PATTERN.matcher(studentNumber).matches()) {
                        errors.add(new RowError(excelRow, "student_number", "INVALID_STUDENT_NUMBER"));
                    } else if (!studentNumbers.add(studentNumber)) {
                        errors.add(new RowError(excelRow, "student_number", "DUPLICATE"));
                    }
                }

                if (!formulas[2]) {
                    if (phone == null || phone.isBlank()) {
                        errors.add(new RowError(excelRow, "phone", "REQUIRED"));
                    } else if (!PHONE_PATTERN.matcher(phone).matches()) {
                        errors.add(new RowError(excelRow, "phone", "INVALID_PHONE"));
                    } else if (!phoneNumbers.add(phone)) {
                        errors.add(new RowError(excelRow, "phone", "DUPLICATE"));
                    }
                }

                if (!formulas[0] && !formulas[1] && !formulas[2]
                        && name != null && !name.isBlank()
                        && studentNumber != null && STUDENT_NUMBER_PATTERN.matcher(studentNumber).matches()
                        && phone != null && PHONE_PATTERN.matcher(phone).matches()) {
                    students.add(new ParsedStudent(name, studentNumber, phone));
                }
            }

            if (students.isEmpty() && errors.isEmpty()) {
                throw new RosterFileException("The roster is empty.");
            }
            if (!errors.isEmpty()) {
                throw new RosterValidationException(errors);
            }

            return List.copyOf(students);
        } catch (RosterFileException | RosterValidationException exception) {
            throw exception;
        } catch (IOException | RuntimeException exception) {
            throw new RosterFileException("The file is not a readable XLSX workbook.", exception);
        }
    }

    private static void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RosterFileException("An XLSX file is required.");
        }
        if (file.getOriginalFilename() == null
                || !file.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new RosterFileException("Only .xlsx files are supported.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.PAYLOAD_TOO_LARGE,
                    "The file must not exceed 2 MB."
            );
        }
    }

    private static void validateHeader(Row header) {
        if (header == null) {
            throw new RosterFileException("The first row must contain the required headers.");
        }
        for (int column = 0; column < HEADERS.length; column++) {
            Cell cell = header.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            if (cell == null || cell.getCellType() == CellType.FORMULA) {
                throw new RosterFileException("The header must be: name, student_number, phone.");
            }
            String value = new DataFormatter(Locale.ROOT).formatCellValue(cell).trim();
            if (!HEADERS[column].equals(value)) {
                throw new RosterFileException("The header must be: name, student_number, phone.");
            }
        }
        for (int column = HEADERS.length; column < header.getLastCellNum(); column++) {
            Cell cell = header.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                throw new RosterFileException("The file must contain exactly three columns.");
            }
        }
    }

    private static boolean isBlank(Row row) {
        for (Cell cell : row) {
            if (cell.getCellType() == CellType.FORMULA) {
                return false;
            }
            if (cell.getCellType() != CellType.BLANK
                    && !new DataFormatter(Locale.ROOT).formatCellValue(cell).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private static String normalizeDigits(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder normalized = new StringBuilder(value.length());
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character >= '\u06F0' && character <= '\u06F9') {
                normalized.append((char) ('0' + character - '\u06F0'));
            } else if (character >= '\u0660' && character <= '\u0669') {
                normalized.append((char) ('0' + character - '\u0660'));
            } else {
                normalized.append(character);
            }
        }
        return normalized.toString().trim();
    }

    private static String normalizePhone(String value) {
        String normalized = normalizeDigits(value);
        if (normalized == null) {
            return null;
        }

        normalized = normalized.replaceAll("[\\s()\\-]", "");
        if (normalized.startsWith("+")) {
            normalized = normalized.substring(1);
        }
        if (normalized.startsWith("09") && normalized.length() == 11) {
            normalized = "98" + normalized.substring(1);
        } else if (normalized.startsWith("9") && normalized.length() == 10) {
            normalized = "98" + normalized;
        }

        return normalized;
    }

    public record ParsedStudent(String name, String studentNumber, String phoneNumber) {
    }

    public record RowError(int row, String column, String code) {
    }
}
