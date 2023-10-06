package com.aizuda.easy.retry.server.job.task.handler.executor;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.client.model.request.DispatchJobRequest;
import com.aizuda.easy.retry.common.core.enums.StatusEnum;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.common.core.log.LogUtils;
import com.aizuda.easy.retry.common.core.model.Result;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.client.RequestBuilder;
import com.aizuda.easy.retry.server.common.client.RpcClient;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobExecutorResultDTO;
import com.aizuda.easy.retry.server.job.task.dto.JobLogDTO;
import com.aizuda.easy.retry.server.job.task.dto.RealJobExecutorDTO;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.Job;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.rholder.retry.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author www.byteblogs.com
 * @date 2023-10-06 16:42:08
 * @since 2.4.0
 */
@Component(ActorGenerator.REAL_JOB_EXECUTOR_ACTOR)
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class RealJobExecutorActor extends AbstractActor {

    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;

    @Override
    public Receive createReceive() {
        return receiveBuilder().match(RealJobExecutorDTO.class, realJobExecutorDTO -> {
            try {
                doExecute(realJobExecutorDTO);
            } catch (Exception e) {
                log.error("请求客户端发生异常", e);
            }
        }).build();
    }

    private void doExecute(RealJobExecutorDTO realJobExecutorDTO) {
        // 检查客户端是否存在
        RegisterNodeInfo registerNodeInfo = CacheRegisterTable.getServerNode(realJobExecutorDTO.getGroupName(), realJobExecutorDTO.getClientId());
        if (Objects.isNull(registerNodeInfo)) {
            taskExecuteFailure(realJobExecutorDTO, "无可执行的客户端");
            return;
        }

        JobLogDTO jobLogDTO = JobTaskConverter.INSTANCE.toJobLogDTO(realJobExecutorDTO);
        DispatchJobRequest dispatchJobRequest = JobTaskConverter.INSTANCE.toDispatchJobRequest(realJobExecutorDTO);

        // 构建重试组件
        Retryer<Result<Boolean>> retryer = buildResultRetryer(realJobExecutorDTO);

        try {
            // 构建请求客户端对象
            RpcClient rpcClient = buildRpcClient(registerNodeInfo);
            Result<Boolean> dispatch = retryer.call(() -> rpcClient.dispatch(dispatchJobRequest));
            if (dispatch.getStatus() == StatusEnum.YES.getStatus() && Objects.equals(dispatch.getData(), Boolean.TRUE)) {
                jobLogDTO.setMessage("任务调度成功");
            } else {
                jobLogDTO.setMessage("任务调度失败.原因:" + dispatch.getMessage());
            }

            ActorRef actorRef = ActorGenerator.jobLogActor();
            actorRef.tell(jobLogDTO, actorRef);
        } catch (Exception e) {
            log.error("调用客户端失败.", e);
            Throwable throwable = e;
            if (e.getClass().isAssignableFrom(RetryException.class)) {
                RetryException re = (RetryException) e;
                throwable = re.getLastFailedAttempt().getExceptionCause();
                taskExecuteFailure(realJobExecutorDTO, throwable.getMessage());
            }
        }

    }

    private Retryer<Result<Boolean>> buildResultRetryer(RealJobExecutorDTO realJobExecutorDTO) {
        Retryer<Result<Boolean>> retryer = RetryerBuilder.<Result<Boolean>>newBuilder()
                .retryIfException(throwable -> true)
                .withStopStrategy(StopStrategies.stopAfterAttempt(realJobExecutorDTO.getMaxRetryTimes()))
                .withWaitStrategy(WaitStrategies.fixedWait(realJobExecutorDTO.getRetryInterval(), TimeUnit.SECONDS))
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        if (attempt.hasException()) {
                            LogUtils.error(log, "任务调度失败. taskInstanceId:[{}] count:[{}]",
                                    realJobExecutorDTO.getTaskInstanceId(), attempt.getAttemptNumber(), attempt.getExceptionCause());
                            JobTaskInstance jobTaskInstance = new JobTaskInstance();
                            jobTaskInstance.setRetryCount((int) attempt.getAttemptNumber());
                            jobTaskInstanceMapper.updateById(jobTaskInstance);
                        }
                    }
                })
                .build();
        return retryer;
    }

    private RpcClient buildRpcClient(RegisterNodeInfo registerNodeInfo) {
        RpcClient rpcClient = RequestBuilder.<RpcClient, Result>newBuilder()
                .hostPort(registerNodeInfo.getHostPort())
                .groupName(registerNodeInfo.getGroupName())
                .hostId(registerNodeInfo.getHostId())
                .hostIp(registerNodeInfo.getHostIp())
                .contextPath(registerNodeInfo.getContextPath())
                .client(RpcClient.class)
                .build();
        return rpcClient;
    }

    private static void taskExecuteFailure(RealJobExecutorDTO realJobExecutorDTO, String message) {
        ActorRef actorRef = ActorGenerator.jobTaskExecutorResultActor();
        JobExecutorResultDTO jobExecutorResultDTO = new JobExecutorResultDTO();
        jobExecutorResultDTO.setTaskInstanceIds(Collections.singletonList(realJobExecutorDTO.getTaskInstanceId()));
        jobExecutorResultDTO.setJobId(realJobExecutorDTO.getJobId());
        jobExecutorResultDTO.setTaskId(realJobExecutorDTO.getTaskId());
        jobExecutorResultDTO.setTaskStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
        jobExecutorResultDTO.setMessage("中断任务失败.原因: " + message);
        actorRef.tell(jobExecutorResultDTO, actorRef);
    }
}
