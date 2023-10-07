package com.aizuda.easy.retry.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-26 14:26
 */
@AllArgsConstructor
@Getter
public enum JobTaskBatchStatusEnum {

    /**
     * 待处理
     */
    WAITING(1),

    /**
     * 运行中
     */
    RUNNING(5),

    /**
     * 处理成功
     */
    SUCCESS(10),

    /**
     * 处理失败
     */
    FAIL(15),

    /**
     * 任务停止
     */
    STOP(20),

    /**
     * 取消
     */
    CANCEL(25),
    ;

    private final int status;


}
