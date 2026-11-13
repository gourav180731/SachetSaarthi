import React, { useState } from 'react';
import { BootstrapIcon } from '../common/BootstrapIcon';
import { rescueCaseService, DistressReportPayload, RescueCase } from '../../services/rescueCaseService';
import { offlineDistressSync } from '../../services/offlineDistressSync';
import { useOnlineStatus } from '../../hooks/useOnlineStatus';
import { useAccessibility } from '../../contexts/AccessibilityContext';

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onCaseCreated?: (createdCase: RescueCase) => void;
  incidentId?: string;
}

export const DistressRequestModal: React.FC<Props> = ({ isOpen, onClose, onCaseCreated, incidentId }) => {
  const isOnline = useOnlineStatus();
  const { language } = useAccessibility();

  const [category, setCategory] = useState<RescueCase['category']>('FLOOD_RESCUE');
  const [citizenName, setCitizenName] = useState('');
  const [citizenPhone, setCitizenPhone] = useState('');
  const [latitude, setLatitude] = useState<number | undefined>();
  const [longitude, setLongitude] = useState<number | undefined>();
  const [locationDescription, setLocationDescription] = useState('');
  const [landmark, setLandmark] = useState('');
  const [adminArea, setAdminArea] = useState('Supaul, Bihar');
  const [affectedPeopleCount, setAffectedPeopleCount] = useState<number>(1);
  const [vulnerablePeopleDetails, setVulnerablePeopleDetails] = useState('');
  const [situationDescription, setSituationDescription] = useState('');

  const [loading, setLoading] = useState(false);
  const [gpsLoading, setGpsLoading] = useState(false);
  const [gpsError, setGpsError] = useState<string | null>(null);
  const [submittedCase, setSubmittedCase] = useState<RescueCase | null>(null);
  const [isOfflineSaved, setIsOfflineSaved] = useState(false);
  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleGetGps = () => {
    if (!navigator.geolocation) {
      setGpsError('Geolocation is not supported by your device.');
      return;
    }
    setGpsLoading(true);
    setGpsError(null);
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setLatitude(pos.coords.latitude);
        setLongitude(pos.coords.longitude);
        setGpsLoading(false);
      },
      (err) => {
        setGpsError('Could not obtain GPS: ' + err.message + '. Please enter landmark manually.');
        setGpsLoading(false);
      },
      { timeout: 10000, enableHighAccuracy: true }
    );
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    const payload: DistressReportPayload = {
      incidentId,
      category,
      citizenName: citizenName.trim() || undefined,
      citizenPhone: citizenPhone.trim() || undefined,
      latitude,
      longitude,
      locationDescription: locationDescription.trim() || 'Unspecified location',
      landmark: landmark.trim() || undefined,
      adminArea: adminArea.trim() || undefined,
      affectedPeopleCount,
      vulnerablePeopleDetails: vulnerablePeopleDetails.trim() || undefined,
      situationDescription: situationDescription.trim(),
      channel: isOnline ? 'TEXT_ASSISTANT' : 'OFFLINE_SYNC',
    };

    if (!isOnline) {
      // Store in offline queue
      try {
        await offlineDistressSync.queueDistressReport(payload);
        setIsOfflineSaved(true);
        setLoading(false);
      } catch (err: any) {
        setError('Failed to queue offline distress report: ' + err.message);
        setLoading(false);
      }
      return;
    }

    try {
      const created = await rescueCaseService.reportDistress(payload);
      setSubmittedCase(created);
      setLoading(false);
      if (onCaseCreated) onCaseCreated(created);
    } catch (err: any) {
      // Fallback to offline queue if network fails
      try {
        await offlineDistressSync.queueDistressReport(payload);
        setIsOfflineSaved(true);
      } catch (qErr: any) {
        setError('Could not submit or save distress report: ' + err.message);
      }
      setLoading(false);
    }
  };

  const resetForm = () => {
    setSubmittedCase(null);
    setIsOfflineSaved(false);
    setError(null);
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in" role="dialog" aria-modal="true" aria-labelledby="distress-modal-title">
      <div className="bg-white dark:bg-slate-900 rounded-2xl max-w-xl w-full p-6 shadow-2xl border border-red-500/30 max-h-[90vh] overflow-y-auto">
        
        {/* Header */}
        <div className="flex items-center justify-between pb-4 border-b border-slate-200 dark:border-slate-800">
          <div className="flex items-center gap-3">
            <span className="p-2.5 bg-red-100 dark:bg-red-950/60 text-red-600 dark:text-red-400 rounded-xl">
              <BootstrapIcon name="shield-fill-exclamation" size={24} />
            </span>
            <div>
              <h2 id="distress-modal-title" className="text-xl font-bold text-slate-900 dark:text-white">
                {language === 'hi' ? 'आपातकालीन बचाव सहायता अनुरोध' : language === 'mai' ? 'आपदा बचाव सहायता अनुरोध' : 'Emergency Rescue Distress Request'}
              </h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                {isOnline ? 'Directly connects to District Emergency Operations Centre' : 'Offline Mode: Automatically saved and synchronized when connection returns'}
              </p>
            </div>
          </div>
          <button onClick={resetForm} className="p-2 text-slate-400 hover:text-slate-600 dark:hover:text-white rounded-lg">
            <BootstrapIcon name="x-lg" size={18} />
          </button>
        </div>

        {/* Life Danger Banner */}
        <div className="my-4 p-3 bg-red-50 dark:bg-red-950/40 border border-red-200 dark:border-red-800/50 rounded-xl flex items-center justify-between gap-3 text-red-700 dark:text-red-300 text-sm">
          <div className="flex items-center gap-2">
            <BootstrapIcon name="telephone-fill" size={16} />
            <span className="font-semibold">Life-threatening immediate danger?</span>
          </div>
          <a href="tel:112" className="px-3 py-1 bg-red-600 hover:bg-red-700 text-white font-bold text-xs rounded-lg shadow-sm flex items-center gap-1">
            <BootstrapIcon name="telephone" size={12} /> Call 112 Now
          </a>
        </div>

        {/* Success / Offline Confirmation State */}
        {submittedCase && (
          <div className="py-6 text-center space-y-4">
            <div className="w-16 h-16 mx-auto bg-green-100 dark:bg-green-950 text-green-600 rounded-full flex items-center justify-center text-3xl">
              <BootstrapIcon name="check-circle-fill" size={32} />
            </div>
            <h3 className="text-xl font-bold text-slate-900 dark:text-white">Distress Request Registered</h3>
            <p className="text-sm text-slate-600 dark:text-slate-300">
              Your emergency case has been registered under case tracking number:
            </p>
            <div className="p-3 bg-slate-100 dark:bg-slate-800 rounded-xl font-mono text-lg font-bold text-primary tracking-wide">
              {submittedCase.caseNumber}
            </div>
            <p className="text-xs text-slate-500">
              The Operations Section Chief and NDRF/SDRF rescue teams have been alerted. You can track this case anytime using the Case Tracker.
            </p>
            <div className="pt-2 flex justify-center gap-3">
              <button onClick={resetForm} className="px-5 py-2.5 bg-primary text-white font-medium text-sm rounded-xl hover:bg-primary/90">
                Close & Return
              </button>
            </div>
          </div>
        )}

        {isOfflineSaved && (
          <div className="py-6 text-center space-y-4">
            <div className="w-16 h-16 mx-auto bg-amber-100 dark:bg-amber-950 text-amber-600 rounded-full flex items-center justify-center text-3xl">
              <BootstrapIcon name="cloud-slash-fill" size={32} />
            </div>
            <h3 className="text-xl font-bold text-slate-900 dark:text-white">Saved in Offline Queue</h3>
            <p className="text-sm text-slate-600 dark:text-slate-300">
              You are currently experiencing low or no connectivity. Your distress report has been securely saved locally and marked <strong>"WAITING TO SYNC"</strong>.
            </p>
            <div className="p-3 bg-amber-50 dark:bg-amber-950/40 border border-amber-200 dark:border-amber-800 rounded-xl text-xs text-amber-800 dark:text-amber-300 text-left space-y-1">
              <div>✓ Stored with guaranteed unique client idempotency key.</div>
              <div>✓ Will automatically transmit to the server the second network returns.</div>
              <div>✓ You do not need to resubmit.</div>
            </div>
            <button onClick={resetForm} className="px-5 py-2.5 bg-amber-600 text-white font-medium text-sm rounded-xl hover:bg-amber-700">
              Understood
            </button>
          </div>
        )}

        {/* Request Form */}
        {!submittedCase && !isOfflineSaved && (
          <form onSubmit={handleSubmit} className="space-y-4 pt-2">
            {error && (
              <div className="p-3 bg-red-100 dark:bg-red-950 text-red-700 dark:text-red-300 rounded-xl text-xs">
                {error}
              </div>
            )}

            {/* Category */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                Emergency Category *
              </label>
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value as any)}
                className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-sm"
              >
                <option value="FLOOD_RESCUE">Flood Water Rescue / Evacuation</option>
                <option value="TRAPPED_PERSON">Trapped Person / Marooned on Roof</option>
                <option value="MEDICAL_EMERGENCY">Urgent Medical Emergency in Flooded Zone</option>
                <option value="FOOD_WATER_RELIEF">Essential Food & Clean Water Depleted</option>
                <option value="VULNERABLE_ASSISTANCE">Elderly / Infant / Pregnant / Disabled Assistance</option>
                <option value="MISSING_PERSON">Missing Person Search</option>
                <option value="OTHER">Other Life Emergency</option>
              </select>
            </div>

            {/* Location & GPS */}
            <div>
              <div className="flex items-center justify-between mb-1">
                <label className="text-xs font-semibold text-slate-700 dark:text-slate-300">
                  Location & Address *
                </label>
                <button
                  type="button"
                  onClick={handleGetGps}
                  disabled={gpsLoading}
                  className="text-xs text-primary dark:text-primary-light hover:underline flex items-center gap-1 font-medium"
                >
                  <BootstrapIcon name="geo-alt-fill" size={12} />
                  {gpsLoading ? 'Acquiring GPS...' : 'Use Device GPS'}
                </button>
              </div>

              {latitude && longitude && (
                <div className="mb-2 p-2 bg-green-50 dark:bg-green-950/40 border border-green-200 dark:border-green-800 text-green-700 dark:text-green-300 rounded-lg text-xs flex items-center justify-between">
                  <span>GPS: {latitude.toFixed(5)}, {longitude.toFixed(5)}</span>
                  <span className="font-semibold text-[10px] uppercase">Accurate</span>
                </div>
              )}
              {gpsError && (
                <div className="mb-2 text-xs text-amber-600 dark:text-amber-400">
                  {gpsError}
                </div>
              )}

              <input
                type="text"
                required
                placeholder="Village, Ward, Street address or house number"
                value={locationDescription}
                onChange={(e) => setLocationDescription(e.target.value)}
                className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-sm mb-2"
              />

              <div className="grid grid-cols-2 gap-2">
                <input
                  type="text"
                  placeholder="Prominent landmark (Temple, School, Bridge)"
                  value={landmark}
                  onChange={(e) => setLandmark(e.target.value)}
                  className="px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-xs"
                />
                <input
                  type="text"
                  placeholder="Tehsil / District (e.g. Nirmali, Supaul)"
                  value={adminArea}
                  onChange={(e) => setAdminArea(e.target.value)}
                  className="px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-xs"
                />
              </div>
            </div>

            {/* Citizen Name & Contact Phone */}
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                  Your Name (Optional)
                </label>
                <input
                  type="text"
                  placeholder="Name or Head of household"
                  value={citizenName}
                  onChange={(e) => setCitizenName(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                  Contact Phone (Optional)
                </label>
                <input
                  type="tel"
                  placeholder="10-digit mobile number"
                  value={citizenPhone}
                  onChange={(e) => setCitizenPhone(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-sm"
                />
              </div>
            </div>

            {/* People Count */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                People Affected *
              </label>
              <input
                type="number"
                min="1"
                max="500"
                required
                value={affectedPeopleCount}
                onChange={(e) => setAffectedPeopleCount(parseInt(e.target.value) || 1)}
                className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-sm"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                Vulnerable Persons (Children, Elderly, Patients)
              </label>
              <input
                type="text"
                placeholder="e.g. 1 infant, 1 elderly person on oxygen/insulin"
                value={vulnerablePeopleDetails}
                onChange={(e) => setVulnerablePeopleDetails(e.target.value)}
                className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-xs"
              />
            </div>

            {/* Situation Details */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                Current Situation & Immediate Needs *
              </label>
              <textarea
                required
                rows={3}
                placeholder="Describe current water level, whether water is rising, roof access, immediate hazards..."
                value={situationDescription}
                onChange={(e) => setSituationDescription(e.target.value)}
                className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-sm resize-none"
              />
            </div>

            {/* Privacy Notice */}
            <p className="text-[11px] text-slate-500 dark:text-slate-400">
              Privacy Notice: Personal details are redacted and encrypted under strict emergency responder operational access control.
            </p>

            {/* Action Buttons */}
            <div className="pt-2 flex items-center justify-end gap-3">
              <button
                type="button"
                onClick={resetForm}
                className="px-4 py-2 border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-300 font-medium text-xs rounded-xl hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={loading}
                className="px-5 py-2.5 bg-red-600 hover:bg-red-700 text-white font-bold text-xs rounded-xl shadow-md flex items-center gap-2"
              >
                {loading ? (
                  <span>Submitting Distress...</span>
                ) : (
                  <>
                    <BootstrapIcon name="send-fill" size={14} />
                    <span>Submit Emergency Request</span>
                  </>
                )}
              </button>
            </div>
          </form>
        )}
      </div>
    </div>
  );
};
