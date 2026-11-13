import React, { useState } from 'react';
import { BootstrapIcon } from '../common/BootstrapIcon';
import { rescueCaseService, RescueCase, CaseStatusHistory, CaseDispatchRecord } from '../../services/rescueCaseService';
import { outcomeService } from '../../services/outcomeService';

export const CaseStatusTracker: React.FC = () => {
  const [caseNumberInput, setCaseNumberInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [trackedCase, setTrackedCase] = useState<RescueCase | null>(null);
  const [history, setHistory] = useState<CaseStatusHistory[]>([]);
  const [dispatches, setDispatches] = useState<CaseDispatchRecord[]>([]);

  // Feedback state
  const [assistanceReceived, setAssistanceReceived] = useState(true);
  const [rating, setRating] = useState(5);
  const [feedbackComments, setFeedbackComments] = useState('');
  const [feedbackSubmitted, setFeedbackSubmitted] = useState(false);
  const [feedbackLoading, setFeedbackLoading] = useState(false);

  const handleSearch = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    if (!caseNumberInput.trim()) return;

    setLoading(true);
    setError(null);
    setTrackedCase(null);
    setFeedbackSubmitted(false);

    try {
      const c = await rescueCaseService.getCaseByNumber(caseNumberInput.trim());
      setTrackedCase(c);
      const [hist, disp] = await Promise.all([
        rescueCaseService.getHistory(c.id).catch(() => []),
        rescueCaseService.getDispatches(c.id).catch(() => []),
      ]);
      setHistory(hist);
      setDispatches(disp);
    } catch (err: any) {
      setError('Case not found. Please verify your case number (e.g. CASE-100001).');
    } finally {
      setLoading(false);
    }
  };

  const handleFeedbackSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!trackedCase) return;

    setFeedbackLoading(true);
    try {
      await outcomeService.recordOutcome({
        caseId: trackedCase.id,
        incidentId: trackedCase.incidentId,
        assistanceReceived,
        rating,
        useful: true,
        understandable: true,
        feedback: feedbackComments,
        recordedBy: 'CITIZEN',
      });
      setFeedbackSubmitted(true);
    } catch (err: any) {
      alert('Could not record feedback: ' + err.message);
    } finally {
      setFeedbackLoading(false);
    }
  };

  const statusSteps = [
    { key: 'RECEIVED', label: 'Received', icon: 'envelope-check' },
    { key: 'VERIFIED', label: 'Verified', icon: 'clipboard-check' },
    { key: 'ASSIGNED', label: 'Assigned', icon: 'person-badge' },
    { key: 'DISPATCHED', label: 'Dispatched', icon: 'send' },
    { key: 'ARRIVED', label: 'Team Arrived', icon: 'geo-alt' },
    { key: 'RESOLVED', label: 'Assistance Delivered', icon: 'check-circle' },
  ];

  const getStepIndex = (status: string) => {
    switch (status) {
      case 'RECEIVED':
      case 'ACKNOWLEDGED':
        return 0;
      case 'VERIFIED':
      case 'PRIORITIZED':
        return 1;
      case 'ASSIGNED':
      case 'APPROVED':
        return 2;
      case 'DISPATCHED':
        return 3;
      case 'ARRIVED':
      case 'ASSISTANCE_PROVIDED':
        return 4;
      case 'RESOLVED':
        return 5;
      default:
        return 0;
    }
  };

  const currentStep = trackedCase ? getStepIndex(trackedCase.status) : 0;

  return (
    <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-6">
      <div>
        <h3 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <BootstrapIcon name="search" size={18} className="text-primary" />
          Track Citizen Rescue & Distress Case
        </h3>
        <p className="text-xs text-slate-500 dark:text-slate-400">
          Enter your assigned tracking number to view live operational status and dispatched rescue team progress.
        </p>
      </div>

      <form onSubmit={handleSearch} className="flex gap-2">
        <input
          type="text"
          placeholder="e.g. CASE-100001"
          value={caseNumberInput}
          onChange={(e) => setCaseNumberInput(e.target.value)}
          className="flex-1 px-4 py-2.5 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-sm font-mono uppercase"
        />
        <button
          type="submit"
          disabled={loading || !caseNumberInput.trim()}
          className="px-5 py-2.5 bg-primary text-white font-semibold text-sm rounded-xl hover:bg-primary/90 flex items-center gap-2 shadow-sm disabled:opacity-50"
        >
          {loading ? 'Searching...' : 'Track'}
        </button>
      </form>

      {error && (
        <div className="p-3 bg-red-50 dark:bg-red-950/40 border border-red-200 dark:border-red-800 text-red-700 dark:text-red-300 text-xs rounded-xl">
          {error}
        </div>
      )}

      {trackedCase && (
        <div className="space-y-6 animate-fade-in">
          {/* Header Card */}
          <div className="p-4 bg-slate-50 dark:bg-slate-800/60 rounded-xl border border-slate-200 dark:border-slate-700 flex flex-wrap items-center justify-between gap-4">
            <div>
              <div className="text-xs text-slate-500">Case Number</div>
              <div className="text-lg font-mono font-bold text-slate-900 dark:text-white tracking-wider">
                {trackedCase.caseNumber}
              </div>
            </div>

            <div className="flex items-center gap-2">
              <span className={`px-2.5 py-1 text-xs font-bold rounded-lg ${
                trackedCase.priority === 'CRITICAL' ? 'bg-red-100 dark:bg-red-950 text-red-700 dark:text-red-400' :
                trackedCase.priority === 'HIGH' ? 'bg-amber-100 dark:bg-amber-950 text-amber-700 dark:text-amber-400' :
                'bg-blue-100 dark:bg-blue-950 text-blue-700 dark:text-blue-400'
              }`}>
                {trackedCase.priority} PRIORITY
              </span>
              <span className="px-2.5 py-1 text-xs font-bold bg-slate-200 dark:bg-slate-700 text-slate-800 dark:text-slate-200 rounded-lg">
                {trackedCase.status}
              </span>
            </div>
          </div>

          {/* Stepper Progress */}
          <div className="py-4">
            <div className="grid grid-cols-2 md:grid-cols-6 gap-2">
              {statusSteps.map((step, idx) => {
                const isPassed = idx <= currentStep;
                const isCurrent = idx === currentStep;
                return (
                  <div
                    key={step.key}
                    className={`p-3 rounded-xl border text-center transition-all ${
                      isCurrent
                        ? 'border-primary bg-primary/10 text-primary dark:text-primary-light font-bold shadow-sm'
                        : isPassed
                        ? 'border-green-300 dark:border-green-800 bg-green-50 dark:bg-green-950/30 text-green-700 dark:text-green-400'
                        : 'border-slate-200 dark:border-slate-800 text-slate-400'
                    }`}
                  >
                    <BootstrapIcon name={step.icon as any} size={20} className="mx-auto mb-1" />
                    <div className="text-xs font-medium">{step.label}</div>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Case Details */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-xs">
            <div className="p-4 bg-slate-50 dark:bg-slate-800/40 rounded-xl space-y-2 border border-slate-200/60 dark:border-slate-800">
              <div className="font-semibold text-slate-700 dark:text-slate-300 mb-2">Location & Distress Details</div>
              <div><strong>Category:</strong> {trackedCase.category}</div>
              <div><strong>Address:</strong> {trackedCase.locationAddress}</div>
              <div><strong>Affected People:</strong> {trackedCase.affectedPeopleCount}</div>
              {trackedCase.vulnerablePeopleDetails && (
                <div><strong>Vulnerable Details:</strong> {trackedCase.vulnerablePeopleDetails}</div>
              )}
              <div><strong>Situation:</strong> {trackedCase.description}</div>
              <div><strong>Reported At:</strong> {new Date(trackedCase.reportedAt).toLocaleString()}</div>
            </div>

            <div className="p-4 bg-slate-50 dark:bg-slate-800/40 rounded-xl space-y-2 border border-slate-200/60 dark:border-slate-800">
              <div className="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response & Team Accountability</div>
              <div><strong>Assigned Team:</strong> {trackedCase.assignedTeamName || 'Pending team assignment'}</div>
              <div><strong>Lead Officer:</strong> {trackedCase.assignedLeadOfficer || 'Pending designation'}</div>
              <div><strong>Contact:</strong> {trackedCase.assignedContactPhone || 'Available upon dispatch'}</div>
              {trackedCase.dispatchedAt && (
                <div><strong>Dispatched At:</strong> {new Date(trackedCase.dispatchedAt).toLocaleString()}</div>
              )}
              {trackedCase.arrivedAt && (
                <div><strong>Arrived At:</strong> {new Date(trackedCase.arrivedAt).toLocaleString()}</div>
              )}
              {trackedCase.resolvedAt && (
                <div><strong>Resolved At:</strong> {new Date(trackedCase.resolvedAt).toLocaleString()}</div>
              )}
              {trackedCase.finalOutcome && (
                <div className="pt-2 text-green-700 dark:text-green-400 font-semibold">
                  Outcome: {trackedCase.finalOutcome}
                </div>
              )}
            </div>
          </div>

          {/* Dispatch Records & Status Log */}
          {(dispatches.length > 0 || history.length > 0) && (
            <div className="p-4 bg-slate-50 dark:bg-slate-800/30 rounded-xl border border-slate-200 dark:border-slate-800 text-xs space-y-3">
              <div className="font-semibold text-slate-800 dark:text-slate-200">
                Operational Dispatch & Audit History
              </div>

              {dispatches.map((d) => (
                <div key={d.id} className="p-2.5 bg-white dark:bg-slate-800 rounded-lg border border-slate-200 dark:border-slate-700 flex justify-between items-center">
                  <div>
                    <div className="font-bold text-slate-900 dark:text-white">Deployed: {d.teamName}</div>
                    <div className="text-[11px] text-slate-500">Officer: {d.leadOfficerName} ({d.contactPhone}) | Equipment: {d.equipmentDeployed}</div>
                  </div>
                  <span className="text-[10px] text-slate-400 font-mono">{new Date(d.dispatchedAt).toLocaleTimeString()}</span>
                </div>
              ))}

              <div className="space-y-1">
                {history.map((h) => (
                  <div key={h.id} className="flex justify-between items-center text-[11px] text-slate-600 dark:text-slate-400 py-0.5">
                    <span>• Status changed to <strong>{h.toStatus}</strong>: {h.comments || 'No comments'}</span>
                    <span className="text-[10px] text-slate-400">{new Date(h.recordedAt).toLocaleTimeString()}</span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Citizen Feedback Form (When Resolved or Assisted) */}
          {(trackedCase.status === 'RESOLVED' || trackedCase.status === 'ASSISTANCE_PROVIDED') && (
            <div className="p-5 bg-blue-50 dark:bg-blue-950/30 border border-blue-200 dark:border-blue-800/60 rounded-xl space-y-3">
              <h4 className="text-sm font-bold text-blue-900 dark:text-blue-300 flex items-center gap-2">
                <BootstrapIcon name="star-fill" size={16} className="text-amber-500" />
                Confirm Assistance & Provide Response Feedback
              </h4>

              {feedbackSubmitted ? (
                <div className="p-3 bg-green-100 dark:bg-green-950 text-green-800 dark:text-green-300 rounded-lg text-xs font-medium">
                  ✓ Thank you. Your feedback has been recorded in the District Emergency Operations audit.
                </div>
              ) : (
                <form onSubmit={handleFeedbackSubmit} className="space-y-3 text-xs">
                  <div className="flex items-center gap-4">
                    <label className="font-medium text-slate-700 dark:text-slate-300">Did you receive actual assistance?</label>
                    <label className="flex items-center gap-1 cursor-pointer">
                      <input
                        type="radio"
                        name="received"
                        checked={assistanceReceived}
                        onChange={() => setAssistanceReceived(true)}
                      />
                      <span>Yes, assistance arrived</span>
                    </label>
                    <label className="flex items-center gap-1 cursor-pointer">
                      <input
                        type="radio"
                        name="received"
                        checked={!assistanceReceived}
                        onChange={() => setAssistanceReceived(false)}
                      />
                      <span>No</span>
                    </label>
                  </div>

                  <div className="flex items-center gap-3">
                    <label className="font-medium text-slate-700 dark:text-slate-300">Rating (1-5 stars):</label>
                    <div className="flex gap-1 text-amber-500 text-base cursor-pointer">
                      {[1, 2, 3, 4, 5].map((s) => (
                        <span key={s} onClick={() => setRating(s)}>
                          <BootstrapIcon name={s <= rating ? 'star-fill' : 'star'} size={18} />
                        </span>
                      ))}
                    </div>
                  </div>

                  <input
                    type="text"
                    placeholder="Comments regarding rescue timeliness, shelter condition, medical support..."
                    value={feedbackComments}
                    onChange={(e) => setFeedbackComments(e.target.value)}
                    className="w-full px-3 py-2 bg-white dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
                  />

                  <button
                    type="submit"
                    disabled={feedbackLoading}
                    className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold text-xs rounded-lg"
                  >
                    {feedbackLoading ? 'Recording...' : 'Submit Assistance Feedback'}
                  </button>
                </form>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
};
