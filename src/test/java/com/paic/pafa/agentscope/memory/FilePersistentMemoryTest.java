package com.paic.pafa.agentscope.memory;

import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FilePersistentMemory测试
 */
class FilePersistentMemoryTest {

    @TempDir
    Path tempDir;

    private FilePersistentMemory memory;
    private String storagePath;

    @BeforeEach
    void setUp() {
        storagePath = tempDir.toFile().getAbsolutePath();
        memory = new FilePersistentMemory("test-session", storagePath);
    }

    @AfterEach
    void tearDown() {
        if (memory != null) {
            memory.clear();
        }
    }

    @Test
    void testAddMessage() {
        Msg msg = Msg.builder()
                .role(MsgRole.USER)
                .textContent("测试消息")
                .build();

        memory.addMessage(msg);

        assertEquals(1, memory.size());
        assertFalse(memory.isEmpty());
    }

    @Test
    void testAddNullMessage() {
        memory.addMessage(null);

        assertEquals(0, memory.size());
        assertTrue(memory.isEmpty());
    }

    @Test
    void testGetMessages() {
        Msg msg1 = Msg.builder()
                .role(MsgRole.USER)
                .textContent("消息1")
                .build();

        Msg msg2 = Msg.builder()
                .role(MsgRole.ASSISTANT)
                .textContent("消息2")
                .build();

        memory.addMessage(msg1);
        memory.addMessage(msg2);

        List<Msg> messages = memory.getMessages();
        assertEquals(2, messages.size());
        assertEquals("消息1", messages.get(0).getTextContent());
        assertEquals("消息2", messages.get(1).getTextContent());
    }

    @Test
    void testDeleteMessage() {
        Msg msg1 = Msg.builder()
                .role(MsgRole.USER)
                .textContent("消息1")
                .build();

        Msg msg2 = Msg.builder()
                .role(MsgRole.ASSISTANT)
                .textContent("消息2")
                .build();

        memory.addMessage(msg1);
        memory.addMessage(msg2);

        memory.deleteMessage(0);

        assertEquals(1, memory.size());
        assertEquals("消息2", memory.getMessages().get(0).getTextContent());
    }

    @Test
    void testDeleteInvalidIndex() {
        Msg msg = Msg.builder()
                .role(MsgRole.USER)
                .textContent("测试消息")
                .build();

        memory.addMessage(msg);

        // 测试负索引
        memory.deleteMessage(-1);
        assertEquals(1, memory.size());

        // 测试超出范围的索引
        memory.deleteMessage(10);
        assertEquals(1, memory.size());
    }

    @Test
    void testClear() {
        Msg msg1 = Msg.builder()
                .role(MsgRole.USER)
                .textContent("消息1")
                .build();

        Msg msg2 = Msg.builder()
                .role(MsgRole.ASSISTANT)
                .textContent("消息2")
                .build();

        memory.addMessage(msg1);
        memory.addMessage(msg2);

        memory.clear();

        assertEquals(0, memory.size());
        assertTrue(memory.isEmpty());
    }

    @Test
    void testSize() {
        assertEquals(0, memory.size());

        memory.addMessage(Msg.builder()
                .role(MsgRole.USER)
                .textContent("消息1")
                .build());

        assertEquals(1, memory.size());

        memory.addMessage(Msg.builder()
                .role(MsgRole.ASSISTANT)
                .textContent("消息2")
                .build());

        assertEquals(2, memory.size());
    }

    @Test
    void testIsEmpty() {
        assertTrue(memory.isEmpty());

        memory.addMessage(Msg.builder()
                .role(MsgRole.USER)
                .textContent("测试消息")
                .build());

        assertFalse(memory.isEmpty());
    }

    @Test
    void testPersistence() {
        String sessionId = "persist-test";
        FilePersistentMemory memory1 = new FilePersistentMemory(sessionId, storagePath);

        Msg msg = Msg.builder()
                .role(MsgRole.USER)
                .textContent("持久化测试消息")
                .build();

        memory1.addMessage(msg);
        assertEquals(1, memory1.size());

        // 创建新的记忆实例，应该从文件加载之前的数据
        FilePersistentMemory memory2 = new FilePersistentMemory(sessionId, storagePath);
        assertEquals(1, memory2.size());
        assertEquals("持久化测试消息", memory2.getMessages().get(0).getTextContent());

        // 清理
        memory2.clear();
    }

    @Test
    void testGetSessionId() {
        assertEquals("test-session", memory.getSessionId());
    }

    @Test
    void testGetStoragePath() {
        assertEquals(storagePath, memory.getStoragePath());
    }

    @Test
    void testMultipleSessions() {
        FilePersistentMemory session1 = new FilePersistentMemory("session-1", storagePath);
        FilePersistentMemory session2 = new FilePersistentMemory("session-2", storagePath);

        session1.addMessage(Msg.builder()
                .role(MsgRole.USER)
                .textContent("会话1的消息")
                .build());

        session2.addMessage(Msg.builder()
                .role(MsgRole.USER)
                .textContent("会话2的消息")
                .build());

        assertEquals(1, session1.size());
        assertEquals(1, session2.size());
        assertEquals("会话1的消息", session1.getMessages().get(0).getTextContent());
        assertEquals("会话2的消息", session2.getMessages().get(0).getTextContent());

        // 清理
        session1.clear();
        session2.clear();
    }
}
