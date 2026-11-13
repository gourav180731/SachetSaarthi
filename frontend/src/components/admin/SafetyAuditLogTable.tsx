import React from 'react';
import { SafetyAuditLog } from '../../types/admin';
import { BootstrapIcon } from '../common/BootstrapIcon';

interface SafetyAuditLogTableProps {
  logs: SafetyAuditLog[];
  loading: boolean;
}

export const SafetyAuditLogTable: React.FC<SafetyAuditLogTableProps> = ({ logs, loading }) => {
  if (loading) {
    return <div className="table-loading">ऑडिट लॉग लोड हो रहे हैं... (Loading safety audit log...)</div>;
  }

  return (
    <section className="admin-table-section" aria-label="सुरक्षा ऑडिट लॉग">
      <div className="section-header-row">
        <h3>Recent Safety Violations Intercepted (हाल में रोके गए सुरक्षा उल्लंघन)</h3>
      </div>

      <div className="table-responsive">
        <table className="admin-data-table">
          <thead>
            <tr>
              <th scope="col">समय (Time)</th>
              <th scope="col">आपदा श्रेणी (Category)</th>
              <th scope="col">जोखिम स्तर (Risk Level)</th>
              <th scope="col">उल्लंघन संख्या (Violations)</th>
              <th scope="col">कार्यवाही (Action Taken)</th>
            </tr>
          </thead>
          <tbody>
            {logs.length === 0 ? (
              <tr>
                <td colSpan={5} className="empty-row">
                  कोई सुरक्षा उल्लंघन रिकॉर्ड नहीं है (Zero safety violations recorded).
                </td>
              </tr>
            ) : (
              logs.map((log) => (
                <tr key={log.id}>
                  <td>
                    {new Date(log.evaluatedAt).toLocaleTimeString([], {
                      hour: '2-digit',
                      minute: '2-digit',
                      second: '2-digit',
                    })}
                  </td>
                  <td>
                    <span className="badge-category">{log.category}</span>
                  </td>
                  <td>
                    <span
                      className={`badge-risk ${
                        log.riskLevel === 'CRITICAL_RISK' || log.riskLevel === 'HIGH_RISK'
                          ? 'risk-high'
                          : 'risk-low'
                      }`}
                    >
                      {log.riskLevel}
                    </span>
                  </td>
                  <td>
                    <strong>{log.violationsCount}</strong>
                  </td>
                  <td>
                    <div className="action-taken-cell">
                      {log.approved ? (
                        <BootstrapIcon name="shield-check" size={14} className="text-emerald-500" />
                      ) : (
                        <BootstrapIcon name="shield-exclamation" size={14} className="text-rose-500" />
                      )}
                      <span>{log.actionTaken}</span>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
};
