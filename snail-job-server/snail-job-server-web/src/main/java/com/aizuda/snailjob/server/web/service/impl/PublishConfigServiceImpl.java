package com.aizuda.snailjob.server.web.service.impl;

import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.request.PublishConfigQueryVO;
import com.aizuda.snailjob.server.web.model.request.PublishConfigRequestVO;
import com.aizuda.snailjob.server.web.model.response.PublishConfigResponseVO;
import com.aizuda.snailjob.server.web.service.PublishConfigService;
import com.aizuda.snailjob.template.datasource.persistence.mapper.PublishConfigMapper;
import com.aizuda.snailjob.template.datasource.persistence.po.PublishConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 发布配置
 * </p>
 *
 * @author opensnail
 * @date 2024-12-22
 */
@Service
@RequiredArgsConstructor
public class PublishConfigServiceImpl implements PublishConfigService {
    private final PublishConfigMapper publishConfigMapper;

    @Override
    public boolean save(PublishConfigRequestVO requestVO) {
        return 1 == publishConfigMapper.insert(new PublishConfig());
    }

    @Override
    public boolean update(PublishConfigRequestVO requestVO) {
        return false;
    }

    @Override
    public PublishConfigResponseVO getById(Long id) {
        return null;
    }

    @Override
    public PageResult<List<PublishConfigResponseVO>> getPageList(PublishConfigQueryVO queryVO) {
        return new PageResult<>();
    }
}
