package cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.impl;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.TooMcpCreateService;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * 搭建 AI Agent 和 SSE 服务之间的通信桥梁
 * 远程实时服务
 */
@Slf4j
@Service
public class SSEToolMcpCreateService implements TooMcpCreateService {
    @Override
    public ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) {
        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.SSEServerParameters sseConfig = toolMcp.getSse();

        //原始Url https://127.0.0.1:9999/sse?apikey=DElk89iu8Ehhnbu
        String originalBaseUrl = sseConfig.getBaseUri();
        String baseUrl;
        String sseEndpoint;

        // indexOf():查找指定字符 / 字符串在当前字符串中「第一次出现的位置」，返回对应的索引值；如果没找到，返回 -1
        int queryParamStartIndex = originalBaseUrl.indexOf("sse");
        if( queryParamStartIndex != -1) {
            baseUrl = originalBaseUrl.substring(0, queryParamStartIndex - 1);//截取到sse前面的字符串
            sseEndpoint = originalBaseUrl.substring(queryParamStartIndex - 1);//截取到sse后面的字符串
        }else {
            baseUrl = originalBaseUrl;
            sseEndpoint = sseConfig.getSseEndpoint();
        }

        sseEndpoint = StringUtils.isBlank(sseEndpoint) ? "/sse" : sseEndpoint;//如果sseEndpoint为空，则赋值为"/sse"

        //构建 SSE 客户端连接的核心入口
        HttpClientSseClientTransport sseClientTransport = HttpClientSseClientTransport
                .builder(baseUrl)       //基础地址（比如https://127.0.0.1:9999）
                .sseEndpoint(sseEndpoint)       // SSE端点（比如/sse?apikey=xxx）
                .build();

        //  基于SSE传输层创建同步MCP客户端，设置请求超时时间（从配置取）
        McpSyncClient mcpSyncClient = McpClient.sync(sseClientTransport)
                .requestTimeout(Duration.ofMinutes(sseConfig.getRequestTimeout())).build();

        //  初始化MCP客户端（建立连接，获取初始化响应）
        var init_sse = mcpSyncClient.initialize();

        log.info("Tool SSE MCP Initialized {}", init_sse);

        //  获取工具回调
        return SyncMcpToolCallbackProvider.builder()
                .mcpClients(mcpSyncClient)
                .build()
                .getToolCallbacks();
    }
}
