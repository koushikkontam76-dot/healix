
package com.hospital.management.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hospital.management.entity.Appointment;
import com.hospital.management.service.AppointmentService;
import com.hospital.management.service.DoctorService;
import com.hospital.management.service.PatientService;

@Controller
public class DashboardController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public DashboardController(
            PatientService patientService,
            DoctorService doctorService,
            AppointmentService appointmentService) {

        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);

        List<Appointment> allAppointments =
                appointmentService.getAllAppointments();

        List<Appointment> upcomingAppointments = allAppointments.stream()
                .filter(a -> a.getAppointmentDate() != null)
                .filter(a -> a.getAppointmentTime() != null)
                .filter(a -> !a.getAppointmentDate().isBefore(today))
                .filter(a -> !"Cancelled".equalsIgnoreCase(a.getStatus()))
                .sorted(Comparator
                        .comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getAppointmentTime))
                .limit(5)
                .collect(Collectors.toList());

        Map<LocalDate, Long> weeklyTrends =
                allAppointments.stream()
                        .filter(a -> a.getAppointmentDate() != null)
                        .filter(a -> !a.getAppointmentDate().isBefore(weekStart))
                        .filter(a -> !a.getAppointmentDate().isAfter(today))
                        .collect(Collectors.groupingBy(
                                Appointment::getAppointmentDate,
                                Collectors.counting()));

        List<Map<String, Object>> weeklyData =
                java.util.stream.IntStream.range(0, 7)
                        .mapToObj(i -> {
                            LocalDate date = weekStart.plusDays(i);
                            return Map.<String, Object>of(
                                    "day", date.getDayOfWeek().name().substring(0, 3),
                                    "count", weeklyTrends.getOrDefault(date, 0L)
                            );
                        })
                        .collect(Collectors.toList());

        YearMonth currentMonth = YearMonth.now();

        List<Map<String, Object>> calendarDays =
                java.util.stream.IntStream.rangeClosed(
                                1, currentMonth.lengthOfMonth())
                        .mapToObj(day -> {
                            LocalDate date = currentMonth.atDay(day);

                            long count = allAppointments.stream()
                                    .filter(a -> date.equals(a.getAppointmentDate()))
                                    .count();

                            return Map.<String, Object>of(
                                    "day", day,
                                    "date", date,
                                    "appointments", count,
                                    "today", date.equals(today)
                            );
                        })
                        .collect(Collectors.toList());

        model.addAttribute("totalPatients",
                patientService.getAllPatients().size());

        model.addAttribute("totalDoctors",
                doctorService.getAllDoctors().size());

        model.addAttribute("totalAppointments",
                allAppointments.size());

        model.addAttribute("upcomingAppointments",
                upcomingAppointments);

        model.addAttribute("weeklyData", weeklyData);

        model.addAttribute("calendarDays", calendarDays);

        model.addAttribute("monthName",
                currentMonth.getMonth().toString());

        model.addAttribute("year",
                currentMonth.getYear());

        model.addAttribute("calendarOffset",
                currentMonth.atDay(1).getDayOfWeek().getValue() % 7);

        return "dashboard";
    }
}
