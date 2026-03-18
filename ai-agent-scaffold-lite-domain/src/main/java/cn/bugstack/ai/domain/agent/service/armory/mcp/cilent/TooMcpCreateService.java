package cn.bugstack.ai.domain.agent.service.armory.mcp.cilent;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import org.springframework.ai.tool.ToolCallback;

/**
 * too mcp 创建服务
 */
public interface TooMcpCreateService {

    /**
     * 创建 too mcp
     */
    ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp);
}
