package com.aizuda.snailjob.server.web.controller;

import com.aizuda.snailjob.server.web.annotation.LoginRequired;
import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.request.PublishConfigQueryVO;
import com.aizuda.snailjob.server.web.model.request.PublishConfigRequestVO;
import com.aizuda.snailjob.server.web.model.response.PublishConfigResponseVO;
import com.aizuda.snailjob.server.web.service.PublishConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 发布配置
 * </p>
 *
 * @author opensnail
 * @date 2024-12-22
 */
@RestController
@RequestMapping("/publish-config")
@RequiredArgsConstructor
@Slf4j
public class PublishConfigController {
    private final PublishConfigService publishConfigService;

    @PostMapping
    @LoginRequired
    public boolean save(@RequestBody @Validated PublishConfigRequestVO requestVO) {
        return publishConfigService.save(requestVO);
    }

    @PutMapping
    @LoginRequired
    public boolean update(@RequestBody @Validated PublishConfigRequestVO requestVO) {
        return publishConfigService.update(requestVO);
    }

    @GetMapping("/{id}")
    @LoginRequired
    public PublishConfigResponseVO getDetail(@PathVariable("id") Long id) {
        return publishConfigService.getById(id);
    }

    @GetMapping("/page/list")
    @LoginRequired
    public PageResult<List<PublishConfigResponseVO>> getPageList(PublishConfigQueryVO queryVO) {
        return publishConfigService.getPageList(queryVO);
    }

    @GetMapping("/list")
    @LoginRequired
    public List<PublishConfigResponseVO> getConfigNameList(@RequestParam("groupName") String groupName)  {
        return publishConfigService.getConfigNameList(groupName);
    }

}
