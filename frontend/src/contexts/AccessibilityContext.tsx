import React, { createContext, useContext, useState, useEffect } from 'react';

export type Language =
  | 'hi'
  | 'en'
  | 'bn'
  | 'te'
  | 'mr'
  | 'ta'
  | 'gu'
  | 'ur'
  | 'kn'
  | 'or'
  | 'ml'
  | 'pa'
  | 'as'
  | 'mai'
  | 'ks'
  | 'kok'
  | 'ne'
  | 'sd'
  | 'doi'
  | 'mni'
  | 'brx'
  | 'sat';

export interface LanguageMeta {
  code: Language;
  name: string;
  nameEn: string;
  region: string;
  script: string;
}

export const INDIAN_LANGUAGES: LanguageMeta[] = [
  { code: 'hi', name: 'हिन्दी', nameEn: 'Hindi', region: 'North & Central India', script: 'Devanagari' },
  { code: 'en', name: 'English', nameEn: 'English', region: 'All India Official / Link', script: 'Latin' },
  { code: 'bn', name: 'বাংলা', nameEn: 'Bengali', region: 'West Bengal, Tripura, Assam', script: 'Bengali' },
  { code: 'te', name: 'తెలుగు', nameEn: 'Telugu', region: 'Andhra Pradesh & Telangana', script: 'Telugu' },
  { code: 'mr', name: 'मराठी', nameEn: 'Marathi', region: 'Maharashtra & Goa', script: 'Devanagari' },
  { code: 'ta', name: 'தமிழ்', nameEn: 'Tamil', region: 'Tamil Nadu & Puducherry', script: 'Tamil' },
  { code: 'gu', name: 'ગુજરાતી', nameEn: 'Gujarati', region: 'Gujarat, DNH & DD', script: 'Gujarati' },
  { code: 'ur', name: 'اردو', nameEn: 'Urdu', region: 'Pan-India, J&K, Telangana, UP', script: 'Perso-Arabic' },
  { code: 'kn', name: 'ಕನ್ನಡ', nameEn: 'Kannada', region: 'Karnataka', script: 'Kannada' },
  { code: 'or', name: 'ଓଡ଼ିଆ', nameEn: 'Odia', region: 'Odisha', script: 'Odia' },
  { code: 'ml', name: 'മലയാളം', nameEn: 'Malayalam', region: 'Kerala & Lakshadweep', script: 'Malayalam' },
  { code: 'pa', name: 'ਪੰਜਾਬੀ', nameEn: 'Punjabi', region: 'Punjab, Haryana, Chandigarh', script: 'Gurmukhi' },
  { code: 'as', name: 'অসমীয়া', nameEn: 'Assamese', region: 'Assam & North East', script: 'Bengali-Assamese' },
  { code: 'mai', name: 'मैथिली', nameEn: 'Maithili', region: 'Bihar & Jharkhand', script: 'Devanagari' },
  { code: 'ks', name: 'کٲشُر', nameEn: 'Kashmiri', region: 'Jammu & Kashmir', script: 'Perso-Arabic' },
  { code: 'kok', name: 'कोंकणी', nameEn: 'Konkani', region: 'Goa & Coastal Konkan', script: 'Devanagari' },
  { code: 'ne', name: 'नेपाली', nameEn: 'Nepali', region: 'Sikkim & West Bengal (Darjeeling)', script: 'Devanagari' },
  { code: 'sd', name: 'سنڌي', nameEn: 'Sindhi', region: 'Gujarat, Rajasthan, Maharashtra', script: 'Perso-Arabic' },
  { code: 'doi', name: 'डोगरी', nameEn: 'Dogri', region: 'Jammu & Kashmir, Himachal Pradesh', script: 'Devanagari' },
  { code: 'mni', name: 'মৈতৈলোন্', nameEn: 'Manipuri', region: 'Manipur & Assam', script: 'Meitei Mayek / Bengali' },
  { code: 'brx', name: 'बर’', nameEn: 'Bodo', region: 'Assam (Bodoland)', script: 'Devanagari' },
  { code: 'sat', name: 'ᱥᱟᱱᱛᱟᱲᱤ', nameEn: 'Santhali', region: 'Jharkhand, Odisha, West Bengal', script: 'Ol Chiki' },
];

interface AccessibilityContextType {
  language: Language;
  setLanguage: (lang: Language) => void;
  isHighContrast: boolean;
  toggleHighContrast: () => void;
  fontScale: number;
  increaseFont: () => void;
  decreaseFont: () => void;
  resetFont: () => void;
  isScreenReaderMode: boolean;
  toggleScreenReaderMode: () => void;
}

const AccessibilityContext = createContext<AccessibilityContextType | undefined>(undefined);

export const AccessibilityProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [language, setLanguageState] = useState<Language>(() => {
    return (localStorage.getItem('ss_lang') as Language) || 'hi';
  });

  const [isHighContrast, setIsHighContrast] = useState<boolean>(() => {
    return localStorage.getItem('ss_high_contrast') === 'true';
  });

  const [fontScale, setFontScale] = useState<number>(() => {
    const saved = localStorage.getItem('ss_font_scale');
    return saved ? parseFloat(saved) : 1.0;
  });

  const [isScreenReaderMode, setIsScreenReaderMode] = useState<boolean>(() => {
    return localStorage.getItem('ss_sr_mode') === 'true';
  });

  const setLanguage = (lang: Language) => {
    setLanguageState(lang);
    localStorage.setItem('ss_lang', lang);
  };

  const toggleHighContrast = () => {
    setIsHighContrast((prev) => {
      const next = !prev;
      localStorage.setItem('ss_high_contrast', String(next));
      return next;
    });
  };

  const increaseFont = () => {
    setFontScale((prev) => {
      const next = Math.min(prev + 0.1, 1.4);
      localStorage.setItem('ss_font_scale', String(next));
      return next;
    });
  };

  const decreaseFont = () => {
    setFontScale((prev) => {
      const next = Math.max(prev - 0.1, 0.9);
      localStorage.setItem('ss_font_scale', String(next));
      return next;
    });
  };

  const resetFont = () => {
    setFontScale(1.0);
    localStorage.setItem('ss_font_scale', '1.0');
  };

  const toggleScreenReaderMode = () => {
    setIsScreenReaderMode((prev) => {
      const next = !prev;
      localStorage.setItem('ss_sr_mode', String(next));
      return next;
    });
  };

  useEffect(() => {
    document.documentElement.style.fontSize = `${fontScale * 100}%`;
    if (isHighContrast) {
      document.body.classList.add('high-contrast');
    } else {
      document.body.classList.remove('high-contrast');
    }
  }, [fontScale, isHighContrast]);

  return (
    <AccessibilityContext.Provider
      value={{
        language,
        setLanguage,
        isHighContrast,
        toggleHighContrast,
        fontScale,
        increaseFont,
        decreaseFont,
        resetFont,
        isScreenReaderMode,
        toggleScreenReaderMode,
      }}
    >
      {children}
    </AccessibilityContext.Provider>
  );
};

export const useAccessibility = (): AccessibilityContextType => {
  const context = useContext(AccessibilityContext);
  if (!context) {
    throw new Error('useAccessibility must be used within an AccessibilityProvider');
  }
  return context;
};
