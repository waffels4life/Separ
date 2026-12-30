package com.separ.roster;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RosterTemplateGeneratorTest {

    private final RosterTemplateGenerator generator = new RosterTemplateGenerator();

    @Test
    void generatesWorkbookWithParserCompatibleHeadersAndGuideSheet() throws Exception {
        byte[] content = generator.generate();

        assertNotNull(content);
        assertTrue(content.length > 0);

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            assertEquals(2, workbook.getNumberOfSheets());

            var roster = workbook.getSheetAt(0);
            assertEquals("Roster", roster.getSheetName());
            assertEquals("name", roster.getRow(0).getCell(0).getStringCellValue());
            assertEquals("student_number", roster.getRow(0).getCell(1).getStringCellValue());
            assertEquals("phone", roster.getRow(0).getCell(2).getStringCellValue());
            assertEquals(0, roster.getLastRowNum());

            assertEquals("راهنما", workbook.getSheetAt(1).getSheetName());
        }
    }
}