package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class ContractComparisonService {

    public Map<String, Object> processContractData(List<List<String>> excelData) {
        if (excelData == null || excelData.isEmpty()) {
            return createEmptyResult();
        }

        // 헤더 행이 있다고 가정하고 데이터 추출
        List<List<String>> processedData = new ArrayList<>();

        // 헤더 행 복사 (첫 번째 행)
        if (!excelData.isEmpty()) {
            List<String> headerRow = new ArrayList<>(excelData.get(0));
            // F열에 "금액 차이" 헤더 추가
            while (headerRow.size() < 6) {
                headerRow.add("");
            }
            headerRow.set(5, "금액 차이"); // F열 (인덱스 5)
            processedData.add(headerRow);
        }

        // 계약 데이터 수집
        Map<String, ContractInfo> bColumnContracts = new HashMap<>(); // B열 계약번호와 C열 금액
        Map<String, ContractInfo> dColumnContracts = new HashMap<>(); // D열 계약번호와 E열 금액
        Set<String> allContractNumbers = new LinkedHashSet<>();

        // 데이터 행 처리 (헤더 제외)
        for (int i = 1; i < excelData.size(); i++) {
            List<String> row = excelData.get(i);

            // B열 계약번호와 C열 금액 처리
            if (row.size() > 1 && isNotEmpty(row.get(1))) { // B열 (인덱스 1)
                String contractNumber = row.get(1).trim();
                String amount = row.size() > 2 ? row.get(2) : ""; // C열 (인덱스 2)
                bColumnContracts.put(contractNumber, new ContractInfo(contractNumber, amount, i));
                allContractNumbers.add(contractNumber);
            }

            // D열 계약번호와 E열 금액 처리
            if (row.size() > 3 && isNotEmpty(row.get(3))) { // D열 (인덱스 3)
                String contractNumber = row.get(3).trim();
                String amount = row.size() > 4 ? row.get(4) : ""; // E열 (인덱스 4)
                dColumnContracts.put(contractNumber, new ContractInfo(contractNumber, amount, i));
                allContractNumbers.add(contractNumber);
            }
        }

        // 정렬된 계약번호별로 새로운 행 생성
        for (String contractNumber : allContractNumbers) {
            ContractInfo bContract = bColumnContracts.get(contractNumber);
            ContractInfo dContract = dColumnContracts.get(contractNumber);

            List<String> newRow = createNewRow(bContract, dContract, contractNumber);
            processedData.add(newRow);
        }

        // 결과 생성
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("originalRowCount", excelData.size());
        result.put("processedRowCount", processedData.size());
        result.put("uniqueContracts", allContractNumbers.size());
        result.put("matchingContracts", countMatchingContracts(bColumnContracts, dColumnContracts));
        result.put("bOnlyContracts", bColumnContracts.size() - countMatchingContracts(bColumnContracts, dColumnContracts));
        result.put("dOnlyContracts", dColumnContracts.size() - countMatchingContracts(bColumnContracts, dColumnContracts));
        result.put("data", processedData);

        log.info("Contract processing completed. Total unique contracts: {}", allContractNumbers.size());

        return result;
    }

    private List<String> createNewRow(ContractInfo bContract, ContractInfo dContract, String contractNumber) {
        List<String> newRow = Arrays.asList("", "", "", "", "", ""); // 6개 열 초기화

        if (bContract != null && dContract != null) {
            // 양쪽 모두 존재하는 경우
            newRow.set(1, bContract.contractNumber); // B열
            newRow.set(2, bContract.amount);         // C열
            newRow.set(3, dContract.contractNumber); // D열
            newRow.set(4, dContract.amount);         // E열
            newRow.set(5, calculateDifference(bContract.amount, dContract.amount)); // F열
        } else if (bContract != null) {
            // B열에만 존재하는 경우
            newRow.set(1, bContract.contractNumber); // B열
            newRow.set(2, bContract.amount);         // C열
            newRow.set(3, "");                       // D열 비움
            newRow.set(4, "");                       // E열 비움
            newRow.set(5, bContract.amount + " (B열만)"); // F열
        } else if (dContract != null) {
            // D열에만 존재하는 경우
            newRow.set(1, "");                       // B열 비움
            newRow.set(2, "");                       // C열 비움
            newRow.set(3, dContract.contractNumber); // D열
            newRow.set(4, dContract.amount);         // E열
            newRow.set(5, dContract.amount + " (D열만)"); // F열
        }

        return new ArrayList<>(newRow); // 수정 가능한 리스트로 변환
    }

    private String calculateDifference(String amount1, String amount2) {
        try {
            BigDecimal amt1 = parseAmount(amount1);
            BigDecimal amt2 = parseAmount(amount2);
            BigDecimal difference = amt1.subtract(amt2);
            return difference.toString();
        } catch (Exception e) {
            log.warn("Failed to calculate difference between {} and {}: {}", amount1, amount2, e.getMessage());
            return "계산 불가";
        }
    }

    private BigDecimal parseAmount(String amount) {
        if (amount == null || amount.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 쉼표 제거하고 숫자만 추출
        String cleanAmount = amount.trim().replaceAll("[^0-9.-]", "");
        return new BigDecimal(cleanAmount);
    }

    private int countMatchingContracts(Map<String, ContractInfo> bContracts, Map<String, ContractInfo> dContracts) {
        int count = 0;
        for (String contractNumber : bContracts.keySet()) {
            if (dContracts.containsKey(contractNumber)) {
                count++;
            }
        }
        return count;
    }

    private boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private Map<String, Object> createEmptyResult() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("originalRowCount", 0);
        result.put("processedRowCount", 0);
        result.put("uniqueContracts", 0);
        result.put("matchingContracts", 0);
        result.put("bOnlyContracts", 0);
        result.put("dOnlyContracts", 0);
        result.put("data", new ArrayList<>());
        return result;
    }

    // 내부 클래스: 계약 정보를 담는 데이터 구조
    private static class ContractInfo {
        String contractNumber;
        String amount;
        int originalRowIndex;

        ContractInfo(String contractNumber, String amount, int originalRowIndex) {
            this.contractNumber = contractNumber;
            this.amount = amount;
            this.originalRowIndex = originalRowIndex;
        }
    }
}