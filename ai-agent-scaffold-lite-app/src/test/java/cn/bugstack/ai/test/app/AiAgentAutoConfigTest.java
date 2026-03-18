package cn.bugstack.ai.test.app;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentRegisterVO;
import com.alibaba.fastjson.JSON;
import com.google.adk.events.Event;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * 组件 / 类	作用说明
 * InMemoryRunner	Google GenAI SDK 中的内存运行器，用于本地运行 AI 智能体（无需远程部署）。
 * Session	对话会话对象，标识一次用户与 AI 智能体的对话生命周期（保存上下文）。
 * Content/Part	Google GenAI SDK 的消息模型，用于构造用户输入 / AI 输出的内容。
 * Flowable<Event>	RxJava 3 的响应式流，用于接收 AI 流式返回的事件（比如逐字返回的回答）。
 * blockingGet()/blockingForEach	RxJava 阻塞方法，将异步操作转为同步，适配测试的同步执行逻辑。
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class AiAgentAutoConfigTest {

    @Resource
    private ApplicationContext applicationContext;

    @Test
    public void test_agent() throws InterruptedException {

        AiAgentRegisterVO aiAgentRegisterVO = applicationContext.getBean("100001", AiAgentRegisterVO.class);

        String appName = aiAgentRegisterVO.getAppName();

        //Google GenAI SDK 中的内存运行器，是执行 AI 智能体对话的核心组件（负责会话管理、消息处理、AI 交互）
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();

        Session session = runner.sessionService()
                .createSession(appName, "ljc")
                .blockingGet();

        Content userMsg = Content.fromParts(Part.fromText("编写冒泡排序"));

        //异步运行智能体，传入用户 ID、会话 ID、用户消息，返回 Flowable<Event>（RxJava 的响应式流），用于接收 AI 返回的流式事件
        Flowable<Event> events = runner.runAsync("ljc", session.id(), userMsg);

        List<String> outputs = new ArrayList<>();

        //阻塞遍历事件流，将每个事件的内容转为字符串并收集到 outputs 列表中（AI 大模型返回的内容通常是流式的，逐段返回）
        events.blockingForEach(event -> outputs.add(event.stringifyContent()));

        log.info("测试结果:{}", JSON.toJSONString(outputs));

        new CountDownLatch(1).await();
    }

    @Test
    public void test_handlerMessage_02(){
        AiAgentRegisterVO aiAgentRegisterVO = applicationContext.getBean("100002", AiAgentRegisterVO.class);

        String appName = aiAgentRegisterVO.getAppName();
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();

        Session session = runner.sessionService()
                .createSession(appName, "ljc")
                .blockingGet();

        Content userMsg = Content.fromParts(Part.fromText("你具备哪些能力"));
        Flowable<Event> events = runner.runAsync("ljc", session.id(), userMsg);

        List<String> outputs = new ArrayList<>();
        events.blockingForEach(event -> outputs.add(event.stringifyContent()));

        log.info("测试结果:{}", JSON.toJSONString(outputs));
    }

    @Test
    public void test_handlerMessage_03(){
        AiAgentRegisterVO aiAgentRegisterVO = applicationContext.getBean("100003", AiAgentRegisterVO.class);

        String appName = aiAgentRegisterVO.getAppName();
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();

        Session session = runner.sessionService()
                .createSession(appName, "xiaofuge")
                .blockingGet();

        Content userMsg = Content.fromParts(Part.fromText("把xiaofuge转换为大写"));
        Flowable<Event> events = runner.runAsync("xiaofuge", session.id(), userMsg);

        List<String> outputs = new ArrayList<>();
        events.blockingForEach(event -> outputs.add(event.stringifyContent()));

        log.info("测试结果:{}", JSON.toJSONString(outputs));
    }
}
