package in.sachetsaarthi.irs.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "irs_role_definitions")
public class IrsRoleDefinition {

    @Id
    private UUID id;

    @Column(name = "role_code", nullable = false, unique = true, length = 64)
    private String roleCode;

    @Column(name = "role_title", nullable = false, length = 128)
    private String roleTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "section_name", nullable = false, length = 32)
    private IrsSection sectionName;

    @Column(length = 512)
    private String description;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    public IrsRoleDefinition() {
        this.id = UUID.randomUUID();
        this.active = true;
        this.displayOrder = 0;
    }

    public IrsRoleDefinition(UUID id, String roleCode, String roleTitle, IrsSection sectionName,
                             String description, boolean active, int displayOrder) {
        this.id = id != null ? id : UUID.randomUUID();
        this.roleCode = roleCode;
        this.roleTitle = roleTitle;
        this.sectionName = sectionName;
        this.description = description;
        this.active = active;
        this.displayOrder = displayOrder;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }

    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }

    public IrsSection getSectionName() { return sectionName; }
    public void setSectionName(IrsSection sectionName) { this.sectionName = sectionName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }
}
