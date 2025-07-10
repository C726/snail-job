package com.aizuda.snailjob.client.common.properties;

/**
 * @author zc
 * 依赖框架 所需要的的
 */

public interface SnailServerInfoService {

    /**
     *  获取服务端口号
     * @return
     */
   Integer   getPort();

   SnailJobProperties getSnailJobProperties();
}
