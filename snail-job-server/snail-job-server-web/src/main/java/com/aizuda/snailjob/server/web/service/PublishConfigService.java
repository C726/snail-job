package com.aizuda.snailjob.server.web.service;

import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.request.PublishConfigQueryVO;
import com.aizuda.snailjob.server.web.model.request.PublishConfigRequestVO;
import com.aizuda.snailjob.server.web.model.response.PublishConfigResponseVO;

import java.util.List;

/**
 * <p>
 * 发布配置
 * </p>
 *
 * @author opensnail
 * @date 2024-12-22
 */
public interface PublishConfigService {

    boolean save(PublishConfigRequestVO requestVO);

    boolean update(PublishConfigRequestVO requestVO);

    PublishConfigResponseVO getById(Long id);

    PageResult<List<PublishConfigResponseVO>> getPageList(PublishConfigQueryVO queryVO);

    List<PublishConfigResponseVO> getConfigNameList(String groupName);

}
