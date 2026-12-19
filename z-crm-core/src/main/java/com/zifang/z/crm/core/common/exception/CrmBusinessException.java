package com.zifang.z.crm.core.common.exception;

import com.zifang.util.core.meta.ResultCode;

/**
 * 业务异常（携带业务错误码，由 web 层统一 Advisor 透传提示）。
 */
public class CrmBusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer code;

    public CrmBusinessException(String message) {
        super(message);
        this.code = ResultCode.PARAM_VALID_ERROR.getCode();
    }

    public CrmBusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public CrmBusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public Integer getCode() {
        return code;
    }
}
