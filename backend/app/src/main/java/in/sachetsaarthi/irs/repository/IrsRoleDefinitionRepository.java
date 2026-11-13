package in.sachetsaarthi.irs.repository;

import in.sachetsaarthi.irs.domain.IrsRoleDefinition;
import in.sachetsaarthi.irs.domain.IrsSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IrsRoleDefinitionRepository extends JpaRepository<IrsRoleDefinition, UUID> {
    Optional<IrsRoleDefinition> findByRoleCode(String roleCode);
    List<IrsRoleDefinition> findBySectionName(IrsSection sectionName);
    List<IrsRoleDefinition> findByActiveOrderByDisplayOrderAsc(boolean active);
}
