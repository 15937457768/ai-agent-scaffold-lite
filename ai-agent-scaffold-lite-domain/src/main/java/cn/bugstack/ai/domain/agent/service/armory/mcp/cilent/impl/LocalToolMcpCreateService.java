package cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.impl;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.TooMcpCreateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 让 AI Agent 调用 Spring 容器内已定义的本地工具 Bean
 * 项目内自定义的 Java 工具（如文件操作、数据处理）
 */
@Slf4j
@Service
public class LocalToolMcpCreateService implements TooMcpCreateService {

    @Resource
    private ApplicationContext applicationContext;

    @Override
    public ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) {
        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.LocalParameters local = toolMcp.getLocal();

        //  通过Bean名称从Spring容器获取ToolCallbackProvider实例
       ToolCallbackProvider localToolCallbackProvider = (ToolCallbackProvider) applicationContext.getBean(local.getName());

        log.info("Tool Local MCP Initialized {}", local.getName());

        return localToolCallbackProvider.getToolCallbacks();
    }
}
