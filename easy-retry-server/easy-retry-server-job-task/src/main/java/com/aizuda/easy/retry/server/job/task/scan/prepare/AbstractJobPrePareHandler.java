package com.aizuda.easy.retry.server.job.task.scan.prepare;

import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.job.task.dto.JobTaskPrepareDTO;

import java.util.Objects;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 09:57:55
 * @since 2.4.0
 */
public abstract class AbstractJobPrePareHandler implements JobPrePareHandler {

    @Override
    public void handler(JobTaskPrepareDTO jobPrepareDTO) {

        doHandler(jobPrepareDTO);
    }

    protected abstract void doHandler(JobTaskPrepareDTO jobPrepareDTO);
}
