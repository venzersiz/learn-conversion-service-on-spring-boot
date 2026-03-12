# `requestParamDate_returns200_withDateInBody` 테스트 응답 오류

## 오류 요약

| 항목           | 내용                                                                              |
|--------------|---------------------------------------------------------------------------------|
| **예상 상태 코드** | 200                                                                             |
| **실제 상태 코드** | 400                                                                             |
| **예외 타입**    | `org.springframework.web.method.annotation.MethodArgumentTypeMismatchException` |
| **핵심 원인**    | `String` → `java.time.LocalDate` 변환 실패                                          |

---

## 상세 오류 메시지

```
Failed to convert value of type 'java.lang.String' to required type 'java.time.LocalDate';
nested exception is org.springframework.core.convert.ConversionFailedException:
  Failed to convert from type [java.lang.String] to type
  [@org.springframework.web.bind.annotation.RequestParam java.time.LocalDate]
  for value [2026-03-11];
  nested exception is java.lang.IllegalArgumentException: Parse attempt failed for value [2026-03-11]
```

애플리케이션에 `String` → `LocalDate` 변환 설정이 없어 발생한다.

---

## 요청/응답 정보 (전체 컨텍스트 테스트 로그 기준)

### HTTP 요청 (TestRestTemplate)

- **HTTP Method**: GET
- **Request URI**: `http://localhost:{RANDOM_PORT}/request-param/date?date=2026-03-11`
- **Parameters**: `date=2026-03-11`
- **Headers**: `Accept: application/json, application/*+json`
- **Body**: null

### Handler

- **Type**: `xyz.krevis.learn.dateconversion.DateConversionController`
- **Method**: `TestController#requestParamDate(LocalDate)`

### Resolved Exception

- **Type**: `org.springframework.web.method.annotation.MethodArgumentTypeMismatchException`
- **로그**: `Could not resolve parameter [0] in public ... TestController.requestParamDate(java.time.LocalDate): ... Parse attempt failed for value [2026-03-11]`

### HTTP 응답

- **Status**: 400 BAD_REQUEST
- **Body**: Spring Boot 기본 오류 JSON
    - `{ "timestamp": "...", "status": 400, "error": "Bad Request", "path": "/request-param/date" }`

---

## 테스트 실패 assertion (전체 컨텍스트 테스트 기준)

```
org.opentest4j.AssertionFailedError: 
expected: 200 OK
 but was: 400 BAD_REQUEST
	at xyz.krevis.learn.dateconversion.DateConversionControllerTest.requestParamDate_returns200_withDateInBody(TestControllerTest.java:34)
```

- `assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK)`에서 기대값 200과 실제값 400이 달라 실패.
- 동일한 원인으로 `requestParamDate_otherValidDate_returnsMatchingBody` (날짜 `2025-12-31` 요청)도 400으로 실패함.

---

## 가능한 대응 방향

1. **애플리케이션에 변환기 등록**
    - `WebMvcConfigurer` 또는 `Converter<String, LocalDate>`를 **애플리케이션 설정**에 등록해  
      `"yyyy-MM-dd"`(ISO-8601) 형식이 `LocalDate`로 파싱되도록 한다.
    - 등록 후에는 현재 전체 컨텍스트 테스트가 통과할 가능성이 높음.
2. **포맷 명시**
    - 컨트롤러에서 `@RequestParam("date") @DateTimeFormat(iso = ISO.DATE) LocalDate date` 등으로  
      포맷을 명시하고, 동일 포맷이 테스트/실제 컨텍스트 모두에서 사용되도록 맞춘다.

위 내용은 `requestParamDate_returns200_withDateInBody` 메서드를 **전체 컨텍스트 테스트**로 실행했을 때의 응답 오류를 정리한 문서이다.
