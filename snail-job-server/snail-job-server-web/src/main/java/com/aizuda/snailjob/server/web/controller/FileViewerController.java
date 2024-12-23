package com.aizuda.snailjob.server.web.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import com.aizuda.snailjob.server.common.exception.SnailJobServerException;
import com.aizuda.snailjob.server.web.constant.WebConstants;
import com.aizuda.snailjob.server.web.model.enums.FileTypeEnum;
import com.aizuda.snailjob.server.web.model.request.InitProjectVO;
import com.aizuda.snailjob.server.web.model.response.FileVO;
import com.aizuda.snailjob.server.web.model.response.SaveFileRequestVO;
import com.aizuda.snailjob.server.web.model.response.ViewFileResponseVO;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Slf4j
public class FileViewerController {

    // 显示文件列表
    @GetMapping("/files")
    public List<FileVO> listFiles(@RequestParam(value = "directory") String directory) {
        try {
            // 读取目录下的文件列表
            return Files.list(Paths.get(WebConstants.WORKDIR + directory))
                    .map(path -> {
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
                    .toList().stream().sorted((o1, o2) -> {
                        if (o2.getFileType().compareTo(o1.getFileType()) == 0) {
                            return o1.getFileName().compareTo(o2.getFileName());
                        }
                        return o2.getFileType().compareTo(o1.getFileType());
                    }).collect(Collectors.toList());
        } catch (IOException e) {
//            log.error("获取文件列表失败", e);
            return Lists.newArrayList();
        }
    }

    // 显示文件内容
    @GetMapping("/detail")
    public ViewFileResponseVO viewFile(@RequestParam(value = "directory") String directory) {
        try {
            // 构建文件路径
            String filePath = Paths.get(WebConstants.WORKDIR + directory).toString();

            // 读取文件内容
            String s = Files.readString(Paths.get(filePath));

            return ViewFileResponseVO.builder().content(s).build();

        } catch (IOException e) {
            throw new SnailJobServerException("读取文件失败", e);
        }
    }

    // 保存修改后的文件内容
    @PutMapping
    public Boolean saveFile(@RequestBody SaveFileRequestVO requestVO) {

        String filePath = WebConstants.WORKDIR + requestVO.getFileName();
        if (!FileUtil.isFile(filePath)) {
            throw new SnailJobServerException("必须是文件才能更新", requestVO.getFileName());
        }

        try {
            FileUtil.writeUtf8String(requestVO.getContent().trim(), WebConstants.WORKDIR + requestVO.getFileName());
        } catch (Exception e) {
            throw new SnailJobServerException("文件更新失败, 请选择需要更新文件的后点击更新");
        }
        return true;
    }

    @PostMapping("/init/project")
    // https://github.com/open-snail/python-client/archive/refs/tags/v0.0.1.zip
    public boolean initPythonProject(@RequestBody InitProjectVO initProjectVO) {

        String projectPath = WebConstants.WORKDIR + initProjectVO.getGroupName();
        boolean file = FileUtil.isFile(projectPath);
        File mkdir;
        if (!file) {
            mkdir = FileUtil.mkdir(projectPath);
        } else {
            mkdir = Paths.get(projectPath).toFile();
        }

        File downloadFile = HttpUtil.downloadFileFromUrl(initProjectVO.getProjectUrl(), mkdir);
        ZipUtil.unzip(downloadFile, mkdir);
        FileUtil.del(downloadFile);
        return true;
    }

}
