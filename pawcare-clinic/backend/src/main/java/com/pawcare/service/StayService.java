package com.pawcare.service;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.RescheduleHistoryResponse;
import com.pawcare.dto.RescheduleRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.dto.StayResponse;
import com.pawcare.entity.RescheduleLog;
import com.pawcare.entity.Stay;
import com.pawcare.exception.ApiException;
import com.pawcare.repository.RescheduleLogRepository;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StayService {
  private static final Set<String> STATUSES =
      Set.of("BOOKED", "CANCELLED", "COMPLETED");
  private static final DateTimeFormatter DATE_FORMATTER =
      new DateTimeFormatterBuilder()
          .appendPattern("uuuu-MM-dd")
          .parseStrict()
          .toFormatter()
          .withResolverStyle(ResolverStyle.STRICT);

  private final StayRepository stayRepository;
  private final RescheduleLogRepository rescheduleLogRepository;
  private final LocalDate today;

  public StayService(StayRepository stayRepository, String configuredToday) {
    this(stayRepository, null, configuredToday);
  }

  @Autowired
  public StayService(
      StayRepository stayRepository,
      RescheduleLogRepository rescheduleLogRepository,
      @Value("${pawcare.today}") String configuredToday) {
    this.stayRepository = stayRepository;
    this.rescheduleLogRepository = rescheduleLogRepository;
    try {
      this.today = LocalDate.parse(configuredToday);
    } catch (DateTimeParseException exception) {
      throw new IllegalArgumentException("pawcare.today must use YYYY-MM-DD format.", exception);
    }
  }

  @Transactional(readOnly = true)
  public List<StayResponse> list(String petName, String status) {
    String keyword = petName == null ? "" : petName.trim();
    String normalizedStatus = status == null || status.trim().isEmpty()
        ? null
        : status.trim().toUpperCase();

    if (normalizedStatus != null && !STATUSES.contains(normalizedStatus)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid status filter.");
    }

    List<Stay> stays;
    if (keyword.isEmpty() && normalizedStatus == null) {
      stays = stayRepository.findAllByOrderByIdAsc();
    } else if (!keyword.isEmpty() && normalizedStatus == null) {
      stays = stayRepository.findByPetNameContainingIgnoreCaseOrderByIdAsc(keyword);
    } else if (keyword.isEmpty()) {
      stays = stayRepository.findByStatusOrderByIdAsc(normalizedStatus);
    } else {
      stays = stayRepository.findByPetNameContainingIgnoreCaseAndStatusOrderByIdAsc(
          keyword, normalizedStatus);
    }
    return stays.stream().map(this::toResponse).toList();
  }

  @Transactional
  public StayResponse create(CreateStayRequest request) {
    if (request == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required.");
    }
    if (isBlank(request.getPetName())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Pet name must not be empty.");
    }
    if (isBlank(request.getOwnerName())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Owner name must not be empty.");
    }

    String kennelType = request.getKennelType() == null
        ? null
        : request.getKennelType().trim().toUpperCase();
    if (!Set.of("SMALL", "LARGE").contains(kennelType)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Kennel type must be SMALL or LARGE.");
    }

    LocalDate checkInDate = parseDate(request.getCheckInDate());
    if (checkInDate.isBefore(today)) {
      throw new ApiException(HttpStatus.BAD_REQUEST,
          "Check-in date must not be before pawcare.today.");
    }
    if (request.getNights() == null
        || request.getNights() < 1
        || request.getNights() > 30) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Nights must be an integer from 1 to 30.");
    }

    long bookedCount = stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        checkInDate, kennelType, "BOOKED");
    if (bookedCount >= 4) {
      throw new ApiException(HttpStatus.CONFLICT,
          "Kennel capacity is full for this date and type.");
    }

    int pricePerNight = "SMALL".equals(kennelType) ? 200000 : 250000;
    Stay stay = new Stay();
    stay.setPetName(request.getPetName().trim());
    stay.setOwnerName(request.getOwnerName().trim());
    stay.setKennelType(kennelType);
    stay.setCheckInDate(checkInDate);
    stay.setNights(request.getNights());
    stay.setTotalPrice(pricePerNight * request.getNights());
    stay.setStatus("BOOKED");
    stay.setTotalFee(0);
    stay.setRescheduleCount(0);
    stay.setDiscount(0);
    stay.setFinalAmount(0);
    return toResponse(stayRepository.save(stay));
  }

  @Transactional
  public StayResponse cancel(Long id) {
    Stay stay = stayRepository.findById(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Stay not found."));
    if (!"BOOKED".equals(stay.getStatus())) {
      throw new ApiException(HttpStatus.CONFLICT, "Only BOOKED stays can be cancelled.");
    }
    stay.setStatus("CANCELLED");
    return toResponse(stayRepository.save(stay));
  }

  @Transactional
  public RescheduleResponse reschedule(Long id, RescheduleRequest request) {
    if (request == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required.");
    }
    Stay stay = stayRepository.findById(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Stay not found."));
    if (!"BOOKED".equals(stay.getStatus())) {
      throw new ApiException(HttpStatus.CONFLICT,
          "Only BOOKED stays can be rescheduled.");
    }

    LocalDate newDate = parseDate(request.getNewCheckInDate());
    if (newDate.equals(stay.getCheckInDate())) {
      throw new ApiException(HttpStatus.BAD_REQUEST,
          "New check-in date must differ from the current date.");
    }
    if (newDate.isBefore(today)) {
      throw new ApiException(HttpStatus.BAD_REQUEST,
          "New check-in date must not be before pawcare.today.");
    }
    int rescheduleCount = stay.getRescheduleCount() == null
        ? 0
        : stay.getRescheduleCount();
    if (rescheduleCount >= 2) {
      throw new ApiException(HttpStatus.CONFLICT,
          "A stay can be rescheduled at most twice.");
    }

    long bookedCount = stayRepository.countByCheckInDateAndKennelTypeAndStatus(
        newDate, stay.getKennelType(), "BOOKED");
    if (bookedCount >= 4) {
      throw new ApiException(HttpStatus.CONFLICT,
          "Kennel capacity is full for this date and type.");
    }

    LocalDate oldDate = stay.getCheckInDate();
    long notice = java.time.temporal.ChronoUnit.DAYS.between(today, oldDate);
    if (notice < 0) {
      throw new ApiException(HttpStatus.CONFLICT,
          "Old check-in date must not be in the past.");
    }
    int fee = calculateRescheduleFee(notice, stay.getTotalPrice());

    RescheduleLog log = new RescheduleLog();
    log.setStay(stay);
    log.setOldCheckInDate(oldDate);
    log.setNewCheckInDate(newDate);
    log.setDaysNotice((int) notice);
    log.setFee(fee);
    log.setActionDate(today);

    stay.setCheckInDate(newDate);
    stay.setRescheduleCount(rescheduleCount + 1);
    stay.setTotalFee((stay.getTotalFee() == null ? 0 : stay.getTotalFee()) + fee);
    stayRepository.save(stay);
    rescheduleLogRepository.save(log);

    RescheduleResponse response = new RescheduleResponse();
    response.setStay(toResponse(stay));
    response.setFee(fee);
    response.setHistory(rescheduleLogRepository
        .findByStayIdOrderByIdAsc(stay.getId())
        .stream()
        .map(this::toHistoryResponse)
        .toList());
    return response;
  }

  int calculateRescheduleFee(long daysNotice, int totalPrice) {
    if (daysNotice >= 3) {
      return 0;
    }
    if (daysNotice >= 1) {
      return (int) Math.round(totalPrice * 0.15);
    }
    return (int) Math.round(totalPrice * 0.30);
  }

  private RescheduleHistoryResponse toHistoryResponse(RescheduleLog log) {
    RescheduleHistoryResponse response = new RescheduleHistoryResponse();
    response.setOldDate(log.getOldCheckInDate());
    response.setNewDate(log.getNewCheckInDate());
    response.setDaysNotice(log.getDaysNotice());
    response.setFee(log.getFee());
    response.setActionDate(log.getActionDate());
    return response;
  }

  private LocalDate parseDate(String value) {
    if (value == null || !value.matches("\\d{4}-\\d{2}-\\d{2}")) {
      throw new ApiException(HttpStatus.BAD_REQUEST,
          "Date must use YYYY-MM-DD format.");
    }
    try {
      return LocalDate.parse(value, DATE_FORMATTER);
    } catch (DateTimeParseException exception) {
      throw new ApiException(HttpStatus.BAD_REQUEST,
          "Date must be a valid calendar date.");
    }
  }

  private boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  StayResponse toResponse(Stay stay) {
    StayResponse response = new StayResponse();
    response.setId(stay.getId());
    response.setPetName(stay.getPetName());
    response.setOwnerName(stay.getOwnerName());
    response.setKennelType(stay.getKennelType());
    response.setCheckInDate(stay.getCheckInDate());
    response.setNights(stay.getNights());
    response.setTotalPrice(stay.getTotalPrice());
    response.setStatus(stay.getStatus());
    response.setTotalFee(stay.getTotalFee());
    response.setRescheduleCount(stay.getRescheduleCount());
    response.setDiscount(stay.getDiscount());
    response.setFinalAmount(stay.getFinalAmount());
    return response;
  }
}
