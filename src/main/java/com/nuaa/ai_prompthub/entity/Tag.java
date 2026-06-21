package com.nuaa.ai_prompthub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

// 标签实体（Tag）
// 责任：存储标签元数据，Prompt 与 Tag 为多对多关系。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_tag")
public class Tag {

    // 主键：标签ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 标签名称（唯一）
    @Column(nullable = false, unique = true, length = 50)
    private String name;
}
