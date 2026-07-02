package com.example.ekyc.exception;

/**
 * Lớp ngoại lệ cơ sở (Base Custom Exception) cho toàn bộ hệ thống eKYC.
 */
public class EkycException extends RuntimeException {
    
    public EkycException(String message) {
        super(message);
    }
}

/**
 * Ngoại lệ ném ra khi phát hiện trùng lặp tài nguyên (ví dụ: Trùng SĐT hoặc CCCD).
 */
class DuplicateResourceException extends EkycException {
    
    public DuplicateResourceException(String message) {
        super(message);
    }
}
