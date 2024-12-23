package com.aizuda.snailjob.template.datasource.persistence.po;

import com.aizuda.snailjob.template.datasource.persistence.dataobject.PublishConfigValueDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Getter;
import lombok.Setter;

/**
 * 告警通知接收人
 *
 * @author opensnail
 * @since 2024-12-22
 */
@Getter
@Setter
@TableName("sj_notify_recipient")
public class PublishConfig extends CreateUpdateDt {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 命名空间id
     */
    private String namespaceId;

    /**
     * 组名称
     */
    private String groupName;

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 配置值 json存储
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private PublishConfigValueDO configValue;
}
