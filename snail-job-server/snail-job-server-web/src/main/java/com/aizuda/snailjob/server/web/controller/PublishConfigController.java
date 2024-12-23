package com.aizuda.snailjob.server.web.controller;

import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.request.PublishConfigQueryVO;
import com.aizuda.snailjob.server.web.model.request.PublishConfigRequestVO;
import com.aizuda.snailjob.server.web.model.response.PublishConfigResponseVO;
import com.aizuda.snailjob.server.web.service.PublishConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    public boolean save(@RequestBody PublishConfigRequestVO requestVO) {
        return publishConfigService.save(requestVO);
    }

    @PutMapping
    public boolean update(@RequestBody PublishConfigRequestVO requestVO) {
        return publishConfigService.update(requestVO);
    }

    @GetMapping("/{id}")
    public PublishConfigResponseVO getDetail(@PathVariable("id") Long id) {
        return publishConfigService.getById(id);
    }

    @GetMapping("/page/list")
    public PageResult<List<PublishConfigResponseVO>> getPageList(PublishConfigQueryVO queryVO) {
        return publishConfigService.getPageList(queryVO);
    }
}
