package xyz.krevis.learn.dateconversion;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.format.datetime.DateFormatter;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("DateConversionController /request-param 엔드포인트 테스트 (전체 컨텍스트)")
@Slf4j
class DateConversionControllerTest {

    private static final LocalDateTime TEST_DATE_TIME = LocalDateTime.of(2026, 3, 12, 14, 30, 0);

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("스프링 MVC 기본 날짜 포맷터는 DateFormat.SHORT 로케일 기반 포맷을 사용한다")
    void springDefaultDateFormatter_usesLocaleBasedShortFormat() throws Exception {
        DateFormatter formatter = new DateFormatter();
        // Spring DateFormatter 기본 스타일은 'SS'(short date + short time)
        // Java DateFormat 출력과 파싱 형식이 로케일별로 다를 수 있으므로, 같은 포맷터로 출력 후 파싱

        for (Locale locale : new Locale[]{Locale.KOREA, Locale.US, Locale.JAPAN}) {
            String shortFormatDateString = formatter.print(toDate(TEST_DATE_TIME), locale);
            // 일부 로케일(예: ko_KR)은 JDK SHORT가 날짜만 포함해 시간이 안 나올 수 있음. 참고용으로 전체 시각도 로깅
            log.info("{} > shortFormatDateString: {} (전체: {})", locale, shortFormatDateString, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(TEST_DATE_TIME));

            Date parsed = formatter.parse(shortFormatDateString, locale);
            assertThat(parsed).isNotNull();
            assertThat(toLocalDateTime(parsed).toLocalDate()).isEqualTo(TEST_DATE_TIME.toLocalDate());
        }
    }

    private static Date toDate(LocalDateTime dateTime) {
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    @Test
    @DisplayName("GET /request-param/date?date=2026-03-11 → 200, 응답에 해당 날짜가 ISO 형식으로 포함된다")
    void requestParamDate_returns200_withDateInBody() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            "/request-param/date?date=2026-03-11",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<Map<String, Object>>() {
            });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("date")).isEqualTo("2026-03-11");
    }

    @Test
    @DisplayName("GET /request-param/date-time?dateTime=2026-03-11T14:30:00 → 200, 응답에 해당 날짜시간이 ISO 형식으로 포함된다")
    void requestParamDateTime_returns200_withDateTimeInBody() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            "/request-param/date-time?dateTime=2026-03-11T14:30:00",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<Map<String, Object>>() {
            });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("dateTime")).isEqualTo("2026-03-11T14:30:00");
    }

    @Test
    @DisplayName("GET /request-param/time?time=14:30:00 → 200, 응답에 해당 시간이 ISO 형식으로 포함된다")
    void requestParamTime_returns200_withTimeInBody() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            "/request-param/time?time=14:30:00",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<Map<String, Object>>() {
            });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("time")).isEqualTo("14:30:00");
    }
}
