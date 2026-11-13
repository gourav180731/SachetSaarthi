package in.sachetsaarthi.shelters.repository;

import in.sachetsaarthi.shelters.domain.ShelterOccupancyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShelterOccupancyLogRepository extends JpaRepository<ShelterOccupancyLog, UUID> {
    List<ShelterOccupancyLog> findByShelterIdOrderByRecordedAtDesc(UUID shelterId);
}
