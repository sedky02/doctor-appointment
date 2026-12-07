package tn.tp.dev.appointment_service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties.StubsMode;
import tn.tp.dev.appointment_service.client.DoctorClient;
import tn.tp.dev.appointment_service.dto.ReservedSlot;
import tn.tp.dev.appointment_service.exception.ResourceNotFoundException;
import tn.tp.dev.appointment_service.exception.SlotUnavailableException;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.loadbalancer.enabled=false",
        "doctor-service.url=http://localhost:8090"
})
@AutoConfigureStubRunner(ids = "tn.tp.dev:doctor-service:+:stubs:8090", stubsMode = StubsMode.LOCAL)
class DoctorClientContractTest {

    @Autowired
    private DoctorClient doctorClient;

    @Test
    void reservingFreeSlotReturnsBookedSlotWithDoctor() {
        ReservedSlot slot = doctorClient.reserve(1L);

        assertThat(slot.id()).isEqualTo(1L);
        assertThat(slot.doctorId()).isEqualTo(10L);
        assertThat(slot.doctorName()).isEqualTo("Dr. Sami Ben Ali");
        assertThat(slot.status()).isEqualTo("BOOKED");
    }

    @Test
    void reservingBookedSlotIsMappedToSlotUnavailable() {
        assertThatThrownBy(() -> doctorClient.reserve(2L)).isInstanceOf(SlotUnavailableException.class);
    }

    @Test
    void reservingUnknownSlotIsMappedToNotFound() {
        assertThatThrownBy(() -> doctorClient.reserve(999L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
