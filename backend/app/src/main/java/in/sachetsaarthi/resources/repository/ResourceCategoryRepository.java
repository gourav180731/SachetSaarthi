package in.sachetsaarthi.resources.repository;

import in.sachetsaarthi.resources.domain.ResourceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResourceCategoryRepository extends JpaRepository<ResourceCategory, UUID> {
    Optional<ResourceCategory> findByCategoryCode(String categoryCode);
    List<ResourceCategory> findAllByOrderByDisplayOrderAsc();
}
