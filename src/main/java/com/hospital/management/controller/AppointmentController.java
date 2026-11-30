package com.hospital.management.controller;

import com.hospital.management.entity.Appointment;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Doctor;
import com.hospital.management.service.AppointmentService;
import com.hospital.management.service.PatientService;
import com.hospital.management.service.DoctorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentController(
            AppointmentService appointmentService,
            PatientService patientService,
            DoctorService doctorService) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    @GetMapping
    public String listAppointments(Model model) {
        model.addAttribute("appointments",
                appointmentService.getAllAppointments());
        return "appointments/list";
    }

    @GetMapping("/new")
    public String showAppointmentForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "appointments/form";
    }

    @PostMapping("/save")
    public String saveAppointment(
            @ModelAttribute("appointment") Appointment appointment) {

        Long patientId = appointment.getPatient().getId();
        Long doctorId = appointment.getDoctor().getId();

        Patient patient = patientService.getPatientById(patientId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid patient ID"));

        Doctor doctor = doctorService.getDoctorById(doctorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid doctor ID"));

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);

        appointmentService.saveAppointment(appointment);

        return "redirect:/appointments";
    }

    @GetMapping("/edit/{id}")
    public String editAppointment(
            @PathVariable Long id, Model model) {

        Appointment appointment = appointmentService
                .getAppointmentById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid appointment ID"));

        model.addAttribute("appointment", appointment);
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());

        return "appointments/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return "redirect:/appointments";
    }
}
