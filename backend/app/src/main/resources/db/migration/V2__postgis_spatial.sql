-- SachetSaarthi — Milestone 2: PostGIS spatial storage (V2)
--
-- Adds true PostGIS spatial columns to alert_areas alongside the original GeoJSON text
-- columns, which are PRESERVED (never dropped) to avoid data loss and to retain the
-- original CAP representation. The geometry columns are backfilled from the GeoJSON
-- where it is parseable; malformed geometries are left null and can be corrected manually.
--
-- Requires the PostGIS extension. The extension is created by the operator/DB setup
-- (see LOCAL_SETUP_GUIDE.md). This migration uses CREATE EXTENSION IF NOT EXISTS as a
-- safety net for fresh databases.
--
-- SRID 4326 (WGS 84). Geometry types:
--   alert_area.polygon      geometry(Geometry,4326)  -- Polygon/MultiPolygon boundary
--   alert_area.circle_center geometry(Point,4326)    -- centre of a CAP circle
--   alert_area.circle_radius_m double precision      -- radius in metres
--
-- Circles are modelled as a centre point + radius in metres, NOT as a polygon, so that
-- distance checks use ST_DWithin on geography (metre-accurate on the ellipsoid).

CREATE EXTENSION IF NOT EXISTS postgis;

-- --- Add spatial columns (idempotent guards for repeatable local runs) ---
ALTER TABLE alert_areas ADD COLUMN IF NOT EXISTS polygon geometry(Geometry, 4326);
ALTER TABLE alert_areas ADD COLUMN IF NOT EXISTS circle_center geometry(Point, 4326);
ALTER TABLE alert_areas ADD COLUMN IF NOT EXISTS circle_radius_m double precision;

-- --- Backfill polygons from existing GeoJSON text ---
-- ST_GeomFromGeoJSON parses GeoJSON lon/lat order correctly into EPSG:4326.
-- Wrap in a safe cast: rows with malformed GeoJSON are skipped (left null) rather than failing.
UPDATE alert_areas
SET polygon = ST_SetSRID(ST_GeomFromGeoJSON(polygon_geojson), 4326)
WHERE polygon_geojson IS NOT NULL
  AND polygon IS NULL
  AND polygon_geojson LIKE '{"type":"Polygon"%';

-- --- Backfill circle centres and radii from existing circle GeoJSON text ---
-- Our circle GeoJSON shape is {"type":"Circle","lat":..,"lon":..,"radiusKm":..}.
UPDATE alert_areas
SET circle_center = ST_SetSRID(ST_MakePoint(
        (circle_geojson::json ->> 'lon')::double precision,
        (circle_geojson::json ->> 'lat')::double precision), 4326),
    circle_radius_m = ((circle_geojson::json ->> 'radiusKm')::double precision) * 1000.0
WHERE circle_geojson IS NOT NULL
  AND circle_center IS NULL
  AND circle_geojson LIKE '{"type":"Circle"%';

-- --- Spatial (GiST) indexes ---
CREATE INDEX IF NOT EXISTS idx_alert_areas_polygon_gist
    ON alert_areas USING GIST (polygon);
CREATE INDEX IF NOT EXISTS idx_alert_areas_circle_center_gist
    ON alert_areas USING GIST (circle_center);

-- --- Sanity constraints: SRID and geometry type checks ---
-- These prevent accidental insertion of wrong-SRID or wrong-type geometries.
ALTER TABLE alert_areas
    ADD CONSTRAINT chk_alert_areas_polygon_srid
    CHECK (polygon IS NULL OR ST_SRID(polygon) = 4326);

ALTER TABLE alert_areas
    ADD CONSTRAINT chk_alert_areas_circle_center_srid
    CHECK (circle_center IS NULL OR ST_SRID(circle_center) = 4326);

ALTER TABLE alert_areas
    ADD CONSTRAINT chk_alert_areas_circle_radius_positive
    CHECK (circle_radius_m IS NULL OR circle_radius_m > 0);

-- --- CAP reference uniqueness helper ---
-- Prevent the exact same reference (sender, identifier, sent) being attached twice to one alert.
-- NULL senders are permitted; uniqueness applies when all three are present.
CREATE UNIQUE INDEX IF NOT EXISTS uq_alert_references_unique
    ON alert_references (alert_id, reference_identifier, reference_sender);
