package in.sachetsaarthi.irs.repository;

import in.sachetsaarthi.irs.domain.IrsPersonnel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IrsPersonnelRepository extends JpaRepository<IrsPersonnel, UUID> {
    @Query("SELECT p FROM IrsPersonnel p WHERE LOWER(p.agencyOrDepartment) = LOWER(:agencyOrDepartment)")
    List<IrsPersonnel> findByAgencyOrDepartmentIgnoreCase(@Param("agencyOrDepartment") String agencyOrDepartment);

    List<IrsPersonnel> findByActive(boolean active);
}
