package com.example.ekyc.controller;

import com.example.ekyc.dto.RegistrationRequest;
import com.example.ekyc.dto.RegistrationResponse;
import com.example.ekyc.service.EkycRegistrationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller xử lý đăng ký mở tài khoản eKYC (Phiên bản REFACTORED sạch đẹp).
 */
@RestController
@RequestMapping("/api/v1/ekyc")
public class EkycRegistrationController {

    private static final Logger log = LoggerFactory.getLogger(EkycRegistrationController.class);

    @Autowired
    private EkycRegistrationService registrationService;

    /**
     * Endpoint đăng ký tài khoản eKYC trực tuyến.
     * Sử dụng @Valid để tự động kích hoạt Bean Validation (JSR-380).
     */
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegistrationRequest request) {
        log.info("Nhận được HTTP POST request đăng ký eKYC từ số điện thoại: {}", request.getPhone());
        
        // Không sử dụng try-catch thủ công.
        // Lỗi logic được xử lý bởi GlobalExceptionHandler.
        RegistrationResponse response = registrationService.registerAccount(request);
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
