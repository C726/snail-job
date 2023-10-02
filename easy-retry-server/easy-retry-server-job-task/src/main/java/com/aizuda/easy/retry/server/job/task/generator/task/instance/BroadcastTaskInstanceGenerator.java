package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.MessageFormat;
import java.util.Set;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 21:25:08
 * @since 2.4.0
 */
@Component
@Slf4j
public class BroadcastTaskInstanceGenerator implements JobTaskInstanceGenerator{

    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.BROADCAST;
    }

    @Override
    @Transactional
    public void generate(JobTaskInstanceGenerateContext context) {
        Set<RegisterNodeInfo> serverNodes = CacheRegisterTable.getServerNodeSet(context.getGroupName());
        if (CollectionUtils.isEmpty(serverNodes)) {
            log.error("无可执行的客户端信息. jobId:[{}]", context.getJobId());
            return;
        }

        for (RegisterNodeInfo serverNode : serverNodes) {
            JobTaskInstance jobTaskInstance = JobTaskConverter.INSTANCE.toJobTaskInstance(context);
            jobTaskInstance.setClientId(serverNode.getHostId());
            Assert.isTrue(1 == jobTaskInstanceMapper.insert(jobTaskInstance), () -> new EasyRetryServerException("新增任务实例失败"));
        }

    }

    @Override
    public void interrupt(InterruptJobContext cancelJobDTO) {

    }
}
