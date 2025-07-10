package com.aizuda.snailjob.client.demo.controller;

import org.noear.solon.annotation.Controller;
import org.noear.solon.annotation.Inject;
import org.noear.solon.annotation.Mapping;

@Controller
public class RetryController {
    @Inject
    private RetryService retryService;

    @Mapping("/snail-job/retry")
    public String retry() {

        retryService.retry("test");
        return  "hello word";
    }
}