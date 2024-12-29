package com.aizuda.snailjob.server.web.service.impl;

import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.request.PublishConfigQueryVO;
import com.aizuda.snailjob.server.web.model.request.PublishConfigRequestVO;
import com.aizuda.snailjob.server.web.model.request.UserSessionVO;
import com.aizuda.snailjob.server.web.model.response.PublishConfigResponseVO;
import com.aizuda.snailjob.server.web.service.PublishConfigService;
import com.aizuda.snailjob.server.web.service.convert.PublishConfigConverter;
import com.aizuda.snailjob.server.web.util.UserSessionUtils;
import com.aizuda.snailjob.template.datasource.persistence.mapper.PublishConfigMapper;
import com.aizuda.snailjob.template.datasource.persistence.po.PublishConfig;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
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
        PublishConfig publishConfig = PublishConfigConverter.INSTANCE.toPublishConfig(requestVO);
        publishConfig.setNamespaceId(UserSessionUtils.currentUserSession().getNamespaceId());
        return 1 == publishConfigMapper.insert(publishConfig);
    }

    @Override
    public boolean update(PublishConfigRequestVO requestVO) {
        return false;
    }

    @Override
    public PublishConfigResponseVO getById(Long id) {
        PublishConfig publishConfig = publishConfigMapper.selectById(id);
        return PublishConfigConverter.INSTANCE.toPublishConfigVO(publishConfig);
    }

    @Override
    public PageResult<List<PublishConfigResponseVO>> getPageList(PublishConfigQueryVO queryVO) {
        PageDTO<PublishConfig> pageDTO = new PageDTO<>(queryVO.getPage(), queryVO.getSize());
        UserSessionVO userSessionVO = UserSessionUtils.currentUserSession();
        PageDTO<PublishConfig> publishConfigPageDTO =
                publishConfigMapper.selectPage(pageDTO,
                        new LambdaQueryWrapper<PublishConfig>()
                                .eq(PublishConfig::getNamespaceId, userSessionVO.getNamespaceId())
                );
        return new PageResult<>(publishConfigPageDTO, PublishConfigConverter.INSTANCE.toPublishConfigList(pageDTO.getRecords()));
    }

    @Override
    public List<PublishConfigResponseVO> getConfigNameList(String groupName) {
        List<PublishConfig> publishConfigs = publishConfigMapper.selectList(new LambdaQueryWrapper<PublishConfig>()
                .select(PublishConfig::getConfigName, PublishConfig::getId)
                .eq(PublishConfig::getGroupName, groupName)
        );

        return PublishConfigConverter.INSTANCE.toPublishConfigList(publishConfigs);
    }
}
