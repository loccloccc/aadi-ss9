package com.pawcare.dto;

import java.time.LocalDate;

public class StayResponse {
  private Long id;
  private String petName;
  private String ownerName;
  private String kennelType;
  private LocalDate checkInDate;
  private Integer nights;
  private Integer totalPrice;
  private String status;
  private Integer totalFee;
  private Integer rescheduleCount;
  private Integer discount;
  private Integer finalAmount;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getPetName() {
    return petName;
  }

  public void setPetName(String petName) {
    this.petName = petName;
  }

  public String getOwnerName() {
    return ownerName;
  }

  public void setOwnerName(String ownerName) {
    this.ownerName = ownerName;
  }

  public String getKennelType() {
    return kennelType;
  }

  public void setKennelType(String kennelType) {
    this.kennelType = kennelType;
  }

  public LocalDate getCheckInDate() {
    return checkInDate;
  }

  public void setCheckInDate(LocalDate checkInDate) {
    this.checkInDate = checkInDate;
  }

  public Integer getNights() {
    return nights;
  }

  public void setNights(Integer nights) {
    this.nights = nights;
  }

  public Integer getTotalPrice() {
    return totalPrice;
  }

  public void setTotalPrice(Integer totalPrice) {
    this.totalPrice = totalPrice;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public Integer getTotalFee() {
    return totalFee;
  }

  public void setTotalFee(Integer totalFee) {
    this.totalFee = totalFee;
  }

  public Integer getRescheduleCount() {
    return rescheduleCount;
  }

  public void setRescheduleCount(Integer rescheduleCount) {
    this.rescheduleCount = rescheduleCount;
  }

  public Integer getDiscount() {
    return discount;
  }

  public void setDiscount(Integer discount) {
    this.discount = discount;
  }

  public Integer getFinalAmount() {
    return finalAmount;
  }

  public void setFinalAmount(Integer finalAmount) {
    this.finalAmount = finalAmount;
  }
}
