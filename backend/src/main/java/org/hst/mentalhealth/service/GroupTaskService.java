package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.GroupTaskRequest;
import org.hst.mentalhealth.dto.GroupTaskVO;
import java.util.List;

public interface GroupTaskService {
    
    List<GroupTaskVO> getTeacherTasks(Long teacherId);
    
    GroupTaskVO getTaskById(Long id);
    
    GroupTaskVO createTask(Long teacherId, GroupTaskRequest request);
    
    void cancelTask(Long teacherId, Long taskId);
    
    void updateTaskStatus();
    
    List<GroupTaskVO> getStudentPendingTasks(Long studentId);
}
