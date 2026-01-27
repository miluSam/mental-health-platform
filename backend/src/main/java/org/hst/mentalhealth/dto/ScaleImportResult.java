package org.hst.mentalhealth.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * 量表导入结果
 */
@Data
public class ScaleImportResult {
    
    private boolean success;
    private String message;
    private Long scaleId;
    private String scaleName;
    private int totalQuestions;
    private int importedQuestions;
    private List<String> errors = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();
    
    public static ScaleImportResult success(Long scaleId, String scaleName, int totalQuestions) {
        ScaleImportResult result = new ScaleImportResult();
        result.setSuccess(true);
        result.setMessage("导入成功");
        result.setScaleId(scaleId);
        result.setScaleName(scaleName);
        result.setTotalQuestions(totalQuestions);
        result.setImportedQuestions(totalQuestions);
        return result;
    }
    
    public static ScaleImportResult error(String message) {
        ScaleImportResult result = new ScaleImportResult();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }
    
    public void addError(String error) {
        this.errors.add(error);
    }
    
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }
}
