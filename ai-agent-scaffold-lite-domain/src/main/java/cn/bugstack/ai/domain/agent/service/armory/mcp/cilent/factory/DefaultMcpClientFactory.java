package cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.factory;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.TooMcpCreateService;
import cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.impl.LocalToolMcpCreateService;
import cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.impl.SSEToolMcpCreateService;
import cn.bugstack.ai.domain.agent.service.armory.mcp.cilent.impl.StdioToolMcpCreateService;
import cn.bugstack.ai.types.enums.ResponseCode;
import cn.bugstack.ai.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class DefaultMcpClientFactory {

    @Resource
    private SSEToolMcpCreateService sseToolMcpCreateService;
    @Resource
    private StdioToolMcpCreateService stdioToolMcpCreateService;
    @Resource
    private LocalToolMcpCreateService localToolMcpCreateService;

    public TooMcpCreateService getTooMcpCreateService(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) {
        if(null != toolMcp.getSse()) return sseToolMcpCreateService;
        if(null != toolMcp.getStdio()) return stdioToolMcpCreateService;
        if(null != toolMcp.getLocal()) return localToolMcpCreateService;
        throw new AppException(ResponseCode.NOT_FOUND.getCode(),ResponseCode.NOT_FOUND.getInfo());
    }
}
