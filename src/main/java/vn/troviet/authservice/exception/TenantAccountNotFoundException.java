package vn.troviet.authservice.exception;

import vn.troviet.authservice.enums.ErrorCode;

public class TenantAccountNotFoundException extends BusinessException {

    public TenantAccountNotFoundException() {
        super(ErrorCode.TENANT_NOT_FOUND);
    }
}
