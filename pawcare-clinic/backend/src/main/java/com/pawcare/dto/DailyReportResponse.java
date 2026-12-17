package com.pawcare.dto;

import java.time.LocalDate;

public class DailyReportResponse {
  private LocalDate date;
  private long smallUsedCapacity;
  private long smallAvailableCapacity;
  private long largeUsedCapacity;
  private long largeAvailableCapacity;
  private long completedCount;
  private long grossTotalPrice;
  private long totalFee;
  private long totalDiscount;
  private long finalAmountRevenue;

  public LocalDate getDate() {
    return date;
  }

  public void setDate(LocalDate date) {
    this.date = date;
  }

  public long getSmallUsedCapacity() {
    return smallUsedCapacity;
  }

  public void setSmallUsedCapacity(long smallUsedCapacity) {
    this.smallUsedCapacity = smallUsedCapacity;
  }

  public long getSmallAvailableCapacity() {
    return smallAvailableCapacity;
  }

  public void setSmallAvailableCapacity(long smallAvailableCapacity) {
    this.smallAvailableCapacity = smallAvailableCapacity;
  }

  public long getLargeUsedCapacity() {
    return largeUsedCapacity;
  }

  public void setLargeUsedCapacity(long largeUsedCapacity) {
    this.largeUsedCapacity = largeUsedCapacity;
  }

  public long getLargeAvailableCapacity() {
    return largeAvailableCapacity;
  }

  public void setLargeAvailableCapacity(long largeAvailableCapacity) {
    this.largeAvailableCapacity = largeAvailableCapacity;
  }

  public long getCompletedCount() {
    return completedCount;
  }

  public void setCompletedCount(long completedCount) {
    this.completedCount = completedCount;
  }

  public long getGrossTotalPrice() {
    return grossTotalPrice;
  }

  public void setGrossTotalPrice(long grossTotalPrice) {
    this.grossTotalPrice = grossTotalPrice;
  }

  public long getTotalFee() {
    return totalFee;
  }

  public void setTotalFee(long totalFee) {
    this.totalFee = totalFee;
  }

  public long getTotalDiscount() {
    return totalDiscount;
  }

  public void setTotalDiscount(long totalDiscount) {
    this.totalDiscount = totalDiscount;
  }

  public long getFinalAmountRevenue() {
    return finalAmountRevenue;
  }

  public void setFinalAmountRevenue(long finalAmountRevenue) {
    this.finalAmountRevenue = finalAmountRevenue;
  }
}
