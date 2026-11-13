import React from 'react';
import { BootstrapIcon } from './BootstrapIcon';

export const HelplineFooter: React.FC = () => {
  return (
    <footer className="helpline-footer" role="contentinfo" aria-label="आपातकालीन हेल्पलाइन नंबर">
      <div className="helpline-wrapper">
        <div className="helpline-title">
          <BootstrapIcon name="telephone-fill" size={15} className="text-yellow-400 mr-1" />
          <span>24/7 आपातकालीन संपर्क (Verified Emergency Helplines):</span>
        </div>
        <div className="helpline-list">
          <div className="helpline-item">
            <span>राष्ट्रीय आपातकाल (ERSS):</span>
            <strong><a href="tel:112">112</a></strong>
          </div>
          <div className="helpline-item">
            <span>राज्य आपदा नियंत्रण (SEOC):</span>
            <strong><a href="tel:1070">1070</a></strong>
          </div>
          <div className="helpline-item">
            <span>आपदा प्राधिकरण (NDMA):</span>
            <strong><a href="tel:1078">1078</a></strong>
          </div>
          <div className="helpline-item">
            <span>एम्बुलेंस (Medical):</span>
            <strong><a href="tel:108">108 / 102</a></strong>
          </div>
          <div className="helpline-item">
            <span>अग्निशमन (Fire):</span>
            <strong><a href="tel:101">101</a></strong>
          </div>
        </div>
      </div>
    </footer>
  );
};
