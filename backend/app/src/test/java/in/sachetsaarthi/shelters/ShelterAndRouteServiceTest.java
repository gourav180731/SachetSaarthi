package in.sachetsaarthi.shelters;

import in.sachetsaarthi.gis.domain.HazardSeverity;
import in.sachetsaarthi.gis.domain.HazardZone;
import in.sachetsaarthi.gis.domain.RouteSegment;
import in.sachetsaarthi.gis.domain.RouteStatus;
import in.sachetsaarthi.gis.repository.HazardZoneRepository;
import in.sachetsaarthi.gis.repository.RouteSegmentRepository;
import in.sachetsaarthi.gis.service.EvacuationRouteService;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import in.sachetsaarthi.resources.domain.*;
import in.sachetsaarthi.resources.repository.EmergencyResourceRepository;
import in.sachetsaarthi.resources.repository.ResourceAllocationRepository;
import in.sachetsaarthi.resources.repository.ResourceCategoryRepository;
import in.sachetsaarthi.resources.repository.ResourceRequirementEstimateRepository;
import in.sachetsaarthi.resources.service.EmergencyResourceService;
import in.sachetsaarthi.shelters.domain.EmergencyShelter;
import in.sachetsaarthi.shelters.domain.ShelterOccupancyLog;
import in.sachetsaarthi.shelters.domain.ShelterStatus;
import in.sachetsaarthi.shelters.repository.EmergencyShelterRepository;
import in.sachetsaarthi.shelters.repository.ShelterOccupancyLogRepository;
import in.sachetsaarthi.shelters.service.ShelterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShelterAndRouteServiceTest {

    @Mock
    private EmergencyShelterRepository shelterRepo;
    @Mock
    private ShelterOccupancyLogRepository occupancyLogRepo;

    @Mock
    private RouteSegmentRepository routeRepo;
    @Mock
    private HazardZoneRepository hazardRepo;

    @Mock
    private EmergencyResourceRepository resourceRepo;
    @Mock
    private ResourceAllocationRepository allocationRepo;
    @Mock
    private ResourceRequirementEstimateRepository estimateRepo;
    @Mock
    private ResourceCategoryRepository categoryRepo;

    @Mock
    private OperationalAuditEventRepository auditRepo;

    private ShelterService shelterService;
    private EvacuationRouteService routeService;
    private EmergencyResourceService resourceService;

    @BeforeEach
    void setUp() {
        shelterService = new ShelterService(shelterRepo, occupancyLogRepo, auditRepo);
        routeService = new EvacuationRouteService(routeRepo, hazardRepo, shelterService);
        resourceService = new EmergencyResourceService(categoryRepo, resourceRepo, allocationRepo, estimateRepo, auditRepo);
    }

    @Test
    @DisplayName("Updates shelter occupancy and marks FULL when current reaches capacity")
    void updatesShelterOccupancyToFull() {
        UUID shelterId = UUID.randomUUID();
        EmergencyShelter shelter = new EmergencyShelter();
        shelter.setId(shelterId);
        shelter.setDesignatedCapacity(500);
        shelter.setCurrentOccupancy(300);
        shelter.setStatus(ShelterStatus.ACTIVE);

        when(shelterRepo.findById(shelterId)).thenReturn(Optional.of(shelter));
        when(shelterRepo.save(any(EmergencyShelter.class))).thenAnswer(i -> i.getArgument(0));

        // Adding +200 to existing 300 reaches designated capacity 500
        EmergencyShelter updated = shelterService.updateOccupancy(shelterId, 200, "Reached capacity", "FACILITIES_UNIT");

        assertThat(updated.getCurrentOccupancy()).isEqualTo(500);
        assertThat(updated.getStatus()).isEqualTo(ShelterStatus.FULL);
        verify(occupancyLogRepo).save(any(ShelterOccupancyLog.class));
    }

    @Test
    @DisplayName("Throws exception when updating shelter occupancy to negative value")
    void rejectsNegativeOccupancy() {
        UUID shelterId = UUID.randomUUID();
        EmergencyShelter shelter = new EmergencyShelter();
        shelter.setId(shelterId);
        shelter.setDesignatedCapacity(200);
        shelter.setCurrentOccupancy(50);

        when(shelterRepo.findById(shelterId)).thenReturn(Optional.of(shelter));

        assertThatThrownBy(() -> shelterService.updateOccupancy(shelterId, -100, "Invalid reduction", "OPERATOR"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cannot become negative");
    }

    @Test
    @DisplayName("Reserves resource allocation and updates available quantity")
    void reservesResourceAllocation() {
        UUID resId = UUID.randomUUID();
        EmergencyResource resource = new EmergencyResource();
        resource.setId(resId);
        resource.setResourceName("Life Jackets Standard");
        resource.setTotalQuantity(100);
        resource.setAvailableQuantity(80);
        resource.setReservedQuantity(20);
        resource.setDispatchedQuantity(0);

        when(resourceRepo.findById(resId)).thenReturn(Optional.of(resource));
        when(allocationRepo.save(any(ResourceAllocation.class))).thenAnswer(i -> i.getArgument(0));
        when(resourceRepo.save(any(EmergencyResource.class))).thenAnswer(i -> i.getArgument(0));

        ResourceAllocation allocation = resourceService.reserveResource(
                resId, null, UUID.randomUUID(), 30, "LOGISTICS_CHIEF", "Field rescue support"
        );

        assertThat(allocation).isNotNull();
        assertThat(allocation.getAllocatedQuantity()).isEqualTo(30);
        assertThat(resource.getAvailableQuantity()).isEqualTo(50);
        assertThat(resource.getReservedQuantity()).isEqualTo(50);
    }

    @Test
    @DisplayName("Rejects allocation when requested quantity exceeds available inventory")
    void rejectsExcessAllocation() {
        UUID resId = UUID.randomUUID();
        EmergencyResource resource = new EmergencyResource();
        resource.setId(resId);
        resource.setAvailableQuantity(10);

        when(resourceRepo.findById(resId)).thenReturn(Optional.of(resource));

        assertThatThrownBy(() -> resourceService.reserveResource(
                resId, null, UUID.randomUUID(), 15, "LOGISTICS", "Reason"
        )).isInstanceOf(IllegalStateException.class)
          .hasMessageContaining("Insufficient available stock");
    }

    @Test
    @DisplayName("Creates route segment and lists segments successfully")
    void managesRouteSegments() {
        RouteSegment seg = new RouteSegment();
        seg.setRouteName("NH-27 Highway");
        seg.setStatus(RouteStatus.OPEN);

        when(routeRepo.save(any(RouteSegment.class))).thenAnswer(i -> i.getArgument(0));
        when(routeRepo.findAll()).thenReturn(List.of(seg));

        RouteSegment created = routeService.createRouteSegment(seg, "PLANNING_CHIEF");
        assertThat(created).isNotNull();
        assertThat(created.getRouteName()).isEqualTo("NH-27 Highway");

        List<RouteSegment> list = routeService.listAllRouteSegments();
        assertThat(list).hasSize(1);
    }
}
