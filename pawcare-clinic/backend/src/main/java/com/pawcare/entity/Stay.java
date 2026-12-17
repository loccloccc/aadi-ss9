package com.pawcare.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stays")
public class Stay {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "pet_name", nullable = false, length = 100)
  private String petName;

  @Column(name = "owner_name", nullable = false, length = 100)
  private String ownerName;

  @Column(name = "kennel_type", nullable = false, length = 10)
  private String kennelType;

  @Column(name = "check_in_date", nullable = false)
  private LocalDate checkInDate;

  @Column(nullable = false)
  private Integer nights;

  @Column(name = "total_price", nullable = false)
  private Integer totalPrice;

  @Column(nullable = false, length = 20)
  private String status = "BOOKED";

  @Column(name = "total_fee", nullable = false)
  private Integer totalFee = 0;

  @Column(name = "reschedule_count", nullable = false)
  private Integer rescheduleCount = 0;

  @Column(nullable = false)
  private Integer discount = 0;

  @Column(name = "final_amount", nullable = false)
  private Integer finalAmount = 0;

  @OneToMany(mappedBy = "stay")
  private List<RescheduleLog> rescheduleLogs = new ArrayList<>();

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

  public List<RescheduleLog> getRescheduleLogs() {
    return rescheduleLogs;
  }

  public void setRescheduleLogs(List<RescheduleLog> rescheduleLogs) {
    this.rescheduleLogs = rescheduleLogs;
  }
}
