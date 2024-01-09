package com.example.easyretrytest.job;

import com.aizuda.easy.retry.client.job.core.annotation.JobExecutor;
import com.aizuda.easy.retry.client.job.core.dto.JobArgs;
import com.aizuda.easy.retry.client.model.ExecuteResult;
import com.aizuda.easy.retry.common.log.EasyRetryLog;
import org.springframework.stereotype.Component;

@Component
public class TestAnnoJobExecutor {

    @JobExecutor(name = "testJobExecutor")
    public ExecuteResult jobExecute(JobArgs jobArgs) {

        for (int i = 0; i < 10; i++) {
            EasyRetryLog.LOCAL.info("======" + i);
            EasyRetryLog.REMOTE.info("======" + i);
        }
        return ExecuteResult.success("测试成功");
    }
}
