snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/NotifyRecipient.java
@Data
@TableName("sj_notify_recipient")
@EqualsAndHashCode(callSuper=true)
public class NotifyRecipient extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private Integer notifyType
  - private String notifyAttribute
  - private Integer systemTaskType

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/Retry.java
@Data
@TableName("sj_retry")
@EqualsAndHashCode(callSuper=true)
public class Retry extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private String sceneName
  - private String idempotentId
  - private String bizNo
  - private String argsStr
  - private String extAttrs
  - private String executorName
  - private LocalDateTime nextTriggerAt
  - private Integer retryCount
  - private Integer retryStatus
  - private Integer taskType
  - private Long parentId
  - private Integer bucketIndex
  - private Integer deleted

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/RetryDeadLetter.java
@Data
@TableName("sj_retry_dead_letter")
@EqualsAndHashCode(callSuper=true)
public class RetryDeadLetter extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private String sceneName
  - private String idempotentId
  - private String bizNo
  - private String argsStr
  - private String extAttrs
  - private String executorName
  - private Integer retryCount
  - private Integer taskType
  - private Long parentId
  - private Integer bucketIndex

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/RetrySceneConfig.java
@Data
@TableName("sj_retry_scene_config")
@EqualsAndHashCode(callSuper=true)
public class RetrySceneConfig extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private String sceneName
  - private Integer retryStatus
  - private Integer retryCount
  - private Integer retryInterval
  - private Integer maxRetryCount
  - private Integer retryBlockStrategy
  - private Integer notifyScene
  - private Integer rateLimiterStatus
  - private Integer rateLimiterThreshold
  - private String description

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/RetrySummary.java
@Data
@TableName("sj_retry_summary")
@EqualsAndHashCode(callSuper=true)
public class RetrySummary extends CreateUpdateDt
  - private String namespaceId
  - private String groupName
  - private String sceneName
  - private LocalDateTime triggerAt
  - private Integer successNum
  - private Integer failNum
  - private String failReason
  - private Integer stopNum
  - private String stopReason
  - private Integer cancelNum
  - private String cancelReason
  - private Integer systemTaskType

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/RetryTask.java
@Data
@TableName("sj_retry_task")
@EqualsAndHashCode(callSuper=true)
public class RetryTask extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private String sceneName
  - private String idempotentId
  - private String bizNo
  - private String argsStr
  - private String extAttrs
  - private String executorName
  - private Integer retryCount
  - private Integer retryStatus
  - private Integer taskType
  - private Long parentId
  - private Integer bucketIndex
  - private LocalDateTime executionAt
  - private Integer taskStatus
  - private String resultMessage
  - private String clientInfo
  - private Integer deleted

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/RetryTaskLogMessage.java
@Data
@TableName("sj_retry_task_log_message")
@EqualsAndHashCode(callSuper=true)
public class RetryTaskLogMessage extends CreateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private Long retryTaskId
  - private Long retryId
  - private Integer logNum
  - private String message
  - private Long realTime

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/SequenceAlloc.java
@Data
@TableName("sj_sequence_alloc")
@EqualsAndHashCode(callSuper=true)
public class SequenceAlloc extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private String bizTag
  - private Long maxId
  - private Long step
  - private Integer remainder
  - private Integer stepMode
  - private Integer version

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/ServerNode.java
@Data
@TableName("sj_server_node")
@EqualsAndHashCode(callSuper=true)
public class ServerNode extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private String ip
  - private Integer port
  - private Integer nodeType
  - private Integer nodeStatus
  - private LocalDateTime lastHeartbeatAt

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/SystemUser.java
@Data
@TableName("sj_system_user")
@EqualsAndHashCode(callSuper=true)
public class SystemUser extends CreateUpdateDt
  - @TableId(value
  - private String username
  - private String password
  - private Integer status
  - private String token
  - private LocalDateTime expireAt

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/SystemUserPermission.java
@Data
@TableName("sj_system_user_permission")
@EqualsAndHashCode(callSuper=true)
public class SystemUserPermission extends CreateUpdateDt
  - @TableId(value
  - private Long userId
  - private String namespaceId
  - private String groupName

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/Workflow.java
@Data
@TableName("sj_workflow")
@EqualsAndHashCode(callSuper=true)
public class Workflow extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private String workflowName
  - private String nodeConfig
  - private Integer workflowStatus
  - private Integer triggerType
  - private String triggerInterval
  - private Integer executorTimeout
  - private Integer blockStrategy
  - private String description

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/WorkflowNode.java
@Data
@TableName("sj_workflow_node")
@EqualsAndHashCode(callSuper=true)
public class WorkflowNode extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private Long workflowId
  - private String nodeName
  - private Integer nodeType
  - private Integer priorityLevel
  - private Integer workflowNodeStatus
  - private Integer failStrategy
  - private Integer taskBatchStatus
  - private String decision
  - private String callback
  - private Long jobTaskId
  - private String childNode
  - private Integer deleted

### snail-job-datasource/snail-job-datasource-template/src/main/java/com/aizuda/snailjob/template/datasource/persistence/po/WorkflowTaskBatch.java
@Data
@TableName("sj_workflow_task_batch")
@EqualsAndHashCode(callSuper=true)
public class WorkflowTaskBatch extends CreateUpdateDt
  - @TableId(value
  - private String namespaceId
  - private String groupName
  - private Long workflowId
  - private Integer workflowBatchStatus
  - private String wfContext
  - private Integer deleted

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/DistributedLockMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/GroupConfigMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/JobBatchMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/JobLogMessageMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/JobMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/JobNotifyConfigMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/JobSummaryMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/JobTaskBatchMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/JobTaskMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/NamespaceMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/NotifyConfigMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/NotifyRecipientMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/RetryDeadLetterMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/RetryMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/RetrySummaryMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/RetryTaskLogMessageMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/RetryTaskMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/SceneConfigMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/SequenceAllocMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/ServerNodeMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/SystemUserMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/SystemUserPermissionMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/WorkflowMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/WorkflowNodeMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mapper/WorkflowTaskBatchMapper.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/mybatis-config.xml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/spring-configuration-metadata.json
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/db/oracle/1_create_user.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/db/oracle/2_create_schema.sh
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/db/sqlserver/create_schema.sh
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/doc/images/aizuda.png
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/doc/images/core.png
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/doc/images/favicon.svg
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/doc/images/logo.png
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/doc/images/retry-strategy.png
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/doc/images/ryp.png
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/doc/tool/dbsync.py
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/sql/snail_job_dm8.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/sql/snail_job_kingbase.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/sql/snail_job_mysql.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/sql/snail_job_oracle.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/sql/snail_job_postgre.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/sql/snail_job_sqlserver.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/tool/.gitignore
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/main/resources/static/tool/dbsync.py
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/config/GroupConfigAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/config/NotifyConfigAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/config/SceneConfigAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/log/JobLogMessageAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/log/RetryTaskLogMessageAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/task/RetryAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/task/RetryDeadLetterTaskAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/access/task/RetryTaskAccessTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/config/SnailJobTemplateAutoConfigurationTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/GroupConfigMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/JobMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/JobTaskBatchMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/JobTaskMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/NamespaceMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/NotifyConfigMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/NotifyRecipientMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/RetryDeadLetterMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/RetryMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/RetryTaskMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/SceneConfigMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/SequenceAllocMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/ServerNodeMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/WorkflowMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/WorkflowNodeMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/java/com/aizuda/snailjob/template/datasource/persistence/mapper/WorkflowTaskBatchMapperTest.java
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/resources/application.yml
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/resources/data.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/resources/data.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/resources/schema.sql
[NO MAP]

### snail-job-datasource/snail-job-datasource-template/src/test/resources/testcontainers.yml
[NO MAP]

### snail-job-server/.gitignore
[NO MAP]

### snail-job-server/pom.xml
[NO MAP]

### snail-job-server/src/main/java/com/aizuda/snailjob/server/SnailJobServerApplication.java
@SpringBootApplication
public class SnailJobServerApplication
  - public static void main(String[] args)

### snail-job-server/src/main/java/com/aizuda/snailjob/server/config/MyBatisPlusConfig.java
@Configuration
@MapperScan("com.aizuda.snailjob.server.mapper")
public class MyBatisPlusConfig

### snail-job-server/src/main/java/com/aizuda/snailjob/server/config/RedisConfig.java
@Configuration
public class RedisConfig
  - @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory)

### snail-job-server/src/main/java/com/aizuda/snailjob/server/config/SnailJobServerConfig.java
@Configuration
@ConfigurationProperties(prefix = "snail-job.server")
@Getter
@Setter
public class SnailJobServerConfig
  - private Integer port
  - private String host
  - private Integer bossGroupThreads
  - private Integer workerGroupThreads
  - private Integer soBacklog
  - private Integer soSndbuf
  - private Integer soRcvbuf
  - private Boolean soKeepalive
  - private Integer soTimeout
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer keepAliveTime
  - private Integer keepAliveTimeout
  - private Integer permitKeepAliveTime
  - private Integer maxConcurrentCallsPerConnection
  - private Integer maxMessageSize
  - private Integer maxMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private Integer maxInboundMessageSize
  - private Integer maxInboundMetadataSize
  - private Integer maxOutboundMessageSize
  - private Integer maxOutboundMetadataSize
  - private Integer flowControlWindow
  - private Integer initialWindowSize
  - private Integer maxHeaderListSize
  - private Integer maxRetries
  - private Integer maxHedgedRequests
  - private Integer initialCallBufferSize
  - private Integer maxCallBufferSize
  - private Integer maxInboundCallBufferSize
  - private Integer maxOutboundCallBufferSize
  - private