package com.wodima.parts.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.wodima.parts.model.StockTransaction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TransactionStore {
  private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
  private final ObjectMapper mapper;
  private final Path filePath;

  public TransactionStore(ObjectMapper objectMapper, @Value("${app.storage.transaction-file:data/transactions.json}") String file) {
    this.mapper = objectMapper.copy().enable(SerializationFeature.INDENT_OUTPUT);
    this.filePath = Path.of(file);
  }

  public List<StockTransaction> loadAll() {
    lock.readLock().lock();
    try {
      if (!Files.exists(filePath)) {
        return new ArrayList<>();
      }
      byte[] bytes = Files.readAllBytes(filePath);
      if (bytes.length == 0) {
        return new ArrayList<>();
      }
      return mapper.readValue(bytes, new TypeReference<List<StockTransaction>>() {});
    } catch (IOException e) {
      throw new StorageException("读取流水存储文件失败: " + filePath, e);
    } finally {
      lock.readLock().unlock();
    }
  }

  public void saveAll(List<StockTransaction> transactions) {
    lock.writeLock().lock();
    try {
      Path parent = filePath.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      byte[] bytes = mapper.writeValueAsBytes(transactions);
      Files.write(filePath, bytes);
    } catch (IOException e) {
      throw new StorageException("写入流水存储文件失败: " + filePath, e);
    } finally {
      lock.writeLock().unlock();
    }
  }
}
