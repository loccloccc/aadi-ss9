package com.pawcare.dto;

import java.time.LocalDate;

public class RescheduleHistoryResponse {
  private LocalDate oldDate;
  private LocalDate newDate;
  private Integer daysNotice;
  private Integer fee;
  private LocalDate actionDate;

  public LocalDate getOldDate() {
    return oldDate;
  }

  public void setOldDate(LocalDate oldDate) {
    this.oldDate = oldDate;
  }

  public LocalDate getNewDate() {
    return newDate;
  }

  public void setNewDate(LocalDate newDate) {
    this.newDate = newDate;
  }

  public Integer getDaysNotice() {
    return daysNotice;
  }

  public void setDaysNotice(Integer daysNotice) {
    this.daysNotice = daysNotice;
  }

  public Integer getFee() {
    return fee;
  }

  public void setFee(Integer fee) {
    this.fee = fee;
  }

  public LocalDate getActionDate() {
    return actionDate;
  }

  public void setActionDate(LocalDate actionDate) {
    this.actionDate = actionDate;
  }
}
