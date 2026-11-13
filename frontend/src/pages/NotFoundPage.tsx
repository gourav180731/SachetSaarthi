import React from 'react';
import { Link } from 'react-router-dom';
import { BootstrapIcon } from '../components/common/BootstrapIcon';

export const NotFoundPage: React.FC = () => {
  return (
    <main id="main-content" className="not-found-layout" role="main">
      <BootstrapIcon name="exclamation-circle-fill" size={64} className="text-amber-500" />
      <h2>404 — पृष्ठ नहीं मिला (Page Not Found)</h2>
      <p>अनुरोधित पृष्ठ मौजूद नहीं है। आपातकालीन सहायता के लिए मुख्य पृष्ठ पर जाएं।</p>
      <Link to="/" className="btn-return-home">
        <BootstrapIcon name="house-door-fill" size={16} />
        <span>होम पर वापस जाएं (Back to Home)</span>
      </Link>
    </main>
  );
};
