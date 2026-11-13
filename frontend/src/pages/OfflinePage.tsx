import React from 'react';
import { Link } from 'react-router-dom';
import { BootstrapIcon } from '../components/common/BootstrapIcon';

export const OfflinePage: React.FC = () => {
  return (
    <main id="main-content" className="offline-page-layout" role="main">
      <div className="offline-warning-card" role="alert" aria-live="assertive">
        <div className="offline-icon-row">
          <BootstrapIcon name="wifi-off" size={28} className="text-amber-400" />
          <h2>इंटरनेट कनेक्शन अनुपलब्ध है (Internet Offline Mode)</h2>
        </div>
        <p>
          लाइव चेतावनी अपडेट एवं एआई मॉडल वर्तमान में ऑफलाइन हैं। नीचे दिए गए निर्देश{' '}
          <strong>पूर्व-सत्यापित राष्ट्रीय सुरक्षा दिशानिर्देश (Static Baseline Protocols)</strong> हैं और
          इनमें वास्तविक समय की वर्तमान स्थिति शामिल नहीं हो सकती है।
        </p>
        <small className="offline-source-meta">
          स्रोत: राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) मानक संचालन प्रक्रिया (SOP) | समीक्षा: नवंबर 2026
        </small>
      </div>

      <div className="offline-protocols-grid">
        <article className="protocol-card flood-protocol">
          <div className="protocol-header">
            <span className="protocol-icon" aria-hidden="true">
              <BootstrapIcon name="water" size={20} className="text-cyan-400" />
            </span>
            <h3>बाढ़ सुरक्षा (Flood Safety Protocol)</h3>
          </div>
          <ul className="protocol-list">
            <li>बहते बाढ़ के पानी में कभी न उतरें या वाहन न चलाएं (Turn Around, Don't Drown)।</li>
            <li>तुरंत पक्के ऊंचे स्थान या छत पर शरण लें।</li>
            <li>घर का मुख्य बिजली स्विच और रसोई गैस रेगुलेटर तुरंत बंद कर दें।</li>
            <li>केवल उबला हुआ या क्लोरीनयुक्त सुरक्षित पानी पिएं।</li>
          </ul>
        </article>

        <article className="protocol-card lightning-protocol">
          <div className="protocol-header">
            <span className="protocol-icon" aria-hidden="true">
              <BootstrapIcon name="cloud-lightning-rain-fill" size={20} className="text-amber-400" />
            </span>
            <h3>आकाशीय बिजली व आंधी (Lightning & Storm Protocol)</h3>
          </div>
          <ul className="protocol-list">
            <li>खुले मैदानों, पानी के स्रोतों, धातु की बाड़ और ऊंचे पेड़ों के नीचे खड़े न हों।</li>
            <li>मजबूत पक्के मकान के अंदर रहें; खिड़कियों, दरवाजों और बिजली के उपकरणों से दूर रहें।</li>
            <li>यदि खुले में फंस जाएं, तो जमीन पर लेटने के बजाय घुटनों के बल उकड़ू बैठें।</li>
          </ul>
        </article>

        <article className="protocol-card fire-protocol">
          <div className="protocol-header">
            <span className="protocol-icon" aria-hidden="true">
              <BootstrapIcon name="fire" size={20} className="text-rose-400" />
            </span>
            <h3>आग सुरक्षा (Urban Fire Protocol)</h3>
          </div>
          <ul className="protocol-list">
            <li>धुएं से बचने के लिए गीला कपड़ा नाक-मुंह पर रखें और फर्श के करीब झुककर बाहर निकलें।</li>
            <li>लिफ्ट (Elevator) का उपयोग कतई न करें, हमेशा आपातकालीन सीढ़ियों का प्रयोग करें।</li>
            <li>यदि कपड़ों में आग लगे तो भागें नहीं: रुकें, जमीन पर लेटें और लुढ़कें (Stop, Drop, and Roll)।</li>
          </ul>
        </article>

        <article className="protocol-card earthquake-protocol">
          <div className="protocol-header">
            <span className="protocol-icon" aria-hidden="true">
              <BootstrapIcon name="building-exclamation" size={20} className="text-emerald-400" />
            </span>
            <h3>भूकंप सुरक्षा (Earthquake Protocol)</h3>
          </div>
          <ul className="protocol-list">
            <li>झुकें, मजबूत मेज के नीचे छिपें और कसकर पकड़ें (Drop, Cover, and Hold On)।</li>
            <li>कांच की खिड़कियों, भारी अलमारियों और बिजली के तारों से दूर रहें।</li>
            <li>झटके रुकने के बाद ही सावधानीपूर्वक खुले मैदान में जाएं।</li>
          </ul>
        </article>
      </div>

      <div className="offline-back-action">
        <Link to="/" className="btn-return-home">
          <BootstrapIcon name="arrow-left" size={16} />
          <span>मुख्य पृष्ठ पर वापस जाएं (Return to Home)</span>
        </Link>
      </div>
    </main>
  );
};
