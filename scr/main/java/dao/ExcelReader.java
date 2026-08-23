package dao;

import dto.Account;
import dto.Customer;
import dto.Transaction;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {
    private final String FILE_PATH = "bank_data.xlsx";

    public List<Customer> readCustomers() {
        List<Customer> list = new ArrayList<>();
        File file = new File(FILE_PATH);
        
        // 파일이 없거나 크기가 0바이트(손상)이면 빈 리스트 반환
        if (!file.exists() || file.length() == 0) {
            return list;
        }

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet("Customer");
            if (sheet == null) {
                return list;
            }
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    list.add(new Customer(
                            getCellValue(row.getCell(0)),
                            getCellValue(row.getCell(1)),
                            getCellValue(row.getCell(2)),
                            getCellValue(row.getCell(3))
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("고객 정보 읽기 실패: " + e.getMessage());
        }
        return list;
    }

    public List<Account> readAccounts() {
        List<Account> list = new ArrayList<>();
        File file = new File(FILE_PATH);
        
        if (!file.exists() || file.length() == 0) {
            return list;
        }

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet("Account");
            if (sheet == null) {
                return list;
            }
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    list.add(new Account(
                            getCellValue(row.getCell(0)),
                            getCellValue(row.getCell(1)),
                            (long) Double.parseDouble(getCellValue(row.getCell(2))),
                            getCellValue(row.getCell(3)),
                            getCellValue(row.getCell(4))
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("계좌 정보 읽기 실패: " + e.getMessage());
        }
        return list;
    }

    public List<Transaction> readTransactions() {
        List<Transaction> list = new ArrayList<>();
        File file = new File(FILE_PATH);
        
        if (!file.exists() || file.length() == 0) {
            return list;
        }

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet("Transaction");
            if (sheet == null) {
                return list;
            }
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    list.add(new Transaction(
                            getCellValue(row.getCell(0)),
                            getCellValue(row.getCell(1)),
                            getCellValue(row.getCell(2)),
                            (long) Double.parseDouble(getCellValue(row.getCell(3))),
                            getCellValue(row.getCell(4)),
                            getCellValue(row.getCell(5))
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("거래 내역 읽기 실패: " + e.getMessage());
        }
        return list;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING: 
                return cell.getStringCellValue();
            case NUMERIC: 
                return String.valueOf(cell.getNumericCellValue());
            default: 
                return "";
        }
    }
}