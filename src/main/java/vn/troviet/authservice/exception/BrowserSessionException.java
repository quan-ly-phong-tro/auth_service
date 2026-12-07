package vn.troviet.authservice.exception;

import vn.troviet.authservice.enums.ErrorCode;

public final class BrowserSessionException extends BusinessException {

    public BrowserSessionException(ErrorCode errorCode) {
        super(errorCode);
    }
}
