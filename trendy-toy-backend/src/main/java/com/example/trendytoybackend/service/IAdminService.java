package com.example.trendytoybackend.service;

import java.util.Map;

/**
 * 运营大屏统计与全域画像业务接口
 */
public interface IAdminService {

    /**
     * 获取大屏核心指标及图表统计数据
     */
    Map<String, Object> getDashboardStats();

    /**
     * 计算并获取指定用户的画像标签及多维评分
     */
    Map<String, Object> getUserPersona(Long userId);
}