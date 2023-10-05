package com.aizuda.easy.retry.client.job.core.client;

import com.aizuda.easy.retry.client.common.proxy.RequestBuilder;
import com.aizuda.easy.retry.client.job.core.cache.JobExecutorInfoCache;
import com.aizuda.easy.retry.client.job.core.cache.ThreadPoolCache;
import com.aizuda.easy.retry.client.model.ExecuteResult;
import com.aizuda.easy.retry.client.job.core.dto.JobContext;
import com.aizuda.easy.retry.client.job.core.dto.JobExecutorInfo;
import com.aizuda.easy.retry.client.model.request.DispatchJobRequest;
import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.client.model.request.DispatchJobResultRequest;
import com.aizuda.easy.retry.common.core.enums.StatusEnum;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.common.core.log.LogUtils;
import com.aizuda.easy.retry.common.core.model.NettyResult;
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

import java.util.Objects;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-27 16:33
 */
@RestController
@RequestMapping("/job")
@Slf4j
public class JobEndPoint {

    private static final JobNettyClient CLIENT = RequestBuilder.<JobNettyClient, NettyResult>newBuilder()
            .client(JobNettyClient.class)
            .callback(nettyResult -> LogUtils.info(log, "Data report successfully requestId:[{}]", nettyResult.getRequestId())).build();


    @PostMapping("/dispatch/v1")
    public Result<Boolean> dispatchJob(@RequestBody @Validated DispatchJobRequest dispatchJob) {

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
                log.info("任务执行成功 [{}]", JsonUtil.toJsonString(result));
                DispatchJobResultRequest dispatchJobRequest = new DispatchJobResultRequest();
                if (result.getStatus() == StatusEnum.NO.getStatus()) {
                    dispatchJobRequest.setTaskStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
                } else {
                    dispatchJobRequest.setTaskStatus(TaskStatusEnum.PROCESSED_SUCCESS.getStatus());
                }

                dispatchJobRequest.setTaskId(dispatchJob.getTaskId());
                dispatchJobRequest.setGroupName(dispatchJob.getGroupName());
                dispatchJobRequest.setJobId(dispatchJob.getJobId());
                dispatchJobRequest.setTaskInstanceId(dispatchJob.getTaskInstanceId());
                dispatchJobRequest.setTaskInstanceType(dispatchJob.getTaskInstanceType());
                dispatchJobRequest.setExecuteResult(result);
                CLIENT.dispatchResult(dispatchJobRequest);
            }

            @Override
            public void onFailure(Throwable t) {
                // 上报执行失败
                log.error("任务执行失败", t);
                DispatchJobResultRequest dispatchJobRequest = new DispatchJobResultRequest();
                dispatchJobRequest.setTaskId(dispatchJob.getTaskId());
                dispatchJobRequest.setGroupName(dispatchJob.getGroupName());
                dispatchJobRequest.setJobId(dispatchJob.getJobId());
                dispatchJobRequest.setTaskInstanceId(dispatchJob.getTaskInstanceId());
                dispatchJobRequest.setTaskStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
                dispatchJobRequest.setTaskInstanceType(dispatchJob.getTaskInstanceType());
                dispatchJobRequest.setExecuteResult(ExecuteResult.failure(null, t.getMessage()));
                CLIENT.dispatchResult(dispatchJobRequest);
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
