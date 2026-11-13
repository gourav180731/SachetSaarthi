package in.sachetsaarthi.irs.repository;

import in.sachetsaarthi.irs.domain.AdministrativeUnit;
import in.sachetsaarthi.irs.domain.AdministrativeUnitLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdministrativeUnitRepository extends JpaRepository<AdministrativeUnit, UUID> {
    List<AdministrativeUnit> findByUnitLevel(AdministrativeUnitLevel unitLevel);
    List<AdministrativeUnit> findByParentId(UUID parentId);
    List<AdministrativeUnit> findByStateNameIgnoreCase(String stateName);
}
