package service;

import dao.ExcelReader;
import dao.ExcelWriter;
import dto.Account;
import dto.Customer;
import dto.Transaction;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

public class AccountService {
    private ExcelReader reader = new ExcelReader();
    private ExcelWriter writer = new ExcelWriter();

    // BUG-05 조치: 계좌번호 형식 검증용 정규식 (예: 100-1234-56)
    private static final Pattern ACCOUNT_ID_PATTERN = Pattern.compile("^\\d{3}-\\d{4}-\\d{2}$");

    //BUG-03/BUG-04 조치: 첫 번째 파라미터는 더 이상 '이름'이 아니라 Customer의 고유 식별값인 '연락처'를 입력받는다
    public void createAccount(String ownerContact, String accountId) {
        // BUG-05 조치: 계좌번호 형식 검증
        if (accountId == null || !ACCOUNT_ID_PATTERN.matcher(accountId.trim()).matches()) {
            System.out.println("계좌번호 형식이 올바르지 않습니다. (예: 100-1234-56)");
            return;
        }

        // BUG-03/BUG-04 조치: 연락처로 Customer 목록을 조회하여 존재 여부 및 소유자를 확정
        List<Customer> customers = reader.readCustomers();
        Customer owner = null;
        for (Customer c : customers) {
            if (c.getContact().equals(ownerContact)) {
                owner = c;
                break;
            }
        }
        if (owner == null) {
            System.out.println("등록되지 않은 고객입니다.");
            return;
        }

        List<Account> accounts = reader.readAccounts();

        // BUG-06 조치: 계좌번호 중복 개설 방지
        for (Account acc : accounts) {
            if (acc.getAccountId().equals(accountId)) {
                System.out.println("이미 존재하는 계좌번호입니다. 다른 계좌번호를 입력해 주세요.");
                return;
            }
        }

        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        accounts.add(new Account(accountId, owner.getName(), 0, "정상", time));
        writer.saveAccounts(accounts);
        System.out.println("계좌가 개설되었습니다. 계좌번호: " + accountId + " (소유주: " + owner.getName() + ")");
    }

    public void printAccountInfo(String accountId) {
        List<Account> accounts = reader.readAccounts();
        for (Account acc : accounts) {
            if (acc.getAccountId().equals(accountId)) {
                System.out.println("소유주: " + acc.getOwner() + " | 현재 잔액: " + acc.getBalance() + "원");
                return;
            }
        }
        System.out.println("존재하지 않는 계좌입니다.");
    }
    
    public void printTransactionHistory(String accountId) {
        List<Transaction> transactions = reader.readTransactions();
        System.out.println("=== 거래 내역 ===");
        for (Transaction t : transactions) {
            if (t.getTargetAccount().equals(accountId)) {
                System.out.println(t.getTime() + " | " + t.getType() + " | " + t.getAmount() + "원 | 상대: " + t.getCounterpartyAccount());
            }
        }
    }
}