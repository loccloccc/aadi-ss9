package com.pawcare.controller;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.CompleteStayRequest;
import com.pawcare.dto.DailyReportResponse;
import com.pawcare.dto.RescheduleRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.dto.StayResponse;
import com.pawcare.service.StayService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stays")
public class StayController {
  private final StayService stayService;

  public StayController(StayService stayService) {
    this.stayService = stayService;
  }

  @GetMapping
  public List<StayResponse> list(
      @RequestParam(required = false) String petName,
      @RequestParam(required = false) String status) {
    return stayService.list(petName, status);
  }

  @PostMapping
  public ResponseEntity<StayResponse> create(@RequestBody CreateStayRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(stayService.create(request));
  }

  @PutMapping("/{id}/cancel")
  public StayResponse cancel(@PathVariable Long id) {
    return stayService.cancel(id);
  }

  @PutMapping("/{id}/complete")
  public StayResponse complete(
      @PathVariable Long id,
      @RequestBody(required = false) CompleteStayRequest request) {
    return stayService.complete(id, request);
  }

  @GetMapping("/report")
  public DailyReportResponse report(@RequestParam String date) {
    return stayService.report(date);
  }

  @PutMapping("/{id}/reschedule")
  public RescheduleResponse reschedule(
      @PathVariable Long id,
      @RequestBody RescheduleRequest request) {
    return stayService.reschedule(id, request);
  }
}
