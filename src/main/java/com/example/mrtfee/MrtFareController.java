package com.example.mrtfee;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Controller
public class MrtFareController {

    private final HolidayService holidayService;

    public MrtFareController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/workdays")
    @ResponseBody
    public List<LocalDate> getWorkdays(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Set<LocalDate> holidays = holidayService.getHolidays();
        List<LocalDate> workdays = new ArrayList<>();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            if (!holidays.contains(date)) {
                workdays.add(date);
            }
        }
        return workdays;
    }

    @PostMapping("/calculate")
    @ResponseBody
    public CalculationResponse calculate(@RequestBody CalculationRequest request) {
        long totalFare = 0;
        final long officeFare = 90;
        final long wfhFare = 60;
        final long leaveFare = 0;

        for (DayStatus dayStatus : request.getDayStatuses()) {
            switch (dayStatus.getStatus()) {
                case "OFFICE":
                    totalFare += officeFare;
                    break;
                case "WFH":
                    totalFare += wfhFare;
                    break;
                case "LEAVE":
                    totalFare += leaveFare;
                    break;
            }
        }

        return new CalculationResponse(totalFare);
    }

    // --- DTO Classes ---

    public static class DayStatus {
        private String date;
        private String status; // e.g., "OFFICE", "WFH", "LEAVE"

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class CalculationRequest {
        private List<DayStatus> dayStatuses;

        public List<DayStatus> getDayStatuses() { return dayStatuses; }
        public void setDayStatuses(List<DayStatus> dayStatuses) { this.dayStatuses = dayStatuses; }
    }

    public static class CalculationResponse {
        private long totalFare;

        public CalculationResponse(long totalFare) {
            this.totalFare = totalFare;
        }

        public long getTotalFare() {
            return totalFare;
        }
    }
}
