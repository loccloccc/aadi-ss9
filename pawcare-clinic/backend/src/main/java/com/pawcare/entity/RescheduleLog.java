package com.pawcare.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "reschedule_logs")
public class RescheduleLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "stay_id", nullable = false)
  private Stay stay;

  @Column(name = "old_check_in_date", nullable = false)
  private LocalDate oldCheckInDate;

  @Column(name = "new_check_in_date", nullable = false)
  private LocalDate newCheckInDate;

  @Column(name = "days_notice", nullable = false)
  private Integer daysNotice;

  @Column(nullable = false)
  private Integer fee;

  @Column(name = "action_date", nullable = false)
  private LocalDate actionDate;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Stay getStay() {
    return stay;
  }

  public void setStay(Stay stay) {
    this.stay = stay;
  }

  public LocalDate getOldCheckInDate() {
    return oldCheckInDate;
  }

  public void setOldCheckInDate(LocalDate oldCheckInDate) {
    this.oldCheckInDate = oldCheckInDate;
  }

  public LocalDate getNewCheckInDate() {
    return newCheckInDate;
  }

  public void setNewCheckInDate(LocalDate newCheckInDate) {
    this.newCheckInDate = newCheckInDate;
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
