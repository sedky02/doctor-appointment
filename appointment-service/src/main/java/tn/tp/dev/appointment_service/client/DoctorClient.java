package tn.tp.dev.appointment_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import tn.tp.dev.appointment_service.dto.ReservedSlot;
import tn.tp.dev.appointment_service.exception.DoctorServiceUnavailableException;
import tn.tp.dev.appointment_service.exception.ResourceNotFoundException;
import tn.tp.dev.appointment_service.exception.SlotUnavailableException;

@Component
public class DoctorClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public DoctorClient(RestTemplate restTemplate, @Value("${doctor-service.url:http://doctor-service}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public ReservedSlot reserve(Long slotId) {
        try {
            return restTemplate.exchange(
                    baseUrl + "/internal/slots/{id}/reserve", HttpMethod.PUT, null, ReservedSlot.class, slotId)
                    .getBody();
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                throw new SlotUnavailableException("Slot " + slotId + " is already booked");
            }
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Slot " + slotId + " not found");
            }
            throw e;
        } catch (RestClientException e) {
            throw new DoctorServiceUnavailableException("doctor-service is not reachable", e);
        }
    }

    public String getDoctorUsername(Long doctorId) {
        try {
            DoctorSummary doctor = restTemplate.getForObject(baseUrl + "/doctors/{id}", DoctorSummary.class, doctorId);
            return doctor != null ? doctor.username() : null;
        } catch (RestClientException e) {
            return null;
        }
    }

    private record DoctorSummary(String username) {
    }
}
