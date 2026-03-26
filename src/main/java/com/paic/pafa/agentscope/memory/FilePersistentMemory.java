package com.paic.pafa.agentscope.memory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.Memory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 文件持久化记忆实现
 *
 * <p>基于JSON文件的持久化存储，支持会话状态的保存和恢复。
 * 使用读写锁保证线程安全。</p>
 *
 * <p>适用于需要会话持久化和多轮对话的场景。
 * 注意：此类的功能与agentscope-core的LongTermMemory不同，后者是RAG相关的接口。</p>
 *
 * @author AgentScope Demo Team
 * @version 2.0.0
 */
public class FilePersistentMemory implements Memory {
    private static final Logger log = LoggerFactory.getLogger(FilePersistentMemory.class);

    private final List<Msg> messages;
    private final String sessionId;
    private final String storagePath;
    private final ObjectMapper objectMapper;
    private final ReentrantReadWriteLock lock;

    /**
     * 构造函数
     *
     * @param sessionId 会话ID，用于区分不同的会话
     * @param storagePath 存储路径
     */
    public FilePersistentMemory(String sessionId, String storagePath) {
        this.sessionId = sessionId;
        this.storagePath = storagePath;
        this.messages = new ArrayList<>();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.lock = new ReentrantReadWriteLock();

        // 确保存储目录存在
        ensureStorageDirectoryExists();

        // 尝试从文件加载历史消息
        loadFromFile();
    }

    /**
     * 确保存储目录存在
     */
    private void ensureStorageDirectoryExists() {
        try {
            Path path = Paths.get(storagePath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.debug("创建存储目录: {}", storagePath);
            }
        } catch (IOException e) {
            log.error("创建存储目录失败: {}", storagePath, e);
        }
    }

    /**
     * 从文件加载历史消息
     */
    private void loadFromFile() {
        lock.writeLock().lock();
        try {
            File file = getStorageFile();
            if (file.exists()) {
                List<Msg> loaded = objectMapper.readValue(
                    file,
                    new TypeReference<List<Msg>>() {}
                );
                messages.addAll(loaded);
                log.debug("从文件加载{}条历史消息: {}", messages.size(), file.getPath());
            } else {
                log.debug("存储文件不存在，创建新的记忆: {}", file.getPath());
            }
        } catch (IOException e) {
            log.error("从文件加载消息失败: {}", getStorageFile().getPath(), e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 保存消息到文件
     */
    private void saveToFile() {
        try {
            File file = getStorageFile();
            objectMapper.writeValue(file, messages);
            log.debug("保存{}条消息到文件: {}", messages.size(), file.getPath());
        } catch (IOException e) {
            log.error("保存消息到文件失败: {}", getStorageFile().getPath(), e);
        }
    }

    /**
     * 获取存储文件
     *
     * @return 存储文件
     */
    private File getStorageFile() {
        String filename = String.format("session-%s.json", sessionId);
        return new File(storagePath, filename);
    }

    @Override
    public void addMessage(Msg message) {
        if (message == null) {
            log.warn("尝试添加null消息，已忽略");
            return;
        }

        lock.writeLock().lock();
        try {
            messages.add(message);
            log.debug("添加消息到文件持久化记忆，当前消息数: {}", messages.size());

            // 每次添加消息后自动保存
            saveToFile();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public List<Msg> getMessages() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(messages);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void deleteMessage(int index) {
        lock.writeLock().lock();
        try {
            if (index >= 0 && index < messages.size()) {
                Msg removed = messages.remove(index);
                log.debug("删除消息[{}]: {}", index, removed);
                saveToFile();
            } else {
                log.warn("无效的消息索引: {}", index);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void clear() {
        lock.writeLock().lock();
        try {
            int size = messages.size();
            messages.clear();
            saveToFile();
            log.debug("清空文件持久化记忆，删除了{}条消息", size);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 获取会话ID
     *
     * @return 会话ID
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * 获取存储路径
     *
     * @return 存储路径
     */
    public String getStoragePath() {
        return storagePath;
    }

    /**
     * 获取消息总数
     *
     * @return 消息总数
     */
    public int size() {
        lock.readLock().lock();
        try {
            return messages.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 判断记忆是否为空
     *
     * @return 如果为空返回true，否则返回false
     */
    public boolean isEmpty() {
        lock.readLock().lock();
        try {
            return messages.isEmpty();
        } finally {
            lock.readLock().unlock();
        }
    }
}
