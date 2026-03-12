# `requestParamDateTime` 테스트 문서

## 개요

`DateConversionController#requestParamDateTime` 메서드는 **쿼리 파라미터로 전달된 문자열을 `LocalDateTime`으로 변환**하여 응답에 ISO-8601 형식으로 담아 반환하는지 검증하는 테스트를 설명한다.

| 항목 | 내용 |
|------|------|
| **대상 엔드포인트** | `GET /request-param/date-time` |
| **테스트 메서드** | `requestParamDateTime_returns200_withDateTimeInBody` |
| **테스트 방식** | 전체 컨텍스트 (`@SpringBootTest` + `TestRestTemplate`) |

---

## 테스트 시나리오

### 요청

- **HTTP Method**: GET  
- **Request URI**: `http://localhost:{RANDOM_PORT}/request-param/date-time?dateTime=2026-03-11T14:30:00`  
- **Query Parameter**: `dateTime=2026-03-11T14:30:00` (ISO-8601 날짜시간 문자열)  
- **Headers**: `Accept: application/json, application/*+json`  
- **Body**: null  

### Handler

- **Type**: `xyz.krevis.learn.dateconversion.DateConversionController`  
- **Method**: `requestParamDateTime(@RequestParam LocalDateTime dateTime)`  
- **반환**: `ResponseData(dateTime)` → JSON 직렬화 시 `dateTime` 필드에 ISO 형식 문자열 포함  

### 기대 응답

- **Status**: 200 OK  
- **Body**: `{ "dateTime": "2026-03-11T14:30:00" }`  
  - `ResponseData`의 `dateTime` 필드가 Jackson에 의해 ISO-8601 문자열로 직렬화됨  

---

## 테스트 assertion

| 단계 | 검증 내용 |
|------|-----------|
| 1 | `response.getStatusCode()` == `HttpStatus.OK` (200) |
| 2 | `response.getBody()` != null |
| 3 | `response.getBody().get("dateTime")` == `"2026-03-11T14:30:00"` |

---

## `requestParamDate` 테스트와의 동일성

동일한 패턴으로 작성되어 있다.

| 구분 | requestParamDate | requestParamDateTime |
|------|------------------|----------------------|
| **경로** | `/request-param/date` | `/request-param/date-time` |
| **파라미터 이름** | `date` | `dateTime` |
| **파라미터 타입** | `LocalDate` | `LocalDateTime` |
| **예시 값** | `2026-03-11` | `2026-03-11T14:30:00` |
| **응답 필드** | `date` | `dateTime` |
| **테스트 클래스** | `DateConversionControllerTest` | 동일 |
| **실행 환경** | `SpringBootTest` (RANDOM_PORT) | 동일 |

---

## 참고: 파라미터 변환

- **String → LocalDateTime** 변환은 MVC용 `ConversionService`에 등록된 Formatter/Converter가 수행한다.  
- 기본 포맷은 `spring.mvc.format.date-time` 설정(또는 로케일 기반 SHORT)을 따르며, ISO를 쓰려면 `spring.mvc.format.date-time=iso` 또는 컨트롤러에서 `@DateTimeFormat(iso = ISO.DATE_TIME)` 등으로 명시할 수 있다.  
- 자세한 내용은 `docs/스프링부트-컨트롤러-파라미터-자동타입변환.md`를 참고한다.

---

위 내용은 `requestParamDateTime_returns200_withDateTimeInBody` 테스트의 목적, 요청/응답 형식, 그리고 `requestParamDate` 테스트와의 대응 관계를 정리한 문서이다.
