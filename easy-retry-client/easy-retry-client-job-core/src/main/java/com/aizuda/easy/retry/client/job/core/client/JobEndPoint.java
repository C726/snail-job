package com.aizuda.easy.retry.client.job.core.client;

import com.aizuda.easy.retry.client.job.core.cache.JobExecutorInfoCache;
import com.aizuda.easy.retry.client.job.core.cache.ThreadPoolCache;
import com.aizuda.easy.retry.client.job.core.dto.ExecuteResult;
import com.aizuda.easy.retry.client.job.core.dto.JobContext;
import com.aizuda.easy.retry.client.job.core.dto.JobExecutorInfo;
import com.aizuda.easy.retry.client.model.DispatchJobDTO;
import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import com.aizuda.easy.retry.common.core.model.Result;
import com.aizuda.easy.retry.common.core.util.JsonUtil;
import com.google.common.util.concurrent.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ReflectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-27 16:33
 */
@RestController
@RequestMapping("/job")
@Slf4j
public class JobEndPoint {
    @PostMapping("/dispatch/v1")
    public Result<Boolean> dispatchJob(@RequestBody @Validated DispatchJobDTO dispatchJob) {

        // 创建可执行的任务
        ThreadPoolExecutor threadPool = ThreadPoolCache.createThreadPool(dispatchJob.getTaskId(), dispatchJob.getParallelNum());

        ListeningExecutorService decorator = MoreExecutors.listeningDecorator(threadPool);

        JobContext jobContext = new JobContext();
        jobContext.setJobId(dispatchJob.getJobId());
        jobContext.setTaskId(dispatchJob.getTaskId());
        jobContext.setGroupName(dispatchJob.getGroupName());

        String executorName = dispatchJob.getExecutorName();
        JobExecutorInfo jobExecutorInfo = JobExecutorInfoCache.get(executorName);

        // 执行任务
        ListenableFuture<ExecuteResult> submit = decorator.submit(() -> {
            return (ExecuteResult) ReflectionUtils.invokeMethod(jobExecutorInfo.getMethod(), jobExecutorInfo.getExecutor(), jobContext);
        });

        Futures.addCallback(submit, new FutureCallback<ExecuteResult>() {
            @Override
            public void onSuccess(ExecuteResult result) {
                // 上报执行成功
                log.error("任务执行成功 [{}]", JsonUtil.toJsonString(result));
            }

            @Override
            public void onFailure(Throwable t) {
                // 上报执行失败
                log.error("任务执行失败", t);
            }
        }, threadPool);


        return new Result<>(Boolean.TRUE);
    }

    @PostMapping("/interrupt/v1")
    public Result<Boolean> dispatchJob(@RequestBody @Validated InterruptJobDTO interruptJob) {
        ThreadPoolExecutor threadPool = ThreadPoolCache.getThreadPool(interruptJob.getTaskId());
        if (Objects.isNull(threadPool) || threadPool.isShutdown() || threadPool.isTerminated()) {
            return new Result<>(Boolean.TRUE);
        }

        if (threadPool.isTerminating()) {
            return new Result<>(Boolean.FALSE);
        }

        threadPool.shutdownNow();
        return new Result<>(threadPool.isShutdown() || threadPool.isTerminated());
    }
}
