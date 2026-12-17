package com.pawcare.dto;

import java.util.List;

public class RescheduleResponse {
  private StayResponse stay;
  private Integer fee;
  private List<RescheduleHistoryResponse> history;

  public StayResponse getStay() {
    return stay;
  }

  public void setStay(StayResponse stay) {
    this.stay = stay;
  }

  public Integer getFee() {
    return fee;
  }

  public void setFee(Integer fee) {
    this.fee = fee;
  }

  public List<RescheduleHistoryResponse> getHistory() {
    return history;
  }

  public void setHistory(List<RescheduleHistoryResponse> history) {
    this.history = history;
  }
}
