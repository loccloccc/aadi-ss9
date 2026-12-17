package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.CompleteStayRequest;
import com.pawcare.dto.DailyReportResponse;
import com.pawcare.dto.RescheduleRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.entity.RescheduleLog;
import com.pawcare.dto.StayResponse;
import com.pawcare.entity.Stay;
import com.pawcare.exception.ApiException;
import com.pawcare.repository.RescheduleLogRepository;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;

class StayServiceTest {
  @Mock
  private StayRepository stayRepository;

  @Mock
  private RescheduleLogRepository rescheduleLogRepository;

  private StayService stayService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    stayService = new StayService(stayRepository, "2026-12-20");
  }

  @Test
  void rescheduleCalculatesZeroFeeWithThreeDaysNotice() {
    StayService service = new StayService(
        stayRepository, rescheduleLogRepository, "2026-12-20");

    assertEquals(0, service.calculateRescheduleFee(3, 400000));
  }

  @Test
  void rescheduleCalculatesFifteenPercentFeeWithOneOrTwoDaysNotice() {
    StayService service = new StayService(
        stayRepository, rescheduleLogRepository, "2026-12-20");

    assertEquals(60000, service.calculateRescheduleFee(2, 400000));
  }

  @Test
  void rescheduleCalculatesThirtyPercentFeeOnCheckInDay() {
    StayService service = new StayService(
        stayRepository, rescheduleLogRepository, "2026-12-20");

    assertEquals(120000, service.calculateRescheduleFee(0, 400000));
  }

  @Test
  void reschedulePersistsStayAndHistoryInOneServiceTransaction() {
    StayService service = new StayService(
        stayRepository, rescheduleLogRepository, "2026-12-20");
    Stay stay = bookedStay();
    stay.setCheckInDate(LocalDate.parse("2026-12-22"));
    stay.setRescheduleCount(0);
    stay.setTotalFee(0);
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        LocalDate.parse("2026-12-27"), "SMALL", "BOOKED")).thenReturn(1L);
    when(stayRepository.save(stay)).thenReturn(stay);
    AtomicReference<RescheduleLog> savedLog = new AtomicReference<>();
    when(rescheduleLogRepository.save(any(RescheduleLog.class)))
        .thenAnswer(invocation -> {
          savedLog.set(invocation.getArgument(0));
          return invocation.getArgument(0);
        });
    when(rescheduleLogRepository.findByStayIdOrderByIdAsc(1L))
        .thenAnswer(invocation -> savedLog.get() == null
            ? List.of()
            : List.of(savedLog.get()));

    RescheduleRequest request = new RescheduleRequest();
    request.setNewCheckInDate("2026-12-27");
    RescheduleResponse response = service.reschedule(1L, request);

    assertEquals(60000, response.getFee());
    assertEquals(LocalDate.parse("2026-12-27"), stay.getCheckInDate());
    assertEquals(1, stay.getRescheduleCount());
    assertEquals(60000, stay.getTotalFee());
    assertEquals(1, response.getHistory().size());
    assertEquals(LocalDate.parse("2026-12-22"), response.getHistory().get(0).getOldDate());
    verify(stayRepository).save(stay);
    verify(rescheduleLogRepository).save(any(RescheduleLog.class));
  }

  @Test
  void rescheduleRejectsThirdAttempt() {
    StayService service = new StayService(
        stayRepository, rescheduleLogRepository, "2026-12-20");
    Stay stay = bookedStay();
    stay.setRescheduleCount(2);
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));

    RescheduleRequest request = new RescheduleRequest();
    request.setNewCheckInDate("2026-12-27");
    ApiException exception = assertThrows(ApiException.class,
        () -> service.reschedule(1L, request));

    assertEquals(HttpStatus.CONFLICT, exception.getStatus());
  }

  @Test
  void rescheduleRejectsFullCapacity() {
    StayService service = new StayService(
        stayRepository, rescheduleLogRepository, "2026-12-20");
    Stay stay = bookedStay();
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        LocalDate.parse("2026-12-27"), "SMALL", "BOOKED")).thenReturn(4L);

    RescheduleRequest request = new RescheduleRequest();
    request.setNewCheckInDate("2026-12-27");
    ApiException exception = assertThrows(ApiException.class,
        () -> service.reschedule(1L, request));

    assertEquals(HttpStatus.CONFLICT, exception.getStatus());
  }

  @Test
  void rescheduleRejectsPastOldDate() {
    StayService service = new StayService(
        stayRepository, rescheduleLogRepository, "2026-12-20");
    Stay stay = bookedStay();
    stay.setCheckInDate(LocalDate.parse("2026-12-19"));
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));

    RescheduleRequest request = new RescheduleRequest();
    request.setNewCheckInDate("2026-12-27");
    ApiException exception = assertThrows(ApiException.class,
        () -> service.reschedule(1L, request));

    assertEquals(HttpStatus.CONFLICT, exception.getStatus());
  }

  private Stay bookedStay() {
    Stay stay = new Stay();
    stay.setId(1L);
    stay.setStatus("BOOKED");
    stay.setKennelType("SMALL");
    stay.setCheckInDate(LocalDate.parse("2026-12-25"));
    stay.setTotalPrice(400000);
    stay.setRescheduleCount(0);
    stay.setTotalFee(0);
    return stay;
  }

  @Test
  void createCalculatesSmallPriceAndSavesBookedStay() {
    CreateStayRequest request = validRequest();
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        LocalDate.parse("2026-12-25"), "SMALL", "BOOKED")).thenReturn(2L);
    when(stayRepository.save(any(Stay.class))).thenAnswer(invocation -> {
      Stay stay = invocation.getArgument(0);
      stay.setId(10L);
      return stay;
    });

    StayResponse response = stayService.create(request);

    assertEquals(400000, response.getTotalPrice());
    assertEquals("BOOKED", response.getStatus());
    verify(stayRepository).save(any(Stay.class));
  }

  @Test
  void completeStayWithPaw10SavesDiscountAndFinalAmount() {
    Stay stay = bookedStay();
    stay.setId(2L);
    stay.setNights(2);
    stay.setTotalPrice(400000);
    stay.setTotalFee(30000);
    when(stayRepository.findById(2L)).thenReturn(Optional.of(stay));
    when(stayRepository.save(stay)).thenReturn(stay);
    CompleteStayRequest request = new CompleteStayRequest();
    request.setLoyaltyCode("PAW10");

    var response = stayService.complete(2L, request);

    assertEquals("COMPLETED", response.getStatus());
    assertEquals(40000, response.getDiscount());
    assertEquals(390000, response.getFinalAmount());
    verify(stayRepository).save(stay);
  }

  @Test
  void completeStayWithoutLoyaltyCodeUsesZeroDiscount() {
    Stay stay = bookedStay();
    stay.setTotalPrice(400000);
    stay.setTotalFee(20000);
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));
    when(stayRepository.save(stay)).thenReturn(stay);

    var response = stayService.complete(1L, new CompleteStayRequest());

    assertEquals(0, response.getDiscount());
    assertEquals(420000, response.getFinalAmount());
  }

  @Test
  void completeRejectsInvalidLoyaltyCode() {
    Stay stay = bookedStay();
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));
    CompleteStayRequest request = new CompleteStayRequest();
    request.setLoyaltyCode("INVALID");

    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.complete(1L, request));
    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
  }

  @Test
  void completeRejectsPaw10ForOneNight() {
    Stay stay = bookedStay();
    stay.setNights(1);
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));
    CompleteStayRequest request = new CompleteStayRequest();
    request.setLoyaltyCode("PAW10");

    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.complete(1L, request));
    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
  }

  @Test
  void completeRejectsCancelledAndCompletedStays() {
    for (String status : List.of("CANCELLED", "COMPLETED")) {
      Stay stay = bookedStay();
      stay.setStatus(status);
      when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));
      ApiException exception = assertThrows(ApiException.class,
          () -> stayService.complete(1L, new CompleteStayRequest()));
      assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }
  }

  @Test
  void completeReturnsNotFoundForMissingStay() {
    when(stayRepository.findById(99L)).thenReturn(Optional.empty());

    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.complete(99L, new CompleteStayRequest()));
    assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
  }

  @Test
  void reportDecember29SeparatesSmallAndLargeOccupancy() {
    LocalDate date = LocalDate.parse("2026-12-29");
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        date, "SMALL", "BOOKED")).thenReturn(2L);
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        date, "LARGE", "BOOKED")).thenReturn(1L);
    when(stayRepository.findByCheckInDateAndStatus(date, "COMPLETED")).thenReturn(List.of());

    DailyReportResponse response = stayService.report("2026-12-29");

    assertEquals(2L, response.getSmallUsedCapacity());
    assertEquals(2L, response.getSmallAvailableCapacity());
    assertEquals(1L, response.getLargeUsedCapacity());
    assertEquals(3L, response.getLargeAvailableCapacity());
  }

  @Test
  void reportDecember26OnlySumsCompletedStaysOnMatchingDate() {
    LocalDate date = LocalDate.parse("2026-12-26");
    Stay completed = bookedStay();
    completed.setStatus("COMPLETED");
    completed.setTotalPrice(500000);
    completed.setTotalFee(30000);
    completed.setDiscount(50000);
    completed.setFinalAmount(480000);
    Stay booked = bookedStay();
    booked.setStatus("BOOKED");
    booked.setTotalPrice(999999);
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        date, "SMALL", "BOOKED")).thenReturn(3L);
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        date, "LARGE", "BOOKED")).thenReturn(1L);
    when(stayRepository.findByCheckInDateAndStatus(date, "COMPLETED"))
        .thenReturn(List.of(completed));

    DailyReportResponse response = stayService.report("2026-12-26");

    assertEquals(1L, response.getCompletedCount());
    assertEquals(500000L, response.getGrossTotalPrice());
    assertEquals(30000L, response.getTotalFee());
    assertEquals(50000L, response.getTotalDiscount());
    assertEquals(480000L, response.getFinalAmountRevenue());
  }

  @Test
  void reportRejectsInvalidDate() {
    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.report("2026-02-30"));
    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
  }

  @Test
  void createRejectsFullCapacity() {
    CreateStayRequest request = validRequest();
    when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        LocalDate.parse("2026-12-25"), "SMALL", "BOOKED")).thenReturn(4L);

    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.create(request));

    assertEquals(HttpStatus.CONFLICT, exception.getStatus());
  }

  @Test
  void createRejectsDateBeforeToday() {
    CreateStayRequest request = validRequest();
    request.setCheckInDate("2026-12-19");

    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.create(request));

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
  }

  @Test
  void cancelUpdatesBookedStay() {
    Stay stay = new Stay();
    stay.setId(1L);
    stay.setStatus("BOOKED");
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));
    when(stayRepository.save(stay)).thenReturn(stay);

    StayResponse response = stayService.cancel(1L);

    assertEquals("CANCELLED", response.getStatus());
  }

  @Test
  void cancelRejectsNonBookedStay() {
    Stay stay = new Stay();
    stay.setId(1L);
    stay.setStatus("COMPLETED");
    when(stayRepository.findById(1L)).thenReturn(Optional.of(stay));

    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.cancel(1L));

    assertEquals(HttpStatus.CONFLICT, exception.getStatus());
  }

  @Test
  void cancelReturnsNotFoundForMissingStay() {
    when(stayRepository.findById(99L)).thenReturn(Optional.empty());

    ApiException exception = assertThrows(ApiException.class,
        () -> stayService.cancel(99L));

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
  }

  private CreateStayRequest validRequest() {
    CreateStayRequest request = new CreateStayRequest();
    request.setPetName("Milo");
    request.setOwnerName("Owner");
    request.setKennelType("SMALL");
    request.setCheckInDate("2026-12-25");
    request.setNights(2);
    return request;
  }
}
