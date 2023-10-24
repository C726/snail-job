package com.example.easy.retry.demp.service;

import com.aizuda.easy.retry.client.core.annotation.Retryable;
import com.aizuda.easy.retry.client.core.retryer.RetryType;
import org.springframework.stereotype.Service;

@Service
public class LocalRetryServiceImpl implements LocalRetryService {

    @Override
    //@Retryable(scene = "localRetry", retryStrategy = RetryType.ONLY_REMOTE, async = false)
    public String localRetry() {
        System.out.println("local retry 方法开始执行");
        //double i = 1 / 0;
        return "SUCCESS";
    }
}
