package tn.tp.dev.doctor_service.contract;

import static org.mockito.Mockito.when;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.web.context.WebApplicationContext;
import tn.tp.dev.doctor_service.controller.InternalSlotController;
import tn.tp.dev.doctor_service.dto.SlotResponse;
import tn.tp.dev.doctor_service.exception.SlotConflictException;
import tn.tp.dev.doctor_service.exception.ResourceNotFoundException;
import tn.tp.dev.doctor_service.model.SlotStatus;
import tn.tp.dev.doctor_service.service.SlotService;

@WebMvcTest(InternalSlotController.class)
public abstract class ContractBaseClass {

    @Autowired
    private WebApplicationContext context;

    @MockBean
    private SlotService slotService;

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.webAppContextSetup(context);
        when(slotService.reserve(1L)).thenReturn(new SlotResponse(
                1L, 10L, "Dr. Sami Ben Ali",
                LocalDateTime.of(2030, 1, 1, 9, 0), LocalDateTime.of(2030, 1, 1, 9, 30),
                SlotStatus.BOOKED));
        when(slotService.reserve(2L)).thenThrow(new SlotConflictException("Slot 2 is already booked"));
        when(slotService.reserve(999L)).thenThrow(new ResourceNotFoundException("Slot 999 not found"));
    }
}
