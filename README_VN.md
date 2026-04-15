[English Edition](README.md)

# Fake DeepL API & Integration Best Practices

## 1. Thông tin định danh (Identity)
*   **Tên dự án:** `fake-deepl-api`
*   **Mô tả:** Hệ thống Mock Server giả lập DeepL API và bộ hướng dẫn thiết kế tích hợp API bên thứ ba (Third-party API Integration).
*   **Nói rõ:** Dùng để tạo môi trường giả lập giúp phát triển và kiểm thử các kịch bản tích hợp API ngoại vi mà không cần phụ thuộc vào Service thật.
*   **Nhấn mạnh:** Dự án tập trung vào **Best Practices** và hướng tới **Production-oriented** trong việc thiết kế HTTP Client.

## 2. Overview (Tổng quan)
Repository này đóng vai trò là một "Blueprint" cho việc tích hợp hệ thống ngoại vi. Thay vì chỉ gọi API một cách đơn thuần, dự án trình bày cách xây dựng một lớp Integration bền bỉ (resilient) và dễ bảo trì.
*   **Công nghệ sử dụng:** Spring Boot 3.x/4.x (Java 21), RestTemplate, WebClient.
*   **Phạm vi:** Tập trung vào DeepL API (Dịch thuật), xử lý các vấn đề thực tế như Timeout, Gateway Error, và Rate Limiting.

## 3. Objectives (Mục tiêu kỹ thuật)
Dự án này giúp người đọc đạt được các kỹ năng:
*   **Thiết kế Integration:** Cách tách biệt Client logic khỏi Business logic.
*   **So sánh Blocking vs Non-blocking:** Hiểu thực tế sự khác biệt giữa RestTemplate và WebClient qua các kịch bản Mock.
*   **Xử lý lỗi external API:** Chiến lược mapping lỗi kỹ thuật (HTTP 4xx/5xx) thành lỗi nghiệp vụ.
*   **Viết code dễ maintain:** Áp dụng Clean Code và SOLID vào tầng Integration.

## 4. Architecture (Kiến trúc)
### 4.1 Flow tổng thể
`Controller` (Input) → `Service` (Business Logic) → `Client Interface` (Abstraction) → `Implementation` (RestTemplate/WebClient) → `External API` (Fake DeepL)

### 4.2 Mô tả các thành phần chính
*   **Service layer:** Chỉ quan tâm đến kết quả dịch thuật, không quan tâm đến giao thức HTTP.
*   **Client abstraction:** Một interface định nghĩa các phương thức giao tiếp (ví dụ: `DeepLClient`).
*   **Implementation:** Hai bộ triển khai riêng biệt sử dụng RestTemplate (Blocking) và WebClient (Reactive).
*   **DTO/Config/Exception:** Các thành phần hỗ trợ việc truyền tải dữ liệu và quản lý lỗi tập trung.

## 5. Design Considerations (Quyết định thiết kế)
Tại sao code được viết như vậy?
*   **Separation of Concerns:** Tách biệt cấu hình (Connection pool, Timeout) khỏi logic gọi API.
*   **Interface-based design:** Cho phép hoán đổi giữa RestTemplate và WebClient mà không phải sửa lại Service.
*   **Error handling strategy:** Sử dụng `ResponseErrorHandler` hoặc `onStatus` để xử lý lỗi ngay tại tầng Client.
*   **Configuration management:** Mọi thông số (URL, Key, Timeout) đều được externalize qua `application.yml`.

## 6. So sánh kỹ thuật (RestTemplate vs WebClient)

| Đặc tính | RestTemplate | WebClient |
| :--- | :--- | :--- |
| **Mô hình** | Blocking (1 thread per request) | Non-blocking (Event Loop) |
| **Performance** | Thấp khi xử lý hàng nghìn request đồng thời | Rất cao, tiết kiệm RAM/CPU |
| **Độ phức tạp** | Thấp, dễ debug | Cao, cần hiểu về Project Reactor |
| **Recommendation** | Bảo trì dự án cũ (Legacy) | Ưu tiên cho dự án mới (Production-ready) |

**Khuyên dùng:** WebClient cho các dự án mới hoặc yêu cầu hiệu năng cao. RestTemplate chỉ dùng cho các dự án legacy hoặc task đơn giản.

## 7. Configuration (Cấu hình)
Ví dụ trong `application.yaml`:
```yaml
deepl:
  api:
    url: http://localhost:8080/v2
    key: ${DEEPL_AUTH_KEY:your-mock-key}
    connect-timeout: 5000ms
    read-timeout: 10000ms
```

## 8. API Usage (Cách dùng)
Hệ thống cung cấp các endpoint giả lập tại `FakeDeepLController`:
*   **Dịch thuật thành công:** `POST /v2/translate`
*   **Giả lập Lỗi:**
    *   `POST /mock/429`: Too Many Requests
    *   `POST /mock/504`: Gateway Timeout
    *   `POST /mock/connect-timeout`: Giả lập lỗi Timeout (sleep 30s)

## 9. Error Handling Strategy
*   **Mapping:** Chuyển đổi HTTP Status Code sang Custom Business Exception (ví dụ: `DeepLApiException`).
*   **Nguyên tắc:** 
    *   Không lồng logic xử lý lỗi phức tạp trong Service.
    *   Tách biệt logic parse error body của external API ra một method riêng.
    *   Phân loại rõ lỗi có thể Retry (5xx, 429) và lỗi không thể Retry (4xx).

## 10. Code Style Principles
*   **Readability over cleverness:** Code tường minh, dễ hiểu cho người mới.
*   **Không nested logic:** Sử dụng Guard Clauses để code phẳng hơn.
*   **Tách concern rõ ràng:** Mỗi class chỉ làm đúng một việc (Single Responsibility).
*   **Naming:** Đặt tên theo ngôn ngữ nghiệp vụ của DeepL (Translation, Billing, SourceLang).

## 11. Limitations (Giới hạn)
Đây là phiên bản hướng dẫn core, nên chưa bao gồm:
*   Cơ chế **Retry** tự động.
*   **Circuit Breaker** (Ngắt mạch khi API lỗi hàng loạt).
*   **Caching** kết quả dịch để tối ưu chi phí.

## 12. Possible Extensions (Hướng mở rộng)
*   Tích hợp **Resilience4j** để xử lý Retry và Circuit Breaker.
*   Sử dụng **Spring Cache** với Redis.
*   Thêm **Micrometer Metrics** để theo dõi tỷ lệ lỗi của API.

## 13. Target Audience
*   Backend Developers muốn nâng cấp kỹ năng Integration.
*   Spring Boot Developers cần môi trường test API bên thứ ba.
*   Người học muốn tìm hiểu sự khác biệt thực tế giữa Blocking và Reactive.

## 14. References (Tài liệu tham khảo)
*   **Official DeepL API Docs:** [Request Translation Reference](https://developers.deepl.com/api-reference/translate/request-translation)

## 15. License
MIT License
