# 프론트엔드 프로젝트 계획서

## 프로젝트 개요
- **기술 스택**: React (Create React App), Axios
- **주요 기능**: 엑셀 파일 업로드, 백엔드 연동, 계약 비교 결과 표시

## 현재 구현된 기능

### 1. 기본 프로젝트 구조
```
my-react-app/
├── src/
│   ├── App.js (메인 컴포넌트)
│   ├── App.css (스타일링)
│   └── index.js (진입점)
├── public/
├── package.json
└── plans.md (프로젝트 계획서)
```

### 2. 의존성 라이브러리
- **axios**: HTTP 클라이언트 라이브러리로 백엔드 API 통신

### 3. 상태 관리
```javascript
const [selectedFile, setSelectedFile] = useState(null);
const [isUploading, setIsUploading] = useState(false);
const [analysisResult, setAnalysisResult] = useState(null);
```

- `selectedFile`: 선택된 엑셀 파일 (File 객체)
- `isUploading`: 파일 업로드 진행 상태 (로딩 상태)
- `analysisResult`: 백엔드에서 받은 분석 결과 데이터

### 4. 핵심 이벤트 핸들러

#### 파일 업로드 처리
```javascript
const handleFileUpload = (event) => {
  const file = event.target.files[0];
  if (file) {
    setSelectedFile(file);
    console.log('Selected file:', file.name);
  }
};
```

#### 파일 제거 처리
```javascript
const handleRemoveFile = () => {
  setSelectedFile(null);
  setAnalysisResult(null); // 분석 결과도 함께 초기화
  document.getElementById('excel-upload').value = '';
};
```

#### 분석 처리 (백엔드 API 호출)
```javascript
const handleAnalyze = async () => {
  if (!selectedFile) return;

  setIsUploading(true);
  const formData = new FormData();
  formData.append('file', selectedFile);

  try {
    const response = await axios.post('http://localhost:8080/api/upload/excel', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    setAnalysisResult(response.data);
    alert('파일 분석 완료!');
  } catch (error) {
    alert('파일 업로드 실패: ' + (error.response?.data?.message || error.message));
  } finally {
    setIsUploading(false);
  }
};
```

### 5. UI 컴포넌트 구조
```
App
└── header (App-header)
    ├── 파일 업로드 섹션
    │   ├── [조건부] 파일 정보 표시 영역 (파일명 + X버튼)
    │   ├── 숨겨진 file input
    │   ├── 업로드 버튼 (label)
    │   └── [조건부] 분석 버튼
    └── [조건부] 분석 결과 표시 섹션
        ├── 통계 정보 (총 계약 수, 매칭 계약 등)
        └── 결과 테이블
```

### 6. 분석 결과 테이블 기능

#### 테이블 구조
- **헤더**: B(계약번호), C(금액), D(계약번호), E(금액), F(금액 차이)
- **데이터**: 백엔드에서 처리된 계약 비교 결과
- **A열 제외**: 원본 데이터의 A열은 화면에서 숨김

#### 데이터 처리 로직
```javascript
{analysisResult.contractComparison?.data?.slice(1).map((row, index) => (
  <tr key={index}>
    {row.slice(1).map((cell, cellIndex) => (
      <td key={cellIndex}>
        {cellIndex === 4 ?
          // F열(금액 차이)인 경우 괄호 부분 제거
          (cell || '-').toString().replace(/\s*\([^)]*\)$/, '')
          :
          (cell || '-')
        }
      </td>
    ))}
  </tr>
))}
```

#### 통계 정보 표시
```javascript
<span>총 계약 수: {analysisResult.contractComparison?.uniqueContracts || 0}</span>
<span>매칭 계약: {analysisResult.contractComparison?.matchingContracts || 0}</span>
<span>B열만: {analysisResult.contractComparison?.bOnlyContracts || 0}</span>
<span>D열만: {analysisResult.contractComparison?.dOnlyContracts || 0}</span>
```

### 7. 스타일링 시스템

#### 테이블 스타일
```javascript
const tableHeaderStyle = {
  padding: '12px 8px',
  textAlign: 'left',
  fontWeight: 'bold',
  color: '#333',
  borderBottom: '2px solid #ddd',
  fontSize: '14px'
};

const tableCellStyle = {
  padding: '10px 8px',
  color: '#333',
  fontSize: '13px',
  maxWidth: '150px',
  wordBreak: 'break-word'
};
```

#### 테이블 컨테이너
- 반응형 가로 스크롤 (`overflowX: 'auto'`)
- 백색 배경과 그림자 효과
- 둥근 모서리와 번갈아가는 행 색상

### 8. 백엔드 API 연동

#### API 엔드포인트
- **URL**: `http://localhost:8080/api/upload/excel`
- **메소드**: POST
- **데이터 형식**: multipart/form-data
- **파일 파라미터**: `file`

#### 응답 데이터 구조
```json
{
  "message": "파일 업로드 및 계약 비교 분석 완료",
  "filename": "example.xlsx",
  "contractComparison": {
    "uniqueContracts": 7,
    "matchingContracts": 5,
    "bOnlyContracts": 1,
    "dOnlyContracts": 1,
    "data": [
      ["", "계약번호", "금액", "계약번호", "금액", "금액 차이"],
      ["", "C001", "100000", "C001", "95000", "5000"],
      ...
    ]
  }
}
```

### 9. 사용자 플로우
1. **초기 화면**: 엑셀 파일 업로드 버튼만 표시
2. **파일 선택**: 파일명 표시 + X버튼 + 업로드버튼 + 분석버튼
3. **분석 실행**:
   - 분석 버튼 클릭 → 로딩 상태 ("업로드 중...")
   - 백엔드로 파일 전송 및 계약 비교 처리
   - 결과 수신 후 테이블 표시
4. **결과 확인**: 통계 정보와 상세 비교 테이블 확인
5. **재시작**: X버튼 클릭 시 모든 상태 초기화

### 10. 에러 처리 및 사용자 피드백
- **로딩 상태**: 버튼 비활성화 및 텍스트 변경
- **성공 알림**: "파일 분석 완료!" 알림
- **에러 알림**: 상세 에러 메시지 표시
- **빈 값 처리**: 테이블 셀의 빈 값은 '-'로 표시

### 11. 주요 기술적 특징
- **React Hooks**: useState를 활용한 상태 관리
- **HTTP 통신**: Axios를 이용한 FormData 전송
- **조건부 렌더링**: 상태에 따른 동적 UI 표시
- **배열 처리**: slice()를 활용한 데이터 필터링
- **문자열 처리**: 정규식을 이용한 텍스트 정제
- **반응형 디자인**: 테이블 가로 스크롤 지원

## 기술 스택 요약
- **프론트엔드**: React 18, JavaScript ES6+
- **HTTP 클라이언트**: Axios
- **스타일링**: CSS-in-JS (인라인 스타일)
- **파일 처리**: HTML5 File API + FormData