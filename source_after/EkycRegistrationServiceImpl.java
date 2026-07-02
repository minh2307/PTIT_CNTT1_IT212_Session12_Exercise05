package com.example.ekyc.service;

import com.example.ekyc.dto.RegistrationRequest;
import com.example.ekyc.dto.RegistrationResponse;
import com.example.ekyc.entity.EkycAccount;
import com.example.ekyc.repository.EkycAccountRepository;
import com.example.ekyc.exception.DuplicateResourceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Random;

/**
 * Lớp triển khai nghiệp vụ đăng ký eKYC (Phiên bản REFACTORED sạch sẽ).
 */
@Service
public class EkycRegistrationServiceImpl implements EkycRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(EkycRegistrationServiceImpl.class);

    @Autowired
    private EkycAccountRepository accountRepository;

    @Override
    @Transactional
    public RegistrationResponse registerAccount(RegistrationRequest request) {
        log.info("Bắt đầu xử lý đăng ký tài khoản eKYC cho khách hàng: {}", request.getFullName());

        // CHÚ THÍCH REFACTOR: Không còn dòng kiểm tra tham số thủ công.
        // Việc validate email, sđt, cccd, trống được chuyển toàn bộ lên tầng JSR-380 Bean Validation ở Controller.

        // 1. Kiểm tra trùng lặp qua Custom Exception cụ thể (Đảm bảo tính dễ đọc và bảo trì)
        if (accountRepository.existsByPhone(request.getPhone())) {
            log.warn("Đăng ký thất bại: Số điện thoại {} đã tồn tại trên hệ thống", request.getPhone());
            throw new DuplicateResourceException("Số điện thoại này đã tồn tại trên hệ thống!");
        }

        if (accountRepository.existsByCitizenId(request.getCitizenId())) {
            log.warn("Đăng ký thất bại: Số CCCD {} đã được đăng ký", request.getCitizenId());
            throw new DuplicateResourceException("Số CCCD này đã được đăng ký tài khoản trước đó!");
        }

        // 2. Sinh số tài khoản tự động
        String generatedAccountNumber = generateRandomAccountNumber();
        log.debug("Đã sinh số tài khoản tự động: {}", generatedAccountNumber);

        // 3. Khởi tạo và lưu thông tin
        EkycAccount account = new EkycAccount(
                request.getFullName(),
                request.getPhone(),
                request.getEmail(),
                request.getCitizenId(),
                generatedAccountNumber,
                "ACTIVE"
        );

        EkycAccount savedAccount = accountRepository.save(account);
        log.info("Đăng ký thành công eKYC. ID Tài khoản mới: {}, Số tài khoản: {}", savedAccount.getId(), savedAccount.getAccountNumber());

        return new RegistrationResponse(
                savedAccount.getId(),
                savedAccount.getAccountNumber(),
                savedAccount.getStatus()
        );
    }

    private String generateRandomAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        sb.append(9700); // Mã ngân hàng ABC Bank
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
