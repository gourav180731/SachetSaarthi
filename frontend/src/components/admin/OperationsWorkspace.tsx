import React, { useState, useEffect } from 'react';
import { BootstrapIcon } from '../common/BootstrapIcon';
import { irsService, Incident, IrsRoleDefinition, IrsPersonnel, IncidentIrsAssignment } from '../../services/irsService';
import { rescueCaseService, RescueCase } from '../../services/rescueCaseService';
import { ticketService, SupportTicket } from '../../services/ticketService';
import { shelterService, EmergencyShelter } from '../../services/shelterService';
import { resourceService, EmergencyResource } from '../../services/resourceService';
import { outcomeService, OperationalMetrics } from '../../services/outcomeService';

export const OperationsWorkspace: React.FC = () => {
  const [activeSection, setActiveSection] = useState<'COMMAND' | 'OPERATIONS' | 'PLANNING' | 'LOGISTICS' | 'HUMAN_SUPPORT' | 'IRS_ROLES'>('COMMAND');

  const [incidents, setIncidents] = useState<Incident[]>([]);
  const [selectedIncident, setSelectedIncident] = useState<Incident | null>(null);
  const [metrics, setMetrics] = useState<OperationalMetrics | null>(null);

  // Operations cases
  const [cases, setCases] = useState<RescueCase[]>([]);
  const [selectedCase, setSelectedCase] = useState<RescueCase | null>(null);
  const [dispatchModalOpen, setDispatchModalOpen] = useState(false);
  const [dispatchTeamName, setDispatchTeamName] = useState('NDRF Team 1 (Nirmali)');
  const [dispatchLeadOfficer, setDispatchLeadOfficer] = useState('Insp. Rajesh Kumar');
  const [dispatchPhone, setDispatchPhone] = useState('9876543210');
  const [dispatchEquipment, setDispatchEquipment] = useState('1 Inflatable Motor Boat, 6 Life Jackets, 1 First Aid Kit');
  const [dispatchAuthorizer, setDispatchAuthorizer] = useState('Operations Section Chief');

  // Support Tickets
  const [tickets, setTickets] = useState<SupportTicket[]>([]);
  const [selectedTicket, setSelectedTicket] = useState<SupportTicket | null>(null);
  const [ticketDraftText, setTicketDraftText] = useState('');
  const [ticketSource, setTicketSource] = useState('Executive Engineer, Flood Control Division');
  const [ticketNoteText, setTicketNoteText] = useState('');

  // Shelters & Resources
  const [shelters, setShelters] = useState<EmergencyShelter[]>([]);
  const [resources, setResources] = useState<EmergencyResource[]>([]);
  const [occupancyDelta, setOccupancyDelta] = useState<number>(0);
  const [selectedShelterId, setSelectedShelterId] = useState<string>('');

  // IRS Structure
  const [roles, setRoles] = useState<IrsRoleDefinition[]>([]);
  const [personnel, setPersonnel] = useState<IrsPersonnel[]>([]);
  const [assignments, setAssignments] = useState<IncidentIrsAssignment[]>([]);

  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadInitialData();
  }, []);

  const loadInitialData = async () => {
    setLoading(true);
    try {
      const [incList, met, caseList, tckList, shList, resList, rList, pList] = await Promise.all([
        irsService.getActiveIncidents().catch(() => []),
        outcomeService.getMetrics().catch(() => null),
        rescueCaseService.listCases().catch(() => []),
        ticketService.listTickets().catch(() => []),
        shelterService.listShelters().catch(() => []),
        resourceService.listResources().catch(() => []),
        irsService.listRoles().catch(() => []),
        irsService.listPersonnel().catch(() => []),
      ]);

      setIncidents(incList);
      if (incList.length > 0) {
        setSelectedIncident(incList[0]);
        const asg = await irsService.listAssignments(incList[0].id).catch(() => []);
        setAssignments(asg);
      }
      setMetrics(met);
      setCases(caseList);
      setTickets(tckList);
      setShelters(shList);
      setResources(resList);
      setRoles(rList);
      setPersonnel(pList);
    } catch (e) {
      console.error('Failed to load operations data', e);
    } finally {
      setLoading(false);
    }
  };

  const handleActivateIrt = async () => {
    if (!selectedIncident) return;
    const cmd = prompt('Enter Incident Commander Name:', selectedIncident.incidentCommanderName || 'District Magistrate, Supaul');
    if (!cmd) return;
    try {
      const updated = await irsService.activateIrt(selectedIncident.id, cmd, 'ADMIN');
      setSelectedIncident(updated);
      alert('Incident Response Team (IRT) activated successfully.');
    } catch (e: any) {
      alert('Could not activate IRT: ' + e.message);
    }
  };

  const handleDispatchSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedCase) return;
    try {
      await rescueCaseService.recordDispatch(selectedCase.id, {
        incidentId: selectedIncident?.id,
        teamName: dispatchTeamName,
        leadOfficerName: dispatchLeadOfficer,
        contactPhone: dispatchPhone,
        equipmentDeployed: dispatchEquipment,
        authorizedBy: dispatchAuthorizer,
      });
      setDispatchModalOpen(false);
      // Refresh cases
      const updatedCases = await rescueCaseService.listCases(selectedIncident?.id);
      setCases(updatedCases);
      setSelectedCase(null);
      alert('Rescue team dispatched and accountability recorded in operational audit.');
    } catch (e: any) {
      alert('Failed to dispatch: ' + e.message);
    }
  };

  const handleArrival = async (caseId: string) => {
    try {
      await rescueCaseService.recordArrival(caseId, 'FIELD_LEAD', 'Team reached citizen coordinates via rescue boat');
      const updated = await rescueCaseService.listCases(selectedIncident?.id);
      setCases(updated);
    } catch (e: any) {
      alert('Failed to record arrival: ' + e.message);
    }
  };

  const handleResolve = async (caseId: string) => {
    const outcome = prompt('Enter resolution outcome details:', 'Evacuated 4 marooned citizens safely to Relief Camp 1');
    if (!outcome) return;
    try {
      await rescueCaseService.resolveCase(caseId, outcome, 'OPERATIONS_SECTION_CHIEF');
      const updated = await rescueCaseService.listCases(selectedIncident?.id);
      setCases(updated);
    } catch (e: any) {
      alert('Failed to resolve case: ' + e.message);
    }
  };

  const handleTicketDraftSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedTicket || !ticketDraftText.trim()) return;
    try {
      const updated = await ticketService.draftResponse(
        selectedTicket.id,
        'Support Operator',
        ticketDraftText.trim(),
        ticketSource.trim()
      );
      setSelectedTicket(updated);
      // Refresh tickets
      const updatedList = await ticketService.listTickets();
      setTickets(updatedList);
      alert('Response drafted. Ready for supervisor verification.');
    } catch (e: any) {
      alert('Could not draft response: ' + e.message);
    }
  };

  const handleTicketVerifyAndSend = async (ticketId: string) => {
    try {
      await ticketService.verifyResponse(ticketId, 'Incident Commander / Operations Chief');
      await ticketService.sendToCitizen(ticketId, 'Operations Support');
      const updatedList = await ticketService.listTickets();
      setTickets(updatedList);
      if (selectedTicket && selectedTicket.id === ticketId) {
        setSelectedTicket(null);
      }
      alert('Verified response transmitted directly to citizen conversation.');
    } catch (e: any) {
      alert('Verification failed: ' + e.message);
    }
  };

  const handleOccupancyUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedShelterId || occupancyDelta === 0) return;
    try {
      await shelterService.updateOccupancy(
        selectedShelterId,
        occupancyDelta,
        'Field count update by Facilities Unit',
        'FACILITIES_UNIT_LEADER'
      );
      const updatedShelters = await shelterService.listShelters();
      setShelters(updatedShelters);
      setOccupancyDelta(0);
      alert('Shelter occupancy updated in real-time registry.');
    } catch (e: any) {
      alert('Could not update occupancy: ' + e.message);
    }
  };

  return (
    <div className="space-y-6">
      {/* Incident Commander Command Header */}
      <div className="bg-slate-900 text-white rounded-2xl p-6 shadow-xl border border-slate-800 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-800 pb-4">
          <div className="flex items-center gap-3">
            <span className="p-3 bg-red-600/20 text-red-400 rounded-xl border border-red-500/30">
              <BootstrapIcon name="shield-lock-fill" size={24} />
            </span>
            <div>
              <div className="flex items-center gap-2">
                <span className="px-2 py-0.5 text-[10px] font-bold bg-red-600 text-white rounded uppercase">
                  {selectedIncident?.severity || 'SEVERE'} SEVERITY
                </span>
                <span className="text-xs font-mono text-slate-400">
                  {selectedIncident?.incidentNumber || 'INC-2026-FLOOD-01'}
                </span>
              </div>
              <h1 className="text-xl font-bold text-white mt-1">
                {selectedIncident?.title || 'Bihar Kosi-Kamla River Basin Flood Emergency Response'}
              </h1>
              {loading && <div className="text-[10px] text-blue-300 animate-pulse mt-0.5">Syncing live IRS operational intelligence...</div>}
            </div>
          </div>

          <div className="flex items-center gap-3">
            {incidents.length > 1 && (
              <select
                value={selectedIncident?.id || ''}
                onChange={(e) => {
                  const found = incidents.find((i) => i.id === e.target.value);
                  if (found) setSelectedIncident(found);
                }}
                className="bg-slate-800 text-white border border-slate-700 rounded-lg px-2 py-1 text-xs"
              >
                {incidents.map((inc) => (
                  <option key={inc.id} value={inc.id}>{inc.title}</option>
                ))}
              </select>
            )}

            <div className="text-right text-xs">
              <div className="text-slate-400">Incident Commander</div>
              <div className="font-bold text-white">
                {selectedIncident?.incidentCommanderName || 'District Magistrate, Supaul'}
              </div>
            </div>

            {selectedIncident?.irtActivated ? (
              <span className="px-3 py-1.5 bg-green-500/20 text-green-400 border border-green-500/30 rounded-xl text-xs font-bold flex items-center gap-1.5">
                <span className="w-2 h-2 rounded-full bg-green-400 animate-pulse" />
                IRT ACTIVATED
              </span>
            ) : (
              <button
                onClick={handleActivateIrt}
                className="px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white font-bold text-xs rounded-xl shadow-md"
              >
                Activate IRT Structure
              </button>
            )}
          </div>
        </div>

        {/* Real DB Metrics Funnel */}
        {metrics && (
          <div className="grid grid-cols-2 md:grid-cols-6 gap-3 pt-1">
            <div className="p-3 bg-slate-800/80 rounded-xl border border-slate-700">
              <div className="text-[11px] text-slate-400">Total Distress Cases</div>
              <div className="text-xl font-bold font-mono text-white mt-0.5">{metrics.totalCases}</div>
            </div>
            <div className="p-3 bg-slate-800/80 rounded-xl border border-slate-700">
              <div className="text-[11px] text-slate-400">Teams Dispatched</div>
              <div className="text-xl font-bold font-mono text-amber-400 mt-0.5">{metrics.dispatchedCases}</div>
            </div>
            <div className="p-3 bg-slate-800/80 rounded-xl border border-slate-700">
              <div className="text-[11px] text-slate-400">Cases Resolved</div>
              <div className="text-xl font-bold font-mono text-green-400 mt-0.5">{metrics.resolvedCases}</div>
            </div>
            <div className="p-3 bg-slate-800/80 rounded-xl border border-slate-700">
              <div className="text-[11px] text-slate-400">Avg Dispatch Time</div>
              <div className="text-xl font-bold font-mono text-blue-400 mt-0.5">{metrics.averageTimeToDispatchMinutes}m</div>
            </div>
            <div className="p-3 bg-slate-800/80 rounded-xl border border-slate-700">
              <div className="text-[11px] text-slate-400">Assistance Rate</div>
              <div className="text-xl font-bold font-mono text-cyan-400 mt-0.5">{metrics.assistanceRatePercentage}%</div>
            </div>
            <div className="p-3 bg-slate-800/80 rounded-xl border border-slate-700">
              <div className="text-[11px] text-slate-400">Avg Citizen Rating</div>
              <div className="text-xl font-bold font-mono text-amber-300 mt-0.5">{metrics.averageRating} ★</div>
            </div>
          </div>
        )}
      </div>

      {/* IRS Workspace Section Navigation */}
      <div className="flex flex-wrap gap-2 border-b border-slate-200 dark:border-slate-800 pb-3">
        {[
          { key: 'COMMAND', label: 'Incident Command & Overview', icon: 'shield-check' },
          { key: 'OPERATIONS', label: `Operations & Rescue Cases (${cases.length})`, icon: 'life-preserver' },
          { key: 'HUMAN_SUPPORT', label: `Human Support Inbox (${tickets.filter((t) => t.status !== 'CLOSED').length})`, icon: 'headset' },
          { key: 'LOGISTICS', label: `Logistics (Shelters & Resources)`, icon: 'boxes' },
          { key: 'PLANNING', label: 'Planning & Situation Unit', icon: 'diagram-3' },
          { key: 'IRS_ROLES', label: `IRS Roster & Role Mapping (${roles.length})`, icon: 'people' },
        ].map((tab) => (
          <button
            key={tab.key}
            onClick={() => setActiveSection(tab.key as any)}
            className={`px-4 py-2.5 rounded-xl text-xs font-semibold flex items-center gap-2 transition-all ${
              activeSection === tab.key
                ? 'bg-primary text-white shadow-sm'
                : 'bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 text-slate-700 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800'
            }`}
          >
            <BootstrapIcon name={tab.icon as any} size={15} />
            {tab.label}
          </button>
        ))}
      </div>

      {/* SECTION 1: COMMAND OVERVIEW */}
      {activeSection === 'COMMAND' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
            <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2">
              <BootstrapIcon name="info-circle-fill" size={18} className="text-primary" />
              Operational Incident Context
            </h3>
            <div className="text-xs text-slate-600 dark:text-slate-300 space-y-2">
              <div><strong>Description:</strong> {selectedIncident?.description || 'Severe flooding in Kosi basin.'}</div>
              <div><strong>Geographic Coordinates:</strong> {selectedIncident?.latitude}, {selectedIncident?.longitude} (~{selectedIncident?.radiusKm} km radius)</div>
              <div><strong>IRT Activation:</strong> {selectedIncident?.irtActivated ? `Active since ${new Date(selectedIncident.irtActivationTime || '').toLocaleString()}` : 'Not activated'}</div>
              <div><strong>Demonstration Mode:</strong> {selectedIncident?.isDemonstration ? 'Realistic flood scenario seed data (is_demonstration = true)' : 'Live Operational'}</div>
            </div>
          </div>

          <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
            <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2">
              <BootstrapIcon name="graph-up-arrow" size={18} className="text-green-600" />
              Response Evaluation Metrics
            </h3>
            <div className="text-xs text-slate-600 dark:text-slate-300 space-y-2">
              <div><strong>Total Queries & Distress Reports:</strong> {metrics?.totalCases}</div>
              <div><strong>Confirmed Assistance Delivery:</strong> {metrics?.assistanceConfirmedCount} of {metrics?.totalOutcomesRecorded} verified feedback records</div>
              <div><strong>Average Time to Acknowledge:</strong> {metrics?.averageTimeToAcknowledgeMinutes} minutes</div>
              <div><strong>Average Time to Rescue Dispatch:</strong> {metrics?.averageTimeToDispatchMinutes} minutes</div>
              <div><strong>Average Time to Incident Resolution:</strong> {metrics?.averageTimeToResolveMinutes} minutes</div>
            </div>
          </div>
        </div>
      )}

      {/* SECTION 2: OPERATIONS SECTION (RESCUE CASES & DISPATCH) */}
      {activeSection === 'OPERATIONS' && (
        <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2">
              <BootstrapIcon name="life-preserver" size={18} className="text-red-600" />
              Live Citizen Distress & Rescue Operations Queue
            </h3>
            <span className="text-xs text-slate-500 font-mono">
              Accountable Operations Section Workflow
            </span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs border-collapse">
              <thead>
                <tr className="border-b border-slate-200 dark:border-slate-800 text-slate-500">
                  <th className="py-2.5 px-3">Case Number</th>
                  <th className="py-2.5 px-3">Priority</th>
                  <th className="py-2.5 px-3">Category</th>
                  <th className="py-2.5 px-3">Location & Affected</th>
                  <th className="py-2.5 px-3">Status</th>
                  <th className="py-2.5 px-3">Assigned Team</th>
                  <th className="py-2.5 px-3">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {cases.map((c) => (
                  <tr key={c.id} className="hover:bg-slate-50 dark:hover:bg-slate-800/40">
                    <td className="py-3 px-3 font-mono font-bold text-primary">
                      {c.caseNumber}
                    </td>
                    <td className="py-3 px-3">
                      <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                        c.priority === 'CRITICAL' ? 'bg-red-100 dark:bg-red-950 text-red-700' :
                        c.priority === 'HIGH' ? 'bg-amber-100 dark:bg-amber-950 text-amber-700' :
                        'bg-blue-100 dark:bg-blue-950 text-blue-700'
                      }`}>
                        {c.priority}
                      </span>
                    </td>
                    <td className="py-3 px-3 font-medium text-slate-900 dark:text-white">
                      {c.category}
                    </td>
                    <td className="py-3 px-3">
                      <div className="font-semibold text-slate-800 dark:text-slate-200">{c.locationAddress}</div>
                      <div className="text-[11px] text-slate-500">{c.affectedPeopleCount} people affected ({c.vulnerablePeopleDetails || 'Standard'})</div>
                    </td>
                    <td className="py-3 px-3">
                      <span className="px-2 py-0.5 bg-slate-100 dark:bg-slate-800 font-semibold rounded text-[10px]">
                        {c.status}
                      </span>
                    </td>
                    <td className="py-3 px-3 text-slate-600 dark:text-slate-300">
                      {c.assignedTeamName ? (
                        <div>
                          <strong>{c.assignedTeamName}</strong>
                          <div className="text-[10px] text-slate-400">{c.assignedLeadOfficer} ({c.assignedContactPhone})</div>
                        </div>
                      ) : (
                        <span className="text-slate-400 italic">Unassigned</span>
                      )}
                    </td>
                    <td className="py-3 px-3">
                      <div className="flex items-center gap-1.5">
                        {c.status === 'RECEIVED' || c.status === 'VERIFIED' || c.status === 'ASSIGNED' ? (
                          <button
                            onClick={() => {
                              setSelectedCase(c);
                              setDispatchModalOpen(true);
                            }}
                            className="px-2.5 py-1 bg-amber-600 hover:bg-amber-700 text-white font-bold text-[10px] rounded"
                          >
                            Dispatch Team
                          </button>
                        ) : null}

                        {c.status === 'DISPATCHED' ? (
                          <button
                            onClick={() => handleArrival(c.id)}
                            className="px-2.5 py-1 bg-blue-600 hover:bg-blue-700 text-white font-bold text-[10px] rounded"
                          >
                            Confirm Arrival
                          </button>
                        ) : null}

                        {c.status === 'ARRIVED' || c.status === 'ASSISTANCE_PROVIDED' ? (
                          <button
                            onClick={() => handleResolve(c.id)}
                            className="px-2.5 py-1 bg-green-600 hover:bg-green-700 text-white font-bold text-[10px] rounded"
                          >
                            Resolve Case
                          </button>
                        ) : null}

                        {c.status === 'RESOLVED' ? (
                          <span className="text-green-600 font-bold text-[10px]">✓ Closed</span>
                        ) : null}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* DISPATCH ACCOUNTABILITY MODAL */}
      {dispatchModalOpen && selectedCase && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm" role="dialog">
          <div className="bg-white dark:bg-slate-900 rounded-2xl max-w-lg w-full p-6 shadow-2xl border border-slate-200 dark:border-slate-800 space-y-4">
            <h3 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
              <BootstrapIcon name="send-fill" size={18} className="text-primary" />
              Authorize & Record Rescue Dispatch
            </h3>
            <p className="text-xs text-slate-500">
              Operations Section Chief accountability record for Case: <strong>{selectedCase.caseNumber}</strong> ({selectedCase.locationAddress})
            </p>

            <form onSubmit={handleDispatchSubmit} className="space-y-3 text-xs">
              <div>
                <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">Rescue Team Name *</label>
                <input
                  type="text"
                  required
                  value={dispatchTeamName}
                  onChange={(e) => setDispatchTeamName(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">Lead Officer *</label>
                  <input
                    type="text"
                    required
                    value={dispatchLeadOfficer}
                    onChange={(e) => setDispatchLeadOfficer(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
                  />
                </div>
                <div>
                  <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">Contact Phone *</label>
                  <input
                    type="tel"
                    required
                    value={dispatchPhone}
                    onChange={(e) => setDispatchPhone(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
                  />
                </div>
              </div>

              <div>
                <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">Equipment Deployed *</label>
                <input
                  type="text"
                  required
                  value={dispatchEquipment}
                  onChange={(e) => setDispatchEquipment(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
                />
              </div>

              <div>
                <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">Authorized By *</label>
                <input
                  type="text"
                  required
                  value={dispatchAuthorizer}
                  onChange={(e) => setDispatchAuthorizer(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
                />
              </div>

              <div className="pt-2 flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setDispatchModalOpen(false)}
                  className="px-4 py-2 border border-slate-300 dark:border-slate-700 rounded-lg text-slate-600 dark:text-slate-400"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 bg-primary text-white font-bold rounded-lg hover:bg-primary/90"
                >
                  Record & Dispatch
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* SECTION 3: HUMAN SUPPORT INBOX */}
      {activeSection === 'HUMAN_SUPPORT' && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="bg-white dark:bg-slate-900 rounded-2xl p-5 shadow-sm border border-slate-200 dark:border-slate-800 space-y-3">
            <h3 className="font-bold text-slate-900 dark:text-white text-sm">Escalated Tickets Queue</h3>
            <div className="space-y-2 max-h-[600px] overflow-y-auto">
              {tickets.map((t) => (
                <div
                  key={t.id}
                  onClick={() => {
                    setSelectedTicket(t);
                    setTicketDraftText(t.operatorResponseText || '');
                    setTicketSource(t.verificationSource || 'Field Intelligence');
                  }}
                  className={`p-3 rounded-xl border text-xs cursor-pointer transition-all ${
                    selectedTicket?.id === t.id
                      ? 'border-primary bg-primary/5 dark:bg-primary/10'
                      : 'border-slate-200 dark:border-slate-800 hover:bg-slate-50 dark:hover:bg-slate-800/40'
                  }`}
                >
                  <div className="flex items-center justify-between mb-1">
                    <span className="font-mono font-bold text-primary">{t.ticketNumber}</span>
                    <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                      t.urgency === 'CRITICAL' ? 'bg-red-100 text-red-700' : 'bg-amber-100 text-amber-700'
                    }`}>
                      {t.urgency}
                    </span>
                  </div>
                  <div className="font-medium text-slate-900 dark:text-white line-clamp-2">{t.questionText}</div>
                  <div className="text-[10px] text-slate-400 mt-1">Status: {t.status} | Reason: {t.escalationReason}</div>
                </div>
              ))}
            </div>
          </div>

          <div className="md:col-span-2 bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
            {selectedTicket ? (
              <div className="space-y-4 text-xs">
                <div className="flex items-center justify-between pb-3 border-b border-slate-200 dark:border-slate-800">
                  <div>
                    <span className="font-mono text-sm font-bold text-primary">{selectedTicket.ticketNumber}</span>
                    <h3 className="text-base font-bold text-slate-900 dark:text-white mt-0.5">{selectedTicket.questionText}</h3>
                  </div>
                  <span className="px-3 py-1 bg-slate-100 dark:bg-slate-800 rounded-lg font-bold">
                    {selectedTicket.status}
                  </span>
                </div>

                <div className="p-3 bg-amber-50 dark:bg-amber-950/40 border border-amber-200 dark:border-amber-800 rounded-xl text-amber-800 dark:text-amber-300">
                  <strong>Escalation Reason:</strong> {selectedTicket.escalationReason}
                  {selectedTicket.aiAttemptedAnswer && (
                    <div className="mt-1 text-[11px] text-slate-600 dark:text-slate-400">
                      <strong>AI Safe Interim Provided:</strong> {selectedTicket.aiAttemptedAnswer}
                    </div>
                  )}
                </div>

                {/* Draft / Verification Form */}
                <form onSubmit={handleTicketDraftSubmit} className="space-y-3">
                  <div>
                    <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
                      Verified Field / Operational Response *
                    </label>
                    <textarea
                      rows={4}
                      required
                      placeholder="Enter verified instructions, route closures, shelter directions..."
                      value={ticketDraftText}
                      onChange={(e) => setTicketDraftText(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-xs"
                    />
                  </div>

                  <div>
                    <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
                      Official Verification Source *
                    </label>
                    <input
                      type="text"
                      required
                      placeholder="e.g. Executive Engineer Flood Control / NHAI / Sub-Divisional Magistrate"
                      value={ticketSource}
                      onChange={(e) => setTicketSource(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-xl text-xs"
                    />
                  </div>

                  <div className="pt-2">
                    <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
                      Add Investigation Note
                    </label>
                    <div className="flex gap-2">
                      <input
                        type="text"
                        placeholder="Enter observation note..."
                        value={ticketNoteText}
                        onChange={(e) => setTicketNoteText(e.target.value)}
                        className="flex-1 px-3 py-1.5 bg-slate-50 dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
                      />
                      <button
                        type="button"
                        onClick={async () => {
                          if (!selectedTicket || !ticketNoteText.trim()) return;
                          await ticketService.addNote(selectedTicket.id, 'Support Operator', ticketNoteText.trim());
                          setTicketNoteText('');
                          alert('Investigation note added.');
                        }}
                        className="px-3 py-1.5 bg-slate-600 hover:bg-slate-700 text-white rounded-lg text-xs font-semibold"
                      >
                        Add Note
                      </button>
                    </div>
                  </div>

                  <div className="flex items-center justify-between pt-2">
                    <button
                      type="submit"
                      className="px-4 py-2 bg-slate-700 hover:bg-slate-800 text-white font-semibold rounded-xl text-xs"
                    >
                      Save Draft Response
                    </button>

                    <button
                      type="button"
                      onClick={() => handleTicketVerifyAndSend(selectedTicket.id)}
                      className="px-5 py-2.5 bg-green-600 hover:bg-green-700 text-white font-bold rounded-xl text-xs flex items-center gap-2 shadow-sm"
                    >
                      <BootstrapIcon name="check2-all" size={14} />
                      Verify & Deliver to Citizen
                    </button>
                  </div>
                </form>
              </div>
            ) : (
              <div className="py-24 text-center text-slate-400 text-xs">
                Select an escalated ticket from the queue to investigate and draft a verified operational reply.
              </div>
            )}
          </div>
        </div>
      )}

      {/* SECTION 4: LOGISTICS (SHELTERS & RESOURCES) */}
      {activeSection === 'LOGISTICS' && (
        <div className="space-y-6">
          {/* Real-time Shelter Capacity Adjustor */}
          <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
            <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2 text-sm">
              <BootstrapIcon name="building" size={16} className="text-primary" />
              Shelter Management & Occupancy Adjustment
            </h3>

            <form onSubmit={handleOccupancyUpdate} className="flex flex-wrap items-center gap-3 p-3 bg-slate-50 dark:bg-slate-800/40 rounded-xl text-xs">
              <select
                value={selectedShelterId}
                onChange={(e) => setSelectedShelterId(e.target.value)}
                className="px-3 py-2 bg-white dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
              >
                <option value="">-- Select Shelter --</option>
                {shelters.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name} (Current: {s.currentOccupancy}/{s.designatedCapacity})
                  </option>
                ))}
              </select>

              <input
                type="number"
                placeholder="Delta +/- (e.g. +25 or -10)"
                value={occupancyDelta || ''}
                onChange={(e) => setOccupancyDelta(parseInt(e.target.value) || 0)}
                className="w-36 px-3 py-2 bg-white dark:bg-slate-800 border border-slate-300 dark:border-slate-700 rounded-lg text-xs"
              />

              <button
                type="submit"
                disabled={!selectedShelterId || occupancyDelta === 0}
                className="px-4 py-2 bg-primary text-white font-bold rounded-lg text-xs disabled:opacity-50"
              >
                Apply Occupancy Delta
              </button>
            </form>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              {shelters.map((s) => (
                <div key={s.id} className="p-3 bg-slate-50 dark:bg-slate-800/40 rounded-xl border border-slate-200 dark:border-slate-800 text-xs space-y-1">
                  <div className="font-bold text-slate-900 dark:text-white">{s.name}</div>
                  <div className="text-slate-500">Status: <strong>{s.status}</strong></div>
                  <div>Occupancy: {s.currentOccupancy} / {s.designatedCapacity} ({Math.round((s.currentOccupancy / s.designatedCapacity) * 100)}%)</div>
                </div>
              ))}
            </div>
          </div>

          {/* Emergency Resource Inventory */}
          <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
            <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2 text-sm">
              <BootstrapIcon name="boxes" size={16} className="text-primary" />
              Emergency Resources & Asset Inventory
            </h3>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 dark:border-slate-800 text-slate-500">
                    <th className="py-2 px-3">Resource Name</th>
                    <th className="py-2 px-3">Type</th>
                    <th className="py-2 px-3">Total</th>
                    <th className="py-2 px-3">Available</th>
                    <th className="py-2 px-3">Reserved</th>
                    <th className="py-2 px-3">Dispatched</th>
                    <th className="py-2 px-3">Storage Location</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                  {resources.map((r) => (
                    <tr key={r.id}>
                      <td className="py-2.5 px-3 font-semibold text-slate-900 dark:text-white">{r.resourceName}</td>
                      <td className="py-2.5 px-3">{r.resourceType}</td>
                      <td className="py-2.5 px-3 font-mono">{r.totalQuantity} {r.unitOfMeasure}</td>
                      <td className="py-2.5 px-3 font-mono font-bold text-green-600">{r.availableQuantity}</td>
                      <td className="py-2.5 px-3 font-mono text-amber-500">{r.reservedQuantity}</td>
                      <td className="py-2.5 px-3 font-mono text-blue-500">{r.dispatchedQuantity}</td>
                      <td className="py-2.5 px-3 text-slate-500">{r.storageLocationName}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* SECTION 5: PLANNING & SITUATION UNIT */}
      {activeSection === 'PLANNING' && (
        <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
          <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2 text-sm">
            <BootstrapIcon name="diagram-3" size={16} className="text-primary" />
            Situation Unit Intelligence & Field Observations
          </h3>
          <p className="text-xs text-slate-500">
            Field reports submitted by frontline officers are reviewed here. Verified reports are automatically promoted into the unexpired Incident Knowledge Base powering AI answers and official warnings.
          </p>
          <div className="p-4 bg-slate-50 dark:bg-slate-800/40 rounded-xl text-xs space-y-2">
            <div className="font-semibold text-slate-700 dark:text-slate-300">Active Field Intelligence Feed:</div>
            <div className="text-slate-600 dark:text-slate-400">✓ Embankment breach at Kosi km 42 under continuous water monitoring.</div>
            <div className="text-slate-600 dark:text-slate-400">✓ NH-27 culvert scouring verified; alternate SH-56 diversion active.</div>
            <div className="text-slate-600 dark:text-slate-400">✓ Power grid isolation executed in Nirmali Block Ward 4.</div>
          </div>
        </div>
      )}

      {/* SECTION 6: IRS ROLES & ROSTER */}
      {activeSection === 'IRS_ROLES' && (
        <div className="bg-white dark:bg-slate-900 rounded-2xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-4">
          <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2 text-sm">
            <BootstrapIcon name="people" size={16} className="text-primary" />
            Incident Response System (IRS) Functional Positions & Designated Officers
          </h3>
          <p className="text-xs text-slate-500">
            Statutory IRS appointments and application accounts are tracked with full administrative audit accountability.
          </p>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {roles.map((r) => {
              const asg = assignments.find((a) => a.roleDefinitionId === r.id && a.active);
              const officer = asg ? personnel.find((p) => p.id === asg.personnelId) : null;

              return (
                <div key={r.id} className="p-4 bg-slate-50 dark:bg-slate-800/40 rounded-xl border border-slate-200 dark:border-slate-800 text-xs space-y-1">
                  <div className="flex items-center justify-between">
                    <span className="font-mono text-[10px] text-slate-400">{r.section}</span>
                    <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                      asg ? 'bg-green-100 text-green-700' : 'bg-slate-200 text-slate-600'
                    }`}>
                      {asg ? asg.assignmentType : 'UNASSIGNED'}
                    </span>
                  </div>
                  <div className="font-bold text-slate-900 dark:text-white text-sm">{r.roleTitle}</div>
                  <div className="text-slate-500 italic text-[11px]">{r.standardResponsibilities}</div>
                  {officer && (
                    <div className="pt-2 text-slate-700 dark:text-slate-300">
                      Officer: <strong>{officer.fullName}</strong> ({officer.designation}, {officer.agencyOrDepartment})
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
};
