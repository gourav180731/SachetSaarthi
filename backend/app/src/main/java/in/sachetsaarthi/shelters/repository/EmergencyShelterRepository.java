package in.sachetsaarthi.shelters.repository;

import in.sachetsaarthi.shelters.domain.EmergencyShelter;
import in.sachetsaarthi.shelters.domain.ShelterStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmergencyShelterRepository extends JpaRepository<EmergencyShelter, UUID> {
    Optional<EmergencyShelter> findByShelterCode(String shelterCode);
    List<EmergencyShelter> findByStatus(ShelterStatus status);
    List<EmergencyShelter> findByAdministrativeUnitId(UUID administrativeUnitId);
    List<EmergencyShelter> findByIsDemonstration(boolean isDemonstration);
}
