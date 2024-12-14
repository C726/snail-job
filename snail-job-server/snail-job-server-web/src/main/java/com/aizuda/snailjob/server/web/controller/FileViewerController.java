package com.aizuda.snailjob.server.web.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.aizuda.snailjob.server.common.exception.SnailJobServerException;
import com.aizuda.snailjob.server.web.model.enums.FileTypeEnum;
import com.aizuda.snailjob.server.web.model.response.FileVO;
import com.aizuda.snailjob.server.web.model.response.SaveFileRequestVO;
import com.aizuda.snailjob.server.web.model.response.ViewFileResponseVO;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileViewerController {

    // todo 用户配置或者默认是运行jar的所在目录
    private static final String workdir = "/Users/zhangshuguang/";
    // 显示文件列表
    @GetMapping("/files")
    public List<FileVO> listFiles(@RequestParam(value = "directory") String directory) {
        try {
            // 读取目录下的文件列表
            return Files.list(Paths.get(workdir + StrUtil.SLASH + directory))
                    .map(path ->{
                        File file = path.toFile();
                        FileVO fileVO = new FileVO();
                        fileVO.setFileName(file.getName());
//                        fileVO.setFilePath(file.getPath());
                        if (file.isDirectory()) {
                            fileVO.setFileType(FileTypeEnum.DIRECTORY.getType());
                        } else {
                            fileVO.setFileType(FileTypeEnum.FILE.getType());
                        }
                        return fileVO;
                    })
                    .toList().stream().sorted(new Comparator<FileVO>() {
                        @Override
                        public int compare(FileVO o1, FileVO o2) {
                            if (o2.getFileType().compareTo(o1.getFileType()) == 0) {
                                return  o1.getFileName().compareTo(o2.getFileName());
                            }
                            return o2.getFileType().compareTo(o1.getFileType());
                        }
                    }).collect(Collectors.toList());
        } catch (IOException e) {
            throw new SnailJobServerException("获取文件列表失败", e);
        }
    }

    // 显示文件内容
    @GetMapping("/detail")
    public ViewFileResponseVO viewFile(@RequestParam(value = "directory") String directory) {
        try {
            // 构建文件路径
            String filePath = Paths.get(workdir + StrUtil.SLASH + directory).toString();

            // 读取文件内容
            String s = Files.readString(Paths.get(filePath));

            return  ViewFileResponseVO.builder().content(s).build();

        } catch (IOException e) {
            throw new SnailJobServerException("读取文件失败", e);
        }
    }

    // 保存修改后的文件内容
    @PutMapping
    public Boolean saveFile(@RequestBody SaveFileRequestVO requestVO) {
            FileUtil.writeUtf8String(requestVO.getContent().trim(), workdir + StrUtil.SLASH + requestVO.getFileName());
            return true;
    }
}
