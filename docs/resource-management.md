# Emergency Resource & Inventory Management

## 1. Logistics Section Resource Model

The resource management subsystem tracks equipment, vehicles, consumables, and relief supplies across staging areas, warehouses, and deployed rescue teams.

---

## 2. Resource Hierarchy & Categories

Resources are organized under standard IRS functional sections:
- **Boats & Water Rescue:** Inflatable motor boats, life jackets, rescue ropes, diving kits.
- **Vehicles & Transport:** High-clearance relief trucks, 4x4 transport, ambulances.
- **Shelter & Camp Infrastructure:** Tents, tarpaulins, mobile generators, emergency lighting towers.
- **Relief Consumables:** Dry ration packets, chlorine water purification tablets, baby food, hygiene kits.
- **Medical Emergency Supplies:** Trauma kits, anti-venom vials, IV fluids, ORS packets.

---

## 3. Transactional Allocation & Reservation Locks

To avoid double-allocating critical assets during concurrent operations:
1. When an operator requests resources for an incident or rescue case, `EmergencyResourceService.reserveResource()` checks `available_quantity`.
2. If sufficient inventory exists, available quantity is decremented and `reserved_quantity` is incremented within an atomic database transaction.
3. If requested quantity exceeds available stock, an `IllegalStateException` is raised, preventing over-allocation.
4. When the asset leaves the warehouse, `recordDispatch()` transitions status from `RESERVED` to `DISPATCHED`.
5. When assets return or consumables are expended, `RETURNED` or `CONSUMED` records close the allocation lifecycle.

---

## 4. Supply Gap Estimation

The `resource_requirement_estimates` table models projected relief needs against currently available stocks, enabling the Logistics Section Chief to identify equipment shortfalls and requisition mutual aid from State/NDMA authorities.
