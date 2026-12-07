package vn.troviet.authservice.exception;

import vn.troviet.authservice.enums.ErrorCode;

public final class TenantProvisioningException extends BusinessException {

    public TenantProvisioningException(ErrorCode errorCode) {
        super(errorCode);
    }
}
