package org.hst.mentalhealth.service;

import java.util.List;
import java.util.Map;

/**
 * 数据管理服务接口
 */
public interface DataManageService {
    
    /**
     * 获取全校心理健康整体状况
     */
    Map<String, Object> getOverallMentalHealthStatus();
    
    /**
     * 获取各年级风险分布
     */
    Map<String, Object> getRiskDistributionByGrade();
    
    /**
     * 获取各专业风险分布
     */
    Map<String, Object> getRiskDistributionByMajor();
    
    /**
     * 获取年度变化趋势
     */
    Map<String, Object> getYearlyTrend(Integer year);
    
    /**
     * 生成全校心理健康分析报告
     */
    Map<String, Object> generateSchoolReport();
    
    /**
     * 备份数据库
     */
    String backupDatabase();
    
    /**
     * 恢复数据库
     */
    void restoreDatabase(String backupFile);
    
    /**
     * 获取备份文件列表
     */
    List<Map<String, Object>> getBackupFiles();
    
    /**
     * 删除备份文件
     */
    void deleteBackupFile(String backupFileName);
}
