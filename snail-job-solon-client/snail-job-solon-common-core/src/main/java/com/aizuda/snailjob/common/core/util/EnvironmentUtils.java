package com.aizuda.snailjob.common.core.util;



import java.util.Objects;
import org.noear.solon.Solon;

/**
 * 获取环境信息
 *
 * @author: opensnail
 * @date : 2021-12-01 14:27
 */
public class EnvironmentUtils {
    public static final String DEFAULT_ENV = "default ";

    /**
     * 获取日志状态
     *
     * @return
     */
    public static Boolean getLogStatus() {
            return  Solon.cfg().getBool("snail.job.log.status",true);
      }

    /**
     * 获取环境
     *
     * @return DEV、FAT、UAT、PROD
     */
    public static String getActiveProfile() {

     String   environment =  Solon.cfg().env();
        if (Objects.isNull(environment)) {
            return DEFAULT_ENV;
        }
       return environment;
    }

}
