package com.aizuda.snailjob.client.solon.plugin.scan;

import com.aizuda.snailjob.client.common.Lifecycle;
import com.aizuda.snailjob.client.common.cache.EndPointInfoCache;
import com.aizuda.snailjob.client.common.exception.SnailJobClientException;
import com.aizuda.snailjob.client.common.rpc.supports.scan.EndPointInfo;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.noear.solon.annotation.Component;


/**
 * @author opensnail
 * @date 2024-04-11 22:57:03
 * @since 3.3.0
 */
@Component
@RequiredArgsConstructor
public class SnailEndPointRegistrar implements Lifecycle {
    private final SnailEndPointScanner snailEndPointScanner;

    @Override
    public void start() {
        List<EndPointInfo> endPointInfos = snailEndPointScanner.doScan();
        for (EndPointInfo endPointInfo : endPointInfos) {
            if (EndPointInfoCache.isExisted(endPointInfo.getPath(), endPointInfo.getRequestMethod())) {
                throw new SnailJobClientException("Duplicate endpoint path: {}", endPointInfo.getPath());
            }

            EndPointInfoCache.put(endPointInfo);
        }

    }

    @Override
    public void close() {

    }
}
