package com.aizuda.snailjob.server.web.service.convert;

import com.aizuda.snailjob.server.web.model.request.PublishConfigRequestVO;
import com.aizuda.snailjob.server.web.model.response.PublishConfigResponseVO;
import com.aizuda.snailjob.template.datasource.persistence.po.PublishConfig;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author opensnail
 * @date 2024-12-29
 */
@Mapper
public interface PublishConfigConverter {
    PublishConfigConverter INSTANCE = Mappers.getMapper(PublishConfigConverter.class);

    PublishConfig toPublishConfig(PublishConfigRequestVO requestVO);

    List<PublishConfigResponseVO> toPublishConfigList(List<PublishConfig> publishConfigList);

    PublishConfigResponseVO toPublishConfigVO(PublishConfig publishConfig);
}
