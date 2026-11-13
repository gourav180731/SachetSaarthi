package in.sachetsaarthi.resources.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "resource_categories")
public class ResourceCategory {

    @Id
    private UUID id;

    @Column(name = "category_code", nullable = false, unique = true, length = 64)
    private String categoryCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 512)
    private String description;

    @Column(name = "standard_unit", nullable = false, length = 32)
    private String standardUnit;

    @Column(name = "is_consumable", nullable = false)
    private boolean consumable;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    public ResourceCategory() {
        this.id = UUID.randomUUID();
        this.consumable = false;
        this.displayOrder = 0;
    }

    public ResourceCategory(UUID id, String categoryCode, String name, String description,
                            String standardUnit, boolean consumable, int displayOrder) {
        this.id = id != null ? id : UUID.randomUUID();
        this.categoryCode = categoryCode;
        this.name = name;
        this.description = description;
        this.standardUnit = standardUnit;
        this.consumable = consumable;
        this.displayOrder = displayOrder;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStandardUnit() { return standardUnit; }
    public void setStandardUnit(String standardUnit) { this.standardUnit = standardUnit; }

    public boolean isConsumable() { return consumable; }
    public void setConsumable(boolean consumable) { this.consumable = consumable; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }
}
