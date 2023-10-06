package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.common.handler.ClientNodeAllocateHandler;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.Job;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 12:59:53
 * @since 2.4.0
 */
@Component
@Slf4j
public class ClusterTaskInstanceGenerator extends AbstractJobTaskInstanceGenerator {

    @Autowired
    protected ClientNodeAllocateHandler clientNodeAllocateHandler;
    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;
    @Autowired
    private JobMapper jobMapper;

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.CLUSTER;
    }

    @Override
    public void doGenerate(JobTaskInstanceGenerateContext context) {
        // 生成可执行任务
        RegisterNodeInfo serverNode = clientNodeAllocateHandler.getServerNode(context.getGroupName());
        if (Objects.isNull(serverNode)) {
            log.error("无可执行的客户端信息. jobId:[{}]", context.getJobId());
            return;
        }

        Job job = jobMapper.selectById(context.getJobId());

        // 新增任务实例
        JobTaskInstance jobTaskInstance = JobTaskConverter.INSTANCE.toJobTaskInstance(context);
        jobTaskInstance.setClientId(serverNode.getHostId());
        jobTaskInstance.setArgsType(job.getArgsType());
        jobTaskInstance.setArgsStr(job.getArgsStr());
        jobTaskInstance.setExtAttrs(job.getExtAttrs());
        jobTaskInstance.setResultMessage(Optional.ofNullable(jobTaskInstance.getResultMessage()).orElse(StrUtil.EMPTY));
        Assert.isTrue(1 == jobTaskInstanceMapper.insert(jobTaskInstance), () -> new EasyRetryServerException("新增任务实例失败"));
    }

}
