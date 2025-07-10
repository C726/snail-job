package com.aizuda.snailjob.client.demo.controller;


import com.aizuda.snailjob.client.core.annotation.Retryable;
import com.aizuda.snailjob.client.core.retryer.RetryType;
import org.noear.solon.annotation.Component;

@Component
public class RetryService {


    @Retryable(scene = "test_sj_retry", retryStrategy = RetryType.LOCAL_REMOTE)
    public void retry(String s) {
        System.out.println(s);
        double i = 1 / 0;
    }
}