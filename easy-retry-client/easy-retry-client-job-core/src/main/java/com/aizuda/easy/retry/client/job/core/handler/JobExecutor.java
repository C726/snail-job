package com.aizuda.easy.retry.client.job.core.handler;

import com.aizuda.easy.retry.client.job.core.dto.ExecuteResult;
import com.aizuda.easy.retry.client.job.core.dto.JobContext;

/**
 * job执行者
 *
 * @author: www.byteblogs.com
 * @date : 2023-09-27 09:38
 * @since 2.4.0
 */
public interface JobExecutor {

    ExecuteResult jobExecute(JobContext jobContext);

}
