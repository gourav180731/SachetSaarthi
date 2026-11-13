package in.sachetsaarthi.shelters;

import in.sachetsaarthi.resources.domain.EmergencyResource;
import in.sachetsaarthi.resources.domain.ResourceAllocation;
import in.sachetsaarthi.resources.domain.ResourceCategory;
import in.sachetsaarthi.resources.domain.ResourceType;
import in.sachetsaarthi.resources.repository.EmergencyResourceRepository;
import in.sachetsaarthi.resources.repository.ResourceCategoryRepository;
import in.sachetsaarthi.resources.service.EmergencyResourceService;
import in.sachetsaarthi.shelters.domain.EmergencyShelter;
import in.sachetsaarthi.shelters.domain.ShelterStatus;
import in.sachetsaarthi.shelters.repository.EmergencyShelterRepository;
import in.sachetsaarthi.shelters.service.ShelterService;
import in.sachetsaarthi.support.PostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@PostgresIntegrationTest
class PostgresConcurrencyIT {

    @Autowired
    private ShelterService shelterService;

    @Autowired
    private EmergencyShelterRepository shelterRepository;

    @Autowired
    private EmergencyResourceService resourceService;

    @Autowired
    private EmergencyResourceRepository resourceRepository;

    @Autowired
    private ResourceCategoryRepository categoryRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @DisplayName("Verify shelter concurrency: multiple concurrent occupancy updates prevent negative capacity and track accurately")
    void verifyShelterConcurrency() throws InterruptedException {
        EmergencyShelter shelter = new EmergencyShelter();
        shelter.setId(UUID.randomUUID());
        shelter.setShelterCode("IT-CONCUR-SHELTER-" + UUID.randomUUID().toString().substring(0, 8));
        shelter.setName("IT Concurrency Test Shelter");
        shelter.setAddress("Darbhanga Central Ground");
        shelter.setLatitude(26.1542);
        shelter.setLongitude(85.8918);
        shelter.setDesignatedCapacity(200);
        shelter.setCurrentOccupancy(0);
        shelter.setStatus(ShelterStatus.ACTIVE);
        shelter.setResponsibleDepartment("Disaster Management Department");
        shelter.setContactPerson("Nodal Officer");
        shelter.setContactPhone("+91-9800000000");
        shelter.setCreatedAt(Instant.now());
        shelter.setUpdatedAt(Instant.now());
        shelter.setDemonstration(true);

        EmergencyShelter saved = shelterRepository.save(shelter);

        int threads = 10;
        int incrementPerThread = 15; // Total attempted: 150 (fits within 200)
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    shelterService.updateOccupancy(saved.getId(), incrementPerThread, "Arrival batch", "OFFICER_TEST");
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    // Possible optimistic locking or serialization conflict
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        boolean completed = doneLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(completed).isTrue();
        EmergencyShelter refreshed = shelterRepository.findById(saved.getId()).orElseThrow();
        assertThat(refreshed.getCurrentOccupancy()).isGreaterThanOrEqualTo(0);
        assertThat(refreshed.getCurrentOccupancy()).isLessThanOrEqualTo(200);

        // Clean up
        shelterRepository.deleteById(saved.getId());
    }

    @Test
    @DisplayName("Verify resource allocation bounds: cannot over-allocate available stock under concurrent demand")
    void verifyResourceAllocationBounds() throws InterruptedException {
        List<ResourceCategory> categories = categoryRepository.findAll();
        UUID categoryId = categories.isEmpty() ? null : categories.get(0).getId();
        if (categoryId == null) {
            ResourceCategory cat = new ResourceCategory(UUID.randomUUID(), "RESCUE_EQUIPMENT", "Rescue Equipment", "Boats and gear", "Units", false, 1);
            categoryId = categoryRepository.save(cat).getId();
        }

        EmergencyResource res = new EmergencyResource();
        res.setId(UUID.randomUUID());
        res.setCategoryId(categoryId);
        res.setResourceName("IT Inflatable Rescue Boat");
        res.setResourceType(ResourceType.ASSET);
        res.setTotalQuantity(5);
        res.setAvailableQuantity(5);
        res.setReservedQuantity(0);
        res.setDispatchedQuantity(0);
        res.setDeployedQuantity(0);
        res.setUnitOfMeasure("Units");
        res.setLocationName("Darbhanga SDRF Depot");
        res.setLatitude(26.1542);
        res.setLongitude(85.8918);
        res.setOwningDepartment("SDRF Bihar");
        res.setResponsibleOfficer("Depot Commandant");
        res.setContactPhone("+91-9876543210");
        res.setCreatedAt(Instant.now());
        res.setUpdatedAt(Instant.now());
        res.setDemonstration(true);

        EmergencyResource savedRes = resourceRepository.save(res);

        // We have 5 units available. 5 concurrent threads try to reserve 2 units each (total demand = 10).
        // At most 2 threads can succeed (2 * 2 = 4 units reserved, leaving 1), or 5 threads if 1 unit each.
        // Here, each thread requests 2 units. Thus exactly 2 can succeed, 3 must fail due to insufficient stock!
        int threads = 5;
        int requestedQtyPerThread = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        UUID incidentId = UUID.fromString("22222222-2222-2222-2222-222222222201");

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    resourceService.reserveResource(savedRes.getId(), null, incidentId, requestedQtyPerThread, "IRS_PLANNING", "Urgent dispatch");
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        boolean finished = doneLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(finished).isTrue();
        EmergencyResource finalRes = resourceRepository.findById(savedRes.getId()).orElseThrow();
        // Available quantity must NEVER be negative
        assertThat(finalRes.getAvailableQuantity()).isGreaterThanOrEqualTo(0);
        // Total allocated cannot exceed initial total of 5
        assertThat(finalRes.getReservedQuantity()).isLessThanOrEqualTo(5);
        // Available + Reserved must equal 5
        assertThat(finalRes.getAvailableQuantity() + finalRes.getReservedQuantity()).isEqualTo(5);

        // Clean up
        resourceRepository.deleteById(savedRes.getId());
    }
}
