package com.aizuda.easy.retry.client.job.core.client;

import com.aizuda.easy.retry.client.job.core.cache.ThreadPoolCache;
import com.aizuda.easy.retry.client.model.DispatchJobDTO;
import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.common.core.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-27 16:33
 */
@RestController
@RequestMapping("/job")
@Slf4j
public class JobEndPoint {

    @PostMapping("/dispatch/v1")
    public Result<DispatchJobDTO> dispatchJob(@RequestBody @Validated DispatchJobDTO dispatchJob) {

        // 创建可执行的任务
        ThreadPoolCache.createThreadPool(dispatchJob.getTaskId(), dispatchJob.getParallelNum());

        return new Result<>();
    }

    @PostMapping("/interrupt/v1")
    public Result<Boolean> dispatchJob(@RequestBody @Validated InterruptJobDTO interruptJob) {

        return new Result<>(Boolean.TRUE);
    }
}
