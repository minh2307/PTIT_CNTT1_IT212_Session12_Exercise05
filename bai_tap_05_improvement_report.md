# BÁO CÁO TÓM TẮT CẢI TIẾN HỆ THỐNG (IMPROVEMENT SUMMARY REPORT)
## HOÀN THIỆN HỆ THỐNG eKYC VỚI CLEAN CODE & DESIGN PATTERNS

---

## 1. PHÂN TÍCH CÁC VẤN ĐỀ TRONG MÃ NGUỒN CŨ (CODE SMELLS & TECHNICAL DEBTS)

Qua quá trình rà soát (Code Review) mã nguồn v1.0 ở Bài 03, chúng tôi đã phát hiện một số điểm hạn chế và nợ kỹ thuật sau:

1. **Vi phạm nguyên lý đơn trách nhiệm (Single Responsibility Principle - SRP):**
   - Lớp `EkycRegistrationServiceImpl` vừa phải gánh vác logic nghiệp vụ chính (tạo tài khoản, kết nối Core), vừa phải tự thực hiện kiểm tra định dạng dữ liệu đầu vào (họ tên, email, số điện thoại, số CCCD). Điều này làm phình to service và gây khó khăn khi cần thay đổi quy tắc kiểm tra.
2. **Xử lý ngoại lệ rải rác và thủ công (Scattered Exception Handling):**
   - Lớp `EkycRegistrationController` chứa quá nhiều khối `try-catch` lồng nhau. Mỗi endpoint mới được thêm vào sẽ đòi hỏi lặp lại các khối try-catch tương tự để sinh đối tượng Map lỗi, dẫn đến mã nguồn bị trùng lặp (Duplicate Code) và khó bảo trì.
3. **Ném ra ngoại lệ quá chung chung (Generic Exceptions):**
   - Việc sử dụng `RuntimeException` hoặc `IllegalArgumentException` cho các lỗi nghiệp vụ đặc thù (như trùng số điện thoại, trùng CCCD) khiến cho tầng gọi API không phân biệt được lỗi nào là lỗi hệ thống (như sập DB) và lỗi nào là lỗi nghiệp vụ (như dữ liệu không hợp lệ).
4. **Không có cơ chế Logging chuẩn hóa (Console Logging Smell):**
   - Việc dùng `System.out.println` làm giảm hiệu năng hệ thống khi ghi ra console đồng bộ, đồng thời không thể lọc log theo mức độ nghiêm trọng (INFO, DEBUG, WARN, ERROR) và không tích hợp được với các hệ thống thu thập log tập trung (như ELK Stack, Splunk).

---

## 2. BẢNG SO SÁNH TRƯỚC VÀ SAU REFACTOR (BEFORE VS AFTER REFACTORING)

| Chỉ tiêu so sánh | Trước khi Refactor (Bài 03) | Sau khi Refactor (Bài 05) |
| :--- | :--- | :--- |
| **Tách biệt Validation** | Logic kiểm tra định dạng viết thủ công, rải rác bên trong Service Layer. | Sử dụng **JSR-380 Bean Validation** (`@NotBlank`, `@Email`, `@Pattern`) trực tiếp trên DTO. Kích hoạt tự động bằng `@Valid` ở Controller. |
| **Xử lý ngoại lệ (Exception Handling)** | Sử dụng các khối `try-catch` lồng nhau thủ công ở từng hàm trong Controller. | Loại bỏ hoàn toàn try-catch trong Controller. Sử dụng **Global Exception Handler** (`@RestControllerAdvice`) để tập trung hóa xử lý lỗi. |
| **Loại Ngoại Lệ (Exception Types)** | Sử dụng ngoại lệ có sẵn chung chung (`RuntimeException`, `IllegalArgumentException`). | Thiết kế các **Custom Business Exceptions** cụ thể (`EkycException`, `DuplicateResourceException`). |
| **Phản hồi lỗi API (API Error Response)** | Tự build thủ công một đối tượng `Map<String, Object>` cho mỗi lỗi. | Chuẩn hóa cấu trúc JSON thông qua DTO `ErrorResponse` duy nhất có kèm thông tin chi tiết của từng trường (`details`). |
| **Ghi nhận nhật ký (Logging)** | Sử dụng `System.out.println` vô tổ chức, không phân cấp độ log. | Sử dụng **SLF4J Logger** chuẩn hóa với các cấp độ `info()`, `warn()`, `debug()`, `error()`. |
| **Nguyên lý SOLID** | Vi phạm nguyên lý SRP nghiêm trọng ở cả Controller và Service. | Tuân thủ nguyên lý **SRP** (Controller chỉ điều phối, Service chỉ làm nghiệp vụ, Handler chỉ xử lý lỗi). |

---

## 3. LỢI ÍCH ĐẠT ĐƯỢC SAU REFACTOR

### 3.1. Tính dễ bảo trì (Maintainability)
- Khi ngân hàng thay đổi quy tắc kiểm tra số điện thoại (ví dụ chấp nhận thêm đầu số mới), chúng ta chỉ cần cập nhật biểu thức chính quy (Regex) ở Annotation `@Pattern` trong DTO `RegistrationRequest` mà không cần sửa đổi bất kỳ dòng mã nào trong logic nghiệp vụ của `EkycRegistrationServiceImpl`.
- Việc thêm các API endpoint mới không đòi hỏi viết lại khối try-catch lỗi. Bất kỳ ngoại lệ nào ném ra trong hệ thống đều sẽ tự động đi qua `GlobalExceptionHandler` để chuyển hóa thành JSON chuẩn.

### 3.2. Tính dễ kiểm thử (Testability)
- Do logic validation và logic nghiệp vụ được phân tách rõ ràng, việc viết các Unit Test với Mockito cho Service trở nên tập trung hơn. Tester có thể test luồng nghiệp vụ lưu DB mà không bị vướng bởi các điều kiện validate chuỗi đầu vào.

### 3.3. Trải nghiệm nhà phát triển tích hợp (Client Developer Experience)
- Phản hồi lỗi API có cấu trúc rõ ràng giúp cho lập trình viên Front-End (Mobile App) dễ dàng bắt lỗi và hiển thị thông báo thân thiện lên ứng dụng cho người dùng cuối. 
- Ví dụ, khi người dùng nhập sai cả SĐT và Email, API sẽ trả về danh sách chi tiết lỗi của cả hai trường cùng lúc thay vì báo lỗi từng trường một, giúp giảm số lần gọi API thừa.
