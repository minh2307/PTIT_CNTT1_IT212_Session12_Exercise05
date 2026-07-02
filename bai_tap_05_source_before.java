package com.example.ekyc;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Service;

// ============================================================================
// 1. CONTROLLER TRƯỚC REFACTOR (EkycRegistrationController.java)
// ============================================================================
@RestController
@RequestMapping("/api/v1/ekyc")
class EkycRegistrationControllerBefore {

    @Autowired
    private EkycRegistrationServiceBefore registrationService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequest request) {
        try {
            // MÙI CODE 1: Không sử dụng @Valid ở đây. Validation thô bị phó thác cho Service.
            // MÙI CODE 2: Sử dụng try-catch thủ công bao quanh mọi yêu cầu API.
            RegistrationResponse response = registrationService.registerAccount(request);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Tạo map phản hồi thủ công làm phình to code controller
            Map<String, Object> errorBody = new HashMap<>();
            errorBody.put("timestamp", LocalDateTime.now());
            errorBody.put("status", HttpStatus.BAD_REQUEST.value());
            errorBody.put("error", "Bad Request");
            errorBody.put("message", e.getMessage());
            return new ResponseEntity<>(errorBody, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            // Phản hồi lỗi hệ thống / logic cũng phải map thủ công
            Map<String, Object> errorBody = new HashMap<>();
            errorBody.put("timestamp", LocalDateTime.now());
            errorBody.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            errorBody.put("error", "Internal Server Error");
            errorBody.put("message", e.getMessage());
            return new ResponseEntity<>(errorBody, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

// ============================================================================
// 2. SERVICE IMPLEMENTATION TRƯỚC REFACTOR (EkycRegistrationServiceImpl.java)
// ============================================================================
@Service
class EkycRegistrationServiceImplBefore implements EkycRegistrationServiceBefore {

    @Autowired
    private EkycAccountRepository accountRepository;

    @Override
    public RegistrationResponse registerAccount(RegistrationRequest request) {
        // MÙI CODE 3: Sử dụng System.out.println để ghi log (Không chuẩn hóa, không có cấu trúc level)
        System.out.println("Bắt đầu xử lý đăng ký tài khoản cho: " + request.getFullName());

        // MÙI CODE 4: Service trực tiếp kiểm tra thủ công đầu vào (Vi phạm Single Responsibility - SRP)
        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được để trống!");
        }

        if (request.getPhone() == null || !request.getPhone().matches("^(03|05|07|08|09)\\d{8}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ!");
        }

        if (request.getEmail() == null || !request.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email không đúng định dạng!");
        }

        if (request.getCitizenId() == null || request.getCitizenId().length() != 12) {
            throw new IllegalArgumentException("Số CCCD phải có đúng 12 chữ số!");
        }

        // MÙI CODE 5: Ném ra các Exception quá chung chung (RuntimeException) khi gặp lỗi logic nghiệp vụ
        if (accountRepository.existsByPhone(request.getPhone())) {
            System.out.println("Lỗi: Số điện thoại đã được sử dụng: " + request.getPhone());
            throw new RuntimeException("Số điện thoại này đã tồn tại trên hệ thống!");
        }

        if (accountRepository.existsByCitizenId(request.getCitizenId())) {
            System.out.println("Lỗi: Số CCCD đã được sử dụng: " + request.getCitizenId());
            throw new RuntimeException("Số CCCD này đã được đăng ký tài khoản trước đó!");
        }

        String generatedAccountNumber = generateRandomAccountNumber();
        System.out.println("Đã sinh số tài khoản tự động: " + generatedAccountNumber);

        EkycAccount account = new EkycAccount(
                request.getFullName(),
                request.getPhone(),
                request.getEmail(),
                request.getCitizenId(),
                generatedAccountNumber,
                "ACTIVE"
        );

        EkycAccount savedAccount = accountRepository.save(account);
        System.out.println("Đăng ký thành công tài khoản ID: " + savedAccount.getId());

        return new RegistrationResponse(
                savedAccount.getId(),
                savedAccount.getAccountNumber(),
                savedAccount.getStatus()
        );
    }

    private String generateRandomAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        sb.append(9700);
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}

// Interfaces định nghĩa giả lập để code biên dịch được
interface EkycRegistrationServiceBefore {
    RegistrationResponse registerAccount(RegistrationRequest request);
}
class RegistrationRequest {
    private String fullName; private String phone; private String email; private String citizenId;
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getCitizenId() { return citizenId; }
}
class RegistrationResponse {
    public RegistrationResponse(Long id, String accNum, String stat) {}
}
interface EkycAccountRepository {
    boolean existsByPhone(String phone);
    boolean existsByCitizenId(String citizenId);
    EkycAccount save(EkycAccount acc);
}
class EkycAccount {
    public EkycAccount(String name, String ph, String em, String cid, String acc, String st) {}
    public Long getId() { return 1L; }
    public String getAccountNumber() { return "9700123456"; }
    public String getStatus() { return "ACTIVE"; }
}
