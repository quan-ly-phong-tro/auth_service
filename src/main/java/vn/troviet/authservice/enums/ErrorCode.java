package vn.troviet.authservice.enums;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Email, số điện thoại hoặc mật khẩu không đúng."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."),
    CROSS_ORIGIN_SESSION_REQUEST(HttpStatus.FORBIDDEN, "Yêu cầu phiên đăng nhập phải đến từ TrọViệt."),
    INVALID_TENANT_PASSWORD(HttpStatus.BAD_REQUEST, "Mật khẩu tài khoản khách thuê vượt quá 72 byte UTF-8."),
    TENANT_EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email đã được sử dụng. Hãy chọn email khác."),
    TENANT_PHONE_ALREADY_EXISTS(HttpStatus.CONFLICT, "Số điện thoại đã được sử dụng cho tài khoản khác."),
    INVALID_ACCOUNT_PHONE(HttpStatus.BAD_REQUEST, "Số điện thoại đăng nhập không hợp lệ."),
    TENANT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản khách thuê."),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Dữ liệu yêu cầu không hợp lệ."),
    REQUEST_REJECTED(HttpStatus.BAD_REQUEST, "Yêu cầu không thể được xử lý."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Đã xảy ra lỗi hệ thống.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}
