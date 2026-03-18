package cn.bugstack.ai.domain.agent.model.valobj;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Ai Agent 智能体配置表值对象
 *
 * @author xiaofuge bugstack.cn @小傅哥
 * 2025/11/29 10:54
 */
@Data
public class AiAgentConfigTableVO {

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 智能体基础信息
     */
    private Agent agent;

    /**
     * 智能体核心模块
     */
    private Module module;

    @Data
    public static class Agent {

        /**
         * 智能体ID
         */
        private String agentId;

        /**
         * 智能体名称
         */
        private String agentName;

        /**
         * 智能体描述
         */
        private String agentDesc;

    }

    @Data
    public static class Module {

        /**
         * Ai 接口配置
         */
        private AiApi aiApi;

        /**
         * 对话模型配置
         */
        private ChatModel chatModel;

        /**
         * 子智能体列表
         */
        private List<Agent> agents;

        /**
         * 智能体工作流
         */
        private List<AgentWorkflow> agentWorkflows;

        /**
         * 运行器配置
         */
        private Runner runner;

        @Data
        public static class AiApi {
            private String baseUrl;     //大模型API的基础地址
            private String apiKey;      //API调用密钥
            private String completionsPath = "/v1/chat/completions";        //对话补全接口路径
            private String embeddingsPath = "/v1/embeddings";       //嵌入接口路径

        }

        @Data
        public static class ChatModel {

            /**
             * 大模型名称
             */
            private String model;

            /**
             * 工具调用参数列表
             */
            private List<ToolMcp> toolMcpList;

            @Data
            public static class ToolMcp {

                private SSEServerParameters sse;

                private StdioServerParameters stdio;

                private LocalParameters local;

                /**
                 * SSE服务参数：用于后端向前端推送实时数据（如智能体思考过程、流式回复）
                 */
                @Data
                public static class SSEServerParameters {
                    private String name;
                    private String baseUri;        //服务基础地址
                    private String sseEndpoint;     //sse接口地址
                    private Integer requestTimeout = 3000;

                }

                /**
                 * 标准IO服务参数：用于调用外部程序/脚本（如执行Python脚本、Shell命令）
                 */
                @Data
                public static class StdioServerParameters {
                    private String name;
                    private Integer requestTimeout = 3000;
                    private ServerParameters serverParameters;      //底层服务执行参数

                    /**
                     * 外部程序核心执行参数
                     */
                    @Data
                    public static class ServerParameters {
                        private String command;      //执行命令
                        private List<String> args;      //命令参数列表
                        private Map<String, String> env;        //执行命令的环境变量

                    }
                }

                /**
                 * 本地服务参数：用于本地服务调用（如本地Python脚本、Shell命令）
                 */
                @Data
                public static class LocalParameters {
                    private String name;
                }

            }
        }

        /**
         * 子智能体
         */
        @Data
        public static class Agent {
            private String name;
            private String instruction;     //子智能体指令（告诉智能体要做什么）
            private String description;
            private String outputKey;       //子智能体输出的键名

        }

        @Data
        public static class AgentWorkflow {
            /**
             * 类型；loop、parallel、sequential
             */
            private String type;        //工作流类型：loop（循环）、parallel（并行）、sequential（串行
            private String name;
            private List<String> subAgents;     //参与工作流的子智能体名称列表
            private String description;
            private Integer maxIterations = 3;      //最大循环次数（默认3次，避免无限循环）

        }

        @Data
        public static class Runner{
            private String agentName;       //入口智能体名称（指定从哪个智能体开始执行）
        }
    }

}
