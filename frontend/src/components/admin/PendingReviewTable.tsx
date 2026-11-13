import React, { useState } from 'react';
import { KnowledgeDocument } from '../../types/admin';
import { BootstrapIcon } from '../common/BootstrapIcon';

interface PendingReviewTableProps {
  documents: KnowledgeDocument[];
  onApprove: (id: string, reason: string) => Promise<void>;
  onReject: (id: string, reason: string) => Promise<void>;
  isAuditor: boolean;
  loading: boolean;
}

export const PendingReviewTable: React.FC<PendingReviewTableProps> = ({
  documents,
  onApprove,
  onReject,
  isAuditor,
  loading,
}) => {
  const [selectedDoc, setSelectedDoc] = useState<KnowledgeDocument | null>(null);
  const [actionType, setActionType] = useState<'APPROVE' | 'REJECT' | null>(null);
  const [reasonText, setReasonText] = useState('');
  const [actionLoading, setActionLoading] = useState(false);

  const openActionModal = (doc: KnowledgeDocument, type: 'APPROVE' | 'REJECT') => {
    setSelectedDoc(doc);
    setActionType(type);
    setReasonText(type === 'APPROVE' ? 'Approved by operations console' : 'Rejected due to safety or validity policy');
  };

  const closeActionModal = () => {
    setSelectedDoc(null);
    setActionType(null);
    setReasonText('');
  };

  const handleConfirmAction = async () => {
    if (!selectedDoc || !actionType) return;
    setActionLoading(true);
    if (actionType === 'APPROVE') {
      await onApprove(selectedDoc.id, reasonText);
    } else {
      await onReject(selectedDoc.id, reasonText);
    }
    setActionLoading(false);
    closeActionModal();
  };

  if (loading) {
    return <div className="table-loading">दस्तावेज लोड हो रहे हैं... (Loading pending queue...)</div>;
  }

  return (
    <section className="admin-table-section" aria-label="ज्ञान समीक्षा कतार">
      <div className="section-header-row">
        <h3>Knowledge Approval Queue (ज्ञान समीक्षा एवं अनुमोदन कतार)</h3>
        {isAuditor && (
          <span className="auditor-readonly-notice">
            <BootstrapIcon name="exclamation-circle-fill" size={14} />
            <span>ऑडिटर मोड: केवल पढ़ने की अनुमति (Read-only)</span>
          </span>
        )}
      </div>

      <div className="table-responsive">
        <table className="admin-data-table">
          <thead>
            <tr>
              <th scope="col">दस्तावेज शीर्षक (Title)</th>
              <th scope="col">श्रेणी (Category)</th>
              <th scope="col">संस्करण (Ver)</th>
              <th scope="col">स्थिति (Status)</th>
              <th scope="col">कार्यवाही (Actions)</th>
            </tr>
          </thead>
          <tbody>
            {documents.length === 0 ? (
              <tr>
                <td colSpan={5} className="empty-row">
                  कोई समीक्षा लंबित दस्तावेज नहीं हैं (No pending knowledge documents awaiting review).
                </td>
              </tr>
            ) : (
              documents.map((doc) => (
                <tr key={doc.id}>
                  <td>
                    <div className="doc-title-cell">
                      <BootstrapIcon name="file-text-fill" size={16} />
                      <strong>{doc.title}</strong>
                    </div>
                  </td>
                  <td>
                    <span className="badge-category">{doc.category || 'GENERAL'}</span>
                  </td>
                  <td>v{doc.currentVersion || 1}</td>
                  <td>
                    <span className="badge-status-pending">PENDING_REVIEW</span>
                  </td>
                  <td>
                    <div className="action-buttons-cell">
                      <button
                        type="button"
                        onClick={() => openActionModal(doc, 'APPROVE')}
                        disabled={isAuditor}
                        className="btn-approve"
                        title={isAuditor ? 'Auditors cannot approve' : 'स्वीकृत करें (Approve)'}
                        aria-label={`Approve ${doc.title}`}
                      >
                        <BootstrapIcon name="check-lg" size={14} />
                        <span>स्वीकृत करें</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => openActionModal(doc, 'REJECT')}
                        disabled={isAuditor}
                        className="btn-reject"
                        title={isAuditor ? 'Auditors cannot reject' : 'अस्वीकृत करें (Reject)'}
                        aria-label={`Reject ${doc.title}`}
                      >
                        <BootstrapIcon name="x-lg" size={14} />
                        <span>अस्वीकृत</span>
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {selectedDoc && actionType && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <h4>
              {actionType === 'APPROVE' ? 'दस्तावेज अनुमोदन (Approve Document)' : 'दस्तावेज अस्वीकरण (Reject Document)'}
            </h4>
            <p style={{ margin: '8px 0 16px', color: 'var(--text-secondary)' }}>
              शीर्षक: <strong>{selectedDoc.title}</strong>
            </p>

            <div className="form-group">
              <label htmlFor="action-reason-input">समीक्षा टिप्पणी / कारण (Review Comments):</label>
              <textarea
                id="action-reason-input"
                rows={3}
                value={reasonText}
                onChange={(e) => setReasonText(e.target.value)}
                className="modal-textarea"
              />
            </div>

            <div className="modal-actions">
              <button
                type="button"
                onClick={handleConfirmAction}
                disabled={actionLoading}
                className={actionType === 'APPROVE' ? 'btn-primary-action' : 'btn-danger-action'}
              >
                {actionLoading ? 'प्रक्रियाधीन...' : actionType === 'APPROVE' ? 'पुष्टि करें (Approve)' : 'अस्वीकृत करें (Reject)'}
              </button>
              <button type="button" onClick={closeActionModal} className="btn-cancel-modal">
                रद्द करें (Cancel)
              </button>
            </div>
          </div>
        </div>
      )}
    </section>
  );
};
