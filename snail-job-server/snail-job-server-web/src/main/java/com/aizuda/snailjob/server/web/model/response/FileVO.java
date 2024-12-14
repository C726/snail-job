package com.aizuda.snailjob.server.web.model.response;

import com.aizuda.snailjob.server.web.model.enums.FileTypeEnum;
import lombok.Data;

@Data
public class FileVO {

    private String fileName;

    private String filePath;

    private Integer fileType;
}
