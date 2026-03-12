package xyz.krevis.learn.dateconversion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Getter;

@Getter
public class ResponseData {

    private LocalDate date;

    private LocalDateTime dateTime;

    private LocalTime time;

    public ResponseData(LocalDate date) {
        this.date = date;
    }

    public ResponseData(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public ResponseData(LocalTime time) {
        this.time = time;
    }
}
