package com.example.memory.model.entity;

/*
 * 注意：此实体类已被弃用，因为我们现在使用Elasticsearch作为向量存储
 * 如果需要回退到PostgreSQL+pgvector，请取消注释以下代码
 */

/*
import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "long_term_memories")
@Data
public class LongTermMemory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "session_id", nullable = false)
    private String sessionId;
    
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "embedding", columnDefinition = "vector(1536)")
    private float[] embedding;
    
    @Column(name = "memory_type")
    private String memoryType; // FACT, DECISION, PREFERENCE, etc.
    
    @Column(name = "importance_score")
    private Double importanceScore;
    
    @Column(name = "access_count")
    private Integer accessCount = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;
    
    @Column(name = "metadata", columnDefinition = "jsonb")
    private String metadata;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastAccessedAt = LocalDateTime.now();
    }
}
*/