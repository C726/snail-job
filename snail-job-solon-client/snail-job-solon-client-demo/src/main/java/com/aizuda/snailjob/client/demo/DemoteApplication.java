package com.aizuda.snailjob.client.demo;


import org.noear.solon.Solon;
import org.noear.solon.annotation.SolonMain;


/**
 * @author zc
 */
@SolonMain
public class DemoteApplication {


    public static void main(String[] args) {
        long s = System.currentTimeMillis();
        Solon.start(DemoteApplication.class, args);
        System.out.println(Solon.cfg().env());
        long s1 = System.currentTimeMillis();
        System.out.println("启动耗时："+((s1-s) / 1000)+" s");

    }


}
