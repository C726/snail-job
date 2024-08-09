package com.aizuda.snailjob.common.log.lang;

import cn.hutool.core.exceptions.UtilException;

//import java.io.Serial;
import java.io.Serializable;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * @author xiaowoniu
 * @date 2024-01-31 23:32:15
 * @since 2.6.0
 */
public class StackWalkerCaller implements Caller, Serializable {
    // @Serial
    private static final long serialVersionUID = 1L;

    private static final int OFFSET = 2;

    @Override
    public Class<?> getCallerCaller() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        if (stackTrace.length >= OFFSET + 2) {
            String className = stackTrace[OFFSET + 1].getClassName();
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException e) {
                throw new UtilException(e, "[%s] not found!", className);
            }
        } else {
            throw new UtilException("Caller's caller not found!");
        }
    }

}
