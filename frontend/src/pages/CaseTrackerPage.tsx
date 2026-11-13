import React from 'react';
import { CaseStatusTracker } from '../components/citizen/CaseStatusTracker';
import { BootstrapIcon } from '../components/common/BootstrapIcon';

export const CaseTrackerPage: React.FC = () => {
  return (
    <div className="max-w-4xl mx-auto px-4 py-8 space-y-6">
      <div className="flex items-center gap-3 mb-2">
        <span className="p-2.5 bg-blue-100 dark:bg-blue-950 text-primary dark:text-primary-light rounded-xl">
          <BootstrapIcon name="radar" size={24} />
        </span>
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Citizen Rescue Case Tracking</h1>
          <p className="text-xs text-slate-500">Live operational accountability and rescue status</p>
        </div>
      </div>

      <CaseStatusTracker />
    </div>
  );
};
