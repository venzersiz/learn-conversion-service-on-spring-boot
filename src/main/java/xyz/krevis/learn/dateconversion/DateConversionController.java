package xyz.krevis.learn.dateconversion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DateConversionController {

    @GetMapping("/request-param/date")
    public ResponseData requestParamDate(@RequestParam LocalDate date) {
        return new ResponseData(date);
    }

    @GetMapping("/request-param/date-time")
    public ResponseData requestParamDateTime(@RequestParam LocalDateTime dateTime) {
        return new ResponseData(dateTime);
    }

    @GetMapping("/request-param/time")
    public ResponseData requestParamTime(@RequestParam LocalTime time) {
        return new ResponseData(time);
    }
}
