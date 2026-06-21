package com.nuaa.ai_prompthub.adapter;

import java.util.List;

// 数据导出器接口（适配器模式 —— Target）
// 责任：定义统一的数据导出接口，不同适配器将领域模型转换为各种目标格式。
// 设计说明：适配器模式的关键在于"接口转换"——领域模型（Prompt）的接口与外部系统所需格式不兼容，
//          适配器负责桥接两者，使客户端可以用统一方式调用不同格式的导出。
public interface DataExporter<T, R> {

    // 导出单条数据
    R export(T data);

    // 导出批量数据
    R exportList(List<T> dataList);

    // 获取导出格式名称
    String getFormatName();

    // 获取导出文件的 MIME 类型
    String getMimeType();
}
