package com.separ.roster;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Component
public class RosterTemplateGenerator {

    private static final String[] HEADERS = {"name", "student_number", "phone"};

    public byte[] generate() {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            var roster = workbook.createSheet("Roster");
            var headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle textStyle = workbook.createCellStyle();
            textStyle.setDataFormat(workbook.createDataFormat().getFormat("@"));

            var header = roster.createRow(0);
            for (int column = 0; column < HEADERS.length; column++) {
                var cell = header.createCell(column);
                cell.setCellValue(HEADERS[column]);
                cell.setCellStyle(headerStyle);
                roster.setDefaultColumnStyle(column, textStyle);
            }

            roster.setColumnWidth(0, 36 * 256);
            roster.setColumnWidth(1, 24 * 256);
            roster.setColumnWidth(2, 22 * 256);
            roster.createFreezePane(0, 1);
            roster.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 2));

            var guide = workbook.createSheet("راهنما");
            guide.setRightToLeft(true);
            guide.setColumnWidth(0, 100 * 256);

            String[][] instructions = {
                    {"راهنمای تکمیل فهرست دانشجویان"},
                    {"۱. اطلاعات را در برگه Roster وارد کنید؛ ردیف اول و نام ستون‌ها را تغییر ندهید."},
                    {"۲. هر دانشجو باید در یک ردیف جداگانه ثبت شود."},
                    {"۳. هر سه ستون الزامی هستند: نام، شماره دانشجویی و تلفن همراه."},
                    {"۴. شماره دانشجویی باید فقط شامل ۱ تا ۵۰ رقم باشد."},
                    {"۵. شماره تلفن باید متعلق به یک شماره همراه معتبر ایران باشد."},
                    {"۶. شماره‌ها را به‌صورت متن وارد کنید تا صفر ابتدایی حذف نشود."},
                    {"۷. شماره دانشجویی و تلفن نباید در فایل تکراری باشند."},
                    {"۸. حداکثر ۵۰۰ دانشجو و فقط فایل XLSX با حجم حداکثر ۲ مگابایت پذیرفته می‌شود."},
                    {""},
                    {"نمونه اطلاعات (این نمونه را در برگه Roster وارد نکنید):"},
                    {"name", "student_number", "phone"},
                    {"علی رضایی", "140312345", "09121234567"}
            };

            Font guideFont = workbook.createFont();
            guideFont.setFontName("Arial");
            CellStyle guideStyle = workbook.createCellStyle();
            guideStyle.setFont(guideFont);
            guideStyle.setWrapText(true);
            for (int rowIndex = 0; rowIndex < instructions.length; rowIndex++) {
                var row = guide.createRow(rowIndex);
                for (int column = 0; column < instructions[rowIndex].length; column++) {
                    var cell = row.createCell(column);
                    cell.setCellValue(instructions[rowIndex][column]);
                    cell.setCellStyle(guideStyle);
                }
                row.setHeightInPoints(24);
            }

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not generate the roster template.", exception);
        }
    }
}