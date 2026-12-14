package com.nguyenquyen.ticketpro.ddd.controller.model.enums;

/**
 * Mã trạng thái phản hồi HTTP/API dùng chung cho ResultUtil.
 */
public enum ResultCode {

    SUCCESS(200, "Thành công"),
    PARAMS_ERROR(400, "Tham số không hợp lệ"),
    UNAUTHORIZED(401, "Vui lòng đăng nhập để tiếp tục"),
    FORBIDDEN(403, "Bạn không có quyền truy cập"),
    NOT_FOUND(404, "Không tìm thấy dữ liệu"),
    ERROR(500, "Lỗi hệ thống, vui lòng thử lại sau"),
    RATE_LIMIT_ERROR(429, "Truy cập quá thường xuyên, vui lòng thử lại sau");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer code() {
        return this.code;
    }

    public String message() {
        return this.message;
    }
}
