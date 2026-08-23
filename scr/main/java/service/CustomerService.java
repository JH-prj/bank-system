package service;

import dao.ExcelReader;
import dao.ExcelWriter;
import dto.Customer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class CustomerService {
    private ExcelReader reader = new ExcelReader();
    private ExcelWriter writer = new ExcelWriter();

    // BUG-02 조치: 연락처 형식 검증용 정규식 ("010-1234-5678" 형태, 지역/이동통신 국번 2~3자리 허용)
    private static final Pattern CONTACT_PATTERN = Pattern.compile("^01[0-9]-\\d{3,4}-\\d{4}$");

    public void registerCustomer(String name, String contact) {
        // BUG-01 조치: 이름 공백/빈 문자열 검증
        if (name == null || name.trim().isEmpty()) {
            System.out.println("\n[시스템 경고] 이름은 공백일 수 없습니다.");
            return;
        }

        // BUG-02 조치: 연락처 형식 검증 (예: 010-1234-5678)
        if (contact == null || !CONTACT_PATTERN.matcher(contact.trim()).matches()) {
            System.out.println("\n[시스템 경고] 연락처 형식이 올바르지 않습니다. (예: 010-1234-5678)");
            return;
        }

        List<Customer> customers = reader.readCustomers();

        // 1. 중복 검사 로직 추가 (연락처를 고유 식별자로 간주)
        for (Customer existingCustomer : customers) {
            if (existingCustomer.getContact().equals(contact)) {
                // 이미 존재하는 연락처라면 경고 메시지 출력 후 메서드 종료(return)
                System.out.println("\n[시스템 경고] 이미 등록된 연락처입니다. (등록된 고객명: " + existingCustomer.getName() + ")");
                return; 
            }
        }

        // 2. 중복이 아닐 경우에만 기존 등록 로직 수행
        String id = "CUST-" + UUID.randomUUID().toString().substring(0, 8);
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        customers.add(new Customer(id, name, contact, time));
        writer.saveCustomers(customers);
        System.out.println("\n▶ [성공] 고객 등록이 완료되었습니다. 고객번호: " + id);
    }
}