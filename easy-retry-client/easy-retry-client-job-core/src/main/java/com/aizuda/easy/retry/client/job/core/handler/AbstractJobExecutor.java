package com.aizuda.easy.retry.client.job.core.handler;

import com.aizuda.easy.retry.client.job.core.IJobExecutor;
import com.aizuda.easy.retry.client.job.core.cache.JobExecutorInfoCache;
import com.aizuda.easy.retry.client.job.core.cache.ThreadPoolCache;
import com.aizuda.easy.retry.client.job.core.dto.JobExecutorInfo;
import com.aizuda.easy.retry.client.model.ExecuteResult;
import com.aizuda.easy.retry.client.job.core.dto.JobContext;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import org.springframework.util.ReflectionUtils;

import java.util.concurrent.DelayQueue;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 广播模式
 *
 * @author: www.byteblogs.com
 * @date : 2023-09-27 09:48
 * @since 2.4.0
 */
abstract class AbstractJobExecutor implements IJobExecutor {

    DelayQueue<Integer> delayQueue = new DelayQueue<Integer>();

    @Override
    public ExecuteResult jobExecute(JobContext jobContext) {

        // 创建可执行的任务
        ThreadPoolExecutor threadPool = ThreadPoolCache.createThreadPool(jobContext.getTaskId(), jobContext.getParallelNum());
        ListeningExecutorService decorator = MoreExecutors.listeningDecorator(threadPool);

        // 执行任务
        ListenableFuture<ExecuteResult> submit = decorator.submit(() -> doJobExecute(jobContext));
        Futures.addCallback(submit, new JobExecutorFutureCallback(jobContext), decorator);

        delayQueue.
        return null;
    }

    protected abstract ExecuteResult doJobExecute(JobContext jobContext);

}
