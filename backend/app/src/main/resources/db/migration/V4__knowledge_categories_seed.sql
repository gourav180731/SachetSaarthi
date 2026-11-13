-- SachetSaarthi — Knowledge categories seed (Milestone 3)
-- Data-driven categories (not hard-coded Java conditionals). Idempotent.
INSERT INTO knowledge_categories (id, name, description, disaster_type, language, active, created_at, updated_at)
VALUES
    (gen_random_uuid(), 'Flood safety', 'Flood safety and preparedness guidance', 'FLOOD', 'en', true, now(), now()),
    (gen_random_uuid(), 'Landslide safety', 'Landslide safety and preparedness guidance', 'LANDSLIDE', 'en', true, now(), now()),
    (gen_random_uuid(), 'Earthquake safety', 'Earthquake safety and preparedness guidance', 'EARTHQUAKE', 'en', true, now(), now()),
    (gen_random_uuid(), 'Fire safety', 'Fire safety and preparedness guidance', 'FIRE', 'en', true, now(), now()),
    (gen_random_uuid(), 'Cyclone safety', 'Cyclone safety and preparedness guidance', 'CYCLONE', 'en', true, now(), now()),
    (gen_random_uuid(), 'Heatwave precautions', 'Heatwave precautions and preparedness', 'HEATWAVE', 'en', true, now(), now()),
    (gen_random_uuid(), 'Lightning safety', 'Lightning safety and precautions', 'LIGHTNING', 'en', true, now(), now()),
    (gen_random_uuid(), 'General emergency preparedness', 'General emergency preparedness guidance', 'GENERAL', 'en', true, now(), now()),
    (gen_random_uuid(), 'Emergency communication', 'Emergency communication guidance', 'GENERAL', 'en', true, now(), now())
ON CONFLICT (name) DO NOTHING;
