package cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.impl;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.TooMcpCreateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.jackson.JacksonMcpJsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 *  搭建 AI Agent 和本地 / 远程命令行程序之间的通信桥梁
 *  本地 / 远程命令行程序（如脚本）
 */
@Slf4j
@Service
public class StdioToolMcpCreateService implements TooMcpCreateService {
    @Override
    public ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) {
        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.StdioServerParameters stdioConfig = toolMcp.getStdio();

        //  提取Stdio的服务参数（命令、参数、环境变量等）
        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.StdioServerParameters.ServerParameters serverParameters =
                stdioConfig.getServerParameters();

        //  https://github.com/modelcontextprotocol/servers/tree/main/src/filesystem
        //  构建MCP协议的Stdio服务参数（绑定命令、参数、环境变量）
        var stdioParams = ServerParameters.builder(serverParameters.getCommand())
                .args(serverParameters.getArgs())
                .env(serverParameters.getEnv())
                .build();

        var mcpClient = McpClient.sync(new StdioClientTransport(stdioParams, new JacksonMcpJsonMapper(new ObjectMapper())))
                .requestTimeout(Duration.ofSeconds(stdioConfig.getRequestTimeout())).build();

        var init_stdio = mcpClient.initialize();

        log.info("Tool Stdio MCP Initialized {}", init_stdio);

        return SyncMcpToolCallbackProvider.builder()
                .mcpClients(mcpClient)
                .build()
                .getToolCallbacks();
    }
}
