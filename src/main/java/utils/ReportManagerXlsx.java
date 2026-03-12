package utils;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.*;

import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReportManagerXlsx
{

    private static final String REPORT_PATH =
            System.getProperty("user.dir") + "/test-output/TestReport.xlsx";

    // still here if you want to seed a new sheet at 1, but we now compute from sheet contents
    private static AtomicInteger screenshotCounter = new AtomicInteger(1);
    private static boolean reportOpened = false;

    /** ✅ MAIN WRITE METHOD */
    public static synchronized void writeReport(String testName, String result, String steps, String errorMessage, String phone, String otp, String screenshotUrl)
    {
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try
        {
            // Ensure output dir exists
            Files.createDirectories(new File(System.getProperty("user.dir") + "/test-output").toPath());

            // Close Excel if it's open (prevents locking)
            killExcelIfOpen();

            XSSFWorkbook workbook;
            XSSFSheet sheet;
            File file = new File(REPORT_PATH);

            if (file.exists())
            {
                fis = new FileInputStream(file);
                workbook = new XSSFWorkbook(fis);
            } else
            {
                workbook = new XSSFWorkbook();
            }

            String todaySheet = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            sheet = workbook.getSheet(todaySheet);

            if (sheet == null)
            {
                sheet = workbook.createSheet(todaySheet);
                createHeader(sheet, workbook);
                screenshotCounter.set(1); // reset visible seed on fresh sheet
            }

            // ✅ Force newly created / current sheet to be the active visible sheet
            int sheetIndex = workbook.getSheetIndex(sheet);
            workbook.setActiveSheet(sheetIndex);
            workbook.setSelectedTab(sheetIndex);

            // Compute next row index
            int nextRow = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(nextRow);

            // Styles
            CellStyle baseStyle      = getBaseStyle(workbook);
            CellStyle resultStyle    = getResultStyle(workbook, result);
            CellStyle hyperlinkStyle = getHyperlinkStyle(workbook);

            // Columns
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

            // ✅ Compute next screenshot label by scanning existing sheet values in the "Screenshot" column (index 8)
            int nextShotNum = computeNextScreenshotNumber(sheet);
            String screenshotLabel = (screenshotUrl == null || screenshotUrl.isEmpty()) ? "" : "Screenshot_" + nextShotNum;

            // Write cells
            setCell(row, 0, nextRow, baseStyle);         // Sr No
            setCell(row, 1, timestamp, baseStyle);       // Timestamp
            setCell(row, 2, testName, baseStyle);        // Test Name
            setCell(row, 3, phone, baseStyle);           // Phone
            setCell(row, 4, otp, baseStyle);             // OTP

            Cell resultCell = row.createCell(5);         // Result (colored)
            resultCell.setCellValue(result == null ? "" : result);
            resultCell.setCellStyle(resultStyle);

            setCell(row, 6, steps, baseStyle);           // Execution Steps (wrap)
            setCell(row, 7, errorMessage, baseStyle);    // Error Message (wrap)

            // Screenshot label with hyperlink in same column
            Cell ssCell = row.createCell(8);
            ssCell.setCellValue(screenshotLabel);
            if (!screenshotLabel.isEmpty())
            {
                Hyperlink hyperlink = workbook.getCreationHelper().createHyperlink(HyperlinkType.URL);
                hyperlink.setAddress(screenshotUrl);
                ssCell.setHyperlink(hyperlink);
                ssCell.setCellStyle(hyperlinkStyle);
            } else {
                ssCell.setCellStyle(baseStyle);
            }

            // Visuals
            autoResizeColumns(sheet);          // ✅ auto fit columns
            sheet.createFreezePane(0, 1);      // freeze header row
            sheet.setDefaultRowHeight((short)-1);   // ✅ auto row height allows wrapping

            // Write out
            fos = new FileOutputStream(REPORT_PATH);
            workbook.write(fos);

            System.out.println("✅ Report Updated — " + (screenshotLabel.isEmpty() ? "No Screenshot" : screenshotLabel));

            workbook.close();
        } catch (Exception e) {
            System.out.println("❌ Error updating report: " + e.getMessage());
        } finally {
            try
            {
                if (fis != null) fis.close();
            } catch (Exception ignored) {}
            try
            {
                if (fos != null) fos.close();
            } catch (Exception ignored) {}
        }
    }

    /** ✅ Derive next screenshot number from the sheet contents */
    private static int computeNextScreenshotNumber(XSSFSheet sheet)
    {
        int max = 0;
        Pattern p = Pattern.compile("^Screenshot_(\\d+)$");

        // Start at row 1 to skip header; Screenshot column index = 8
        for (int r = 1; r <= sheet.getLastRowNum(); r++)
        {
            Row rr = sheet.getRow(r);
            if (rr == null) continue;
            Cell c = rr.getCell(8);
            if (c == null) continue;
            String val = safeString(c);
            if (val == null) continue;
            Matcher m = p.matcher(val.trim());
            if (m.matches())
            {
                try
                {
                    int n = Integer.parseInt(m.group(1));
                    if (n > max) max = n;
                } catch (NumberFormatException ignored) {}
            }
        }
        return max + 1;
    }

    private static String safeString(Cell c)
    {
        if (c == null) return null;
        try
        {
            if (c.getCellType() == CellType.STRING) return c.getStringCellValue();
            if (c.getCellType() == CellType.NUMERIC) return String.valueOf((int)c.getNumericCellValue());
            return c.toString();
        } catch (Exception e) {
            return null;
        }
    }

    // ✅ HEADER ROW
    private static void createHeader(XSSFSheet sheet, XSSFWorkbook workbook)
    {
        Row row = sheet.createRow(0);
        CellStyle headerStyle = getHeaderStyle(workbook);

        String[] headers = {
                "Sr No", "Timestamp", "Test Name", "Phone", "OTP",
                "Result", "Execution Steps", "Error Message", "Screenshot"
        };

        for (int i = 0; i < headers.length; i++)
        {
            Cell c = row.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }
    }

    private static void setCell(Row row, int col, Object value, CellStyle style)
    {
        Cell cell = row.createCell(col);
        cell.setCellValue(value == null ? "" : value.toString());
        cell.setCellStyle(style);
    }

    /** ✅ Base style for all cells */
    private static CellStyle getBaseStyle(XSSFWorkbook workbook)
    {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 15);
        style.setFont(font);

        style.setWrapText(true);
        style.setVerticalAlignment(VerticalAlignment.TOP);

        // Borders
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        return style;
    }

    /** ✅ Header style */
    private static CellStyle getHeaderStyle(XSSFWorkbook workbook)
    {
        CellStyle style = getBaseStyle(workbook);

        Font boldFont = workbook.createFont();
        boldFont.setBold(true);
        boldFont.setFontHeightInPoints((short) 20);

        style.setFont(boldFont);
        return style;
    }

    /** ✅ PASS/FAIL color (Green/Red) */
    private static CellStyle getResultStyle(XSSFWorkbook workbook, String result)
    {
        CellStyle style = getBaseStyle(workbook);

        if ("PASSED".equalsIgnoreCase(result))
            style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        else
            style.setFillForegroundColor(IndexedColors.RED.getIndex());

        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    /** ✅ Hyperlink style */
    private static CellStyle getHyperlinkStyle(XSSFWorkbook workbook)
    {
        CellStyle style = getBaseStyle(workbook);

        Font linkFont = workbook.createFont();
        linkFont.setUnderline(Font.U_SINGLE);
        linkFont.setColor(IndexedColors.BLUE.getIndex());
        style.setFont(linkFont);

        return style;
    }

    private static void autoResizeColumns(XSSFSheet sheet)
   {
      for (int i = 0; i <= 8; i++)
      {
          sheet.autoSizeColumn(i);
          if (sheet.getColumnWidth(i) > 255 * 256)
          {
               sheet.setColumnWidth(i, 255 * 256);
          }
      }
        sheet.setDefaultRowHeightInPoints(28);
   }

    /** ✅ Force close Excel before writing */
    private static void killExcelIfOpen()
    {
        try
        {
            if (System.getProperty("os.name").toLowerCase().contains("mac")) {
                Runtime.getRuntime().exec(new String[]{"bash", "-c", "pkill -f 'Excel'"});
            } else {
                Runtime.getRuntime().exec("taskkill /F /IM excel.exe");
            }
            Thread.sleep(800);
        } catch (Exception ignored) {}
    }

    /** ✅ Open report only once at the end */
    public static void openReportAfterExecution()
    {
        if (reportOpened) return;
        reportOpened = true;

        try {
            Desktop.getDesktop().open(new File(REPORT_PATH));
        } catch (Exception ignored) {}
    }
}
