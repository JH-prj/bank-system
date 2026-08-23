package service;

import dao.ExcelReader;
import dao.ExcelWriter;
import dto.Account;
import dto.Transaction;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class TransferService {
    private ExcelReader reader = new ExcelReader();
    private ExcelWriter writer = new ExcelWriter();

    public void deposit(String accountId, long amount) {
        // BUG-07 조치: 0원/음수 금액 입금 차단
        if (amount <= 0) {
            System.out.println("입금액은 1원 이상이어야 합니다.");
            return;
        }

        List<Account> accounts = reader.readAccounts();
        List<Transaction> transactions = reader.readTransactions();
        
        Account target = findAccount(accounts, accountId);
        if (target == null) {
            System.out.println("계좌를 찾을 수 없습니다.");
            return;
        }

        target.setBalance(target.getBalance() + amount);
        transactions.add(createTransaction(accountId, "입금", amount, "-"));

        writer.saveAccounts(accounts);
        writer.saveTransactions(transactions);
        System.out.println("입금 완료, 현재 잔액: " + target.getBalance() + "원");
    }

    public void withdraw(String accountId, long amount) {
        // BUG-08 조치: 0원/음수 금액 출금 차단
        if (amount <= 0) {
            System.out.println("출금액은 1원 이상이어야 합니다.");
            return;
        }

        List<Account> accounts = reader.readAccounts();
        List<Transaction> transactions = reader.readTransactions();
        
        Account target = findAccount(accounts, accountId);
        if (target == null) {
            System.out.println("계좌를 찾을 수 없습니다.");
            return;
        }

        if (target.getBalance() < amount) {
            System.out.println("잔액이 부족합니다.");
            return;
        }

        target.setBalance(target.getBalance() - amount);
        transactions.add(createTransaction(accountId, "출금", amount, "-"));

        writer.saveAccounts(accounts);
        writer.saveTransactions(transactions);
        System.out.println("출금 완료, 현재 잔액: " + target.getBalance() + "원");
    }

    public void transfer(String fromAccount, String toAccount, long amount) {
        // BUG-09 조치: 동일 계좌로의 이체 차단
        if (fromAccount != null && fromAccount.equals(toAccount)) {
            System.out.println("동일 계좌로는 이체할 수 없습니다.");
            return;
        }

        // BUG-10 조치: 0원/음수 금액 이체 차단
        if (amount <= 0) {
            System.out.println("이체 금액은 1원 이상이어야 합니다.");
            return;
        }

        List<Account> accounts = reader.readAccounts();
        List<Transaction> transactions = reader.readTransactions();
        
        Account sender = findAccount(accounts, fromAccount);
        Account receiver = findAccount(accounts, toAccount);

        if (sender == null || receiver == null) {
            System.out.println("송금 또는 수취 계좌를 찾을 수 없습니다.");
            return;
        }

        if (sender.getBalance() < amount) {
            System.out.println("잔액이 부족합니다.");
            return;
        }

        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);
        
        transactions.add(createTransaction(fromAccount, "이체(출금)", amount, toAccount));
        transactions.add(createTransaction(toAccount, "이체(입금)", amount, fromAccount));

        writer.saveAccounts(accounts);
        writer.saveTransactions(transactions);
        System.out.println("이체 완료. 현재 잔액: " + sender.getBalance() + "원");
    }

    private Account findAccount(List<Account> accounts, String accountId) {
        for (Account a : accounts) {
            if (a.getAccountId().equals(accountId)) {
                return a;
            }
        }
        return null;
    }

    private Transaction createTransaction(String target, String type, long amount, String counter) {
        String id = "TR-" + UUID.randomUUID().toString().substring(0, 8);
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return new Transaction(id, target, type, amount, counter, time);
    }
}