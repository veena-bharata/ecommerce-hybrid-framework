package com.ecommerce.tests;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileOutputStream;

public class ExcelGenerator {
    public static void main(String[] args) {
        File file = new File("src/main/resources/testdata.xlsx");
        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(file)) {

            Sheet sheet = workbook.createSheet("SearchData");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ProductName");
            header.createCell(1).setCellValue("ExpectedCategory");

            Row row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue("Blue Top");
            row1.createCell(1).setCellValue("Women > Tops");

            Row row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue("Men Tshirt");
            row2.createCell(1).setCellValue("Men > Tshirts");

            workbook.write(fos);
            fos.flush();
            System.out.println("SUCCESS! Created at: " + file.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
