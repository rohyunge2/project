# 백엔드 프로젝트 계획서

## 프로젝트 개요
- **기술 스택**: Spring Boot 3.2.0, Java 17, Gradle
- **주요 기능**: 엑셀 파일 업로드, 계약 데이터 비교 분석, REST API 제공

## 현재 구현된 기능

### 1. 기본 프로젝트 구조
```
backend/
├── src/main/java/com/example/demo/
│   ├── DemoApplication.java (메인 애플리케이션)
│   ├── config/
│   │   └── CorsConfig.java (CORS 설정)
│   ├── controller/
│   │   ├── HelloController.java (기본 API)
│   │   └── FileUploadController.java (파일 업로드 API)
│   └── service/
│       ├── ExcelReaderService.java (엑셀 읽기 서비스)
│       └── ContractComparisonService.java (계약 비교 서비스)
├── src/main/resources/
│   └── application.yml (애플리케이션 설정)
├── build.gradle (의존성 관리)
├── gradlew.bat (Gradle 래퍼)
└── plans.md (프로젝트 계획서)
```

### 2. 주요 의존성
```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.apache.poi:poi:5.2.3'
    implementation 'org.apache.poi:poi-ooxml:5.2.3'
    runtimeOnly 'com.h2database:h2'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

- **Apache POI**: 엑셀 파일 읽기 및 처리
- **H2 Database**: 인메모리 데이터베이스 (개발용)
- **Lombok**: 코드 간소화

### 3. 애플리케이션 설정 (application.yml)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: update
    show-sql: true

server:
  port: 8080

logging:
  level:
    com.example.demo: DEBUG
```

### 4. CORS 설정 (CorsConfig.java)
```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        // ...
    }
}
```

### 5. 핵심 API 엔드포인트

#### 기본 테스트 API (HelloController.java)
```java
@RestController
@RequestMapping("/api")
public class HelloController {
    @GetMapping("/hello")
    public Map<String, String> hello();

    @GetMapping("/hello/{name}")
    public Map<String, String> helloName(@PathVariable String name);
}
```

#### 파일 업로드 API (FileUploadController.java)
```java
@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "http://localhost:3000")
public class FileUploadController {

    @PostMapping("/excel")
    public ResponseEntity<Map<String, Object>> uploadExcel(@RequestParam("file") MultipartFile file);
}
```

**주요 기능:**
- 파일 유효성 검사 (비어있음, 엑셀 파일 형식)
- ExcelReaderService를 통한 파일 읽기
- ContractComparisonService를 통한 계약 비교
- 에러 처리 및 적절한 HTTP 상태 코드 반환

### 6. 엑셀 읽기 서비스 (ExcelReaderService.java)

#### 주요 메소드
```java
public Map<String, Object> readFirstSheet(MultipartFile file) throws IOException {
    // 파일 확장자에 따라 적절한 Workbook 생성
    // 첫 번째 시트 읽기
    // 모든 행과 열 데이터 추출
    // 결과 맵 생성 및 반환
}
```

#### 지원 기능
- **.xlsx**, **.xls** 파일 모두 지원
- **XSSFWorkbook** (xlsx), **HSSFWorkbook** (xls) 자동 선택
- 모든 셀 타입 처리 (문자열, 숫자, 날짜, 수식, 불린)
- 빈 셀 및 빈 행 처리

#### 셀 데이터 변환 로직
```java
private String getCellValueAsString(Cell cell) {
    switch (cell.getCellType()) {
        case STRING: return cell.getStringCellValue();
        case NUMERIC:
            if (DateUtil.isCellDateFormatted(cell)) {
                return cell.getDateCellValue().toString();
            } else {
                // 정수형 숫자는 소수점 제거
                double numericValue = cell.getNumericCellValue();
                if (numericValue == Math.floor(numericValue)) {
                    return String.valueOf((long) numericValue);
                }
                return String.valueOf(numericValue);
            }
        case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
        case FORMULA: // 수식 처리 로직
        case BLANK:
        default: return "";
    }
}
```

### 7. 계약 비교 서비스 (ContractComparisonService.java)

#### 핵심 기능
**계약 데이터 매칭 및 비교:**
- B열(계약번호) + C열(금액) 추출
- D열(계약번호) + E열(금액) 추출
- 계약번호 기준으로 매칭
- 금액 차이 계산 및 F열에 추가

#### 주요 메소드
```java
public Map<String, Object> processContractData(List<List<String>> excelData) {
    // 1. 계약 데이터 수집 (B-C열, D-E열)
    // 2. 계약번호별 매칭
    // 3. 새로운 행 생성 및 금액 차이 계산
    // 4. 통계 정보 생성
}
```

#### 데이터 처리 로직

**1. 계약 정보 추출**
```java
Map<String, ContractInfo> bColumnContracts = new HashMap<>(); // B열 계약번호 + C열 금액
Map<String, ContractInfo> dColumnContracts = new HashMap<>(); // D열 계약번호 + E열 금액
```

**2. 매칭 및 행 생성**
- **양쪽 모두 존재**: B열에 계약번호, C열에 금액, D열에 계약번호, E열에 금액, F열에 금액 차이
- **B열에만 존재**: B-C열 채움, D-E열 비움, F열에 금액
- **D열에만 존재**: B-C열 비움, D-E열 채움, F열에 금액

**3. 금액 차이 계산**
```java
private String calculateDifference(String amount1, String amount2) {
    try {
        BigDecimal amt1 = parseAmount(amount1);
        BigDecimal amt2 = parseAmount(amount2);
        BigDecimal difference = amt1.subtract(amt2);
        return difference.toString();
    } catch (Exception e) {
        return "계산 불가";
    }
}
```

#### 내부 데이터 구조
```java
private static class ContractInfo {
    String contractNumber;  // 계약번호
    String amount;         // 금액
    int originalRowIndex;  // 원본 행 위치
}
```

### 8. API 응답 데이터 구조

#### 성공 응답
```json
{
  "message": "파일 업로드 및 계약 비교 분석 완료",
  "filename": "contracts.xlsx",
  "size": 12345,
  "contentType": "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
  "originalExcelData": {
    "sheetName": "Sheet1",
    "totalSheets": 1,
    "rowCount": 10,
    "columnCount": 6,
    "data": [...]
  },
  "contractComparison": {
    "originalRowCount": 10,
    "processedRowCount": 8,
    "uniqueContracts": 7,
    "matchingContracts": 5,
    "bOnlyContracts": 1,
    "dOnlyContracts": 1,
    "data": [
      ["", "계약번호", "금액", "계약번호", "금액", "금액 차이"],
      ["", "C001", "100000", "C001", "95000", "5000"],
      ["", "C002", "200000", "", "", "200000"],
      ["", "", "", "C003", "150000", "150000"]
    ]
  }
}
```

#### 에러 응답
```json
{
  "error": "파일이 비어있습니다."
}
// 또는
{
  "error": "엑셀 파일(.xlsx, .xls)만 업로드 가능합니다."
}
// 또는
{
  "error": "파일 업로드 중 오류가 발생했습니다: 상세 메시지"
}
```

### 9. 에러 처리 및 검증

#### 파일 검증
- **빈 파일 체크**: `file.isEmpty()`
- **파일 형식 검증**: 확장자 및 Content-Type 확인
- **엑셀 파일 여부**: `.xlsx`, `.xls`, MIME 타입 검증

#### 예외 처리
- **IOException**: 파일 읽기 오류
- **IllegalArgumentException**: 지원하지 않는 파일 형식
- **NumberFormatException**: 금액 파싱 오류
- **일반 Exception**: 예상치 못한 오류

### 10. 개발 및 배포 환경

#### 개발 환경
- **Java**: 17
- **Spring Boot**: 3.2.0
- **빌드 도구**: Gradle 8.4
- **데이터베이스**: H2 (인메모리)
- **서버 포트**: 8080

#### H2 데이터베이스 접속 정보
- **콘솔 URL**: http://localhost:8080/h2-console
- **JDBC URL**: jdbc:h2:mem:testdb
- **Username**: sa
- **Password**: (공백)

### 11. 주요 기술적 특징

#### Spring Boot 기능 활용
- **@RestController**: RESTful API 구현
- **@CrossOrigin**: CORS 정책 설정
- **@RequestParam**: 멀티파트 파일 파라미터 처리
- **ResponseEntity**: HTTP 응답 상태 코드 제어

#### 파일 처리
- **MultipartFile**: Spring의 파일 업로드 인터페이스
- **Apache POI**: 엑셀 파일 파싱 라이브러리
- **InputStream**: 파일 스트림 처리

#### 데이터 처리
- **BigDecimal**: 정확한 금액 계산
- **HashMap/LinkedHashMap**: 계약 데이터 매핑
- **LinkedHashSet**: 순서 보장된 고유 계약번호 관리

#### 로깅 및 모니터링
- **Lombok @Slf4j**: 구조화된 로깅
- **Spring Boot Actuator**: 애플리케이션 상태 모니터링 (필요시 추가)

## 실행 방법

### 1. IDE에서 실행
- IntelliJ IDEA 또는 VS Code에서 `DemoApplication.java` 실행
- 또는 IDE의 Spring Boot 실행 버튼 사용

### 2. 명령행에서 실행 (Gradle 필요)
```bash
cd backend
gradle bootRun
# 또는
./gradlew bootRun  # Unix/Mac
gradlew.bat bootRun  # Windows
```

### 3. JAR 빌드 후 실행
```bash
cd backend
gradle build
java -jar build/libs/demo-0.0.1-SNAPSHOT.jar
```

## API 테스트 방법

### 1. 기본 API 테스트
```bash
curl http://localhost:8080/api/hello
curl http://localhost:8080/api/hello/Claude
```

### 2. 파일 업로드 API 테스트
```bash
curl -X POST \
  http://localhost:8080/api/upload/excel \
  -H 'Content-Type: multipart/form-data' \
  -F 'file=@path/to/your/excel/file.xlsx'
```

## 기술 스택 요약
- **프레임워크**: Spring Boot 3.2.0
- **언어**: Java 17
- **빌드 도구**: Gradle 8.4
- **데이터베이스**: H2 (개발용)
- **엑셀 처리**: Apache POI 5.2.3
- **로깅**: Logback + Lombok SLF4J
- **테스트**: Spring Boot Test Starter