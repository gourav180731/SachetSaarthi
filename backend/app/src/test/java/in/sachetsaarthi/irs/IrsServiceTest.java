package in.sachetsaarthi.irs;

import in.sachetsaarthi.irs.domain.*;
import in.sachetsaarthi.irs.repository.*;
import in.sachetsaarthi.irs.service.IncidentService;
import in.sachetsaarthi.irs.service.IrsOrganizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IrsServiceTest {

    @Mock
    private AdministrativeUnitRepository adminUnitRepo;

    @Mock
    private IncidentRepository incidentRepo;

    @Mock
    private IrsRoleDefinitionRepository roleDefRepo;

    @Mock
    private IrsPersonnelRepository personnelRepo;

    @Mock
    private IncidentIrsAssignmentRepository assignmentRepo;

    @Mock
    private OperationalAuditEventRepository auditRepo;

    private IncidentService incidentService;
    private IrsOrganizationService irsService;

    @BeforeEach
    void setUp() {
        incidentService = new IncidentService(incidentRepo, auditRepo);
        irsService = new IrsOrganizationService(adminUnitRepo, roleDefRepo, personnelRepo, assignmentRepo, auditRepo);
    }

    @Test
    @DisplayName("Creates incident with initial ACTIVE status and records audit event")
    void createsIncidentSuccessfully() {
        Incident incident = new Incident();
        incident.setTitle("Bihar Flood 2026");
        incident.setDisasterType(DisasterType.FLOOD);
        incident.setSeverity(IncidentSeverity.SEVERE);
        incident.setAdministrativeUnitId(UUID.randomUUID());

        when(incidentRepo.save(any(Incident.class))).thenAnswer(i -> i.getArgument(0));

        Incident created = incidentService.createIncident(incident, "ADMIN");

        assertThat(created).isNotNull();
        assertThat(created.getStatus()).isEqualTo(IncidentStatus.ACTIVE);
        assertThat(created.getIncidentNumber()).startsWith("INC-");
        verify(incidentRepo).save(any(Incident.class));
        verify(auditRepo).save(any(OperationalAuditEvent.class));
    }

    @Test
    @DisplayName("Activates incident IRT and records Commander assignment")
    void activatesIncidentIrt() {
        UUID incId = UUID.randomUUID();
        Incident existing = new Incident();
        existing.setId(incId);
        existing.setStatus(IncidentStatus.ACTIVE);

        when(incidentRepo.findById(incId)).thenReturn(Optional.of(existing));
        when(incidentRepo.save(any(Incident.class))).thenAnswer(i -> i.getArgument(0));

        Incident activated = incidentService.activateIrt(incId, "District Magistrate", "ADMIN");

        assertThat(activated.getStatus()).isEqualTo(IncidentStatus.ACTIVE);
        assertThat(activated.isIrtActivated()).isTrue();
        assertThat(activated.getIncidentCommanderName()).isEqualTo("District Magistrate");
        verify(auditRepo).save(any(OperationalAuditEvent.class));
    }

    @Test
    @DisplayName("Assigns personnel to IRS position with designated official mapping")
    void assignsPersonnelToIrsRole() {
        UUID incId = UUID.randomUUID();
        UUID persId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();

        IrsPersonnel pers = new IrsPersonnel();
        pers.setId(persId);
        pers.setFullName("Col. Ramesh Verma");

        IrsRoleDefinition role = new IrsRoleDefinition();
        role.setId(roleId);
        role.setRoleCode("OPERATIONS_SECTION_CHIEF");

        when(assignmentRepo.save(any(IncidentIrsAssignment.class))).thenAnswer(i -> i.getArgument(0));

        IncidentIrsAssignment assignment = irsService.assignPersonnelToRole(
                incId, roleId, persId, AssignmentType.OFFICIAL_DESIGNATION,
                "ORDER-101", "Assigned as OSC", "ADMIN"
        );

        assertThat(assignment).isNotNull();
        assertThat(assignment.getAssignmentType()).isEqualTo(AssignmentType.OFFICIAL_DESIGNATION);
        assertThat(assignment.getAppointedBy()).isEqualTo("ORDER-101");
        verify(assignmentRepo).save(any(IncidentIrsAssignment.class));
        verify(auditRepo).save(any(OperationalAuditEvent.class));
    }
}
