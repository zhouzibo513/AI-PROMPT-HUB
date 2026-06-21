package com.nuaa.ai_prompthub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

// 分类实体（Category）
// 责任：保存 Prompt 分类信息，便于按分类检索和聚合统计。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_category")
public class Category {

	// 主键：分类ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 分类名称（唯一）
	@Column(nullable = false, unique = true, length = 50)
	private String name;

	// 分类描述
	@Column
	private String description;

	// 创建时间
	@CreationTimestamp
	@Column(name = "create_time", updatable = false)
	private LocalDateTime createTime;
}


