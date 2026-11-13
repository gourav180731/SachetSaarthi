-- =============================================================================
-- SACHETSAARTHI — Milestone 16: Realistic Flood Response Demo Seed Data (V12)
-- Bihar Kosi-Kamla Emergency Flood Demonstration Environment
-- ALL RECORDS CLEARLY MARKED is_demonstration = true
-- =============================================================================

-- 1. Administrative Units
INSERT INTO administrative_units (id, name, unit_level, parent_id, state_name, district_name, contact_officer, contact_phone, contact_email, headquarters_address)
VALUES 
('11111111-1111-1111-1111-111111111101', 'Bihar State Disaster Management Authority (BSDMA)', 'STATE', NULL, 'Bihar', NULL, 'Sri Pratyaya Amrit, IAS', '+91-612-2547233', 'controlroom@bsdma.bihar.gov.in', 'Sardar Patel Bhawan, Bailey Road, Patna'),
('11111111-1111-1111-1111-111111111102', 'Darbhanga District Disaster Management Authority (DDMA)', 'DISTRICT', '11111111-1111-1111-1111-111111111101', 'Bihar', 'Darbhanga', 'Sri Rajiv Raushan, IAS (District Magistrate)', '+91-6272-245201', 'dm-darbhanga.bih@nic.in', 'Collectorate Campus, Darbhanga'),
('11111111-1111-1111-1111-111111111103', 'Kusheshwar Asthan Sub-Divisional Administration', 'TEHSIL', '11111111-1111-1111-1111-111111111102', 'Bihar', 'Darbhanga', 'Sri Amit Kumar, BAS (Sub-Divisional Officer)', '+91-6272-282110', 'sdo-kusheshwar@bihar.gov.in', 'Sub-Divisional Office, Kusheshwar Asthan')
ON CONFLICT (id) DO NOTHING;

-- 2. Demonstration Incident
INSERT INTO incidents (id, incident_number, title, disaster_type, severity, status, administrative_unit_id, incident_commander_name, irt_activated, irt_activation_time, description, latitude, longitude, radius_km, is_demonstration)
VALUES
('22222222-2222-2222-2222-222222222201', 'INC-2026-FL01', '[DEMO] North Bihar Kamla-Balan Flash Inundation Incident', 'FLOOD', 'SEVERE', 'ACTIVE', '11111111-1111-1111-1111-111111111102', 'Sri Rajiv Raushan, IAS (DM & IC)', true, '2026-11-09 06:00:00+05:30', 'Severe floodwaters following heavy catchment precipitation upstream of Kamla-Balan river causing embankment overtopping in Kusheshwar Asthan and Biraul blocks. IRT activated at District and Block levels.', 26.0125, 86.1875, 25.0, true)
ON CONFLICT (incident_number) DO NOTHING;

-- 3. IRS Master Role Definitions
INSERT INTO irs_role_definitions (id, role_code, role_title, section_name, description, is_active, display_order)
VALUES
('33333333-3333-3333-3333-333333333001', 'INCIDENT_COMMANDER', 'Incident Commander (IC)', 'COMMAND', 'Overall authority and responsibility for management of incident operations', true, 1),
('33333333-3333-3333-3333-333333333002', 'DEPUTY_IC', 'Deputy Incident Commander', 'COMMAND', 'Assists Incident Commander with operational decisions and continuity of command', true, 2),
('33333333-3333-3333-3333-333333333003', 'INFORMATION_OFFICER', 'Information & Media Officer', 'COMMAND', 'Point of contact for authorized media releases, verified public safety announcements', true, 3),
('33333333-3333-3333-3333-333333333004', 'LIAISON_OFFICER', 'Liaison Officer', 'COMMAND', 'Coordinates with external military, paramilitary (NDRF), NGO, and inter-agency representatives', true, 4),
('33333333-3333-3333-3333-333333333005', 'SAFETY_OFFICER', 'Safety Officer', 'COMMAND', 'Monitors incident operations and advises IC on operational responder safety hazards', true, 5),
('33333333-3333-3333-3333-333333333006', 'OPERATIONS_SECTION_CHIEF', 'Operations Section Chief (OSC)', 'OPERATIONS', 'Directs tactical response: citizen rescues, water evacuation, staging, team deployment', true, 6),
('33333333-3333-3333-3333-333333333007', 'PLANNING_SECTION_CHIEF', 'Planning Section Chief (PSC)', 'PLANNING', 'Collects, evaluates, and disseminates operational info; develops Incident Action Plan (IAP)', true, 7),
('33333333-3333-3333-3333-333333333008', 'SITUATION_UNIT_LEADER', 'Situation Unit Leader (SUL)', 'PLANNING', 'Tracks ground status, maps active hazard boundaries, processes field situation reports', true, 8),
('33333333-3333-3333-3333-333333333009', 'DOCUMENTATION_UNIT', 'Documentation Unit Leader', 'PLANNING', 'Maintains incident files, timestamps, records, and prepares legal handover audit', true, 9),
('33333333-3333-3333-3333-333333333010', 'LOGISTICS_SECTION_CHIEF', 'Logistics Section Chief (LSC)', 'LOGISTICS', 'Coordinates resource supply, emergency shelters, transport, medical supplies, food', true, 10),
('33333333-3333-3333-3333-333333333011', 'RESOURCE_UNIT_LEADER', 'Resource Unit Leader (RUL)', 'LOGISTICS', 'Maintains master inventory of boats, life jackets, vehicles, fuel, and consumable stock', true, 11),
('33333333-3333-3333-3333-333333333012', 'COMMUNICATION_UNIT', 'Communication Unit Leader', 'LOGISTICS', 'Maintains field radio repeaters, satellite phones, and low-connectivity synchronization', true, 12),
('33333333-3333-3333-3333-333333333013', 'MEDICAL_UNIT_LEADER', 'Medical Unit Leader', 'LOGISTICS', 'Coordinates first-aid staging, ambulance routing, and epidemic prophylaxis distribution', true, 13),
('33333333-3333-3333-3333-333333333014', 'FOOD_UNIT_LEADER', 'Food & Relief Provisioning Unit', 'LOGISTICS', 'Coordinates dry ration distribution, clean drinking water pouches, and community kitchens', true, 14),
('33333333-3333-3333-3333-333333333015', 'FACILITIES_UNIT', 'Facilities & Shelter Unit Leader', 'LOGISTICS', 'Maintains emergency shelter registration, occupancy hygiene, and relief camp infrastructure', true, 15),
('33333333-3333-3333-3333-333333333016', 'STAGING_AREA_MANAGER', 'Staging Area Manager', 'OPERATIONS', 'Manages deployment staging base for incoming boats, ambulances, and NDRF rescue teams', true, 16),
('33333333-3333-3333-3333-333333333017', 'TRANSPORT_BRANCH_DIRECTOR', 'Transport Branch Director', 'LOGISTICS', 'Coordinates tractor trolleys, government transport buses, and motorboat fuel convoys', true, 17),
('33333333-3333-3333-3333-333333333018', 'FINANCE_SECTION_CHIEF', 'Finance & Admin Section Chief', 'FINANCE', 'Tracks emergency procurement expenses, compensation records, and vendor requisitioning', true, 18),
('33333333-3333-3333-3333-333333333019', 'HUMAN_SUPPORT_OPERATOR', 'Human Support Operator (Citizen Escalations)', 'COMMAND', 'Investigates citizen queries escalated by AI Safety Engine and dispatches verified answers', true, 19),
('33333333-3333-3333-3333-333333333020', 'NODAL_OFFICER_AIR_OPS', 'Nodal Officer, Air Operations', 'OPERATIONS', 'Coordinates helicopter food packet air-dropping and aerial casualty evacuations', true, 20)
ON CONFLICT (role_code) DO NOTHING;

-- 4. Key Personnel Directory
INSERT INTO irs_personnel (id, full_name, designation, agency_or_department, phone_number, email, badge_number, station_location)
VALUES
('44444444-4444-4444-4444-444444444001', 'Sri Rajiv Raushan', 'District Magistrate & Collector', 'DDMA Darbhanga', '+91-9431818300', 'dm-darbhanga@bihar.gov.in', 'IAS-2010-BH', 'Collectorate Darbhanga'),
('44444444-4444-4444-4444-444444444002', 'Sri Jagunath Reddy', 'Senior Superintendent of Police', 'Bihar Police', '+91-9431822900', 'ssp-darbhanga@bihar.gov.in', 'IPS-2015-BH', 'Police HQ Darbhanga'),
('44444444-4444-4444-4444-444444444003', 'Commandant Vijay Kumar', 'Commandant 9th Bn NDRF', 'NDRF Bihta', '+91-9431800109', 'ops.9ndrf@gov.in', 'NDRF-9BN-CO', 'Bihta Patna Staging Camp'),
('44444444-4444-4444-4444-444444444004', 'Dr. Anil Kumar Sinha', 'Civil Surgeon & Chief Medical Officer', 'Health Department', '+91-9470003401', 'cs-darbhanga@bihar.gov.in', 'MED-DIR-04', 'DMCH Darbhanga'),
('44444444-4444-4444-4444-444444444005', 'Er. Rameshwar Prasad', 'Executive Engineer, Flood Control Division', 'Water Resources Dept', '+91-9431005521', 'ee-wrd-kamla@bihar.gov.in', 'WRD-DIV-KAMLA', 'Jhanjharpur Division Office'),
('44444444-4444-4444-4444-444444444006', 'Smt. Priya Sharma', 'District Information Officer', 'Information & Public Relations', '+91-9472008812', 'pro-darbhanga@bihar.gov.in', 'IPRD-BH-99', 'Collectorate Media Room'),
('44444444-4444-4444-4444-444444444007', 'Inspector Manoj Paswan', 'Commander, Team Charlie', 'SDRF Bihar', '+91-9430007712', 'sdrf-teamc@bihar.gov.in', 'SDRF-INSP-21', 'Kusheshwar Asthan Boat Ghat'),
('44444444-4444-4444-4444-444444444008', 'Sri Rajesh Varma', 'Emergency Response System Specialist', 'SACHETSAARTHI Operations', '+91-9473009988', 'ops-support@sachetsaarthi.in', 'OPR-CONSOLE-01', 'District Emergency Operations Center')
ON CONFLICT (id) DO NOTHING;

-- 5. Incident-Specific IRS Functional Assignments
INSERT INTO incident_irs_assignments (id, incident_id, role_definition_id, personnel_id, assignment_type, appointed_by, appointed_at, is_active, notes)
VALUES
('55555555-5555-5555-5555-555555555001', '22222222-2222-2222-2222-222222222201', '33333333-3333-3333-3333-333333333001', '44444444-4444-4444-4444-444444444001', 'OFFICIAL_DESIGNATION', 'State Disaster Management Authority Notification', '2026-11-09 06:00:00+05:30', true, 'Statutory Incident Commander appointment under DM Act 2005'),
('55555555-5555-5555-5555-555555555002', '22222222-2222-2222-2222-222222222201', '33333333-3333-3333-3333-333333333006', '44444444-4444-4444-4444-444444444003', 'OFFICIAL_DESIGNATION', 'Sri Rajiv Raushan (IC)', '2026-11-09 07:00:00+05:30', true, 'NDRF Commandant designated as Operations Section Chief for water rescue'),
('55555555-5555-5555-5555-555555555003', '22222222-2222-2222-2222-222222222201', '33333333-3333-3333-3333-333333333007', '44444444-4444-4444-4444-444444444005', 'OFFICIAL_DESIGNATION', 'Sri Rajiv Raushan (IC)', '2026-11-09 07:30:00+05:30', true, 'Planning Section Chief leading embankment and waterflow modeling'),
('55555555-5555-5555-5555-555555555004', '22222222-2222-2222-2222-222222222201', '33333333-3333-3333-3333-333333333010', '44444444-4444-4444-4444-444444444004', 'OFFICIAL_DESIGNATION', 'Sri Rajiv Raushan (IC)', '2026-11-09 08:00:00+05:30', true, 'Logistics Section Chief in charge of medical and food supplies'),
('55555555-5555-5555-5555-555555555005', '22222222-2222-2222-2222-222222222201', '33333333-3333-3333-3333-333333333003', '44444444-4444-4444-4444-444444444006', 'OFFICIAL_DESIGNATION', 'Sri Rajiv Raushan (IC)', '2026-11-09 08:00:00+05:30', true, 'Information & Media Officer for public CAP bulletin alignment'),
('55555555-5555-5555-5555-555555555006', '22222222-2222-2222-2222-222222222201', '33333333-3333-3333-3333-333333333019', '44444444-4444-4444-4444-444444444008', 'APPLICATION_USER', 'Sri Rajiv Raushan (IC)', '2026-11-09 08:30:00+05:30', true, 'Human Support Operator managing citizen question verification queue')
ON CONFLICT (id) DO NOTHING;

-- 6. Emergency Resource Categories
INSERT INTO resource_categories (id, category_code, name, description, standard_unit, is_consumable, display_order)
VALUES
('66666666-6666-6666-6666-666666666001', 'RESCUE_BOAT', 'Inflatable Motor Rescue Boats (IRB / OBM)', 'Heavy-duty motorized rescue boats for swift water evacuation', 'Boats', false, 1),
('66666666-6666-6666-6666-666666666002', 'LIFE_JACKET', 'Certified Life Jackets & PFDs', 'ISO/EN certified adult and child personal flotation devices', 'Units', false, 2),
('66666666-6666-6666-6666-666666666003', 'AMBULANCE', 'Advanced Life Support / 4x4 Ambulances', 'Emergency patient transport equipped with oxygen and stretchers', 'Vehicles', false, 3),
('66666666-6666-6666-6666-666666666004', 'DRINKING_WATER', 'Purified Potable Water Pouches', '1-Litre hygienic sealed mineral water drinking packets', 'Litres / Pouches', true, 4),
('66666666-6666-6666-6666-666666666005', 'FOOD_RATIONS', 'Dry Emergency Ready-To-Eat Food Kits', 'Chura, gur, sattu, biscuits, baby food sealed relief rations', 'Packets', true, 5),
('66666666-6666-6666-6666-666666666006', 'DEWATERING_PUMP', 'High-Discharge Diesel Dewatering Pumps', '100 HP submersible dewatering pumps for public road draining', 'Units', false, 6),
('66666666-6666-6666-6666-666666666007', 'RESCUE_ROPE', 'Floating Water Rescue Life Ropes', '50-metre polypropylene floating rescue ropes with throwbags', 'Coils', false, 7)
ON CONFLICT (category_code) DO NOTHING;

-- 7. Emergency Resources Inventory
INSERT INTO emergency_resources (id, incident_id, category_id, resource_name, resource_type, total_quantity, available_quantity, reserved_quantity, dispatched_quantity, deployed_quantity, unit_of_measure, location_name, latitude, longitude, owning_department, responsible_officer, contact_phone, condition_status, availability_status, verified_by, is_demonstration)
VALUES
('77777777-7777-7777-7777-777777777001', '22222222-2222-2222-2222-222222222201', '66666666-6666-6666-6666-666666666001', 'NDRF Motorized Zodiac Rescue Boats (OBM)', 'ASSET', 18, 12, 2, 2, 2, 'Boats', 'Kusheshwar Asthan Staging Ghat', 26.0080, 86.1920, 'NDRF 9th Battalion', 'Commandant Vijay Kumar', '+91-9431800109', 'EXCELLENT', 'AVAILABLE', 'Commandant Vijay Kumar', true),
('77777777-7777-7777-7777-777777777002', '22222222-2222-2222-2222-222222222201', '66666666-6666-6666-6666-666666666002', 'High-Buoyancy Adult & Child Life Jackets', 'ASSET', 450, 320, 50, 40, 40, 'Units', 'Kusheshwar Asthan Block Store', 26.0110, 86.1850, 'SDRF Bihar', 'Inspector Manoj Paswan', '+91-9430007712', 'GOOD', 'AVAILABLE', 'Inspector Manoj Paswan', true),
('77777777-7777-7777-7777-777777777003', '22222222-2222-2222-2222-222222222201', '66666666-6666-6666-6666-666666666003', '4x4 High-Ground Ambulances (ALS)', 'ASSET', 6, 4, 1, 1, 0, 'Vehicles', 'Biraul Sub-Divisional Hospital Base', 26.0350, 86.1550, 'Health Dept Bihar', 'Dr. Anil Kumar Sinha', '+91-9470003401', 'EXCELLENT', 'AVAILABLE', 'Dr. Anil Kumar Sinha', true),
('77777777-7777-7777-7777-777777777004', '22222222-2222-2222-2222-222222222201', '66666666-6666-6666-6666-666666666004', 'Packaged 1L Drinking Water Pouches', 'CONSUMABLE', 15000, 11500, 2000, 1500, 0, 'Litres', 'District Relief Godown Darbhanga', 26.1520, 85.8970, 'Revenue & Relief Dept', 'Sri Rajiv Raushan (IC)', '+91-9431818300', 'GOOD', 'AVAILABLE', 'Sri Rajiv Raushan (IC)', true),
('77777777-7777-7777-7777-777777777005', '22222222-2222-2222-2222-222222222201', '66666666-6666-6666-6666-666666666005', 'Ready-to-Eat Flood Ration Packets (72hr)', 'CONSUMABLE', 8000, 5200, 1500, 1300, 0, 'Packets', 'District Relief Godown Darbhanga', 26.1520, 85.8970, 'Revenue & Relief Dept', 'Sri Rajiv Raushan (IC)', '+91-9431818300', 'GOOD', 'AVAILABLE', 'Sri Rajiv Raushan (IC)', true)
ON CONFLICT (id) DO NOTHING;

-- 8. Emergency Shelters
INSERT INTO emergency_shelters (id, shelter_code, name, administrative_unit_id, address, latitude, longitude, designated_capacity, current_occupancy, status, responsible_department, contact_person, contact_phone, has_drinking_water, has_food_supply, has_sanitation, has_medical_support, has_electricity, has_special_needs_care, is_accessible_for_disabled, notes, verified_by, is_demonstration)
VALUES
('88888888-8888-8888-8888-888888888001', 'SHELTER-DBG-01', 'Kusheshwar Asthan High School Relief Camp', '11111111-1111-1111-1111-111111111103', 'High School Campus, Main Road, Kusheshwar Asthan', 26.0142, 86.1895, 600, 280, 'ACTIVE', 'Education & Revenue Dept', 'Headmaster Ram Bilas Sah', '+91-9835012345', true, true, true, true, true, true, true, 'Elevated two-storey reinforced concrete building with generator backup and 24x7 medical triage room.', 'Dr. Anil Sinha (Medical Lead)', true),
('88888888-8888-8888-8888-888888888002', 'SHELTER-DBG-02', 'Biraul Community Multipurpose Cyclone/Flood Shelter', '11111111-1111-1111-1111-111111111102', 'Biraul Block Campus, Station Road, Biraul', 26.0380, 86.1510, 800, 740, 'NEAR_CAPACITY', 'Disaster Management Dept', 'BDO Biraul', '+91-9431445566', true, true, true, true, true, false, true, 'Operating at near-capacity. Additional arrivals should be directed to Kusheshwar High School or Dak Bungalow.', 'Sri Amit Kumar (SDO)', true),
('88888888-8888-8888-8888-888888888003', 'SHELTER-DBG-03', 'PWD High Ground Inspection Bungalow Camp', '11111111-1111-1111-1111-111111111103', 'PWD Campus, Embankment Ridge, Kusheshwar Asthan North', 26.0250, 86.1950, 300, 45, 'ACTIVE', 'Road Construction Dept', 'Assistant Engineer PWD', '+91-9431889900', true, true, true, true, false, true, false, 'High embankment ridge camp, safe against rising water. Mobile drinking water tanker stationed.', 'Er. Rameshwar Prasad (WRD)', true)
ON CONFLICT (shelter_code) DO NOTHING;

-- 9. Evacuation Route Segments & Blockages
INSERT INTO route_segments (id, incident_id, route_name, start_point_name, end_point_name, start_lat, start_lon, end_lat, end_lon, status, road_condition, hazard_type, water_depth_cm, safe_for_four_wheelers, safe_for_heavy_vehicles, safe_for_pedestrians, verified_by, notes, is_demonstration)
VALUES
('99999999-9999-9999-9999-999999999001', '22222222-2222-2222-2222-222222222201', 'SH-56 Kusheshwar Asthan to Biraul Link', 'Kusheshwar Asthan Chowk', 'Biraul Hospital Junction', 26.0125, 86.1875, 26.0380, 86.1510, 'OPEN', 'Dry, elevated asphalt highway', 'None', 0, true, true, true, 'Traffic Police Inspector Darbhanga', 'Primary recommended corridor for evacuation to Biraul Community Shelter.', true),
('99999999-9999-9999-9999-999999999002', '22222222-2222-2222-2222-222222222201', 'Mahisoth Rural Road (Kusheshwar Asthan East)', 'Mahisoth Bundh', 'Kusheshwar Main Market', 26.0020, 86.2050, 26.0125, 86.1875, 'FLOODED', 'Submerged under Kamla-Balan spillover', 'FLOOD_WATER', 90, false, false, false, 'Executive Engineer WRD', 'DO NOT ATTEMPT TO CROSS BY VEHICLE OR ON FOOT. Water velocity is 2.5 m/s. Only NDRF boats operational.', true)
ON CONFLICT (id) DO NOTHING;

-- 10. Hazard Zones
INSERT INTO hazard_zones (id, incident_id, zone_name, hazard_type, severity, center_lat, center_lon, radius_meters, water_depth_cm, evacuation_ordered, is_active, verified_by, is_demonstration)
VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '22222222-2222-2222-2222-222222222201', 'Mahisoth-Hirni Embankment Inundation Zone', 'FLOOD_INUNDATION', 'EXTREME', 26.0050, 86.2020, 2500, 140, true, true, 'Executive Engineer WRD & NDRF', true)
ON CONFLICT (id) DO NOTHING;

-- 11. Pre-Seeded Citizen Distress Cases
INSERT INTO rescue_cases (id, case_number, incident_id, conversation_id, channel, category, priority, status, citizen_name_redacted, citizen_phone_masked, description, affected_people_count, vulnerable_people_details, latitude, longitude, location_address, location_source, assigned_team_name, assigned_lead_officer, assigned_contact_phone, reported_at, verified_at, dispatched_at, arrived_at, assistance_provided_at, resolved_at, final_outcome, is_demonstration)
VALUES
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbb0001', 'CASE-2026-0001', '22222222-2222-2222-2222-222222222201', NULL, 'VOICE_ASSISTANT', 'TRAPPED_PERSON', 'CRITICAL', 'DISPATCHED', 'Citizen R. Devi', '+91-98XXXXX123', 'Water entering roof terrace of thatched house near Mahisoth Primary School. 4 family members including an 8-month infant and elderly grandmother.', 4, '1 infant (8 months), 1 elderly woman (75 yrs, mobility impaired)', 26.0042, 86.2015, 'Near Mahisoth Primary School, Ward 4, Kusheshwar Asthan East', 'GPS', 'NDRF Rescue Boat Team 2', 'Sub-Inspector R. K. Yadav (NDRF)', '+91-9431800109', '2026-11-09 10:15:00+05:30', '2026-11-09 10:20:00+05:30', '2026-11-09 10:28:00+05:30', NULL, NULL, NULL, 'Team en route via motorized boat with life jackets and infant emergency basket.', true),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbb0002', 'CASE-2026-0002', '22222222-2222-2222-2222-222222222201', NULL, 'TEXT_ASSISTANT', 'MEDICAL_EMERGENCY', 'HIGH', 'RECEIVED', 'Citizen S. Kumar', '+91-97XXXXX884', 'Diabetic patient requiring insulin refrigeration, marooned in village Hirni. No electricity for 24 hours.', 1, '1 diabetic adult needing cold-chain insulin', 26.0090, 86.1980, 'Hirni Village, Middle School Tola', 'CITIZEN_REPORT', NULL, NULL, NULL, '2026-11-09 11:05:00+05:30', NULL, NULL, NULL, NULL, NULL, NULL, true),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbb0003', 'CASE-2026-0003', '22222222-2222-2222-2222-222222222201', NULL, 'OPERATOR', 'EVACUATION_REQUEST', 'HIGH', 'RESOLVED', 'Citizen M. Jha', '+91-94XXXXX552', '6 family members safely evacuated from flooded homestead in Biraul outskirts to Kusheshwar High School camp.', 6, '2 children (ages 6 and 9)', 26.0220, 86.1750, 'Biraul Outskirts, Near Kamla Embankment km 14', 'OPERATOR_VERIFIED', 'SDRF Team Charlie', 'Inspector Manoj Paswan', '+91-9430007712', '2026-11-09 07:30:00+05:30', '2026-11-09 07:45:00+05:30', '2026-11-09 08:00:00+05:30', '2026-11-09 08:25:00+05:30', '2026-11-09 08:50:00+05:30', '2026-11-09 09:15:00+05:30', 'All 6 citizens safely transferred to Kusheshwar Asthan High School Shelter. Verified by camp coordinator.', true)
ON CONFLICT (case_number) DO NOTHING;

-- 12. Human Support Escalation Tickets
INSERT INTO support_tickets (id, ticket_number, conversation_id, citizen_token_hash, incident_id, question_text, language, query_category, urgency, ai_attempted_answer, escalation_reason, status, assigned_operator_name, operator_response_text, verification_source, valid_until, approved_by, sent_to_citizen_at, created_at)
VALUES
('cccccccc-cccc-cccc-cccc-cccccccc0001', 'TKT-2026-0001', NULL, 'demo-token-hash-01', '22222222-2222-2222-2222-222222222201', 'क्या कुशेश्वरस्थान से बिरौल जाने वाली मुख्य सड़क अभी खुली है या पानी आ गया है? (Is the main road from Kusheshwar Asthan to Biraul open or flooded?)', 'hi', 'ROAD_STATUS', 'HIGH', 'सुरक्षा कारणों से स्थानीय सड़क की स्थिति की पुष्टि आधिकारिक प्रशासन से की जा रही है। कृपया बहते पानी में न जाएं।', 'UNVERIFIED_LOCAL_CONDITION', 'VERIFIED', 'Sri Rajesh Varma (Operator)', 'कुशेश्वरस्थान से बिरौल जाने वाला राज्य राजमार्ग (SH-56) पूरी तरह खुला और सूखा है। चार पहिया और आवश्यक वाहन सामान्य रूप से चल सकते हैं। लेकिन ग्रामीण महिषोथ मार्ग पर 3 फीट पानी है, वहां न जाएं।', 'Executive Engineer, PWD & Traffic Control Darbhanga', '2026-11-10 18:00:00+05:30', 'Sri Rajiv Raushan (IC)', '2026-11-09 11:30:00+05:30', '2026-11-09 11:15:00+05:30'),
('cccccccc-cccc-cccc-cccc-cccccccc0002', 'TKT-2026-0002', NULL, 'demo-token-hash-02', '22222222-2222-2222-2222-222222222201', 'हम कुशेश्वरस्थान हाई स्कूल रिलीफ कैंप में आना चाहते हैं, क्या वहां पीने का साफ पानी और बच्चों के लिए दूध उपलब्ध है? (We want to come to Kusheshwar High School camp, is clean drinking water and milk available?)', 'hi', 'SHELTER_INQUIRY', 'MEDIUM', 'कुशेश्वरस्थान राहत शिविर सक्रिय है। शिविर सुविधाओं की सटीक उपलब्धता की पुष्टि की जा रही है।', 'UNVERIFIED_LOCAL_CONDITION', 'ASSIGNED', 'Sri Rajesh Varma (Operator)', NULL, NULL, NULL, NULL, NULL, '2026-11-09 11:45:00+05:30')
ON CONFLICT (ticket_number) DO NOTHING;

-- 13. Incident-Specific Verified Knowledge Store
INSERT INTO incident_knowledge_records (id, incident_id, title, knowledge_type, summary_text, detailed_instructions, geographic_scope, latitude, longitude, radius_meters, source_organization, observed_at, verified_by, valid_from, valid_until, is_approved, is_withdrawn, version, is_demonstration)
VALUES
('dddddddd-dddd-dddd-dddd-dddddddd0001', '22222222-2222-2222-2222-222222222201', 'SH-56 Kusheshwar Asthan - Biraul Highway Fully Operational', 'ROAD_STATUS', 'State Highway 56 connecting Kusheshwar Asthan to Biraul is fully operational and elevated above flood levels.', 'Four-wheelers, relief trucks, and emergency ambulances can move without restriction. Rural link roads towards eastern bundh (Mahisoth, Hirni) remain completely blocked by 90-140cm water.', 'Kusheshwar Asthan - Biraul Corridor', 26.0250, 86.1690, 8000, 'PWD & Traffic Police Darbhanga', '2026-11-09 11:00:00+05:30', 'Executive Engineer PWD & DM', '2026-11-09 11:00:00+05:30', '2026-11-10 18:00:00+05:30', true, false, 1, true),
('dddddddd-dddd-dddd-dddd-dddddddd0002', '22222222-2222-2222-2222-222222222201', 'Kusheshwar Asthan High School Relief Camp Open with Medical Support', 'SHELTER_UPDATE', 'High School relief camp has 320 available spaces, 24x7 doctor on site, clean drinking water, and hot cooked food.', 'Citizens moving from inundated lowlands should proceed to Kusheshwar High School. Do not attempt to cross flooded village roads without an SDRF/NDRF escort.', 'Kusheshwar Asthan Town Area', 26.0142, 86.1895, 4000, 'District Administration Darbhanga', '2026-11-09 09:30:00+05:30', 'Civil Surgeon & Sub-Divisional Officer', '2026-11-09 09:30:00+05:30', '2026-11-10 20:00:00+05:30', true, false, 1, true)
ON CONFLICT (id) DO NOTHING;
