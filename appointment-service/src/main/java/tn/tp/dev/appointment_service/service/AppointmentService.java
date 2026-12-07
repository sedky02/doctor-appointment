package tn.tp.dev.appointment_service.service;

import java.util.List;
import org.springframework.stereotype.Service;
import tn.tp.dev.appointment_service.client.DoctorClient;
import tn.tp.dev.appointment_service.dto.AppointmentCreatedEvent;
import tn.tp.dev.appointment_service.dto.AppointmentResponse;
import tn.tp.dev.appointment_service.dto.CreateAppointmentRequest;
import tn.tp.dev.appointment_service.dto.ReservedSlot;
import tn.tp.dev.appointment_service.exception.ResourceNotFoundException;
import tn.tp.dev.appointment_service.messaging.AppointmentEventPublisher;
import tn.tp.dev.appointment_service.model.Appointment;
import tn.tp.dev.appointment_service.repository.AppointmentRepository;

@Service
public class AppointmentService {

    private final AppointmentRepository appointments;
    private final DoctorClient doctorClient;
    private final AppointmentEventPublisher publisher;

    public AppointmentService(
            AppointmentRepository appointments, DoctorClient doctorClient, AppointmentEventPublisher publisher) {
        this.appointments = appointments;
        this.doctorClient = doctorClient;
        this.publisher = publisher;
    }

    public AppointmentResponse book(String patientUsername, CreateAppointmentRequest request) {
        ReservedSlot slot = doctorClient.reserve(request.slotId());
        if (!slot.doctorId().equals(request.doctorId())) {
            throw new ResourceNotFoundException(
                    "Slot " + request.slotId() + " does not belong to doctor " + request.doctorId());
        }
        Appointment saved = appointments.save(new Appointment(
                patientUsername, slot.doctorId(), slot.doctorName(), slot.id(), slot.startTime()));
        String doctorUsername = doctorClient.getDoctorUsername(slot.doctorId());
        publisher.publishCreated(new AppointmentCreatedEvent(
                saved.getId(), saved.getPatientUsername(), saved.getDoctorId(),
                saved.getDoctorName(), doctorUsername, saved.getStartTime()));
        return AppointmentResponse.from(saved);
    }

    public List<AppointmentResponse> findByPatient(String patientUsername) {
        return appointments.findByPatientUsernameOrderByStartTime(patientUsername).stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    public AppointmentResponse findById(Long id, String requesterUsername, boolean privileged) {
        Appointment appointment = appointments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment " + id + " not found"));
        if (!privileged && !appointment.getPatientUsername().equals(requesterUsername)) {
            throw new ResourceNotFoundException("Appointment " + id + " not found");
        }
        return AppointmentResponse.from(appointment);
    }
}
