package com.pawcare.repository;

import com.pawcare.entity.Stay;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StayRepository extends JpaRepository<Stay, Long> {
  List<Stay> findAllByOrderByIdAsc();

  List<Stay> findByPetNameContainingIgnoreCaseOrderByIdAsc(String petName);

  List<Stay> findByStatusOrderByIdAsc(String status);

  List<Stay> findByPetNameContainingIgnoreCaseAndStatusOrderByIdAsc(String petName, String status);

  long countByCheckInDateAndKennelTypeAndStatus(
      LocalDate checkInDate, String kennelType, String status);

  List<Stay> findByCheckInDateAndStatus(LocalDate checkInDate, String status);
}
