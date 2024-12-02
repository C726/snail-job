package com.aizuda.snailjob.server.web.controller;

import com.aizuda.snailjob.server.common.exception.SnailJobServerException;
import com.aizuda.snailjob.server.web.model.response.SaveFileRequestVO;
import com.aizuda.snailjob.server.web.model.response.ViewFileResponseVO;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileViewerController {

    // 显示文件列表
    @GetMapping("/files")
    public List<String> listFiles(@RequestParam("rootPath") String rootPath) {
        try {
            // 读取目录下的文件列表
            return Files.list(Paths.get(rootPath))
                    .map(path -> path.getFileName().toString())
                    .toList();
        } catch (IOException e) {
            throw new SnailJobServerException("获取文件列表失败", e);
        }
    }

    // 显示文件内容
    @GetMapping("/file")
    public ViewFileResponseVO viewFile(@RequestParam("fileName") String fileName, @RequestParam("fullPath") String fullPath) {
        try {
            // 构建文件路径
            String filePath = Paths.get(fullPath, fileName).toString();

            // 读取文件内容
            String s = Files.readString(Paths.get(filePath));

            return  ViewFileResponseVO.builder().content(s).build();

        } catch (IOException e) {
            throw new SnailJobServerException("读取文件失败", e);
        }
    }

    // 保存修改后的文件内容
    @PostMapping("/file")
    public Boolean saveFile(@RequestBody SaveFileRequestVO requestVO) {
        try {
            String filePath = Paths.get(requestVO.getFilePath(), requestVO.getFileName()).toString();
            Files.writeString(Paths.get(filePath), requestVO.getContent()); // 更新文件内容
            return true;
        } catch (IOException e) {
            throw new SnailJobServerException("文件更新时候", e);
        }
    }
}
