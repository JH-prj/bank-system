package dao;

import dto.Account;
import dto.Customer;
import dto.Transaction;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class ExcelWriter {
    private final String FILE_PATH = "bank_data.xlsx";

    public void initExcelFile() {
        File file = new File(FILE_PATH);
        // 파일이 없거나 크기가 0바이트(손상)이면 구조를 새로 생성
        if (!file.exists() || file.length() == 0) {
            try (Workbook workbook = new XSSFWorkbook();
                 FileOutputStream fos = new FileOutputStream(file)) {
                
                Sheet custSheet = workbook.createSheet("Customer");
                Row custHeader = custSheet.createRow(0);
                custHeader.createCell(0).setCellValue("고객번호");
                custHeader.createCell(1).setCellValue("이름");
                custHeader.createCell(2).setCellValue("연락처");
                custHeader.createCell(3).setCellValue("등록일시");

                Sheet accSheet = workbook.createSheet("Account");
                Row accHeader = accSheet.createRow(0);
                accHeader.createCell(0).setCellValue("계좌번호");
                accHeader.createCell(1).setCellValue("소유주");
                accHeader.createCell(2).setCellValue("잔액");
                accHeader.createCell(3).setCellValue("상태");
                accHeader.createCell(4).setCellValue("개설일시");

                Sheet trSheet = workbook.createSheet("Transaction");
                Row trHeader = trSheet.createRow(0);
                trHeader.createCell(0).setCellValue("거래번호");
                trHeader.createCell(1).setCellValue("대상계좌");
                trHeader.createCell(2).setCellValue("유형");
                trHeader.createCell(3).setCellValue("금액");
                trHeader.createCell(4).setCellValue("상대계좌");
                trHeader.createCell(5).setCellValue("일시");

                workbook.write(fos);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void saveCustomers(List<Customer> customers) {
        updateSheet("Customer", workbook -> {
            Sheet sheet = workbook.getSheet("Customer");
            clearSheetData(sheet);
            int rowIdx = 1;
            for (Customer c : customers) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(c.getCustomerId());
                row.createCell(1).setCellValue(c.getName());
                row.createCell(2).setCellValue(c.getContact());
                row.createCell(3).setCellValue(c.getRegDate());
            }
        });
    }

    public void saveAccounts(List<Account> accounts) {
        updateSheet("Account", workbook -> {
            Sheet sheet = workbook.getSheet("Account");
            clearSheetData(sheet);
            int rowIdx = 1;
            for (Account a : accounts) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(a.getAccountId());
                row.createCell(1).setCellValue(a.getOwner());
                row.createCell(2).setCellValue(a.getBalance());
                row.createCell(3).setCellValue(a.getStatus());
                row.createCell(4).setCellValue(a.getCreateDate());
            }
        });
    }

    public void saveTransactions(List<Transaction> transactions) {
        updateSheet("Transaction", workbook -> {
            Sheet sheet = workbook.getSheet("Transaction");
            clearSheetData(sheet);
            int rowIdx = 1;
            for (Transaction t : transactions) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(t.getTransactionId());
                row.createCell(1).setCellValue(t.getTargetAccount());
                row.createCell(2).setCellValue(t.getType());
                row.createCell(3).setCellValue(t.getAmount());
                row.createCell(4).setCellValue(t.getCounterpartyAccount());
                row.createCell(5).setCellValue(t.getTime());
            }
        });
    }

    private void clearSheetData(Sheet sheet) {
        int lastRow = sheet.getLastRowNum();
        for (int i = 1; i <= lastRow; i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                sheet.removeRow(row);
            }
        }
    }

    private interface WorkbookAction {
        void execute(Workbook workbook);
    }

    private void updateSheet(String sheetName, WorkbookAction action) {
        File file = new File(FILE_PATH);
        
        // 파일이 없거나 0바이트면, 덮어쓰기를 시도하기 전에 안전하게 새 파일로 강제 복구
        if (!file.exists() || file.length() == 0) {
            initExcelFile();
        }

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {
            
            action.execute(workbook);
            
            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
        } catch (Exception e) {
            System.out.println("파일 잠금 또는 저장 실패 발생: " + e.getMessage());
        }
    }
}