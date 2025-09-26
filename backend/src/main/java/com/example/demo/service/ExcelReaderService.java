package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ExcelReaderService {

    public Map<String, Object> readFirstSheet(MultipartFile file) throws IOException {
        Workbook workbook = null;
        try {
            // 파일 확장자에 따라 적절한 Workbook 생성
            if (file.getOriginalFilename().toLowerCase().endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(file.getInputStream());
            } else if (file.getOriginalFilename().toLowerCase().endsWith(".xls")) {
                workbook = new HSSFWorkbook(file.getInputStream());
            } else {
                throw new IllegalArgumentException("지원하지 않는 파일 형식입니다.");
            }

            // 첫 번째 시트 가져오기
            Sheet firstSheet = workbook.getSheetAt(0);
            String sheetName = firstSheet.getSheetName();

            log.info("Reading first sheet: {}", sheetName);

            // 시트 데이터 읽기
            List<List<String>> sheetData = readSheetData(firstSheet);

            // 결과 맵 생성
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("sheetName", sheetName);
            result.put("totalSheets", workbook.getNumberOfSheets());
            result.put("rowCount", sheetData.size());
            result.put("columnCount", sheetData.isEmpty() ? 0 : sheetData.get(0).size());
            result.put("data", sheetData);

            return result;

        } finally {
            if (workbook != null) {
                workbook.close();
            }
        }
    }

    private List<List<String>> readSheetData(Sheet sheet) {
        List<List<String>> sheetData = new ArrayList<>();

        for (Row row : sheet) {
            List<String> rowData = new ArrayList<>();

            // 각 행의 마지막 셀 번호까지 반복
            int lastCellNum = row.getLastCellNum();
            if (lastCellNum <= 0) {
                // 빈 행인 경우 빈 리스트 추가하고 계속
                sheetData.add(rowData);
                continue;
            }

            for (int cellIndex = 0; cellIndex < lastCellNum; cellIndex++) {
                Cell cell = row.getCell(cellIndex);
                String cellValue = getCellValueAsString(cell);
                rowData.add(cellValue);
            }

            sheetData.add(rowData);
        }

        return sheetData;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // 숫자값에서 불필요한 소수점 제거
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == Math.floor(numericValue)) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        return cell.getCellFormula();
                    }
                }
            case BLANK:
            default:
                return "";
        }
    }
}