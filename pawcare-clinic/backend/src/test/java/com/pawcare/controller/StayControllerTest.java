package com.pawcare.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.RescheduleRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.dto.StayResponse;
import com.pawcare.exception.ApiException;
import com.pawcare.exception.GlobalExceptionHandler;
import com.pawcare.service.StayService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.mockito.Mockito;

class StayControllerTest {
  private MockMvc mockMvc;
  private StayService stayService;

  @BeforeEach
  void setUp() {
    stayService = Mockito.mock(StayService.class);
    mockMvc = MockMvcBuilders.standaloneSetup(new StayController(stayService))
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
  }

  @Test
  void listReturnsOrders() throws Exception {
    StayResponse stay = new StayResponse();
    stay.setId(1L);
    stay.setPetName("Milo");
    when(stayService.list(isNull(), isNull())).thenReturn(List.of(stay));

    mockMvc.perform(get("/api/stays"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].petName").value("Milo"));
  }

  @Test
  void invalidStatusReturnsBadRequestError() throws Exception {
    when(stayService.list(null, "INVALID"))
        .thenThrow(new ApiException(HttpStatus.BAD_REQUEST, "Invalid status filter."));

    mockMvc.perform(get("/api/stays").param("status", "INVALID"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Invalid status filter."));
  }

  @Test
  void createReturnsCreated() throws Exception {
    StayResponse stay = new StayResponse();
    stay.setId(1L);
    stay.setStatus("BOOKED");
    when(stayService.create(any(CreateStayRequest.class))).thenReturn(stay);

    mockMvc.perform(post("/api/stays")
            .contentType("application/json")
            .content("""
                {"petName":"Milo","ownerName":"Owner","kennelType":"SMALL",
                 "checkInDate":"2026-12-25","nights":2}
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.status").value("BOOKED"));
  }

  @Test
  void cancelReturnsOk() throws Exception {
    StayResponse stay = new StayResponse();
    stay.setId(1L);
    stay.setStatus("CANCELLED");
    when(stayService.cancel(1L)).thenReturn(stay);

    mockMvc.perform(put("/api/stays/1/cancel"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("CANCELLED"));
  }

  @Test
  void rescheduleReturnsOkResponse() throws Exception {
    StayResponse stay = new StayResponse();
    stay.setId(1L);
    stay.setCheckInDate(java.time.LocalDate.parse("2026-12-27"));
    RescheduleResponse response = new RescheduleResponse();
    response.setStay(stay);
    response.setFee(60000);
    response.setHistory(List.of());
    when(stayService.reschedule(eq(1L), any(RescheduleRequest.class))).thenReturn(response);

    mockMvc.perform(put("/api/stays/1/reschedule")
            .contentType("application/json")
            .content("{\"newCheckInDate\":\"2026-12-27\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.fee").value(60000))
        .andExpect(jsonPath("$.stay.id").value(1));
  }
}
