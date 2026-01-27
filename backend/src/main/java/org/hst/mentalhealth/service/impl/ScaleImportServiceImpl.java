package org.hst.mentalhealth.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hst.mentalhealth.dto.ScaleImportResult;
import org.hst.mentalhealth.entity.Question;
import org.hst.mentalhealth.entity.Scale;
import org.hst.mentalhealth.entity.ScaleDimension;
import org.hst.mentalhealth.mapper.QuestionMapper;
import org.hst.mentalhealth.mapper.ScaleDimensionMapper;
import org.hst.mentalhealth.mapper.ScaleMapper;
import org.hst.mentalhealth.service.ScaleImportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScaleImportServiceImpl implements ScaleImportService {
    
    private final ScaleMapper scaleMapper;
    private final ScaleDimensionMapper dimensionMapper;
    private final QuestionMapper questionMapper;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public ScaleImportResult importFromExcel(MultipartFile file, Long createdBy) {
        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {
            
            // 1. 读取量表基本信息（第一个Sheet）
            Sheet scaleSheet = workbook.getSheetAt(0);
            if (scaleSheet == null) {
                return ScaleImportResult.error("Excel文件格式错误：缺少量表信息Sheet");
            }
            
            Scale scale = parseScaleInfo(scaleSheet, createdBy);
            if (scale == null) {
                return ScaleImportResult.error("无法解析量表基本信息");
            }
            
            // 检查量表编码是否已存在
            Scale existingScale = scaleMapper.selectByCode(scale.getCode());
            if (existingScale != null) {
                return ScaleImportResult.error("量表编码已存在：" + scale.getCode());
            }
            
            // 保存量表
            scaleMapper.insert(scale);
            Long scaleId = scale.getId();
            
            // 2. 读取维度信息（第二个Sheet，可选）
            Map<String, Long> dimensionMap = new HashMap<>();
            if (workbook.getNumberOfSheets() > 2) {
                Sheet dimensionSheet = workbook.getSheetAt(1);
                if (dimensionSheet != null && dimensionSheet.getPhysicalNumberOfRows() > 1) {
                    dimensionMap = parseDimensions(dimensionSheet, scaleId);
                }
            }
            
            // 3. 读取题目信息（最后一个Sheet或第二个Sheet）
            int questionSheetIndex = workbook.getNumberOfSheets() > 2 ? 2 : 1;
            Sheet questionSheet = workbook.getSheetAt(questionSheetIndex);
            if (questionSheet == null) {
                return ScaleImportResult.error("Excel文件格式错误：缺少题目Sheet");
            }
            
            int importedCount = parseQuestions(questionSheet, scaleId, dimensionMap);
            
            // 更新量表题目数
            scale.setTotalQuestions(importedCount);
            scaleMapper.updateById(scale);
            
            log.info("成功导入量表: {}, 题目数: {}", scale.getName(), importedCount);
            return ScaleImportResult.success(scaleId, scale.getName(), importedCount);
            
        } catch (Exception e) {
            log.error("导入量表失败", e);
            return ScaleImportResult.error("导入失败：" + e.getMessage());
        }
    }
    
    @Override
    public byte[] downloadTemplate() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            // 创建单元格样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            // Sheet1: 量表基本信息
            Sheet scaleSheet = workbook.createSheet("量表信息");
            createScaleInfoTemplate(scaleSheet, headerStyle);
            
            // Sheet2: 维度信息（可选）
            Sheet dimensionSheet = workbook.createSheet("维度信息(可选)");
            createDimensionTemplate(dimensionSheet, headerStyle);
            
            // Sheet3: 题目信息
            Sheet questionSheet = workbook.createSheet("题目信息");
            createQuestionTemplate(questionSheet, headerStyle);
            
            workbook.write(out);
            return out.toByteArray();
            
        } catch (Exception e) {
            log.error("生成模板失败", e);
            throw new RuntimeException("生成模板失败：" + e.getMessage());
        }
    }
    
    private Scale parseScaleInfo(Sheet sheet, Long createdBy) {
        Scale scale = new Scale();
        
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            String field = getCellStringValue(row.getCell(0));
            String value = getCellStringValue(row.getCell(1));
            
            if (field == null || value == null) continue;
            
            switch (field) {
                case "量表名称" -> scale.setName(value);
                case "量表编码" -> scale.setCode(value);
                case "量表类型" -> scale.setCategory(parseCategory(value));
                case "量表描述" -> scale.setDescription(value);
                case "测评说明" -> scale.setInstructions(value);
                case "适用人群" -> scale.setApplicablePopulation(value);
                case "预估时长(分钟)" -> scale.setEstimatedMinutes(parseInteger(value));
                case "计分方法" -> scale.setScoringMethod(value);
                case "结果解读" -> scale.setInterpretationGuide(value);
                case "风险阈值" -> scale.setRiskThreshold(value);
            }
        }
        
        if (scale.getName() == null || scale.getCode() == null) {
            return null;
        }
        
        scale.setCreatedBy(createdBy);
        scale.setIsActive(true);
        scale.setIsPublic(true);
        scale.setIsRecommended(false);
        scale.setTotalQuestions(0);
        scale.setCreatedTime(LocalDateTime.now());
        scale.setUpdatedTime(LocalDateTime.now());
        
        return scale;
    }
    
    private Map<String, Long> parseDimensions(Sheet sheet, Long scaleId) {
        Map<String, Long> dimensionMap = new HashMap<>();
        
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            String code = getCellStringValue(row.getCell(0));
            String name = getCellStringValue(row.getCell(1));
            String description = getCellStringValue(row.getCell(2));
            
            if (code == null || name == null) continue;
            
            ScaleDimension dimension = new ScaleDimension();
            dimension.setScaleId(scaleId);
            dimension.setCode(code);
            dimension.setName(name);
            dimension.setDescription(description);
            dimension.setWeight(new java.math.BigDecimal("1.0"));
            dimension.setOrderNum(i);
            dimension.setCreatedTime(LocalDateTime.now());
            
            dimensionMapper.insert(dimension);
            dimensionMap.put(code, dimension.getId());
        }
        
        return dimensionMap;
    }

    
    private int parseQuestions(Sheet sheet, Long scaleId, Map<String, Long> dimensionMap) {
        int count = 0;
        
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            Integer questionNo = parseInteger(getCellStringValue(row.getCell(0)));
            String content = getCellStringValue(row.getCell(1));
            String questionType = getCellStringValue(row.getCell(2));
            String optionsStr = getCellStringValue(row.getCell(3));
            String dimensionCode = getCellStringValue(row.getCell(4));
            String isReverseStr = getCellStringValue(row.getCell(5));
            
            if (questionNo == null || content == null) continue;
            
            Question question = new Question();
            question.setScaleId(scaleId);
            question.setQuestionNo(questionNo);
            question.setOrderNum(questionNo);
            question.setContent(content);
            question.setQuestionType(parseQuestionType(questionType));
            question.setOptions(parseOptions(optionsStr));
            question.setScoringRule("{\"type\":\"direct\"}");
            question.setIsReverse("是".equals(isReverseStr) || "1".equals(isReverseStr));
            question.setIsRequired(true);
            question.setCreatedTime(LocalDateTime.now());
            
            // 设置维度
            if (dimensionCode != null && dimensionMap.containsKey(dimensionCode)) {
                question.setDimensionId(dimensionMap.get(dimensionCode));
            }
            
            questionMapper.insert(question);
            count++;
        }
        
        return count;
    }
    
    private void createScaleInfoTemplate(Sheet sheet, CellStyle headerStyle) {
        String[] fields = {"字段名", "值", "说明"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < fields.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(fields[i]);
            cell.setCellStyle(headerStyle);
        }
        
        String[][] data = {
            {"量表名称", "", "必填，如：抑郁自评量表(SDS)"},
            {"量表编码", "", "必填，唯一标识，如：SDS"},
            {"量表类型", "", "必填，可选：EMOTION(情绪)/STRESS(压力)/INTERPERSONAL(人际)/ACADEMIC(学业)/PERSONALITY(人格)/OTHER(其他)"},
            {"量表描述", "", "选填，量表的详细描述"},
            {"测评说明", "", "选填，给测评者的指导语"},
            {"适用人群", "", "选填，如：适用于成年人"},
            {"预估时长(分钟)", "", "选填，预计完成时间"},
            {"计分方法", "", "选填，计分规则说明"},
            {"结果解读", "", "选填，分数解读指南"},
            {"风险阈值", "", "选填，JSON格式，如：{\"low\":50,\"medium\":60,\"high\":70}"}
        };
        
        for (int i = 0; i < data.length; i++) {
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < data[i].length; j++) {
                row.createCell(j).setCellValue(data[i][j]);
            }
        }
        
        sheet.setColumnWidth(0, 5000);
        sheet.setColumnWidth(1, 10000);
        sheet.setColumnWidth(2, 15000);
    }
    
    private void createDimensionTemplate(Sheet sheet, CellStyle headerStyle) {
        String[] headers = {"维度编码", "维度名称", "维度描述"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 示例数据
        String[][] examples = {
            {"DIM1", "焦虑维度", "评估焦虑相关症状"},
            {"DIM2", "抑郁维度", "评估抑郁相关症状"}
        };
        
        for (int i = 0; i < examples.length; i++) {
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < examples[i].length; j++) {
                row.createCell(j).setCellValue(examples[i][j]);
            }
        }
        
        sheet.setColumnWidth(0, 4000);
        sheet.setColumnWidth(1, 5000);
        sheet.setColumnWidth(2, 10000);
    }
    
    private void createQuestionTemplate(Sheet sheet, CellStyle headerStyle) {
        String[] headers = {"题号", "题目内容", "题目类型", "选项(JSON格式)", "所属维度编码", "是否反向计分"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 示例数据
        String[][] examples = {
            {"1", "我觉得闷闷不乐，情绪低沉", "SINGLE_CHOICE", 
             "[{\"label\":\"没有或很少时间\",\"value\":1},{\"label\":\"少部分时间\",\"value\":2},{\"label\":\"相当多时间\",\"value\":3},{\"label\":\"绝大部分时间\",\"value\":4}]", 
             "", "否"},
            {"2", "我觉得一天中早晨最好", "SINGLE_CHOICE", 
             "[{\"label\":\"没有或很少时间\",\"value\":4},{\"label\":\"少部分时间\",\"value\":3},{\"label\":\"相当多时间\",\"value\":2},{\"label\":\"绝大部分时间\",\"value\":1}]", 
             "", "是"},
            {"3", "请描述您最近的心情", "TEXT", "", "", "否"}
        };
        
        for (int i = 0; i < examples.length; i++) {
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < examples[i].length; j++) {
                row.createCell(j).setCellValue(examples[i][j]);
            }
        }
        
        sheet.setColumnWidth(0, 2000);
        sheet.setColumnWidth(1, 15000);
        sheet.setColumnWidth(2, 4000);
        sheet.setColumnWidth(3, 25000);
        sheet.setColumnWidth(4, 4000);
        sheet.setColumnWidth(5, 4000);
    }
    
    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }
    
    private Integer parseInteger(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return null;
        }
    }
    
    private Scale.ScaleCategory parseCategory(String value) {
        if (value == null) return Scale.ScaleCategory.OTHER;
        try {
            return Scale.ScaleCategory.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return Scale.ScaleCategory.OTHER;
        }
    }
    
    private Question.QuestionType parseQuestionType(String value) {
        if (value == null) return Question.QuestionType.SINGLE_CHOICE;
        try {
            return Question.QuestionType.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return Question.QuestionType.SINGLE_CHOICE;
        }
    }
    
    private String parseOptions(String optionsStr) {
        if (optionsStr == null || optionsStr.isEmpty()) {
            // 默认选项
            return "[{\"label\":\"是\",\"value\":1},{\"label\":\"否\",\"value\":0}]";
        }
        
        // 如果已经是JSON格式，直接返回
        if (optionsStr.startsWith("[")) {
            return optionsStr;
        }
        
        // 尝试解析简单格式：选项1:分值1,选项2:分值2
        try {
            List<Map<String, Object>> options = new ArrayList<>();
            String[] parts = optionsStr.split(",");
            for (String part : parts) {
                String[] kv = part.split(":");
                if (kv.length == 2) {
                    Map<String, Object> option = new HashMap<>();
                    option.put("label", kv[0].trim());
                    option.put("value", Integer.parseInt(kv[1].trim()));
                    options.add(option);
                }
            }
            return objectMapper.writeValueAsString(options);
        } catch (Exception e) {
            return "[{\"label\":\"是\",\"value\":1},{\"label\":\"否\",\"value\":0}]";
        }
    }
}
