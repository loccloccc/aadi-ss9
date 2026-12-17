package com.pawcare.repository;

import com.pawcare.entity.RescheduleLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RescheduleLogRepository extends JpaRepository<RescheduleLog, Long> {
  @Query("select r from RescheduleLog r where r.stay.id = :stayId order by r.id asc")
  List<RescheduleLog> findByStayIdOrderByIdAsc(@Param("stayId") Long stayId);
}
