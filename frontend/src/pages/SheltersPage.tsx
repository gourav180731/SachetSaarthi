import React, { useState, useEffect } from 'react';
import { BootstrapIcon } from '../components/common/BootstrapIcon';
import { shelterService, EmergencyShelter } from '../services/shelterService';
import { gisService, RouteSegment, HazardZone } from '../services/gisService';
import { irsService, Incident } from '../services/irsService';
import { DistressRequestModal } from '../components/citizen/DistressRequestModal';
import { useAccessibility } from '../contexts/AccessibilityContext';

export const SheltersPage: React.FC = () => {
  const { language } = useAccessibility();

  const [activeTab, setActiveTab] = useState<'shelters' | 'routes' | 'hazards'>('shelters');
  const [shelters, setShelters] = useState<EmergencyShelter[]>([]);
  const [routes, setRoutes] = useState<RouteSegment[]>([]);
  const [hazards, setHazards] = useState<HazardZone[]>([]);
  const [activeIncident, setActiveIncident] = useState<Incident | null>(null);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [isDistressModalOpen, setIsDistressModalOpen] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [incidents, shelterList, routeList, hazardList] = await Promise.all([
        irsService.getActiveIncidents().catch(() => []),
        shelterService.listShelters().catch(() => []),
        gisService.listRoutes().catch(() => []),
        gisService.listHazards().catch(() => []),
      ]);

      if (incidents.length > 0) {
        setActiveIncident(incidents[0]);
      }
      setShelters(shelterList);
      setRoutes(routeList);
      setHazards(hazardList);
    } catch (e) {
      console.error('Failed to load shelter data', e);
    } finally {
      setLoading(false);
    }
  };

  const filteredShelters = shelters.filter(
    (s) =>
      s.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      s.address.toLowerCase().includes(searchTerm.toLowerCase()) ||
      s.shelterCode.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const filteredRoutes = routes.filter(
    (r) =>
      r.routeName.toLowerCase().includes(searchTerm.toLowerCase()) ||
      r.startPointName.toLowerCase().includes(searchTerm.toLowerCase()) ||
      r.endPointName.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="max-w-7xl mx-auto px-4 py-8 space-y-6">
      {/* Top Banner */}
      <div className="bg-gradient-to-r from-blue-900 to-indigo-900 rounded-2xl p-6 text-white shadow-md flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-blue-200 text-xs font-semibold uppercase tracking-wider mb-1">
            <BootstrapIcon name="geo-alt-fill" size={14} />
            {activeIncident ? `${activeIncident.title} Operations` : 'Verified Emergency Services'}
          </div>
          <h1 className="text-2xl font-bold">
            {language === 'hi' ? 'आपातकालीन आश्रय स्थल एवं सुरक्षित निकास मार्ग' : 'Emergency Shelters & Evacuation Routes'}
          </h1>
          <p className="text-xs text-blue-100 max-w-2xl mt-1">
            Real-time verified shelter capacities, active evacuation corridors, and road flood hazard warnings verified by the District Emergency Operations Centre.
          </p>
        </div>

        <button
          onClick={() => setIsDistressModalOpen(true)}
          className="px-5 py-3 bg-red-600 hover:bg-red-700 text-white font-bold text-xs rounded-xl shadow-lg flex items-center gap-2 border border-red-400"
        >
          <BootstrapIcon name="shield-fill-exclamation" size={16} />
          {language === 'hi' ? 'आपातकालीन बचाव अनुरोध' : 'Request Emergency Rescue'}
        </button>
      </div>

      {/* Tabs & Search */}
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-200 dark:border-slate-800 pb-3">
        <div className="flex gap-2">
          <button
            onClick={() => setActiveTab('shelters')}
            className={`px-4 py-2 rounded-xl text-xs font-semibold flex items-center gap-2 transition-all ${
              activeTab === 'shelters'
                ? 'bg-primary text-white shadow-sm'
                : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 hover:bg-slate-200'
            }`}
          >
            <BootstrapIcon name="building" size={14} />
            Emergency Shelters ({shelters.length})
          </button>
          <button
            onClick={() => setActiveTab('routes')}
            className={`px-4 py-2 rounded-xl text-xs font-semibold flex items-center gap-2 transition-all ${
              activeTab === 'routes'
                ? 'bg-primary text-white shadow-sm'
                : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 hover:bg-slate-200'
            }`}
          >
            <BootstrapIcon name="signpost-2" size={14} />
            Evacuation Corridors ({routes.length})
          </button>
          <button
            onClick={() => setActiveTab('hazards')}
            className={`px-4 py-2 rounded-xl text-xs font-semibold flex items-center gap-2 transition-all ${
              activeTab === 'hazards'
                ? 'bg-primary text-white shadow-sm'
                : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 hover:bg-slate-200'
            }`}
          >
            <BootstrapIcon name="exclamation-octagon" size={14} />
            Hazard & Inundation Zones ({hazards.length})
          </button>
        </div>

        <div className="relative w-full sm:w-64">
          <input
            type="text"
            placeholder="Search shelters, routes, villages..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full pl-9 pr-3 py-1.5 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-xs"
          />
          <span className="absolute left-3 top-2 text-slate-400">
            <BootstrapIcon name="search" size={13} />
          </span>
        </div>
      </div>

      {loading && (
        <div className="py-12 text-center text-slate-500 text-sm">
          Loading verified shelter and route data...
        </div>
      )}

      {/* Tab 1: Shelters List */}
      {!loading && activeTab === 'shelters' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {filteredShelters.length === 0 ? (
            <div className="col-span-full py-12 text-center text-slate-500 text-sm">
              No emergency shelters matched your search.
            </div>
          ) : (
            filteredShelters.map((shelter) => {
              const occupancyPct = Math.round((shelter.currentOccupancy / shelter.designatedCapacity) * 100);
              const isFull = shelter.status === 'FULL' || occupancyPct >= 100;
              const isNearCap = shelter.status === 'NEAR_CAPACITY' || (occupancyPct >= 80 && !isFull);

              return (
                <div
                  key={shelter.id}
                  className="bg-white dark:bg-slate-900 rounded-2xl p-5 shadow-sm border border-slate-200 dark:border-slate-800 flex flex-col justify-between hover:shadow-md transition-shadow"
                >
                  <div>
                    <div className="flex items-start justify-between gap-2 mb-2">
                      <span className="px-2 py-0.5 font-mono text-[10px] font-bold bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-400 rounded">
                        {shelter.shelterCode}
                      </span>
                      <span
                        className={`px-2 py-0.5 text-[10px] font-bold rounded-full ${
                          isFull
                            ? 'bg-red-100 dark:bg-red-950 text-red-700 dark:text-red-400'
                            : isNearCap
                            ? 'bg-amber-100 dark:bg-amber-950 text-amber-700 dark:text-amber-400'
                            : 'bg-green-100 dark:bg-green-950 text-green-700 dark:text-green-400'
                        }`}
                      >
                        {shelter.status}
                      </span>
                    </div>

                    <h3 className="text-base font-bold text-slate-900 dark:text-white mb-1">
                      {shelter.name}
                    </h3>
                    <p className="text-xs text-slate-500 dark:text-slate-400 mb-3 flex items-start gap-1">
                      <BootstrapIcon name="geo-alt" size={13} className="shrink-0 mt-0.5" />
                      {shelter.address}
                    </p>

                    {/* Occupancy Progress */}
                    <div className="space-y-1 mb-4">
                      <div className="flex justify-between text-xs font-semibold">
                        <span className="text-slate-600 dark:text-slate-300">Occupancy</span>
                        <span className={isFull ? 'text-red-600' : 'text-slate-900 dark:text-white'}>
                          {shelter.currentOccupancy} / {shelter.designatedCapacity} ({occupancyPct}%)
                        </span>
                      </div>
                      <div className="w-full h-2.5 bg-slate-100 dark:bg-slate-800 rounded-full overflow-hidden">
                        <div
                          className={`h-full rounded-full transition-all ${
                            isFull ? 'bg-red-600' : isNearCap ? 'bg-amber-500' : 'bg-green-500'
                          }`}
                          style={{ width: `${Math.min(100, occupancyPct)}%` }}
                        />
                      </div>
                    </div>

                    {/* Amenities Badges */}
                    <div className="flex flex-wrap gap-1.5 mb-4 text-[10px]">
                      {shelter.hasMedicalPost && (
                        <span className="px-2 py-0.5 bg-blue-50 dark:bg-blue-950/40 text-blue-700 dark:text-blue-300 rounded-md font-medium">
                          + Medical Post
                        </span>
                      )}
                      {shelter.hasFoodProvision && (
                        <span className="px-2 py-0.5 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300 rounded-md font-medium">
                          🍲 Food Provided
                        </span>
                      )}
                      {shelter.hasDrinkingWater && (
                        <span className="px-2 py-0.5 bg-cyan-50 dark:bg-cyan-950/40 text-cyan-700 dark:text-cyan-300 rounded-md font-medium">
                          💧 Clean Water
                        </span>
                      )}
                      {shelter.hasPowerBackup && (
                        <span className="px-2 py-0.5 bg-amber-50 dark:bg-amber-950/40 text-amber-700 dark:text-amber-300 rounded-md font-medium">
                          ⚡ Generator Backup
                        </span>
                      )}
                      {shelter.isAccessibleForDisabled && (
                        <span className="px-2 py-0.5 bg-purple-50 dark:bg-purple-950/40 text-purple-700 dark:text-purple-300 rounded-md font-medium">
                          ♿ Wheelchair Access
                        </span>
                      )}
                    </div>
                  </div>

                  {/* Footer Details */}
                  <div className="pt-3 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between text-xs text-slate-500">
                    <div>
                      <div>Incharge: <strong>{shelter.contactPerson}</strong></div>
                      <div>Phone: {shelter.contactPhone}</div>
                    </div>
                    <a
                      href={`https://maps.google.com/?q=${shelter.latitude},${shelter.longitude}`}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="px-2.5 py-1.5 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 text-slate-700 dark:text-slate-300 rounded-lg text-xs font-semibold flex items-center gap-1"
                    >
                      <BootstrapIcon name="map" size={12} /> Map
                    </a>
                  </div>
                </div>
              );
            })
          )}
        </div>
      )}

      {/* Tab 2: Routes List */}
      {!loading && activeTab === 'routes' && (
        <div className="space-y-3">
          {filteredRoutes.map((route) => {
            const isBlocked = route.status === 'BLOCKED';
            const isCaution = route.status === 'CAUTION' || route.status === 'RESTRICTED';

            return (
              <div
                key={route.id}
                className="bg-white dark:bg-slate-900 rounded-2xl p-5 shadow-sm border border-slate-200 dark:border-slate-800 flex flex-wrap items-center justify-between gap-4"
              >
                <div className="space-y-1">
                  <div className="flex items-center gap-2">
                    <span
                      className={`px-2.5 py-0.5 text-xs font-bold rounded-lg ${
                        isBlocked
                          ? 'bg-red-100 dark:bg-red-950 text-red-700 dark:text-red-400'
                          : isCaution
                          ? 'bg-amber-100 dark:bg-amber-950 text-amber-700 dark:text-amber-400'
                          : 'bg-green-100 dark:bg-green-950 text-green-700 dark:text-green-400'
                      }`}
                    >
                      {route.status}
                    </span>
                    <h3 className="text-base font-bold text-slate-900 dark:text-white">
                      {route.routeName}
                    </h3>
                  </div>
                  <div className="text-xs text-slate-600 dark:text-slate-300 flex items-center gap-2">
                    <span>From: <strong>{route.startPointName}</strong></span>
                    <span>→</span>
                    <span>To: <strong>{route.endPointName}</strong></span>
                  </div>
                  {route.waterDepthCm && route.waterDepthCm > 0 && (
                    <div className="text-xs text-red-600 font-semibold">
                      ⚠ Waterlogging Depth: ~{route.waterDepthCm} cm
                    </div>
                  )}
                  {route.alternativeRouteNotes && (
                    <div className="text-xs text-slate-500 italic">
                      Diversion: {route.alternativeRouteNotes}
                    </div>
                  )}
                </div>

                <div className="text-xs text-right text-slate-500">
                  <div>Condition: <strong>{route.roadCondition || 'Standard'}</strong></div>
                  <div>Verified: {route.lastVerifiedAt ? new Date(route.lastVerifiedAt).toLocaleDateString() : 'Active'}</div>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Tab 3: Hazard Zones */}
      {!loading && activeTab === 'hazards' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {hazards.map((hazard) => (
            <div
              key={hazard.id}
              className="bg-white dark:bg-slate-900 rounded-2xl p-5 shadow-sm border border-red-200 dark:border-red-900/50 space-y-2"
            >
              <div className="flex items-center justify-between">
                <span className="px-2.5 py-0.5 bg-red-100 dark:bg-red-950 text-red-700 dark:text-red-300 font-bold text-xs rounded-lg">
                  {hazard.severity} SEVERITY
                </span>
                {hazard.evacuationOrdered && (
                  <span className="px-2.5 py-0.5 bg-red-600 text-white font-bold text-[10px] rounded-full uppercase">
                    Mandatory Evacuation
                  </span>
                )}
              </div>
              <h3 className="text-base font-bold text-slate-900 dark:text-white">
                {hazard.zoneName}
              </h3>
              <p className="text-xs text-slate-600 dark:text-slate-300">
                Hazard Type: <strong>{hazard.hazardType}</strong>
              </p>
              <div className="text-xs text-slate-500 flex gap-4">
                <span>Radius: {hazard.radiusMeters} m</span>
                {hazard.waterDepthCm && <span>Water Level: {hazard.waterDepthCm} cm</span>}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Distress Modal */}
      <DistressRequestModal
        isOpen={isDistressModalOpen}
        onClose={() => setIsDistressModalOpen(false)}
        incidentId={activeIncident?.id}
      />
    </div>
  );
};
