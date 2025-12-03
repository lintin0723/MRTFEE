package com.example.mrtfee;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HolidayService {

    // A hardcoded, verified list of Taiwan's 2025 national holidays.
    private static final List<LocalDate> NATIONAL_HOLIDAYS_2025 = List.of(
            LocalDate.of(2025, 1, 1),   // New Year's Day
            LocalDate.of(2025, 1, 28),  // Lunar New Year's Eve
            LocalDate.of(2025, 1, 29),  // Lunar New Year
            LocalDate.of(2025, 1, 30),  // Lunar New Year
            LocalDate.of(2025, 1, 31),  // Lunar New Year
            LocalDate.of(2025, 2, 28),  // 228 Peace Memorial Day
            LocalDate.of(2025, 4, 4),   // Children's Day
            // Note: Tomb Sweeping Day (Apr 5) and Dragon Boat Festival (May 31) are on Saturdays in 2025, so they are already covered by weekend logic.
            LocalDate.of(2025, 10, 6),  // Mid-Autumn Festival
            LocalDate.of(2025, 10, 10), // National Day
            LocalDate.of(2025, 10, 24), // 光復節
            LocalDate.of(2025, 12, 25) // 行憲
    );

    private Set<LocalDate> allNonWorkdays = new HashSet<>();

    @PostConstruct
    public void init() {
        System.out.println("======================================================================");
        System.out.println("HolidayService is initializing in OFFLINE mode.");
        
        // 1. Add all national holidays
        allNonWorkdays.addAll(NATIONAL_HOLIDAYS_2025);

        // 2. Add all Saturdays and Sundays for the year 2025
        LocalDate yearStart = LocalDate.of(2025, Month.JANUARY, 1);
        LocalDate yearEnd = LocalDate.of(2025, Month.DECEMBER, 31);

        for (LocalDate date = yearStart; !date.isAfter(yearEnd); date = date.plusDays(1)) {
            DayOfWeek day = date.getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                allNonWorkdays.add(date);
            }
        }
        
        System.out.println("Successfully generated " + allNonWorkdays.size() + " non-workdays (weekends + holidays) for 2025.");
        System.out.println("National holidays loaded: " + NATIONAL_HOLIDAYS_2025.stream().sorted().collect(Collectors.toList()));
        System.out.println("======================================================================");
    }

    /**
     * Returns a complete set of all non-workdays in 2025, including weekends and national holidays.
     */
    public Set<LocalDate> getHolidays() {
        return allNonWorkdays;
    }
}
