import { Language, LanguageMeta, INDIAN_LANGUAGES } from '../contexts/AccessibilityContext';
import { HazardId, PhaseType, HazardCategory } from '../pages/GuidelinesPage';

export { INDIAN_LANGUAGES };
export type { Language, LanguageMeta };

export interface UiTranslations {
  pageTitle: string;
  pageSubtitle: string;
  askAi: string;
  before: string;
  during: string;
  after: string;
  dosHeading: string;
  dontsHeading: string;
  ndmaBadge: string;
  survivalGuide: string;
  docRefPrefix: string;
  bookletPageLabel: string;
  pdfPageLabel: string;
  openPdfBtn: string;
  previewInAppBtn: string;
  searchPlaceholder: string;
  provenanceText: string;
  provenanceLinkText: string;
  changeLanguage: string;
  allHazards: string;
  categories: Record<HazardCategory, string>;
}

export const UI_TRANSLATIONS: Record<Language, UiTranslations> = {
  hi: {
    pageTitle: 'आधिकारिक आपदा सुरक्षा निर्देश (SOP)',
    pageSubtitle: 'राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) द्वारा सत्यापित मानक संचालन प्रक्रियाएं',
    askAi: 'AI से विस्तृत सलाह लें',
    before: '1. आपदा से पूर्व (तैयारी)',
    during: '2. आपदा के समय (जीवन रक्षा)',
    after: '3. आपदा के बाद (सुरक्षा)',
    dosHeading: 'क्या करें (Do\'s)',
    dontsHeading: 'क्या न करें (Don\'ts)',
    ndmaBadge: 'राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) आधिकारिक निर्देशिका',
    survivalGuide: 'आधिकारिक उत्तरजीविता गाइड',
    docRefPrefix: 'दस्तावेज़ संदर्भ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'खंड पृष्ठ संख्या',
    pdfPageLabel: 'PDF पृष्ठ',
    openPdfBtn: 'PDF में खोलें',
    previewInAppBtn: 'ऐप में देखें',
    searchPlaceholder: '18 आपदाएं खोजें (उदा. बाढ़, भूकंप, आग, चक्रवात)...',
    provenanceText: 'निर्देश स्रोत: राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) आधिकारिक नागरिक सुरक्षा निर्देशिका (सितंबर 2019)।',
    provenanceLinkText: 'इस अध्याय का NDMA PDF खोलें',
    changeLanguage: 'भाषा बदलें (Regional Language)',
    allHazards: 'सभी आपदाएं (18)',
    categories: {
      all: 'सभी आपदाएं (18)',
      hydro: 'जल व चक्रवात',
      geo: 'भूगर्भीय आपदाएं',
      weather: 'मौसम व लू',
      fire: 'आग व दावानल',
      tech: 'जैविक व रासायनिक',
    },
  },
  en: {
    pageTitle: 'Official Emergency Safety Guidelines',
    pageSubtitle: 'Standard Operating Procedures verified by National Disaster Management Authority',
    askAi: 'Ask AI for Guidelines',
    before: '1. Before (Prepare)',
    during: '2. During (Survive)',
    after: '3. After (Recover)',
    dosHeading: 'Do\'s (Recommended Actions)',
    dontsHeading: 'Don\'ts (Prohibited Actions)',
    ndmaBadge: 'National Disaster Management Authority (NDMA) Official Handbook',
    survivalGuide: 'Official Survival Guide',
    docRefPrefix: 'Document Reference: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'Section Booklet Page',
    pdfPageLabel: 'PDF Page',
    openPdfBtn: 'Open in PDF',
    previewInAppBtn: 'Preview In-App',
    searchPlaceholder: 'Search 18 disasters (e.g. flood, earthquake, cyclone)...',
    provenanceText: 'Advisory Source: National Disaster Management Authority (NDMA) Official Disaster Survival Guide (September 2019).',
    provenanceLinkText: 'Open NDMA Chapter PDF',
    changeLanguage: 'Change Language (Regional)',
    allHazards: 'All Hazards (18)',
    categories: {
      all: 'All Hazards (18)',
      hydro: 'Water & Wind',
      geo: 'Geological Hazards',
      weather: 'Weather & Heat',
      fire: 'Fire & Forest',
      tech: 'Bio & Chemical',
    },
  },
  bn: {
    pageTitle: 'সরকারি দুর্যোগ সুরক্ষা নির্দেশিকা (SOP)',
    pageSubtitle: 'জাতীয় দুর্যোগ ব্যবস্থাপনা কর্তৃপক্ষ (NDMA) দ্বারা যাচাইকৃত মানক কার্যপ্রণালী',
    askAi: 'AI এর কাছে পরামর্শ নিন',
    before: '১. দুর্যোগের পূর্বে (প্রস্তুতি)',
    during: '২. দুর্যোগ চলাকালীন (জীবন রক্ষা)',
    after: '৩. দুর্যোগের পরে (সুরক্ষা ও পুনরুদ্ধার)',
    dosHeading: 'করণীয় (Do\'s)',
    dontsHeading: 'বর্জনীয় (Don\'ts)',
    ndmaBadge: 'জাতীয় দুর্যোগ ব্যবস্থাপনা কর্তৃপক্ষ (NDMA) সরকারি নির্দেশিকা',
    survivalGuide: 'সরকারি দুর্যোগ সুরক্ষা গাইড',
    docRefPrefix: 'নথি সূত্র: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'পুস্তিকা পৃষ্ঠা',
    pdfPageLabel: 'PDF পৃষ্ঠা',
    openPdfBtn: 'PDF-এ খুলুন',
    previewInAppBtn: 'অ্যাপে প্রিভিউ দেখুন',
    searchPlaceholder: '১৮টি দুর্যোগ খুঁজুন (যেমন বন্যা, ভূমিকম্প, ঘূর্ণিঝড়)...',
    provenanceText: 'নির্দেশিকার উৎস: জাতীয় দুর্যোগ ব্যবস্থাপনা কর্তৃপক্ষ (NDMA) সরকারি সুরক্ষা গাইড (সেপ্টেম্বর ২০১৯)।',
    provenanceLinkText: 'এই অধ্যায়ের NDMA PDF খুলুন',
    changeLanguage: 'ভাষা পরিবর্তন করুন (বাংলা)',
    allHazards: 'সকল দুর্যোগ (১৮)',
    categories: {
      all: 'সকল দুর্যোগ (১৮)',
      hydro: 'জল ও ঘূর্ণিঝড়',
      geo: 'ভূতাত্ত্বিক দুর্যোগ',
      weather: 'আবহাওয়া ও তাপপ্রবাহ',
      fire: 'অগ্নি ও দাবানল',
      tech: 'জৈব ও রাসায়নিক',
    },
  },
  te: {
    pageTitle: 'అధికారిక విపత్తు భద్రతా మార్గదర్శకాలు (SOP)',
    pageSubtitle: 'నేషనల్ డిజాస్టర్ మేనేజ్‌మెంట్ అథారిటీ (NDMA) ధృవీకరించిన ప్రామాణిక నిర్వహణ విధానాలు',
    askAi: 'AI సలహా తీసుకోండి',
    before: '1. విపత్తుకు ముందు (సన్నద్ధత)',
    during: '2. విపత్తు సమయంలో (ప్రాణ రక్షణ)',
    after: '3. విపత్తు తర్వాత (కోలుకోవడం)',
    dosHeading: 'చేయవలసినవి (Do\'s)',
    dontsHeading: 'చేయకూడనివి (Don\'ts)',
    ndmaBadge: 'నేషనల్ డిజాస్టర్ మేనేజ్‌మెంట్ అథారిటీ (NDMA) అధికారిక గైడ్',
    survivalGuide: 'అధికారిక విపత్తు రక్షణ గైడ్',
    docRefPrefix: 'పత్ర మూలం: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'పుస్తక పేజీ సంఖ్య',
    pdfPageLabel: 'PDF పేజీ',
    openPdfBtn: 'PDFలో తెరవండి',
    previewInAppBtn: 'యాప్‌లో చూడండి',
    searchPlaceholder: '18 విపత్తులను శోధించండి (ఉదా. వరదలు, భూకంపం, తుఫాను)...',
    provenanceText: 'మూలం: నేషనల్ డిజాస్టర్ మేనేజ్‌మెంట్ అథారిటీ (NDMA) అధికారిక మార్గదర్శకాలు (సెప్టెంబర్ 2019).',
    provenanceLinkText: 'ఈ అధ్యాయం NDMA PDF తెరవండి',
    changeLanguage: 'భాషను మార్చండి (తెలుగు)',
    allHazards: 'అన్ని విపత్తులు (18)',
    categories: {
      all: 'అన్ని విపత్తులు (18)',
      hydro: 'నీరు మరియు తుఫాను',
      geo: 'భూగర్భ విపత్తులు',
      weather: 'వాతావరణం మరియు ఎండతీవ్రత',
      fire: 'అగ్ని ప్రమాదాలు',
      tech: 'జీవ మరియు రసాయన విపత్తులు',
    },
  },
  mr: {
    pageTitle: 'अधिकृत आपत्कालीन सुरक्षा मार्गदर्शक तत्त्वे (SOP)',
    pageSubtitle: 'राष्ट्रीय आपत्ती व्यवस्थापन प्राधिकरण (NDMA) द्वारे प्रमाणित मानक कार्यप्रणाली',
    askAi: 'AI चा सल्ला घ्या',
    before: '१. आपत्तीपूर्वी (तयारी)',
    during: '२. आपत्तीच्या वेळी (जीव वाचवा)',
    after: '३. आपत्तीनंतर (सुरक्षा व पुनर्वसन)',
    dosHeading: 'काय करावे (Do\'s)',
    dontsHeading: 'काय करू नये (Don\'ts)',
    ndmaBadge: 'राष्ट्रीय आपत्ती व्यवस्थापन प्राधिकरण (NDMA) अधिकृत मार्गदर्शिका',
    survivalGuide: 'अधिकृत आपत्ती सर्व्हायव्हल गाईड',
    docRefPrefix: 'दस्तऐवज संदर्भ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'पुस्तिका पृष्ठ क्रमांक',
    pdfPageLabel: 'PDF पृष्ठ',
    openPdfBtn: 'PDF मध्ये उघडा',
    previewInAppBtn: 'ॲपमध्ये पाहा',
    searchPlaceholder: '१८ आपत्ती शोधा (उदा. पूर, भूकंप, चक्रीवादळ, आग)...',
    provenanceText: 'माहिती स्रोत: राष्ट्रीय आपत्ती व्यवस्थापन प्राधिकरण (NDMA) अधिकृत नियमावली (सप्टेंबर २०१९).',
    provenanceLinkText: 'या प्रकरणाची NDMA PDF उघडा',
    changeLanguage: 'भाषा बदला (मराठी)',
    allHazards: 'सर्व आपत्ती (१८)',
    categories: {
      all: 'सर्व आपत्ती (१८)',
      hydro: 'जल व चक्रीवादळ',
      geo: 'भूगर्भीय आपत्ती',
      weather: 'हवामान व उष्णतेची लाट',
      fire: 'आग व वणवा',
      tech: 'जैविक व रासायनिक',
    },
  },
  ta: {
    pageTitle: 'அதிகாரப்பூர்வ அவசரக்கால பாதுகாப்பு வழிகாட்டுதல்கள் (SOP)',
    pageSubtitle: 'தேசிய பேரிடர் மேலாண்மை ஆணையத்தால் (NDMA) சரிபார்க்கப்பட்ட நடைமுறைகள்',
    askAi: 'AI வழிகாட்டுதல் பெறுக',
    before: '1. பேரிடருக்கு முன் (தயாரிப்பு)',
    during: '2. பேரிடரின் போது (உயிர் காத்தல்)',
    after: '3. பேரிடருக்கு பின் (மீட்பு)',
    dosHeading: 'செய்ய வேண்டியவை (Do\'s)',
    dontsHeading: 'செய்யக்கூடாதவை (Don\'ts)',
    ndmaBadge: 'தேசிய பேரிடர் மேலாண்மை ஆணையம் (NDMA) அதிகாரப்பூர்வ வழிகாட்டி',
    survivalGuide: 'அதிகாரப்பூர்வ பேரிடர் உயிர்வாழ்வு கையேடு',
    docRefPrefix: 'ஆவண குறிப்பு: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'கையேடு பக்க எண்',
    pdfPageLabel: 'PDF பக்கம்',
    openPdfBtn: 'PDF-ல் திறக்கவும்',
    previewInAppBtn: 'செயலியில் காண்க',
    searchPlaceholder: '18 பேரிடர்களைத் தேடுங்கள் (எ.கா. வெள்ளம், புயல், நிலநடுக்கம்)...',
    provenanceText: 'ஆதார தகவல்: தேசிய பேரிடர் மேலாண்மை ஆணையம் (NDMA) அதிகாரப்பூர்வ கையேடு (செப்டம்பர் 2019).',
    provenanceLinkText: 'இந்த அத்தியாயத்தின் NDMA PDF திறக்கவும்',
    changeLanguage: 'மொழியை மாற்றவும் (தமிழ்)',
    allHazards: 'அனைத்து பேரிடர்கள் (18)',
    categories: {
      all: 'அனைத்து பேரிடர்கள் (18)',
      hydro: 'வெள்ளம் & புயல்',
      geo: 'புவியியல் பேரிடர்கள்',
      weather: 'வானிலை & வெப்ப அலை',
      fire: 'தீ & காட்டுத்தீ',
      tech: 'உயிரியல் & வேதியியல்',
    },
  },
  gu: {
    pageTitle: 'સત્તાવાર આપત્તિ સુરક્ષા માર્ગદર્શિકા (SOP)',
    pageSubtitle: 'રાષ્ટ્રીય આપત્તિ વ્યવસ્થાપન સત્તામંડળ (NDMA) દ્વારા પ્રમાણિત સંચાલન પ્રક્રિયાઓ',
    askAi: 'AI ની સલાહ લો',
    before: '૧. આપત્તિ પહેલાં (તૈયારી)',
    during: '૨. આપત્તિ દરમિયાન (જીવન રક્ષા)',
    after: '૩. આપત્તિ પછી (સલામતી અને રાહત)',
    dosHeading: 'શું કરવું (Do\'s)',
    dontsHeading: 'શું ન કરવું (Don\'ts)',
    ndmaBadge: 'રાષ્ટ્રીય આપત્તિ વ્યવસ્થાપન સત્તામંડળ (NDMA) સત્તાવાર ગાઈડ',
    survivalGuide: 'સત્તાવાર આપત્તિ સર્વાઇવલ ગાઇડ',
    docRefPrefix: 'દસ્તાવેજ સંદર્ભ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'પુસ્તિકા પૃષ્ઠ ક્રમાંક',
    pdfPageLabel: 'PDF પૃષ્ઠ',
    openPdfBtn: 'PDF માં ખોલો',
    previewInAppBtn: 'એપમાં જુઓ',
    searchPlaceholder: '૧૮ આપત્તિઓ શોધો (દા.ત. પૂર, ધરતીકંપ, વાવાઝોડું, આગ)...',
    provenanceText: 'સ્ત્રોત: રાષ્ટ્રીય આપત્તિ વ્યવસ્થાપન સત્તામંડળ (NDMA) સત્તાવાર માર્ગદર્શિકા (સપ્ટેમ્બર ૨૦૧૯).',
    provenanceLinkText: 'આ પ્રકરણની NDMA PDF ખોલો',
    changeLanguage: 'ભાષા બદલો (ગુજરાતી)',
    allHazards: 'તમામ આપત્તિઓ (૧૮)',
    categories: {
      all: 'તમામ આપત્તિઓ (૧૮)',
      hydro: 'જળ અને વાવાઝોડું',
      geo: 'ભૂગર્ભીય આપત્તિઓ',
      weather: 'હવામાન અને લૂ',
      fire: 'આગ અને દાવાનળ',
      tech: 'જૈવિક અને રાસાયણિક',
    },
  },
  ur: {
    pageTitle: 'سرکاری ہنگامی حفاظتی رہنما خطوط (SOP)',
    pageSubtitle: 'نیشنل ڈیزاسٹر مینجمنٹ اتھارٹی (NDMA) سے تصدیق شدہ معیاری طریقہ کار',
    askAi: 'AI سے مشورہ حاصل کریں',
    before: '1. آفت سے پہلے (تیاری)',
    during: '2. آفت کے دوران (جان بچانا)',
    after: '3. آفت کے بعد (بحالی اور حفاظت)',
    dosHeading: 'کیا کریں (Do\'s)',
    dontsHeading: 'کیا نہ کریں (Don\'ts)',
    ndmaBadge: 'نیشنل ڈیزاسٹر مینجمنٹ اتھارٹی (NDMA) آفیشل ہینڈ بک',
    survivalGuide: 'آفیشل ڈیزاسٹر سروائیول گائیڈ',
    docRefPrefix: 'دستاویز حوالہ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'کتابچہ صفحہ نمبر',
    pdfPageLabel: 'PDF صفحہ',
    openPdfBtn: 'PDF میں کھولیں',
    previewInAppBtn: 'ایپ میں دیکھیں',
    searchPlaceholder: '18 آفات تلاش کریں (جیسے سیلاب، زلزلہ، طوفان، آگ)...',
    provenanceText: 'ماخذ: نیشنل ڈیزاسٹر مینجمنٹ اتھارٹی (NDMA) آفیشل گائیڈ لائنز (ستمبر 2019)۔',
    provenanceLinkText: 'اس باب کا NDMA PDF کھولیں',
    changeLanguage: 'زبان تبدیل کریں (اردو)',
    allHazards: 'تمام آفات (18)',
    categories: {
      all: 'تمام آفات (18)',
      hydro: 'پانی اور طوفان',
      geo: 'ارضیاتی آفات',
      weather: 'موسم اور ہیٹ ویو',
      fire: 'آگ اور جنگلاتی آگ',
      tech: 'حیاتیاتی اور کیمیائی',
    },
  },
  kn: {
    pageTitle: 'ಅಧಿಕೃತ ತುರ್ತು ಸುರಕ್ಷತಾ ಮಾರ್ಗಸೂಚಿಗಳು (SOP)',
    pageSubtitle: 'ರಾಷ್ಟ್ರೀಯ ವಿಪತ್ತು ನಿರ್ವಹಣಾ ಪ್ರಾಧಿಕಾರ (NDMA) ದೃಢೀಕರಿಸಿದ ಕಾರ್ಯಾಚರಣೆ ವಿಧಾನಗಳು',
    askAi: 'AI ಮಾರ್ಗದರ್ಶನ ಪಡೆಯಿರಿ',
    before: '1. ವಿಪತ್ತಿನ ಮೊದಲು (ಸಿದ್ಧತೆ)',
    during: '2. ವಿಪತ್ತಿನ ಸಮಯದಲ್ಲಿ (ಜೀವ ರಕ್ಷಣೆ)',
    after: '3. ವಿಪತ್ತಿನ ನಂತರ (ಚೇತರಿಕೆ)',
    dosHeading: 'ಮಾಡಬೇಕಾದವು (Do\'s)',
    dontsHeading: 'ಮಾಡಬಾರದವು (Don\'ts)',
    ndmaBadge: 'ರಾಷ್ಟ್ರೀಯ ವಿಪತ್ತು ನಿರ್ವಹಣಾ ಪ್ರಾಧಿಕಾರ (NDMA) ಅಧಿಕೃತ ಕೈಪಿಡಿ',
    survivalGuide: 'ಅಧಿಕೃತ ವಿಪತ್ತು ಬದುಕುಳಿಯುವ ಮಾರ್ಗದರ್ಶಿ',
    docRefPrefix: 'ದಾಖಲೆ ಉಲ್ಲೇಖ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'ಪುಸ್ತಕ ಪುಟ ಸಂಖ್ಯೆ',
    pdfPageLabel: 'PDF ಪುಟ',
    openPdfBtn: 'PDF ನಲ್ಲಿ ತೆರೆಯಿರಿ',
    previewInAppBtn: 'ಆ್ಯಪ್‌ನಲ್ಲಿ ವೀಕ್ಷಿಸಿ',
    searchPlaceholder: '18 ವಿಪತ್ತುಗಳನ್ನು ಹುಡುಕಿ (ಉದಾ. ಪ್ರವಾಹ, ಭೂಕಂಪ, ಚಂಡಮಾರುತ)...',
    provenanceText: 'ಮೂಲ: ರಾಷ್ಟ್ರೀಯ ವಿಪತ್ತು ನಿರ್ವಹಣಾ ಪ್ರಾಧಿಕಾರ (NDMA) ಅಧಿಕೃತ ಮಾರ್ಗಸೂಚಿಗಳು (ಸೆಪ್ಟೆಂಬರ್ 2019).',
    provenanceLinkText: 'ಈ ಅಧ್ಯಾಯದ NDMA PDF ತೆರೆಯಿರಿ',
    changeLanguage: 'ಭಾಷೆ ಬದಲಾಯಿಸಿ (ಕನ್ನಡ)',
    allHazards: 'ಎಲ್ಲಾ ವಿಪತ್ತುಗಳು (18)',
    categories: {
      all: 'ಎಲ್ಲಾ ವಿಪತ್ತುಗಳು (18)',
      hydro: 'ನೀರು ಮತ್ತು ಚಂಡಮಾರುತ',
      geo: 'ಭೂವೈಜ್ಞಾನಿಕ ವಿಪತ್ತುಗಳು',
      weather: 'ಹವಾಮಾನ ಮತ್ತು ಬಿಸಿಗಾಳಿ',
      fire: 'ಬೆಂಕಿ ಮತ್ತು ಕಾಡ್ಗಿಚ್ಚು',
      tech: 'ಜೈವಿಕ ಮತ್ತು ರಾಸಾಯನಿಕ',
    },
  },
  or: {
    pageTitle: 'ସରକାରୀ ଜରୁରୀକାଳୀନ ସୁରକ୍ଷା ନିର୍ଦ୍ଦେଶାବଳୀ (SOP)',
    pageSubtitle: 'ଜାତୀୟ ବିପର୍ଯ୍ୟୟ ପରିଚାଳନା ପ୍ରାଧିକରଣ (NDMA) ଦ୍ୱାରା ପ୍ରମାଣିତ ମାନକ ପ୍ରକ୍ରିୟା',
    askAi: 'AI ଠାରୁ ପରାମର୍ଶ ନିଅନ୍ତୁ',
    before: '୧. ବିପର୍ଯ୍ୟୟ ପୂର୍ବରୁ (ପ୍ରସ୍ତୁତି)',
    during: '୨. ବିପର୍ଯ୍ୟୟ ସମୟରେ (ଜୀବନ ରକ୍ଷା)',
    after: '୩. ବିପର୍ଯ୍ୟୟ ପରେ (ସୁରକ୍ଷା ଓ ପୁନରୁଦ୍ଧାର)',
    dosHeading: 'କରଣୀୟ (Do\'s)',
    dontsHeading: 'ବର୍ଜନୀୟ (Don\'ts)',
    ndmaBadge: 'ଜାତୀୟ ବିପର୍ଯ୍ୟୟ ପରିଚାଳନା ପ୍ରାଧିକରଣ (NDMA) ଅଫିସିଆଲ୍ ନିର୍ଦ୍ଦେଶିକା',
    survivalGuide: 'ଅଫିସିଆଲ୍ ବିପର୍ଯ୍ୟୟ ସୁରକ୍ଷା ଗାଇଡ୍',
    docRefPrefix: 'ଦଲିଲ୍ ସନ୍ଦର୍ଭ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'ପୁସ୍ତିକା ପୃଷ୍ଠା ସଂଖ୍ୟା',
    pdfPageLabel: 'PDF ପୃଷ୍ଠା',
    openPdfBtn: 'PDF ରେ ଖୋଲନ୍ତୁ',
    previewInAppBtn: 'ଆପ୍‌ରେ ଦେଖନ୍ତୁ',
    searchPlaceholder: '୧୮ଟି ବିପର୍ଯ୍ୟୟ ଖୋଜନ୍ତୁ (ଯଥା ବନ୍ୟା, ବାତ୍ୟା, ଭୂମିକମ୍ପ, ଅଗ୍ନିକାଣ୍ଡ)...',
    provenanceText: 'ତଥ୍ୟ ଉତ୍ସ: ଜାତୀୟ ବିପର୍ଯ୍ୟୟ ପରିଚାଳନା ପ୍ରାଧିକରଣ (NDMA) ସରକାରୀ ଗାଇଡ୍ (ସେପ୍ଟେମ୍ବର ୨୦୧୯)।',
    provenanceLinkText: 'ଏହି ଅଧ୍ୟାୟର NDMA PDF ଖୋଲନ୍ତୁ',
    changeLanguage: 'ଭାଷା ବଦଳାନ୍ତୁ (ଓଡ଼ିଆ)',
    allHazards: 'ସମସ୍ତ ବିପର୍ଯ୍ୟୟ (୧୮)',
    categories: {
      all: 'ସମସ୍ତ ବିପର୍ଯ୍ୟୟ (୧୮)',
      hydro: 'ଜଳ ଓ ବାତ୍ୟା',
      geo: 'ଭୂତାତ୍ତ୍ୱିକ ବିପର୍ଯ୍ୟୟ',
      weather: 'ପାଣିପାଗ ଓ ଅଂଶୁଘାତ',
      fire: 'ଅଗ୍ନି ଓ ଜଙ୍ଗଲ ନିଆଁ',
      tech: 'ଜୈବିକ ଓ ରାସାୟନିକ',
    },
  },
  ml: {
    pageTitle: 'ഔദ്യോഗിക അടിയന്തര സുരക്ഷാ മാർഗ്ഗനിർദ്ദേശങ്ങൾ (SOP)',
    pageSubtitle: 'ദേശീയ ദുരന്ത നിവാരണ അതോറിറ്റി (NDMA) അംഗീകരിച്ച പ്രവർത്തന മാനദണ്ഡങ്ങൾ',
    askAi: 'AI ഉപദേശം തേടുക',
    before: '1. ദുരന്തത്തിന് മുൻപ് (തയ്യാറെടുപ്പ്)',
    during: '2. ദുരന്ത സമയത്ത് (ജീവൻ രക്ഷിക്കുക)',
    after: '3. ദുരന്തത്തിന് ശേഷം (സുരക്ഷയും വീണ്ടെടുക്കലും)',
    dosHeading: 'ചെയ്യേണ്ടവ (Do\'s)',
    dontsHeading: 'ചെയ്യരുതാത്തവ (Don\'ts)',
    ndmaBadge: 'ദേശീയ ദുരന്ത നിവാരണ അതോറിറ്റി (NDMA) ഔദ്യോഗിക ഗൈഡ്',
    survivalGuide: 'ഔദ്യോഗിക ദുരന്ത അതിജീവന സഹായി',
    docRefPrefix: 'ഡോക്യുമെന്റ് റഫറൻസ്: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'പുസ്തക പേജ് നമ്പർ',
    pdfPageLabel: 'PDF പേജ്',
    openPdfBtn: 'PDF-ൽ തുറക്കുക',
    previewInAppBtn: 'ആപ്പിൽ കാണുക',
    searchPlaceholder: '18 ദുരന്തങ്ങൾ തിരയുക (ഉദാ. പ്രളയം, ഭൂകമ്പം, ചുഴലിക്കാറ്റ്)...',
    provenanceText: 'ഉറവിടം: ദേശീയ ദുരന്ത നിവാരണ അതോറിറ്റി (NDMA) ഔദ്യോഗിക മാർഗ്ഗനിർദ്ദേശങ്ങൾ (സെപ്റ്റംബർ 2019).',
    provenanceLinkText: 'ഈ അധ്യായത്തിന്റെ NDMA PDF തുറക്കുക',
    changeLanguage: 'ഭാഷ മാറ്റുക (മലയാളം)',
    allHazards: 'എല്ലാ ദുരന്തങ്ങളും (18)',
    categories: {
      all: 'എല്ലാ ദുരന്തങ്ങളും (18)',
      hydro: 'വെള്ളപ്പൊക്കവും ചുഴലിക്കാറ്റും',
      geo: 'ഭൂഗർഭ ദുരന്തങ്ങൾ',
      weather: 'കാലാവസ്ഥയും ഉഷ്ണതരംഗവും',
      fire: 'തീപിടുത്തവും കാട്ടുതീയും',
      tech: 'ജൈവ-രാസ ദുരന്തങ്ങൾ',
    },
  },
  pa: {
    pageTitle: 'ਸਰਕਾਰੀ ਆਫ਼ਤ ਸੁਰੱਖਿਆ ਦਿਸ਼ਾ-ਨਿਰਦੇਸ਼ (SOP)',
    pageSubtitle: 'ਰਾਸ਼ਟਰੀ ਆਫ਼ਤ ਪ੍ਰਬੰਧਨ ਅਥਾਰਟੀ (NDMA) ਦੁਆਰਾ ਪ੍ਰਮਾਣਿਤ ਕਾਰਜ ਪ੍ਰਣਾਲੀਆਂ',
    askAi: 'AI ਤੋਂ ਸਲਾਹ ਲਵੋ',
    before: '1. ਆਫ਼ਤ ਤੋਂ ਪਹਿਲਾਂ (ਤਿਆਰੀ)',
    during: '2. ਆਫ਼ਤ ਦੇ ਦੌਰਾਨ (ਜਾਨ ਬਚਾਓ)',
    after: '3. ਆਫ਼ਤ ਤੋਂ ਬਾਅਦ (ਸੁਰੱਖਿਆ ਤੇ ਬਹਾਲੀ)',
    dosHeading: 'ਕੀ ਕਰਨਾ ਚਾਹੀਦਾ ਹੈ (Do\'s)',
    dontsHeading: 'ਕੀ ਨਹੀਂ ਕਰਨਾ ਚਾਹੀਦਾ (Don\'ts)',
    ndmaBadge: 'ਰਾਸ਼ਟਰੀ ਆਫ਼ਤ ਪ੍ਰਬੰਧਨ ਅਥਾਰਟੀ (NDMA) ਅਧਿਕਾਰਤ ਗਾਈਡ',
    survivalGuide: 'ਸਰਕਾਰੀ ਆਫ਼ਤ ਸਰਵਾਈਵਲ ਗਾਈਡ',
    docRefPrefix: 'ਦਸਤਾਵੇਜ਼ ਹਵਾਲਾ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'ਪੁਸਤਕ ਸਫ਼ਾ ਨੰਬਰ',
    pdfPageLabel: 'PDF ਸਫ਼ਾ',
    openPdfBtn: 'PDF ਵਿੱਚ ਖੋਲ੍ਹੋ',
    previewInAppBtn: 'ਐਪ ਵਿੱਚ ਦੇਖੋ',
    searchPlaceholder: '18 ਆਫ਼ਤਾਂ ਖੋਜੋ (ਜਿਵੇਂ ਹੜ੍ਹ, ਭੂਚਾਲ, ਤੂਫ਼ਾਨ, ਅੱਗ)...',
    provenanceText: 'ਸਰੋਤ: ਰਾਸ਼ਟਰੀ ਆਫ਼ਤ ਪ੍ਰਬੰਧਨ ਅਥਾਰਟੀ (NDMA) ਅਧਿਕਾਰਤ ਦਿਸ਼ਾ-ਨਿਰਦੇਸ਼ (ਸਤੰਬਰ 2019)।',
    provenanceLinkText: 'ਇਸ ਅਧਿਆਇ ਦੀ NDMA PDF ਖੋਲ੍ਹੋ',
    changeLanguage: 'ਭਾਸ਼ਾ ਬਦਲੋ (ਪੰਜਾਬੀ)',
    allHazards: 'ਸਾਰੀਆਂ ਆਫ਼ਤਾਂ (18)',
    categories: {
      all: 'ਸਾਰੀਆਂ ਆਫ਼ਤਾਂ (18)',
      hydro: 'ਪਾਣੀ ਅਤੇ ਤੂਫ਼ਾਨ',
      geo: 'ਭੂਗੋਲਿਕ ਆਫ਼ਤਾਂ',
      weather: 'ਮੌਸਮ ਅਤੇ ਲੂ',
      fire: 'ਅੱਗ ਅਤੇ ਜੰਗਲੀ ਅੱਗ',
      tech: 'ਜੈਵਿਕ ਅਤੇ ਰਸਾਇਣਕ',
    },
  },
  as: {
    pageTitle: 'চৰকাৰী দুৰ্যোগ সুৰক্ষা নিৰ্দেশনাৱলী (SOP)',
    pageSubtitle: 'ৰাষ্ট্ৰীয় দুৰ্যোগ ব্যৱস্থাপনা প্ৰাধিকৰণ (NDMA) দ্বাৰা সত্যায়িত মানক কাৰ্যপ্ৰণালী',
    askAi: 'AI ৰ পৰামৰ্শ লওক',
    before: '১. দুৰ্যোগৰ পূৰ্বে (প্ৰস্তুতি)',
    during: '২. দুৰ্যোগৰ সময়ত (জীৱন ৰক্ষা)',
    after: '৩. দুৰ্যোগৰ পিছত (সুৰক্ষা আৰু পুনৰুদ্ধাৰ)',
    dosHeading: 'কৰণীয় (Do\'s)',
    dontsHeading: 'বৰ্জনীয় (Don\'ts)',
    ndmaBadge: 'ৰাষ্ট্ৰীয় দুৰ্যোগ ব্যৱস্থাপনা প্ৰাধিকৰণ (NDMA) চৰকাৰী নিৰ্দেশিকা',
    survivalGuide: 'চৰকাৰী দুৰ্যোগ সুৰক্ষা গাইড',
    docRefPrefix: 'নথি প্ৰসংগ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'পুস্তিকা পৃষ্ঠা সংখ্যা',
    pdfPageLabel: 'PDF পৃষ্ঠা',
    openPdfBtn: 'PDF ত খোলক',
    previewInAppBtn: 'এপত প্ৰিভিউ চাওক',
    searchPlaceholder: '১৮টা দুৰ্যোগ সন্ধান কৰক (যেনে বানপানী, ভূমিকম্প, ঘূৰ্ণীবতাহ)...',
    provenanceText: 'উৎস: ৰাষ্ট্ৰীয় দুৰ্যোগ ব্যৱস্থাপনা প্ৰাধিকৰণ (NDMA) চৰকাৰী গাইড (ছেপ্টেম্বৰ ২০১৯)।',
    provenanceLinkText: 'এই অধ্যায়ৰ NDMA PDF খোলক',
    changeLanguage: 'ভাষা সলনি কৰক (অসমীয়া)',
    allHazards: 'সকলো দুৰ্যোগ (১৮)',
    categories: {
      all: 'সকলো দুৰ্যোগ (১৮)',
      hydro: 'পানী আৰু ঘূৰ্ণীবতাহ',
      geo: 'ভূতাত্ত্বিক দুৰ্যোগ',
      weather: 'বতৰ আৰু উত্তাপ প্ৰবাহ',
      fire: 'অগ্নি আৰু বনজুই',
      tech: 'জৈৱিক আৰু ৰাসায়নিক',
    },
  },
  mai: {
    pageTitle: 'आधिकारिक आपदा सुरक्षा निर्देश (SOP)',
    pageSubtitle: 'राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) द्वारा सत्यापित मानक संचालन प्रक्रिया',
    askAi: 'AI सं सलाह लीअ',
    before: '1. आपदा सं पूर्व (तैयारी)',
    during: '2. आपदा काल में (जीवन रक्षा)',
    after: '3. आपदा क बाद (सुरक्षा व बहाली)',
    dosHeading: 'की करू (Do\'s)',
    dontsHeading: 'की नहि करू (Don\'ts)',
    ndmaBadge: 'राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) आधिकारिक निर्देशिका',
    survivalGuide: 'आधिकारिक उत्तरजीविता गाइड',
    docRefPrefix: 'दस्तावेज़ संदर्भ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'पुस्तिका पृष्ठ संख्या',
    pdfPageLabel: 'PDF पृष्ठ',
    openPdfBtn: 'PDF में खोलू',
    previewInAppBtn: 'ऐप में देखू',
    searchPlaceholder: '18 टा आपदा खोजू (उदा. बाढ़ि, भूकंप, आंधी, आगि)...',
    provenanceText: 'निर्देश स्रोत: राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) आधिकारिक निर्देशिका (सितंबर 2019)।',
    provenanceLinkText: 'एहि अध्याय क NDMA PDF खोलू',
    changeLanguage: 'भाषा बदलू (मैथिली)',
    allHazards: 'सब आपदा (18)',
    categories: {
      all: 'सब आपदा (18)',
      hydro: 'जल व चक्रवात',
      geo: 'भूगर्भीय आपदा',
      weather: 'मौसम व लू',
      fire: 'आगि व दावानल',
      tech: 'जैविक व रासायनिक',
    },
  },
  ks: {
    pageTitle: 'سرکٲرؠ آفت بَچاو رہنما خطوط (SOP)',
    pageSubtitle: 'نیشنل ڈیزاسٹر مینجمنٹ اتھارٹی (NDMA) تصدیق شُدہ طریقہ کار',
    askAi: 'AI مشورہ حٲصل کٔریو',
    before: '1. آفتس برونٹھ (تیٲری)',
    during: '2. آفتس دوران (جان بچاون)',
    after: '3. آفت پتہٕ (بحٲلی)',
    dosHeading: 'کیا کٔریو (Do\'s)',
    dontsHeading: 'کیا مَہ کٔریو (Don\'ts)',
    ndmaBadge: 'نیشنل ڈیزاسٹر مینجمنٹ اتھارٹی (NDMA) سرکٲرؠ کتابچہ',
    survivalGuide: 'آفیشل ڈیزاسٹر سروائیول گائیڈ',
    docRefPrefix: 'دستاویز حوالہ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'کتابچہ صَفہٕ نمبر',
    pdfPageLabel: 'PDF صَفہٕ',
    openPdfBtn: 'PDF مَنٛز کٔھلیو',
    previewInAppBtn: 'ایپ مَنٛز وُچھیو',
    searchPlaceholder: '18 آفت ژھانڈیو (مِثال سَیلاب، بُنیُل، طوفان)...',
    provenanceText: 'ماخذ: نیشنل ڈیزاسٹر مینجمنٹ اتھارٹی (NDMA) سرکٲرؠ ہینڈ بک (ستمبر 2019)۔',
    provenanceLinkText: 'اَتھ سبقُک NDMA PDF کٔھلیو',
    changeLanguage: 'زبان بَدلیو (کٲشُر)',
    allHazards: 'سٲری آفت (18)',
    categories: {
      all: 'سٲری آفت (18)',
      hydro: 'آب تہٕ طوفان',
      geo: 'زمینُک آفت',
      weather: 'موسم تہٕ گرمی',
      fire: 'نار تہٕ جنگلُک نار',
      tech: 'حیاتیاتی تہٕ کیمیائی',
    },
  },
  kok: {
    pageTitle: 'अधिकृत आपत्कालीन सुरक्षा मार्गदर्शक तत्त्वां (SOP)',
    pageSubtitle: 'राष्ट्रीय आपत्ती व्यवस्थापन प्राधिकरण (NDMA) प्रमाणित नेम',
    askAi: 'AI कडेन सल्ला घेयात',
    before: '१. आपत्ती आदीं (तयारी)',
    during: '२. आपत्ती वेळार (जीव वाटावप)',
    after: '३. आपत्ती उपरांत (सुरक्षा)',
    dosHeading: 'किदें करचें (Do\'s)',
    dontsHeading: 'किदें करचें न्हय (Don\'ts)',
    ndmaBadge: 'राष्ट्रीय आपत्ती व्यवस्थापन प्राधिकरण (NDMA) अधिकृत पुस्तिका',
    survivalGuide: 'अधिकृत आपत्ती राखण गाईड',
    docRefPrefix: 'दस्तऐवज संदर्भ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'पुस्तिका पान नंबर',
    pdfPageLabel: 'PDF पान',
    openPdfBtn: 'PDF उकत्यें करात',
    previewInAppBtn: 'ॲपांत पळयात',
    searchPlaceholder: '१८ आपत्ती सोदात (उदा. व्हड हुंव्हार, भुंयकांप, वादळ)...',
    provenanceText: 'माहिती स्त्रोत: राष्ट्रीय आपत्ती व्यवस्थापन प्राधिकरण (NDMA) अधिकृत मार्गदर्शक (सप्टेंबर २०१९).',
    provenanceLinkText: 'ह्या अध्यायाची NDMA PDF उकती करात',
    changeLanguage: 'भास बदलात (कोंकणी)',
    allHazards: 'सगळ्यो आपत्ती (१८)',
    categories: {
      all: 'सगळ्यो आपत्ती (१८)',
      hydro: 'उदक आनी वादळ',
      geo: 'भूगर्भीय आपत्ती',
      weather: 'हवामान आनी ल्हार',
      fire: 'उजो आनी रानउजो',
      tech: 'जैविक आनी रासायनिक',
    },
  },
  ne: {
    pageTitle: 'आधिकारिक विपद् सुरक्षा निर्देशिका (SOP)',
    pageSubtitle: 'राष्ट्रिय विपद् व्यवस्थापन प्राधिकरण (NDMA) द्वारा प्रमाणित मानक सञ्चालन कार्यविधि',
    askAi: 'AI बाट सल्लाह लिनुहोस्',
    before: '१. विपद् अगाडि (पूर्व तयारी)',
    during: '२. विपद्को समयमा (जीवन रक्षा)',
    after: '३. विपद् पछि (सुरक्षा र पुनर्लाभ)',
    dosHeading: 'के गर्ने (Do\'s)',
    dontsHeading: 'के नगर्ने (Don\'ts)',
    ndmaBadge: 'राष्ट्रिय विपद् व्यवस्थापन प्राधिकरण (NDMA) आधिकारिक पुस्तिका',
    survivalGuide: 'आधिकारिक विपद् बचाउ गाइड',
    docRefPrefix: 'दस्तावेज सन्दर्भ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'पुस्तिका पृष्ठ सङ्ख्या',
    pdfPageLabel: 'PDF पृष्ठ',
    openPdfBtn: 'PDF मा खोल्नुहोस्',
    previewInAppBtn: 'एपमा हेर्नुहोस्',
    searchPlaceholder: '१८ विपद्हरू खोज्नुहोस् (जस्तै बाढी, भूकम्प, पहिरो)...',
    provenanceText: 'निर्देशन स्रोत: राष्ट्रिय विपद् व्यवस्थापन प्राधिकरण (NDMA) आधिकारिक निर्देशिका (सेप्टेम्बर २०१९)।',
    provenanceLinkText: 'यस अध्यायको NDMA PDF खोल्नुहोस्',
    changeLanguage: 'भाषा परिवर्तन गर्नुहोस् (नेपाली)',
    allHazards: 'सबै विपद्हरू (१८)',
    categories: {
      all: 'सबै विपद्हरू (१८)',
      hydro: 'जल तथा चक्रवात',
      geo: 'भूगर्भीय विपद्',
      weather: 'मौसम तथा तातो हावा',
      fire: 'आगो तथा डढेलो',
      tech: 'जैविक तथा रासायनिक',
    },
  },
  sd: {
    pageTitle: 'سرڪاري آفت بچاءُ هدايتون (SOP)',
    pageSubtitle: 'قومي آفت مئنيجمينٽ اٿارٽي (NDMA) تصديق ٿيل طريقيڪار',
    askAi: 'AI کان صلاح وٺو',
    before: '1. آفت کان اڳ (تياري)',
    during: '2. آفت دوران (زندگي بچائڻ)',
    after: '3. آفت کان پوءِ (حفاظت ۽ بحالي)',
    dosHeading: 'ڇا ڪجي (Do\'s)',
    dontsHeading: 'ڇا نه ڪجي (Don\'ts)',
    ndmaBadge: 'نيشنل ڊزاسٽر مئنيجمينٽ اٿارٽي (NDMA) سرڪاري ڪتابچو',
    survivalGuide: 'آفيسل ڊزاسٽر سروائيول گائيڊ',
    docRefPrefix: 'دستاويز حوالو: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'ڪتابچو صفحو نمبر',
    pdfPageLabel: 'PDF صفحو',
    openPdfBtn: 'PDF ۾ کوليو',
    previewInAppBtn: 'ايپ ۾ ڏسو',
    searchPlaceholder: '18 آفتون ڳوليو (مثال ٻوڏ، زلزلو، طوفان)...',
    provenanceText: 'ذريعو: نيشنل ڊزاسٽر مئنيجمينٽ اٿارٽي (NDMA) سرڪاري گائيڊ (سيپٽمبر 2019)۔',
    provenanceLinkText: 'هن باب جو NDMA PDF کوليو',
    changeLanguage: 'ٻولي مٽايو (سنڌي)',
    allHazards: 'سموريون آفتون (18)',
    categories: {
      all: 'سموريون آفتون (18)',
      hydro: 'پاڻي ۽ طوفان',
      geo: 'زميني آفتون',
      weather: 'موسم ۽ گرمي لهر',
      fire: 'باهه ۽ ٻيلن جي باهه',
      tech: 'حياتياتي ۽ ڪيميائي',
    },
  },
  doi: {
    pageTitle: 'सरकारी आपदा सुरक्षा निर्देश (SOP)',
    pageSubtitle: 'राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) द्वारा प्रमाणित नियम',
    askAi: 'AI थमा सलाह लैओ',
    before: '१. आपदा शा पैहले (त्यारी)',
    during: '२. आपदा दे बक्त (जान बचाना)',
    after: '३. आपदा थमा बाद (सुरक्षा)',
    dosHeading: 'केह् करना (Do\'s)',
    dontsHeading: 'केह् नेईं करना (Don\'ts)',
    ndmaBadge: 'राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) सरकारी पोथी',
    survivalGuide: 'सरकारी आपदा बचाव गाइड',
    docRefPrefix: 'दस्तावेज संदर्भ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'किताब सफा नंबर',
    pdfPageLabel: 'PDF सफा',
    openPdfBtn: 'PDF चा खोलो',
    previewInAppBtn: 'ऐप चा दिक्खो',
    searchPlaceholder: '१८ आपदाएं खोलो (हड़, भूंभड़ा, तुफान, अग्ग)...',
    provenanceText: 'स्रोत: राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) सरकारी निर्देश (सितंबर २०१९)।',
    provenanceLinkText: 'इस सबक दा NDMA PDF खोलो',
    changeLanguage: 'बोली बदलो (डोगरी)',
    allHazards: 'सारियां आपदाएं (१८)',
    categories: {
      all: 'सारियां आपदाएं (१८)',
      hydro: 'पाणी ते तुफान',
      geo: 'भूगर्भीय आपदाएं',
      weather: 'मौसम ते लूंह',
      fire: 'अग्ग ते जंगल दी अग्ग',
      tech: 'जैविक ते रासायनिक',
    },
  },
  mni: {
    pageTitle: 'অফিসিয়েল খুদোংথিবা ঙাকথোকপগী লমজিং (SOP)',
    pageSubtitle: 'নেস্নেল দিজাস্তর মেনেজমেন্ত ওথোরিতি (NDMA) না অয়াবা পীবা চৎন-পথাপ',
    askAi: 'AI দগী পাউতাক লৌবীয়ু',
    before: '১. খুদোংথিবা থোকত্রিঙৈদা (শেম-শাবা)',
    during: '২. খুদোংথিবা মনুংদা (পুন্সি কনবা)',
    after: '৩. খুদোংথিবা মতুংদা (ঙাকথোকপা)',
    dosHeading: 'তৌগদবা (Do\'s)',
    dontsHeading: 'তৌরোইদবা (Don\'ts)',
    ndmaBadge: 'নেস্নেল দিজাস্তর মেনেজমেন্ত ওথোরিতি (NDMA) অফিসিয়েল গাইদ',
    survivalGuide: 'অফিসিয়েল দিজাস্তর সর্ভাইভেল গাইদ',
    docRefPrefix: 'চেফোং লমজিং: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'লাইরিক্কী লমাই মশিং',
    pdfPageLabel: 'PDF লমাই',
    openPdfBtn: 'PDF দা হাংদোকউ',
    previewInAppBtn: 'এপ তা য়েংবীয়ু',
    searchPlaceholder: 'খুদোংথিবা ১৮ থীবীয়ু (ঈশিং ঈচাও, য়ুহা হাবা, নোংলৈ)...',
    provenanceText: 'লমজিং পাম্বৈ: নেস্নেল দিজাস্তর মেনেজমেন্ত ওথোরিতি (NDMA) চেফোং (সেপ্তেম্বর ২০১৯)।',
    provenanceLinkText: 'পন্দুপ অসিগী NDMA PDF হাংদোকউ',
    changeLanguage: 'লোন হোংদোকউ (মৈতৈলোন্)',
    allHazards: 'খুদোংথিবা পুম্নমক (১৮)',
    categories: {
      all: 'খুদোংথিবা পুম্নমক (১৮)',
      hydro: 'ঈশিং অমসুং নোংলৈ',
      geo: 'লৈবাক্কী খুদোংথিবা',
      weather: 'নুংশিৎ অমসুং অশাংবা',
      fire: 'মৈ অমসুং উমং মৈ',
      tech: 'বায়ো অমসুং কেমিকেল',
    },
  },
  brx: {
    pageTitle: 'सोरखारि खौरां आफोद रैखाथि बिथोन (SOP)',
    pageSubtitle: 'नेश्नेल दिजास्टार मेनेजमेन्ट अथरिथिनि (NDMA) नि गेजेरजों रोखा खालामनाय',
    askAi: 'AI निफ्राय रायथि हो',
    before: '१. आफोदनि सिगां (थियारि)',
    during: '२. आफोद समाव (जिउ रैखा)',
    after: '३. आफोदनि उनाव (रैखाथि)',
    dosHeading: 'मा मा खालामगोन (Do\'s)',
    dontsHeading: 'मा मा खालामनो नाङा (Don\'ts)',
    ndmaBadge: 'नेश्नेल दिजास्टार मेनेजमेन्ट अथरिथि (NDMA) सोरखारि बिथोन',
    survivalGuide: 'सोरखारि आफोद रैखाथि गाइड',
    docRefPrefix: 'लाइजाम महर: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'बिजाब बिलाइ अनजिमा',
    pdfPageLabel: 'PDF बिलाइ',
    openPdfBtn: 'PDF आव खेव',
    previewInAppBtn: 'एपाव नाय',
    searchPlaceholder: '१८ आफोदफोरखौ नागिर (दैबाना, बांग్రిं, बारहुंखा)...',
    provenanceText: 'फुंखा: नेश्नेल दिजास्टार मेनेजमेन्ट अथरिथि (NDMA) सोरखारि बिथोन (सेप्टेम्बर २०१९)।',
    provenanceLinkText: 'बे खोन्दोनि NDMA PDF खेव',
    changeLanguage: 'राव सोलाय (बर’)',
    allHazards: 'गासै आफोदफोर (१८)',
    categories: {
      all: 'गासै आफोदफोर (१८)',
      hydro: 'दै आरो बारहुंखा',
      geo: 'बुहुमनि आफोद',
      weather: 'अखा-बथोर आरो गुदुं बार',
      fire: 'अर आरो हाग्रामा अर',
      tech: 'जिब आरो रासायनारि',
    },
  },
  sat: {
    pageTitle: 'ᱥᱚᱨᱠᱟᱨᱤ ᱟᱯᱚᱛ ᱨᱩᱠᱷᱤᱭᱟᱹ ᱫᱤᱥᱟᱹ ᱦᱩᱫᱤᱥ (SOP)',
    pageSubtitle: 'ᱱᱮᱥᱱᱟᱞ ᱰᱤᱡᱟᱥᱴᱟᱨ ᱢᱮᱱᱮᱡᱽᱢᱮᱱᱴ ᱚᱛᱷᱚᱨᱤᱴᱤ (NDMA) ᱦᱚᱛᱮᱛᱮ ᱯᱟᱥᱱᱟᱣ',
    askAi: 'AI ᱴᱷᱮᱱ ᱠᱷᱚᱱ ᱥᱟᱞᱟᱦ ᱦᱟᱛᱟᱣ ᱢᱮ',
    before: '᱑. ᱟᱯᱚᱛ ᱞᱟᱦᱟᱨᱮ (ᱥᱟᱯᱲᱟᱣ)',
    during: '᱒. ᱟᱯᱚᱛ ᱚᱠᱛᱚᱨᱮ (ᱡᱤᱣᱤ ᱵᱟᱧᱪᱟᱣ)',
    after: '᱓. ᱟᱯᱚᱛ ᱛᱟᱭᱚᱢ (ᱨᱩᱠᱷᱤᱭᱟᱹ)',
    dosHeading: 'ᱪᱮᱫ ᱪᱤᱠᱟᱹᱭᱟ (Do\'s)',
    dontsHeading: 'ᱪᱮᱫ ᱵᱟᱝ ᱪᱤᱠᱟᱹᱭᱟ (Don\'ts)',
    ndmaBadge: 'ᱱᱮᱥᱱᱟᱞ ᱰᱤᱡᱟᱥᱴᱟᱨ ᱢᱮᱱᱮᱡᱽᱢᱮᱱᱴ ᱚᱛᱷᱚᱨᱤᱴᱤ (NDMA) ᱥᱚᱨᱠᱟᱨᱤ ᱯᱩᱛᱷᱤ',
    survivalGuide: 'ᱥᱚᱨᱠᱟᱨᱤ ᱟᱯᱚᱛ ᱵᱟᱧᱪᱟᱣ ᱜᱟᱭᱰ',
    docRefPrefix: 'ᱫᱚᱞᱤᱞ: "BE SMART BE PREPARED - Disaster Survival Guide"',
    bookletPageLabel: 'ᱯᱩᱛᱷᱤ ᱥᱟᱠᱟᱢ ᱮᱞ',
    pdfPageLabel: 'PDF ᱥᱟᱠᱟᱢ',
    openPdfBtn: 'PDF ᱨᱮ ᱡᱷᱤᱡᱽ ᱢᱮ',
    previewInAppBtn: 'ᱮᱯ ᱨᱮ ᱧᱮᱞ ᱢᱮ',
    searchPlaceholder: '᱑᱘ ᱜᱚᱴᱟᱝ ᱟᱯᱚᱛ ᱥᱮᱸᱫᱽᱨᱟᱭ ᱢᱮ (ᱵᱟᱹᱰ, ᱚᱛᱞᱟᱲᱟᱣ, ᱦᱩᱰᱩᱨ)...',
    provenanceText: 'ᱢᱩᱬ ᱯᱷᱮᱰᱟᱛ: ᱱᱮᱥᱱᱟᱞ ᱰᱤᱡᱟᱥᱴᱟᱨ ᱢᱮᱱᱮᱡᱽᱢᱮᱱᱴ ᱚᱛᱷᱚᱨᱤᱴᱤ (NDMA) ᱥᱚᱨᱠᱟᱨᱤ ᱜᱟᱭᱰ (ᱥᱮᱯᱴᱮᱢᱵᱚᱨ ᱒᱐᱑᱙)᱾',
    provenanceLinkText: 'ᱱᱚᱣᱟ ᱦᱟᱹᱴᱤᱧ ᱨᱮᱱᱟᱜ NDMA PDF ᱡᱷᱤᱡᱽ ᱢᱮ',
    changeLanguage: 'ᱯᱟᱹᱨᱥᱤ ᱵᱚᱫᱚᱞ ᱢᱮ (ᱥᱟᱱᱛᱟᱲᱤ)',
    allHazards: 'ᱡᱚᱛᱚ ᱟᱯᱚᱛ (᱑᱘)',
    categories: {
      all: 'ᱡᱚᱛᱚ ᱟᱯᱚᱛ (᱑᱘)',
      hydro: 'ᱫᱟᱜ ᱟᱨ ᱦᱩᱰᱩᱨ',
      geo: 'ᱚᱛᱱᱚᱜ ᱟᱯᱚᱛ',
      weather: 'ᱦᱚᱭ-ᱦᱤᱥᱤᱫ ᱟᱨ ᱞᱚᱞᱚ',
      fire: 'ᱥᱮᱸᱜᱮᱞ ᱟᱨ ᱵᱤᱨ ᱥᱮᱸᱜᱮᱞ',
      tech: 'ᱡᱤᱣᱤ ᱟᱨ ᱨᱟᱥᱟᱭᱱᱤᱠ',
    },
  },
};

export const HAZARD_NAMES_I18N: Record<HazardId, Partial<Record<Language, string>>> = {
  flood: {
    hi: 'बाढ़ (Flood)',
    en: 'Floods',
    bn: 'বন্যা (Floods)',
    te: 'వరదలు (Floods)',
    mr: 'पूर (Floods)',
    ta: 'வெள்ளப்பெருக்கு (Floods)',
    gu: 'પૂર (Floods)',
    ur: 'سیلاب (Floods)',
    kn: 'ಪ್ರವಾಹ (Floods)',
    or: 'ବନ୍ୟା (Floods)',
    ml: 'വെള്ളപ്പൊക്കം (Floods)',
    pa: 'ਹੜ੍ਹ (Floods)',
    as: 'বানপানী (Floods)',
    mai: 'बाढ़ि (Floods)',
    ks: 'سَیلاب (Floods)',
    kok: 'व्हड हुंव्हार (Floods)',
    ne: 'बाढी (Floods)',
    sd: 'ٻوڏ (Floods)',
    doi: 'हड़ (Floods)',
    mni: 'ঈশিং ঈচাও (Floods)',
    brx: 'दैबाना (Floods)',
    sat: 'ᱵᱟᱹᱰ (Floods)',
  },
  urban_floods: {
    hi: 'शहरी बाढ़ / जलभराव (Urban Floods)',
    en: 'Urban Floods',
    bn: 'শহুরে বন্যা ও জলজট (Urban Floods)',
    te: 'పట్టణ వరదలు (Urban Floods)',
    mr: 'शहरी पूर व पाणी साचणे (Urban Floods)',
    ta: 'நகர்ப்புற வெள்ளம் (Urban Floods)',
    gu: 'શહેરી પૂર અને જળભરાવ (Urban Floods)',
    ur: 'شہری سیلاب اور پانی کا جماؤ (Urban Floods)',
    kn: 'ನಗರ ಪ್ರವಾಹ (Urban Floods)',
    or: 'ସହରାଞ୍ଚଳ ବନ୍ୟା ଓ ଜଳବନ୍ଦୀ (Urban Floods)',
    ml: 'നഗര വെള്ളപ്പൊക്കം (Urban Floods)',
    pa: 'ਸ਼ਹਿਰੀ ਹੜ੍ਹ (Urban Floods)',
    as: 'নগৰীয়া বানপানী (Urban Floods)',
    mai: 'शहरी जलजमाव (Urban Floods)',
    ks: 'شَہَری سَیلاب (Urban Floods)',
    kok: 'शहरांतलें उदक (Urban Floods)',
    ne: 'सहरी बाढी (Urban Floods)',
    sd: 'شهري ٻوڏ (Urban Floods)',
    doi: 'शेहरी हड़ (Urban Floods)',
    mni: 'সহরগী ঈচাও (Urban Floods)',
    brx: 'सहोरनि दैबाना (Urban Floods)',
    sat: 'ᱵᱟᱡᱟᱨ ᱫᱟᱜ ᱡᱟᱣᱨᱟ (Urban Floods)',
  },
  cyclone: {
    hi: 'चक्रवात (Cyclone)',
    en: 'Cyclones',
    bn: 'ঘূর্ণিঝড় (Cyclones)',
    te: 'తుఫాను (Cyclones)',
    mr: 'चक्रीवादळ (Cyclones)',
    ta: 'புயல் (Cyclones)',
    gu: 'વાવાઝોડું (Cyclones)',
    ur: 'سمندری طوفان (Cyclones)',
    kn: 'ಚಂಡಮಾರುತ (Cyclones)',
    or: 'ବାତ୍ୟା (Cyclones)',
    ml: 'ചുഴലിക്കാറ്റ് (Cyclones)',
    pa: 'ਚੱਕਰਵਾਤ ਤੂਫ਼ਾਨ (Cyclones)',
    as: 'ঘূৰ্ণীবতাহ (Cyclones)',
    mai: 'चक्रवात / आंधी (Cyclones)',
    ks: 'طوفان (Cyclones)',
    kok: 'चक्रीवादळ (Cyclones)',
    ne: 'चक्रवात (Cyclones)',
    sd: 'سامونڊي طوفان (Cyclones)',
    doi: 'तुफान (Cyclones)',
    mni: 'নোংলৈ (Cyclones)',
    brx: 'बारहुंखा (Cyclones)',
    sat: 'ᱦᱩᱰᱩᱨ ᱦᱚᱭ (Cyclones)',
  },
  earthquake: {
    hi: 'भूकंप (Earthquake)',
    en: 'Earthquakes',
    bn: 'ভূমিকম্প (Earthquakes)',
    te: 'భూకంపం (Earthquakes)',
    mr: 'भूकंप (Earthquakes)',
    ta: 'நிலநடுக்கம் (Earthquakes)',
    gu: 'ધરતીકંપ (Earthquakes)',
    ur: 'زلزلہ (Earthquakes)',
    kn: 'ಭೂಕಂಪ (Earthquakes)',
    or: 'ଭୂମିକମ୍ପ (Earthquakes)',
    ml: 'ഭൂകമ്പം (Earthquakes)',
    pa: 'ਭੂਚਾਲ (Earthquakes)',
    as: 'ভূমিকম্প (Earthquakes)',
    mai: 'भूकंप (Earthquakes)',
    ks: 'بُنیُل (Earthquakes)',
    kok: 'भुंयकांप (Earthquakes)',
    ne: 'भूकम्प (Earthquakes)',
    sd: 'زلزلو (Earthquakes)',
    doi: 'भूंभड़ा (Earthquakes)',
    mni: 'য়ুহা হাবা (Earthquakes)',
    brx: 'बांग्रिं (Earthquakes)',
    sat: 'ᱚᱛᱞᱟᱲᱟᱣ (Earthquakes)',
  },
  heatwave: {
    hi: 'लू / भीषण गर्मी (Heat Waves)',
    en: 'Heat Waves',
    bn: 'তাপপ্রবাহ / লু (Heat Waves)',
    te: 'వడగాల్పులు (Heat Waves)',
    mr: 'उष्णतेची लाट / उन्हाचा तडाखा (Heat Waves)',
    ta: 'வெப்ப அலை (Heat Waves)',
    gu: 'લૂ / હીટવેવ (Heat Waves)',
    ur: 'لو / شدید گرمی (Heat Waves)',
    kn: 'ಬಿಸಿಗಾಳಿ (Heat Waves)',
    or: 'ଅଂଶୁଘାତ ଓ ଗ୍ରୀଷ୍ମ ପ୍ରବାହ (Heat Waves)',
    ml: 'ഉഷ്ണതരംഗം (Heat Waves)',
    pa: 'ਲੂ / ਕਹਿਰਵਾਨ ਗਰਮੀ (Heat Waves)',
    as: 'উত্তাপ প্ৰবাহ (Heat Waves)',
    mai: 'लू / ग्रीष्म लहर (Heat Waves)',
    ks: 'لُو / شٔدیٖد گرمی (Heat Waves)',
    kok: 'उष्णतेची ल्हार (Heat Waves)',
    ne: 'लू / अत्यधिक गर्मी (Heat Waves)',
    sd: 'لو لهر / گرمي لهر (Heat Waves)',
    doi: 'लूंह / तगड़ी गर्मी (Heat Waves)',
    mni: 'লূ / অশাংবা নুংশিৎ (Heat Waves)',
    brx: 'गुदुं बार (Heat Waves)',
    sat: 'ᱞᱚᱞᱚ ᱦᱚᱭ (Heat Waves)',
  },
  lightning: {
    hi: 'आकाशीय बिजली (Lightning)',
    en: 'Lightning',
    bn: 'বজ্রপাত (Lightning)',
    te: 'పిడుగుపాటు (Lightning)',
    mr: 'वीज कोसळणे (Lightning)',
    ta: 'மின்னல் & இடி (Lightning)',
    gu: 'વીજળી પડવી (Lightning)',
    ur: 'آسمانی بجلی (Lightning)',
    kn: 'ಮಿಂಚು & ಸಿಡಿಲು (Lightning)',
    or: 'ବଜ୍ରପାତ (Lightning)',
    ml: 'ഇടിമിന്നൽ (Lightning)',
    pa: 'ਅਸਮਾਨੀ ਬਿਜਲੀ (Lightning)',
    as: 'বজ্ৰপাত (Lightning)',
    mai: 'बिजली चमकब / ठनका (Lightning)',
    ks: 'آسمٲنی ترٛٹھ (Lightning)',
    kok: 'वीज पडप (Lightning)',
    ne: 'चट्याङ (Lightning)',
    sd: 'آسماني وڄ (Lightning)',
    doi: 'असमानी बिजली (Lightning)',
    mni: 'নোংথাং কুপ্পা (Lightning)',
    brx: 'अखा मोदै / बिरगौश्री (Lightning)',
    sat: 'ᱴᱤᱨᱤᱞ ᱵᱤᱡᱽᱞᱤ (Lightning)',
  },
  thunderstorm: {
    hi: 'आंधी-तूफान व धूल भरी आंधी (Thunderstorms)',
    en: 'Thunderstorms & Squall',
    bn: 'কালবৈশাখী ও ধূলিঝড় (Thunderstorms)',
    te: 'ఉరుములు, మెరుపులతో కూడిన తుఫాను (Thunderstorms)',
    mr: 'वादळी पाऊस व धुळीचे वादळ (Thunderstorms)',
    ta: 'இடிமின்னலுடன் கூடிய புயல் (Thunderstorms)',
    gu: 'ધૂળની ડમરી અને વાવાઝોડું (Thunderstorms)',
    ur: 'گرج چمک اور گرد آلود طوفان (Thunderstorms)',
    kn: 'ಗುಡುಗು ಸಹಿತ ಬಿರುಗಾಳಿ (Thunderstorms)',
    or: 'ଘୂର୍ଣ୍ଣିଝଡ଼ ଓ ଧୂଳିଝଡ଼ (Thunderstorms)',
    ml: 'ഇടിയോടുകൂടിയ കൊടുങ്കാറ്റ് (Thunderstorms)',
    pa: 'ਗਰਜ-ਚਮਕ ਅਤੇ ਧੂੜ ਭਰੀ ਹਨ੍ਹੇਰੀ (Thunderstorms)',
    as: 'ধুমুহা আৰু ধূলিৰ ধুমুহা (Thunderstorms)',
    mai: 'आंधी-तूफान व धूलि आंधी (Thunderstorms)',
    ks: 'طوفان تہٕ گردُک واو (Thunderstorms)',
    kok: 'धुंवरेचें वादळ (Thunderstorms)',
    ne: 'हावाहुरी तथा धुलोको आँधी (Thunderstorms)',
    sd: 'کن ۽ مٽيءَ جو طوفان (Thunderstorms)',
    doi: 'झख्खड़ ते धूड़ तुफान (Thunderstorms)',
    mni: 'নোংলৈ অমসুং লৈবাক নুংশিৎ (Thunderstorms)',
    brx: 'बारहुंखा आरो धुली बार (Thunderstorms)',
    sat: 'ᱦᱩᱰᱩᱨ ᱫᱟᱜ ᱟᱨ ᱦᱚᱭ (Thunderstorms)',
  },
  landslides: {
    hi: 'भूस्खलन (Landslides)',
    en: 'Landslides',
    bn: 'ভূমিধস (Landslides)',
    te: 'కొండచరియలు విరిగిపడటం (Landslides)',
    mr: 'दरड कोसळणे (Landslides)',
    ta: 'நிலச்சரிவு (Landslides)',
    gu: 'ભૂસ્ખલન / ભેખડ ધસી પડવી (Landslides)',
    ur: 'زمین کا کھسکنا / لینڈ سلائیڈنگ (Landslides)',
    kn: 'ಭೂಕುಸಿತ (Landslides)',
    or: 'ଭୂସ୍ଖଳନ (Landslides)',
    ml: 'ഉരുൾപൊട്ടൽ (Landslides)',
    pa: 'ਜ਼ਮੀਨ ਖਿਸਕਣਾ (Landslides)',
    as: 'ভূমিস্খলন (Landslides)',
    mai: 'पहाड़ खसकब (Landslides)',
    ks: 'زٔمیٖن پٔسُن (Landslides)',
    kok: 'दोंगराचो कुडको कोसळप (Landslides)',
    ne: 'पहिरो (Landslides)',
    sd: 'ٽڪري ڪرڻ / لينڊ سلائيڊنگ (Landslides)',
    doi: 'धड़ेआ खिसकना (Landslides)',
    mni: 'চিং মৈকায়বা (Landslides)',
    brx: 'हा खनाय (Landslides)',
    sat: 'ᱵᱩᱨᱩ ᱦᱟᱥᱟ ᱫᱷᱟᱹᱥᱩᱲ (Landslides)',
  },
  fire: {
    hi: 'आग व अग्निकांड (Fire Safety)',
    en: 'Fire Safety',
    bn: 'অগ্নিকাণ্ড ও নিরাপত্তা (Fire Safety)',
    te: 'అగ్ని ప్రమాదాలు (Fire Safety)',
    mr: 'आग व सुरक्षा (Fire Safety)',
    ta: 'தீ விபத்து பாதுகாப்பு (Fire Safety)',
    gu: 'આગ અકસ્માત સુરક્ષા (Fire Safety)',
    ur: 'آتشزدگی اور آگ سے بچاؤ (Fire Safety)',
    kn: 'ಬೆಂಕಿ ಸುರಕ್ಷತೆ (Fire Safety)',
    or: 'ଅଗ୍ନିକାଣ୍ଡ ଓ ସୁରକ୍ଷା (Fire Safety)',
    ml: 'തീപിടുത്തം & അഗ്നിസുരക്ഷ (Fire Safety)',
    pa: 'ਅੱਗ ਸੁਰੱਖਿਆ (Fire Safety)',
    as: 'অগ্নি সুৰক্ষা (Fire Safety)',
    mai: 'आगि लागब (Fire Safety)',
    ks: 'نارٕ نِش بَچاو (Fire Safety)',
    kok: 'उज्या सावन राखण (Fire Safety)',
    ne: 'आगलागी सुरक्षा (Fire Safety)',
    sd: 'باهه کان بچاءُ (Fire Safety)',
    doi: 'अग्ग सुरक्षा (Fire Safety)',
    mni: 'মৈ থোকপা ঙাকথোকপা (Fire Safety)',
    brx: 'अरनिफ्राय रैखाथि (Fire Safety)',
    sat: 'ᱥᱮᱸᱜᱮᱞ ᱨᱩᱠᱷᱤᱭᱟᱹ (Fire Safety)',
  },
  forest_fire: {
    hi: 'दावानल / जंगल की आग (Forest Fire)',
    en: 'Forest Fire',
    bn: 'দাবানল / বনের আগুন (Forest Fire)',
    te: 'దావానలం / అడవి మంటలు (Forest Fire)',
    mr: 'वणवा / जंगलातील आग (Forest Fire)',
    ta: 'காட்டுத்தீ (Forest Fire)',
    gu: 'દાવાનળ / જંગલની આગ (Forest Fire)',
    ur: 'جنگل کی آگ / داوانل (Forest Fire)',
    kn: 'ಕಾಡ್ಗಿಚ್ಚು (Forest Fire)',
    or: 'ଜଙ୍ଗଲ ନିଆଁ / ଦାବାନଳ (Forest Fire)',
    ml: 'കാട്ടുതീ (Forest Fire)',
    pa: 'ਜੰਗਲੀ ਅੱਗ (Forest Fire)',
    as: 'বনজুই / দাবানল (Forest Fire)',
    mai: 'जंगलक आगि (Forest Fire)',
    ks: 'جنگلُک نار (Forest Fire)',
    kok: 'रानउजो (Forest Fire)',
    ne: 'डढेलो (Forest Fire)',
    sd: 'ٻيلن جي باهه (Forest Fire)',
    doi: 'जंगल दी अग्ग (Forest Fire)',
    mni: 'উমং মৈ (Forest Fire)',
    brx: 'हाग्रामा अर (Forest Fire)',
    sat: 'ᱵᱤᱨ ᱥᱮᱸᱜᱮᱞ (Forest Fire)',
  },
  cold_wave: {
    hi: 'शीत लहर (Cold Wave)',
    en: 'Cold Wave',
    bn: 'শৈত্যপ্রবাহ (Cold Wave)',
    te: 'శీతల పవనాలు (Cold Wave)',
    mr: 'थंडीची लाट (Cold Wave)',
    ta: 'குளிர் அலை (Cold Wave)',
    gu: 'શીત લહેર (Cold Wave)',
    ur: 'شدید سردی کی لہر (Cold Wave)',
    kn: 'ಶೀತ ಅಲೆ (Cold Wave)',
    or: 'ଶୀତ ଲହରୀ (Cold Wave)',
    ml: 'ശീതതരംഗം (Cold Wave)',
    pa: 'ਸੀਤ ਲਹਿਰ (Cold Wave)',
    as: 'শীতল বতাহ / শৈত্যপ্ৰবাহ (Cold Wave)',
    mai: 'शीत लहर / पाला (Cold Wave)',
    ks: 'شٔدیٖد شؠٹھ (Cold Wave)',
    kok: 'थंडीची ल्हार (Cold Wave)',
    ne: 'शीतलहर (Cold Wave)',
    sd: 'سردي لهر (Cold Wave)',
    doi: 'पाला ते शीत लहर (Cold Wave)',
    mni: 'ইংলবা নুংশিৎ (Cold Wave)',
    brx: 'गोजां बार (Cold Wave)',
    sat: 'ᱨᱮᱭᱟᱲ ᱦᱚᱭ (Cold Wave)',
  },
  tsunami: {
    hi: 'सुनामी (Tsunamis)',
    en: 'Tsunamis',
    bn: 'সুনামি (Tsunamis)',
    te: 'సునామీ (Tsunamis)',
    mr: 'सुनामी (Tsunamis)',
    ta: 'ஆழிப்பேரலை / சுனாமி (Tsunamis)',
    gu: 'સુનામી (Tsunamis)',
    ur: 'سونامی (Tsunamis)',
    kn: 'ಸುನಾಮಿ (Tsunamis)',
    or: 'ସୁନାମି (Tsunamis)',
    ml: 'സുനാമി (Tsunamis)',
    pa: 'ਸੁਨਾਮੀ (Tsunamis)',
    as: 'চুনামী (Tsunamis)',
    mai: 'सुनामी (Tsunamis)',
    ks: 'سونامی (Tsunamis)',
    kok: 'सुनामी (Tsunamis)',
    ne: 'सुनामी (Tsunamis)',
    sd: 'سُونامي (Tsunamis)',
    doi: 'सुनामी (Tsunamis)',
    mni: 'সুनामी (Tsunamis)',
    brx: 'सुनामी (Tsunamis)',
    sat: 'ᱥᱩᱱᱟᱢᱤ (Tsunamis)',
  },
  avalanches: {
    hi: 'हिमस्खलन (Avalanches)',
    en: 'Avalanches',
    bn: 'হিমবাহ ধস (Avalanches)',
    te: 'హిమపాతం (Avalanches)',
    mr: 'हिमस्खलन (Avalanches)',
    ta: 'பனிச்சரிவு (Avalanches)',
    gu: 'હિમસ્ખલન (Avalanches)',
    ur: 'برفانی طوفان / تودے گرنا (Avalanches)',
    kn: 'ಹಿಮಪಾತ (Avalanches)',
    or: 'ହିମସ୍ଖଳନ (Avalanches)',
    ml: 'ഹിമപാതം (Avalanches)',
    pa: 'ਬਰਫ਼ਾਨੀ ਤੋਦੇ ਡਿੱਗਣਾ (Avalanches)',
    as: 'হিমস্খলন (Avalanches)',
    mai: 'बर्फ खसकब (Avalanches)',
    ks: 'شؠنہٕ پھٹُن (Avalanches)',
    kok: 'बर्फ कोसळप (Avalanches)',
    ne: 'हिमपहिरो (Avalanches)',
    sd: 'برفاني ڌپ (Avalanches)',
    doi: 'बर्फ खिसकना (Avalanches)',
    mni: 'উন চিংশিংবা (Avalanches)',
    brx: 'बरफ खनाय (Avalanches)',
    sat: 'ᱵᱚᱨᱚᱯᱷ ᱫᱷᱟᱹᱥᱩᱲ (Avalanches)',
  },
  biological: {
    hi: 'जैविक आपात स्थिति / महामारी (Biological Emergencies)',
    en: 'Biological Emergencies',
    bn: 'জৈব জরুরি অবস্থা ও মহামারী (Biological Emergencies)',
    te: 'జీవ సంబంధిత అత్యవసరాలు (Biological Emergencies)',
    mr: 'जैविक आपत्कालीन परिस्थिती व साथीचे रोग (Biological Emergencies)',
    ta: 'உயிரியல் அவசரநிலை (Biological Emergencies)',
    gu: 'જૈવિક કટોકટી અને રોગચાળો (Biological Emergencies)',
    ur: 'حیاتیاتی ایمرجنسی اور وبا (Biological Emergencies)',
    kn: 'ಜೈವಿಕ ತುರ್ತುಸ್ಥಿತಿ (Biological Emergencies)',
    or: 'ଜୈବିକ ଜରୁରୀକାଳୀନ ପରିସ୍ଥିତି (Biological Emergencies)',
    ml: 'ജൈവ അടിയന്തരാവസ്ഥ (Biological Emergencies)',
    pa: 'ਜੈਵਿਕ ਐਮਰਜੈਂਸੀ ਅਤੇ ਮਹਾਂਮਾਰੀ (Biological Emergencies)',
    as: 'জৈৱিক জৰুৰীকালীন অৱস্থা (Biological Emergencies)',
    mai: 'जैविक आपात / महामारी (Biological Emergencies)',
    ks: 'حیاتیاتی وٕبا (Biological Emergencies)',
    kok: 'जैविक आपत्ती (Biological Emergencies)',
    ne: 'जैविक सङ्कट तथा महामारी (Biological Emergencies)',
    sd: 'حياتياتي ايمرجنسي (Biological Emergencies)',
    doi: 'जैविक बीमारी (Biological Emergencies)',
    mni: 'বায়োলোজিকেল খুদোংথিবা (Biological Emergencies)',
    brx: 'जिबआरि आफोद (Biological Emergencies)',
    sat: 'ᱡᱤᱣᱤ ᱨᱩᱣᱟᱹ ᱟᱯᱚᱛ (Biological Emergencies)',
  },
  chemical: {
    hi: 'रासायनिक रिसाव व दुर्घटनाएं (Chemical Emergencies)',
    en: 'Chemical Emergencies',
    bn: 'রাসায়নিক দুর্ঘটনা ও গ্যাস লিক (Chemical Emergencies)',
    te: 'రసాయన అత్యవసరాలు / గ్యాస్ లీకేజీ (Chemical Emergencies)',
    mr: 'रासायनिक आपत्ती व गळती (Chemical Emergencies)',
    ta: 'இரசாயன விபத்துகள் (Chemical Emergencies)',
    gu: 'રાસાયણિક કટોકટી અને ગેસ ગળતર (Chemical Emergencies)',
    ur: 'کیمیائی اخراج اور حادثات (Chemical Emergencies)',
    kn: 'ರಾಸಾಯನಿಕ ಅನಿಲ ಸೋರಿಕೆ (Chemical Emergencies)',
    or: 'ରାସାୟନିକ ଦୁର୍ଘଟଣା (Chemical Emergencies)',
    ml: 'രാസ ദുരന്തങ്ങൾ (Chemical Emergencies)',
    pa: 'ਰਸਾਇਣਕ ਗੈਸ ਲੀਕੇਜ ਤੇ ਦੁਰਘਟਨਾਵਾਂ (Chemical Emergencies)',
    as: 'ৰাসায়নিক দুৰ্ঘটনা (Chemical Emergencies)',
    mai: 'रासायनिक दुर्घटना (Chemical Emergencies)',
    ks: 'کیمیائی گیس لیک (Chemical Emergencies)',
    kok: 'रासायनिक आपत्ती (Chemical Emergencies)',
    ne: 'रासायनिक चुहावट तथा दुर्घटना (Chemical Emergencies)',
    sd: 'ڪيميائي گئس ليڪ ۽ حادثا (Chemical Emergencies)',
    doi: 'रासायनिक गैस लीकेज (Chemical Emergencies)',
    mni: 'কেমিকেল এক্সিদেন্ত (Chemical Emergencies)',
    brx: 'रासायनारि खौरां (Chemical Emergencies)',
    sat: 'ᱨᱟᱥᱟᱭᱱᱤᱠ ᱜᱮᱥ ᱞᱤᱠ (Chemical Emergencies)',
  },
  droughts: {
    hi: 'सूखा व जल संकट (Droughts)',
    en: 'Droughts',
    bn: 'খরা ও পানিসংকট (Droughts)',
    te: 'కరువు & నీటి ఎద్దడి (Droughts)',
    mr: 'दुष्काळ व पाणी टंचाई (Droughts)',
    ta: 'வறட்சி & குடிநீர் தட்டுப்பாடு (Droughts)',
    gu: 'દુષ્કાળ અને પાણીની અછત (Droughts)',
    ur: 'خشک سالی اور قحط (Droughts)',
    kn: 'ಬರಗಾಲ ಮತ್ತು ನೀರಿನ ಕೊರತೆ (Droughts)',
    or: 'ମରୁଡ଼ି ଓ ଜଳ ସଙ୍କଟ (Droughts)',
    ml: 'വരൾച്ച (Droughts)',
    pa: 'ਸੋਕਾ ਅਤੇ ਪਾਣੀ ਸੰਕਟ (Droughts)',
    as: 'খৰাং আৰু পানীৰ নাটনি (Droughts)',
    mai: 'सुखाड़ि (Droughts)',
    ks: 'قَحط تہٕ دۆراو (Droughts)',
    kok: 'दुष्काळ (Droughts)',
    ne: 'खडेरी तथा पानी सङ्कट (Droughts)',
    sd: 'ڏڪار ۽ پاڻي جي کوٽ (Droughts)',
    doi: 'सुक्खा ते पाणी दी कमी (Droughts)',
    mni: 'ঈচিং খায়বা (Droughts)',
    brx: 'अखा खनाय / सुखा (Droughts)',
    sat: 'ᱫᱟᱜ ᱟᱠᱟᱞ (Droughts)',
  },
  smog: {
    hi: 'स्मॉग व वायु प्रदूषण (Smog & Air Pollution)',
    en: 'Smog & Air Pollution',
    bn: 'ধোঁয়াশা ও বায়ু দূষণ (Smog & Air Pollution)',
    te: 'పొగమంచు & వాయు కాలుష్యం (Smog & Air Pollution)',
    mr: 'धुरके व वायू प्रदूषण (Smog & Air Pollution)',
    ta: 'புகைமூட்டம் & காற்று மாசுபாடு (Smog & Air Pollution)',
    gu: 'ધુમ્મસ અને વાયુ પ્રદૂષણ (Smog & Air Pollution)',
    ur: 'سموگ اور فضائی آلودگی (Smog & Air Pollution)',
    kn: 'ಹೊಗೆಮಂಜು & ವಾಯು ಮಾಲಿನ್ಯ (Smog & Air Pollution)',
    or: 'କୁହୁଡ଼ି ଓ ବାୟୁ ପ୍ରଦୂଷଣ (Smog & Air Pollution)',
    ml: 'പുകമഞ്ഞ് & വായു മലിനീകരണം (Smog & Air Pollution)',
    pa: 'ਧੂੰਆਂਖੀ ਧੁੰਦ ਅਤੇ ਹਵਾ ਪ੍ਰਦੂਸ਼ਣ (Smog & Air Pollution)',
    as: 'ধোঁৱাশা আৰু বায়ু প্ৰদূষণ (Smog & Air Pollution)',
    mai: 'धुआं व वायु प्रदूषण (Smog & Air Pollution)',
    ks: 'سماگ تہٕ ہواہُک کثافت (Smog & Air Pollution)',
    kok: 'धुंवरें आनी हवेचें प्रदूषण (Smog & Air Pollution)',
    ne: 'धुँवाधुलो तथा वायु प्रदूषण (Smog & Air Pollution)',
    sd: 'سموگ ۽ هوا جي گندگي (Smog & Air Pollution)',
    doi: 'धूंआ ते हवा दा प्रदूषण (Smog & Air Pollution)',
    mni: 'মৈখু অমসুং নুংশিৎ কায়বা (Smog & Air Pollution)',
    brx: 'खुन्दुं आरो बार सोदोबनाय (Smog & Air Pollution)',
    sat: 'ᱫᱷᱩᱶᱟᱹ ᱟᱨ ᱦᱚᱭ ᱵᱟᱹᱲᱤᱡ (Smog & Air Pollution)',
  },
  nuclear: {
    hi: 'परमाणु व विकिरण आपात स्थिति (Nuclear & Radiological)',
    en: 'Nuclear & Radiological',
    bn: 'পারমাণবিক ও তেজস্ক্রিয় জরুরি অবস্থা (Nuclear & Radiological)',
    te: 'అణు మరియు రేడియేషన్ అత్యవసరాలు (Nuclear & Radiological)',
    mr: 'अणु व किरणोत्सर्ग आपत्कालीन स्थिती (Nuclear & Radiological)',
    ta: 'அணு மற்றும் கதிர்வீச்சு அவசரநிலை (Nuclear & Radiological)',
    gu: 'અણુ અને કિરણોત્સર્ગ કટોકटी (Nuclear & Radiological)',
    ur: 'جوہری اور تابکاری ایمرجنسی (Nuclear & Radiological)',
    kn: 'ಪರಮಾಣು ವಿಕಿರಣ ತುರ್ತುಸ್ಥಿತಿ (Nuclear & Radiological)',
    or: 'ପରମାଣୁ ଓ ବିକିରଣ ଜରୁରୀକାଳୀନ ପରିସ୍ଥିତି (Nuclear & Radiological)',
    ml: 'ആണവ റേഡിയേഷൻ അടിയന്തരാവസ്ഥ (Nuclear & Radiological)',
    pa: 'ਪਰਮਾਣੂ ਅਤੇ ਰੇਡੀਏਸ਼ਨ ਐਮਰਜੈਂਸੀ (Nuclear & Radiological)',
    as: 'পাৰমাণৱিক আৰু বিকিৰণ জৰুৰীকালীন অৱস্থা (Nuclear & Radiological)',
    mai: 'परमाणु विकिरण आपात (Nuclear & Radiological)',
    ks: 'ایٹمی تابکاری ایمرجنسی (Nuclear & Radiological)',
    kok: 'अणु आपत्ती (Nuclear & Radiological)',
    ne: 'आणविक तथा विकिरण सङ्कट (Nuclear & Radiological)',
    sd: 'ايٽمي ۽ تابڪاري ايمرجنسي (Nuclear & Radiological)',
    doi: 'परमाणु खतरा (Nuclear & Radiological)',
    mni: 'নুক্লিয়র রেডিয়েশন (Nuclear & Radiological)',
    brx: 'परमानु बिखां (Nuclear & Radiological)',
    sat: 'ᱯᱚᱨᱢᱟᱬᱩ ᱵᱤᱡᱽᱞᱤ (Nuclear & Radiological)',
  },
};

export interface TranslatedInstructions {
  dos: string[];
  donts: string[];
}

export type MultilingualInstructions = Partial<Record<Language, TranslatedInstructions>>;

export const REGIONAL_INSTRUCTIONS_I18N: Partial<Record<HazardId, Record<PhaseType, MultilingualInstructions>>> = {
  "flood": {
    "before": {
      "en": {
        "dos": [
          "Monitor official flood warnings on radio, TV, and disaster management apps continuously.",
          "Prepare emergency kit (flashlight, batteries, battery radio, first aid, 1 week food & water).",
          "Store important documents, identity cards, and valuables in waterproof bags at high elevation.",
          "Identify safe routes to nearest elevated pucca shelters beforehand.",
          "Untie domestic cattle and pets so they can reach higher ground."
        ],
        "donts": [
          "Do not dump garbage or plastic bottles into drainage channels or sewers.",
          "Do not plan to shelter in low-lying or basement locations prone to waterlogging.",
          "Do not believe or circulate unverified social media rumours."
        ]
      },
      "bn": {
        "dos": [
          "রেডিও, টিভি ও সরকারি মোবাইল সতর্কতায় বন্যার পূর্বাভাসের ওপর সার্বক্ষণিক নজর রাখুন।",
          "জরুরি কিট প্রস্তুত রাখুন (টর্চ, অতিরিক্ত ব্যাটারি, রেডিও, প্রাথমিক চিকিৎসা, ৭ দিনের শুকনো খাবার ও বিশুদ্ধ জল)।",
          "গুরুত্বপূর্ণ নথিপত্র ও মূল্যবান জিনিসপত্র ওয়াটারপ্রুফ ব্যাগে উঁচুতে রাখুন।",
          "নিকটবর্তী পাকা আশ্রয়কেন্দ্র বা উঁচু স্থানের নিরাপদ পথ আগে থেকেই জেনে রাখুন।",
          "গবাদি পশুদের দড়ি খুলে দিন যাতে তারা নিজের প্রাণ বাঁচাতে পারে।"
        ],
        "donts": [
          "নিকাশি নালা বা খালে প্লাস্টিক ও বর্জ্য ফেলবেন না।",
          "নিচু জায়গায় বা বেসমেন্টে আশ্রয় নেওয়ার পরিকল্পনা করবেন না।",
          "গুজবে কান দেবেন না এবং যাচাই না করে সামাজিক মাধ্যমে ছড়াবেন না।"
        ]
      },
      "te": {
        "dos": [
          "రేడియో, టీవీ మరియు అధికారిక యాప్‌ల ద్వారా వరద హెచ్చరికలను నిరంతరం గమనించండి.",
          "అత్యవసర కిట్ సిద్ధం చేసుకోండి (టార్చ్, బ్యాటరీలు, రేడియో, ప్రథమ చికిత్స, 1 వారం పొడి ఆహారం, తాగునీరు).",
          "ముఖ్యమైన పత్రాలు మరియు విలువైన వస్తువులను వాటర్‌ప్రూఫ్ బ్యాగులలో భద్రపరుచుకోండి.",
          "సమీపంలోని ఎత్తైన సురక్షిత ఆశ్రయాల మార్గాలను ముందుగానే తెలుసుకోండి.",
          "పశువులను కట్టేయకుండా విడిచిపెట్టండి, అవి తమను తాము కాపాడుకోగలవు."
        ],
        "donts": [
          "మురుగు కాలువలు, డ్రైనేజీలలో ప్లాస్టిక్ మరియు వ్యర్థాలను వేయవద్దు.",
          "పల్లపు ప్రాంతాలలో లేదా బేస్‌మెంట్‌లలో ఉండటానికి ప్రయత్నించవద్దు.",
          "వదంతులను నమ్మవద్దు మరియు భయాందోళనలు సృష్టించవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "रेडिओ, टीव्ही व अधिकृत सूत्रांवरून जारी पुराच्या इशाऱ्यांवर सतत लक्ष ठेवा.",
          "आपत्कालीन किट तयार ठेवा (टॉर्च, बॅटरी, रेडिओ, प्रथमोपचार, १ आठवड्याचे सुके अन्न, पाणी).",
          "महत्त्वाची कागदपत्रे व ओळखपत्रे वॉटरप्रूफ बॅगमध्ये सुरक्षित ठिकाणी ठेवा.",
          "जवळच्या सुरक्षित उंच ठिकाणांचे व पक्क्या निवारा केंद्रांचे रस्ते माहिती करून घ्या.",
          "जनावरांना बांधून ठेवू नका, जेणेकरून ते सुरक्षित जागी जाऊ शकतील."
        ],
        "donts": [
          "गटारे किंवा पाण्याच्या नाल्यांमध्ये प्लास्टिक कचरा टाकू नका.",
          "सखल भागात किंवा तळघरात थांबण्याचा विचार करू नका.",
          "अफवांवर विश्वास ठेवू नका आणि घबराट पसरवू नका."
        ]
      },
      "ta": {
        "dos": [
          "வானொலி, தொலைக்காட்சி மற்றும் அரசு செயலிகளில் வெள்ள எச்சரிக்கைகளை தொடர்ந்து கவனியுங்கள்.",
          "அவசரகால பெட்டியை தயார் நிலையில் வையுங்கள் (டார்ச், பேட்டரி, ரேடியோ, முதலுதவி, 1 வார உணவு, குடிநீர்).",
          "முக்கிய ஆவணங்கள் மற்றும் அடையாள அட்டைகளை நீர் புகா பைகளில் பாதுகாப்பாக வையுங்கள்.",
          "அருகிலுள்ள உயரமான பாதுகாப்பு மையங்களுக்கான வழிகளை முன்கூட்டியே தெரிந்து கொள்ளுங்கள்.",
          "கால்நடைகளை கயிற்றிலிருந்து அவிழ்த்து விடுங்கள், அவை தப்பித்துக் கொள்ள உதவும்."
        ],
        "donts": [
          "வடிகால் வாய்க்கால்களில் பிளாస్ቲክ மற்றும் குப்பைகளை கொட்டாதீர்கள்.",
          "தாழ்வான பகுதிகள் அல்லது அடித்தளங்களில் தங்குவதை தவிர்க்கவும்.",
          "வதந்திகளை நம்பாதீர்கள், தேவையற்ற அச்சத்தை பரப்பாதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "રેડિયો, ટીવી પર સત્તાવાર પૂર ચેતવણીઓ પર સતત નજર રાખો.",
          "ઇમરજન્સી કીટ તૈયાર રાખો (ટોર્ચ, બેટરી, રેડિયો, પ્રાથમિક સારવાર, ૧ અઠવાડિયાનું સૂકું ભોજન, પાણી).",
          "મહત્વના દસ્તાવેજો અને કિંમતી સામાન વોટરપ્રૂફ બેગમાં ઊંચાઈવાળી જગ્યાએ રાખો.",
          "નજીકના પાકા આશ્રયસ્થાનોના સુરક્ષિત માર્ગો જાણી રાખો.",
          "પશુઓને બાંધી ન રાખો જેથી તેઓ પોતાનો જીવ બચાવી શકે."
        ],
        "donts": [
          "ગટરો કે પાણીના નિકાલ માર્ગોમાં પ્લાસ્ટિક કે કચરો ન ફેંકો.",
          "નીચાણવાળા વિસ્તારો કે બેઝમેન્ટમાં આશરો ન લો.",
          "અફવાઓ પર ધ્યાન ન આપો અને ખોટી માહિતી ન ફેલાવો."
        ]
      },
      "ur": {
        "dos": [
          "ریڈیو، ٹی وی اور سرکاری اعلانات کے ذریعے سیلاب کی وارننگ پر نظر رکھیں۔",
          "ہنگامی بقا کی کٹ تیار رکھیں (ٹارچ، بیٹریاں، فرسٹ ایڈ، ایک ہفتے کا راشن اور صاف پانی)۔",
          "شناختی کارڈ اور ضروری دستاویزات واٹر پروف بیگ میں اونچی جگہ پر رکھیں۔",
          "قریبی اونچے پکے ریلیف کیمپوں کے محفوظ راستے پہلے سے معلوم کر لیں۔",
          "مویشیوں کو کھول دیں تاکہ وہ اپنی جان بچا سکیں۔"
        ],
        "donts": [
          "نالیوں اور نالوں میں پلاسٹک اور کوڑا کرکٹ نہ پھینکیں۔",
          "نچلے علاقوں یا تہہ خانوں میں پناہ لینے کا ارادہ نہ کریں۔",
          "افواہوں پر یقین نہ کریں اور نہ ہی خوف پھیلائیں۔"
        ]
      }
    },
    "during": {
      "en": {
        "dos": [
          "Evacuate immediately to higher ground or reinforced designated shelters upon orders.",
          "Turn off electricity main switch and cooking gas regulator completely.",
          "Drink only boiled or chlorine-tablet treated water.",
          "Consume freshly cooked hot food or dry rations; keep food strictly covered.",
          "Mark open manholes, drains, or submerged pits with visible red flags or barricades."
        ],
        "donts": [
          "Never attempt to walk, swim, or drive through flowing floodwaters (2 feet washes away cars).",
          "Stay far away from open sewerage lines, culverts, gutters, and fast drains.",
          "Do not touch or approach damaged electric poles, transformers, or fallen cables.",
          "Never permit children to play or swim in floodwater."
        ]
      },
      "bn": {
        "dos": [
          "কর্তৃপক্ষের নির্দেশ পেলে অবিলম্বে উঁচু স্থান বা পাকা সাইক্লোন/বন্যা আশ্রয়কেন্দ্রে চলে যান।",
          "বিদ্যুতের প্রধান সুইচ (Main switch) এবং রান্নার গ্যাসের রেগুলেটর বন্ধ করে দিন।",
          "কেবলমাত্র ফুটানো বা হ্যালোজেন/ক্লোরিন ট্যাবলেট দিয়ে বিশুদ্ধ করা জল পান করুন।",
          "তাজা রান্না করা বা শুকনো খাবার খান এবং খাবার সবসময় ঢেকে রাখুন।",
          "খোলা ম্যানহোল বা গর্ত চিহ্নিত করতে লাল নিশানা বা বাঁশ দিয়ে ব্যারিকেড দিন।"
        ],
        "donts": [
          "প্রবাহিত বন্যার জলে কখনো হাঁটার বা গাড়ি চালানোর চেষ্টা করবেন না (২ ফুট জল বড় গাড়িও ভাসিয়ে দেয়)।",
          "খোলা ড্রেন, সুয়ারেজ লাইন বা কালভার্টের কাছে যাবেন না।",
          "ছেঁড়া বিদ্যুতের তার বা ক্ষতিগ্রস্ত বৈদ্যুতিক খুঁটি স্পর্শ করবেন না।",
          "বন্যার জলে শিশুদের খেলাধুলা বা সাঁতার কাটতে দেবেন না।"
        ]
      },
      "te": {
        "dos": [
          "అధికారుల ఆదేశాలు రాగానే వెంటనే ఎత్తైన సురక్షిత ప్రాంతాలకు లేదా పునరావాస కేంద్రాలకు తరలివెళ్లండి.",
          "విద్యుత్ మెయిన్ స్విచ్ మరియు గ్యాస్ సిలిండర్ రెగ్యులేటర్‌ను వెంటనే ఆపివేయండి.",
          "మరిగించిన లేదా క్లోరినేట్ చేసిన నీటిని మాత్రమే తాగండి.",
          "తాజాగా వండిన వేడి ఆహారం లేదా పొడి ఆహారాన్ని మాత్రమే తినండి; ఆహారాన్ని ఎల్లప్పుడూ మూసి ఉంచండి.",
          "తెరిచి ఉన్న మ్యాన్‌హోల్స్, గుంతల వద్ద ఎరుపు జెండాలు లేదా అడ్డంకులు ఉంచండి."
        ],
        "donts": [
          "ప్రవహించే వరద నీటిలో నడవడానికి లేదా వాహనాలు నడపడానికి ఎట్టి పరిస్థితుల్లోనూ ప్రయత్నించవద్దు.",
          "మురుగు కాలువలు, డ్రైనేజీలకు దూరంగా ఉండండి.",
          "తెగిపడిన విద్యుత్ తీగలు మరియు స్తంభాల దగ్గరకు వెళ్లవద్దు.",
          "పిల్లలను వరద నీటిలో ఈత కొట్టనివ్వకండి లేదా ఆడుకోనివ్వకండి."
        ]
      },
      "mr": {
        "dos": [
          "आदेश मिळताच त्वरित उंच सुरक्षित जागी किंवा पक्क्या निवारा केंद्रात जा.",
          "घरातील विजेचे मुख्य बटण (Main Switch) आणि स्वयंपाकाचा गॅस तत्काळ बंद करा.",
          "केवळ उकळलेले किंवा क्लोरीनच्या गोळ्यांनी शुद्ध केलेले पाणीच प्या.",
          "ताजे शिजवलेले किंवा सुके अन्न खा आणि अन्न नेहमी झाकून ठेवा.",
          "उघडी गटारे किंवा मॅनहोलवर धोक्याची खूण म्हणून लाल झेंडा किंवा बांबू लावा."
        ],
        "donts": [
          "वाहत्या पाण्यातून पायी किंवा वाहनाने जाण्याचा प्रयत्न करू नका (२ फूट पाणी वाहने वाहून नेते).",
          "गटारे, नाल्यांच्या किंवा जलकुंभांच्या जवळ जाऊ नका.",
          "तुटलेल्या विजेच्या तारांना किंवा खांबांना अजिबात हात लावू नका.",
          "मुलांना पुराच्या पाण्यात पोहण्यास किंवा खेळण्यास मनाई करा."
        ]
      },
      "ta": {
        "dos": [
          "அதிகாரிகள் அறிவுறுத்தியவுடன் உடனடியாக உயரமான பாதுகாப்பான இடங்களுக்குச் செல்லுங்கள்.",
          "மின்சார மெயின் சுவிட்ச் மற்றும் எரிவாயு சிலிண்டர் ரெகுலேட்டரை உடனடியாக அணைக்கவும்.",
          "காய்ச்சிய அல்லது குளோரின் மாத்திரை கொண்டு சுத்திகரிக்கப்பட்ட தண்ணீரை மட்டுமே குடியுங்கள்.",
          "புதிதாக சமைத்த அல்லது உலர் உணவுகளை மட்டுமே உண்ணுங்கள்; உணவை மூடி வையுங்கள்.",
          "திறந்த கழிவுநீர் குழிகள் அல்லது பள்ளங்களை சிவப்பு கொடி கொண்டு அடையாளப்படுத்துங்கள்."
        ],
        "donts": [
          "வெள்ள நீரில் நடக்கவோ அல்லது வாகனங்களை ஓட்டவோ ஒருபோதும் முயற்சிக்காதீர்கள்.",
          "சாக்கடை வடிகால்கள் மற்றும் கால்வாய்களின் அருகில் செல்லாதீர்கள்.",
          "அறுந்து கிடக்கும் மின்கம்பிகள் மற்றும் மின்கம்பங்களை தொடாதீர்கள்.",
          "குழந்தைகளை வெள்ள நீரில் நீந்தவோ அல்லது விளையாடவோ அனுமதிக்காதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "સૂચના મળતાં જ તરત જ ઊંચા સુરક્ષિત સ્થળોએ અથવા રાહત શિબિરોમાં ખસી જાઓ.",
          "વીજળીનું મુખ્ય સ્વીચ (Main switch) અને રાંધણ ગેસ રેગ્યુલેટર તાત્કાલિક બંધ કરો.",
          "માત્ર ઉકાળેલું અથવા ક્લોરીન ટેબ્લેટથી શુદ્ધ કરેલું પાણી જ પીવો.",
          "તાજું રાંધેલું ભોજન અથવા સૂકો ખોરાક જ ખાઓ અને ખોરાક હંમેશા ઢાંકીને રાખો.",
          "ખુલ્લા ગટર કે ખાડાઓ પર લાલ ઝંડી લગાવી નિશાન બનાવો."
        ],
        "donts": [
          "વહેતા પૂરના પાણીમાં ચાલવા કે વાહન ચલાવવાનો પ્રયાસ ક્યારેય ન કરો.",
          "ગટરો, નાળાઓ કે નિકાલ પાઈપોની નજીક ન જાઓ.",
          "તૂટેલા વીજળીના વાયરો કે થાંભલાઓને અડશો નહીં.",
          "બાળકોને પૂરના પાણીમાં રમવા કે તરવા ન દો."
        ]
      },
      "ur": {
        "dos": [
          "حکام کے احکامات ملتے ہی فوری طور پر اونچے محفوظ مقامات پر منتقل ہو جائیں۔",
          "بجلی کا مین سوئچ اور گیس سلنڈر کا ریگولیٹر فوری طور پر بند کر دیں۔",
          "صرف ابلا ہوا یا کلورین سے صاف شدہ پانی پیئیں۔",
          "تازہ پکا ہوا یا خشک کھانا کھائیں اور کھانے کو ہمیشہ ڈھانپ کر رکھیں۔",
          "کھلے مین ہول یا گڑھوں پر خطرے کے نشان کے طور پر سرخ جھنڈی لگائیں۔"
        ],
        "donts": [
          "بہتے ہوئے پانی میں چلنے یا گاڑی چلانے کی ہرگز کوشش نہ کریں۔",
          "سیوریج لائنوں اور گندے نالوں کے قریب نہ جائیں۔",
          "ٹوٹے ہوئے بجلی کے تاروں یا کھمبوں کو ہاتھ نہ لگائیں۔",
          "بچوں کو سیلاب کے پانی میں تیرنے یا کھیلنے کی اجازت نہ دیں۔"
        ]
      }
    },
    "after": {
      "en": {
        "dos": [
          "Get electrical wiring and gas connections inspected by a licensed technician before entering home.",
          "Clean and disinfect all flooded surfaces, floors, utensils, and furniture thoroughly.",
          "Be alert for venomous snakes, scorpions, and pests seeking dry shelter; probe with a stick.",
          "Sleep under mosquito nets to prevent malaria and dengue outbreaks."
        ],
        "donts": [
          "Do not re-enter damaged buildings until certified structurally sound by municipal authorities.",
          "Do not consume any food that came into contact with floodwaters.",
          "Do not drink tap water until local health department certifies water mains safe."
        ]
      },
      "bn": {
        "dos": [
          "ঘরে প্রবেশের আগে বিদ্যুৎ ও গ্যাস সংযোগ ভালো করে পরীক্ষা করে নিন।",
          "বন্যার জল লাগা সমস্ত মেঝে, বাসনপত্র ও ঘর ব্লিচিং বা জীবাণুনাশক দিয়ে পরিষ্কার করুন।",
          "সাপ ও অন্যান্য বিষাক্ত পোকা-মাকড় সম্পর্কে সতর্ক থাকুন, লাঠি দিয়ে পরীক্ষা করে এগোন।",
          "ম্যালেরিয়া ও ডেঙ্গু সংক্রমণ রোধে সর্বদা মশারি ব্যবহার করুন।"
        ],
        "donts": [
          "প্রশাসন নিরাপদ ঘোষণা না করা পর্যন্ত ক্ষতিগ্রস্ত ভবনে প্রবেশ করবেন না।",
          "বন্যার জলের সংস্পর্শে আসা কোনো খাদ্যদ্রব্য খাবেন না।",
          "স্বাস্থ্য দপ্তরের অনুমোদন ছাড়া নলের কাঁচা জল পান করবেন না।"
        ]
      },
      "te": {
        "dos": [
          "ఇంట్లోకి ప్రవేశించే ముందు విద్యుత్ వైరింగ్ మరియు గ్యాస్ లీకేజీని తనిఖీ చేయించండి.",
          "వరద నీరు చేరిన ప్రదేశాలు, పాత్రలు మరియు ఫ్లోరింగ్‌ను క్రిమిసంహారకాలతో శుభ్రం చేయండి.",
          "పాములు మరియు తేళ్ల పట్ల జాగ్రత్తగా ఉండండి; కర్రతో పరీక్షించి ముందుకు వెళ్లండి.",
          "మలేరియా, డెంగ్యూ వ్యాధులు రాకుండా ఎల్లప్పుడూ దోమతెరలను వాడండి."
        ],
        "donts": [
          "అధికారులు సురక్షితమని ప్రకటించే వరకు దెబ్బతిన్న భవనాల్లోకి వెళ్లవద్దు.",
          "వరద నీటిలో తడిసిన ఏ ఆహారాన్ని కూడా తినవద్దు.",
          "ఆరోగ్య శాఖ అనుమతించే వరకు కుళాయి నీటిని నేరుగా తాగవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "घरात परतण्यापूर्वी वीज व गॅस कनेक्शनची संपूर्ण तपासणी करून घ्या.",
          "पूरग्रस्त भाग, भांडी आणि फरशी जंतुनाशक टाकून स्वच्छ धुवून घ्या.",
          "साप व इतर विषारी प्राण्यांपासून सावध राहा, काठीने खात्री करून पुढे जा.",
          "मलेरिया व डेंग्यूपासून संरक्षणासाठी मच्छरदाणीचा वापर करा."
        ],
        "donts": [
          "अधिकाऱ्यांनी सुरक्षित घोषित केल्याशिवाय पडझड झालेल्या घरात जाऊ नका.",
          "पुराच्या पाण्याच्या संपर्कात आलेले कोणतेही अन्न खाऊ नका.",
          "आरोग्य विभागाच्या परवानगीशिवाय नळाचे कच्चे पाणी पिऊ नका."
        ]
      },
      "ta": {
        "dos": [
          "வீட்டிற்குள் நுழைவதற்கு முன் மின்சாரம் மற்றும் எரிவாயு இணைப்புகளை முழுமையாக சோதிக்கவும்.",
          "வெள்ள நீர் புகுந்த பகுதிகள், பாத்திரங்கள் மற்றும் தளங்களை கிருமிநாசினி கொண்டு சுத்தம் செய்யவும்.",
          "பாம்புகள் மற்றும் விஷப்பூச்சிகள் குறித்து எச்சரிக்கையாக இருங்கள்; குச்சியால் தட்டிப் பார்த்து செல்லுங்கள்.",
          "மலேரியா மற்றும் டெங்கு காய்ச்சலைத் தடுக்க கொசுவலையைப் பயன்படுத்துங்கள்."
        ],
        "donts": [
          "அரசு அதிகாரிகள் அனுமதிக்கும் வரை சேதமடைந்த கட்டிடங்களுக்குள் நுழையாதீர்கள்.",
          "வெள்ள நீரில் நனைந்த எந்தவொரு உணவுப் பொருளையும் உண்ணாதீர்கள்.",
          "சுகாதாரத்துறை அனுமதிக்கும் வரை குழாய் தண்ணீரை நேரடியாகக் குடிக்காதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "ઘરમાં પાછા ફરતા પહેલાં વીજળી અને ગેસનું સંપૂર્ણ ચેકિંગ કરાવો.",
          "પૂરના પાણીના સંપર્કમાં આવેલા વાસણો અને ફર્શને જંતુનાશકથી સાફ કરો.",
          "સાપ અને અન્ય ઝેરી જીવોથી સાવચેત રહો, લાકડીથી તપાસીને આગળ વધો.",
          "મેલેરિયા અને ડેન્ગ્યુથી બચવા હંમેશા મચ્છરદાનીનો ઉપયોગ કરો."
        ],
        "donts": [
          "જ્યાં સુધી સત્તાવાળાઓ મંજૂરી ન આપે ત્યાં સુધી ક્ષતિગ્રસ્ત મકાનમાં પ્રવેશ ન કરો.",
          "પૂરના પાણીના સંપર્કમાં આવેલો ખોરાક ક્યારેય ન ખાવો.",
          "આરોગ્ય વિભાગની સૂચના વગર નળનું પાણી સીધું ન પીવો."
        ]
      },
      "ur": {
        "dos": [
          "گھر واپس جانے سے پہلے بجلی اور گیس کی فٹنگز کسی ماہر سے چیک کرائیں۔",
          "سیلاب زدہ فرش، برتنوں اور فرنیچر کو جراثیم کش ادویات سے اچھی طرح دھوئیں۔",
          "سانپوں اور دیگر زہریلے کیڑوں سے ہوشیار رہیں، لکڑی سے ٹٹول کر آگے بڑھیں۔",
          "ملیریا اور ڈینگی سے بچاؤ کے لیے مچھر دانی کا لازمی استعمال کریں۔"
        ],
        "donts": [
          "جب تک حکام محفوظ قرار نہ دیں، تباہ شدہ عمارتوں میں داخل نہ ہوں۔",
          "سیلاب کے پانی سے چھوا ہوا کوئی بھی کھانا مت کھائیں۔",
          "محکمہ صحت کی اجازت کے بغیر نل کا کچا پانی نہ پیئیں۔"
        ]
      }
    }
  },
  "cyclone": {
    "before": {
      "en": {
        "dos": [
          "Keep mobile phones and power banks fully charged; use SMS during network congestion.",
          "Secure roof sheets, doors, and loose exterior items that could become airborne missiles.",
          "Stock non-perishable food, drinking water, and essential medicines for at least 1 week.",
          "Trim overgrown tree branches near structures with permission from local authority.",
          "Fishermen must tie up boats in safe harbours and avoid venturing into the open sea."
        ],
        "donts": [
          "Fishermen must not go into the sea under any circumstances during cyclone alerts.",
          "Do not spread or believe rumours; listen strictly to All India Radio or official bulletins.",
          "Do not keep domestic cattle or pets tied up inside sheds."
        ]
      },
      "bn": {
        "dos": [
          "মোবাইল ও পাওয়ার ব্যাঙ্ক চার্জ রাখুন; জরুরি যোগাযোগের জন্য SMS ব্যবহার করুন।",
          "ঘরের চাল, দরজা ও টিনের শেড ভালো করে বেঁধে সুরক্ষিত করুন।",
          "কমপক্ষে এক সপ্তাহের জন্য শুকনো খাবার, চিঁড়ে, গুড় ও বিশুদ্ধ জল মজুত রাখুন।",
          "ঘরের পাশের শুকনো গাছের ডালপালা সাবধানে কেটে ফেলুন।",
          "মৎস্যজীবীদের নৌকা সুরক্ষিত স্থানে বেঁধে রাখা উচিত।"
        ],
        "donts": [
          "মৎস্যজীবীরা কোনো অবস্থাতেই সমুদ্রে বা নদীতে যাবেন না।",
          "গুজবে বিশ্বাস করবেন না এবং সামাজিক মাধ্যমে আতঙ্ক ছড়াবেন না।",
          "গবাদি পশুদের খুঁটিতে বেঁধে রাখবেন না।"
        ]
      },
      "te": {
        "dos": [
          "మొబైల్ ఫోన్లు మరియు పవర్ బ్యాంక్‌లను పూర్తిగా ఛార్జ్ చేసి ఉంచండి; ఎస్ఎమ్మెస్ (SMS) వాడండి.",
          "ఇంటి పైకప్పులు, రేకులు మరియు ఎగిరిపోయే వస్తువులను సురక్షితంగా కట్టి ఉంచండి.",
          "కనీసం 1 వారానికి సరిపడా పొడి ఆహారం, తాగునీరు సిద్ధం చేసుకోండి.",
          "ఇంటి చుట్టూ ఉన్న బలహీనమైన చెట్ల కొమ్మలను తొలగించండి.",
          "మత్స్యకారులు తమ పడవలను సురక్షిత ప్రదేశాలలో కట్టి ఉంచాలి."
        ],
        "donts": [
          "మత్స్యకారులు ఎట్టి పరిస్థితుల్లోనూ సముద్రంలోకి వేటకు వెళ్లకూడదు.",
          "వదంతులను నమ్మవద్దు, అధికారిక బులిటెన్లను మాత్రమే వినండి.",
          "పశువులను తాళ్లతో కట్టి ఉంచవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "मोबाईल फोन व पॉवर बँक पूर्ण चार्ज ठेवा; संवादासाठी एसएमएसचा (SMS) वापर करा.",
          "घराचे छप्पर व खिडक्या तपासून घ्या; उडून जाणारे साहित्य सुरक्षित बांधून ठेवा.",
          "किमान एक आठवड्यासाठी सुका खाऊ आणि पिण्याचे पाणी साठवून ठेवा.",
          "घराभोवतालच्या धोकादायक झाडांच्या फांद्या छाटून घ्या.",
          "मच्छिमारांनी त्यांच्या बोटी सुरक्षित ठिकाणी बांधून ठेवाव्यात."
        ],
        "donts": [
          "मच्छिमारांनी कोणत्याही परिस्थितीत समुद्रात जाऊ नये.",
          "अफवांवर विश्वास ठेवू नका आणि अधिकृत बातम्यांचे अनुसरण करा.",
          "जनावरांना गोठ्यात बांधून ठेवू नका."
        ]
      },
      "ta": {
        "dos": [
          "மொபைல் போன் மற்றும் பவர் பேங்குகளை முழுமையாக சார்ஜ் செய்து வையுங்கள்; குறுஞ்செய்தி (SMS) பயன்படுத்துங்கள்.",
          "வீட்டின் கூரைகள், கதவுகள் மற்றும் பறக்கக்கூடிய பொருட்களை பாதுகாப்பாக கட்டுங்கள்.",
          "குறைந்தது 1 வாரத்திற்கு தேவையான உலர் உணவு மற்றும் குடிநீரை சேமியுங்கள்.",
          "வீட்டின் அருகிலுள்ள காய்ந்த மரக்கிளைகளை வெட்டுங்கள்.",
          "மீனவர்கள் தங்கள் படகுகளை பாதுகாப்பான இடங்களில் கட்டி வைக்க வேண்டும்."
        ],
        "donts": [
          "மீனவர்கள் எந்த காரணத்தை முன்னிட்டும் கடலுக்குள் செல்லக்கூடாது.",
          "வதந்திகளை நம்பாதீர்கள்; அதிகாரப்பூர்வ அறிவிப்புகளை மட்டுமே கேளுங்கள்.",
          "கால்நடைகளை கயிற்றால் கட்டி வைக்காதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "મોબાઇલ ફોન અને પાવર બેંક ફુલ ચાર્જ રાખો; સંદેશાવ્યવહાર માટે SMS વાપરો.",
          "ઘરની છત અને બારી-બારણાં મજબૂત કરો; ઉડી શકે તેવી વસ્તુઓ બાંધી દો.",
          "ઓછામાં ઓછું ૧ અઠવાડિયાનું સૂકું રાશન અને પીવાનું પાણી સંગ્રહો.",
          "ઘરની આસપાસના જોખમી ઝાડની ડાળીઓ કાપી લો.",
          "માછીમારો પોતાની હોડીઓ સલામત જગ્યાએ બાંધી રાખે."
        ],
        "donts": [
          "માછીમારોએ કોઈ પણ સંજોગોમાં દરિયામાં ન જવું.",
          "અફવાઓ પર વિશ્વાસ ન કરો, માત્ર સરકારી બુલેટિન સાંભળો.",
          "ઢોરઢાંખરને બાંધી ન રાખો."
        ]
      },
      "ur": {
        "dos": [
          "موبائل فون اور پاور بینک مکمل چارج رکھیں؛ رابطے کے لیے SMS کا استعمال کریں۔",
          "مکان کی چھت اور اڑنے والی چیزوں کو مضبوطی سے باندھ دیں۔",
          "کم از کم ایک ہفتے کا راشن اور پینے کا صاف پانی محفوظ رکھیں۔",
          "مکان کے قریب سوکھی شاخوں کو تراش دیں۔",
          "ماہی گیر اپنی کشتیاں محفوظ مقام پر باندھ دیں۔"
        ],
        "donts": [
          "ماہی گیر کسی بھی صورت میں سمندر میں نہ جائیں۔",
          "افواہوں پر کان نہ دھریں اور سرکاری ریڈیو سنیں۔",
          "مویشیوں کو رسیوں سے باندھ کر نہ رکھیں۔"
        ]
      }
    },
    "during": {
      "en": {
        "dos": [
          "Stay in the strongest room of the house, away from glass windows and doors.",
          "Take cover under a sturdy table or bed, protecting yourself with mattresses or blankets.",
          "Turn off electrical mains switch and disconnect gas supplies."
        ],
        "donts": [
          "Do not go outside during the calm 'eye of the storm'; violent hurricane winds resume rapidly from opposite direction.",
          "Never stand under tall trees, electric poles, or dilapidated structures.",
          "Do not stay under tin roofs or next to exterior glass windows."
        ]
      },
      "bn": {
        "dos": [
          "ঘরের সবচেয়ে মজবুত অংশে কাচের জানালা থেকে দূরে আশ্রয় নিন।",
          "শক্ত টেবিল বা খাটের নিচে থাকুন এবং গদি বা কম্বল দিয়ে নিজেকে ঢেকে রাখুন।",
          "বিদ্যুতের মেইন সুইচ এবং গ্যাসের রেগুলেটর বন্ধ রাখুন।"
        ],
        "donts": [
          "ঝড়ের মাঝখানে শান্ত সময়ের (Eye of the storm) মধ্যে বাইরে বের হবেন না, পুনরায় প্রবল বাতাস বিপরীত দিক থেকে ফিরে আসে।",
          "গাছ বা বিদ্যুতের খুঁটির নিচে কখনো দাঁড়াবেন না।",
          "কাচের জানালার পাশে বা টিনের চালের নিচে থাকবেন না।"
        ]
      },
      "te": {
        "dos": [
          "ఇంటిలోని అత్యంత బలమైన గదిలో, కిటికీలకు దూరంగా ఉండండి.",
          "బలమైన టేబుల్ లేదా మంచం కింద పరుపులు లేదా దుప్పట్లతో మిమ్మల్ని మీరు కప్పుకోండి.",
          "విద్యుత్ మెయిన్స్ మరియు గ్యాస్ కనెక్షన్లను ఆపివేయండి."
        ],
        "donts": [
          "తుఫాను మధ్యలో గాలి ఆగినట్లు అనిపించినా బయటకు రావద్దు, తీవ్రమైన గాలి మళ్లీ మొదలవుతుంది.",
          "చెట్లు లేదా విద్యుత్ స్తంభాల కింద ఎప్పుడూ నిలబడవద్దు.",
          "గాజు కిటికీలు లేదా రేకుల పైకప్పుల కింద ఉండవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "घरातील सर्वात सुरक्षित खोलीत, काचेच्या खिडक्यांपासून दूर राहा.",
          "मजबूत टेबल किंवा कॉटखाली आश्रय घ्या आणि स्वतःला गादी वा चादरीने झाकून घ्या.",
          "विजेचा मुख्य स्विच आणि गॅस सिलिंडर बंद ठेवा."
        ],
        "donts": [
          "वादळाच्या डोळ्यात (शांततेच्या काळात) बाहेर पडू नका; वारा पुन्हा उलट दिशेने वेगाने येतो.",
          "झाडांखाली किंवा विजेच्या खांबांखाली उभे राहू नका.",
          "काचेच्या खिडक्यांजवळ किंवा पत्र्याच्या छताखाली थांबू नका."
        ]
      },
      "ta": {
        "dos": [
          "வீட்டின் மிகவும் பாதுகாப்பான அறையில், கண்ணாடி ஜன்னல்களிலிருந்து தள்ளி இருங்கள்.",
          "வலுவான மேசை அல்லது கட்டிலின் கீழ் மெத்தைகள் அல்லது போர்வைகளால் உங்களைப் பாதுகாத்துக் கொள்ளுங்கள்.",
          "மின்சார மெயின் சுவிட்ச் மற்றும் கேஸ் சிலிண்டரை அணைத்து வைக்கவும்."
        ],
        "donts": [
          "புயலின் கண் பகுதி அமைதியாக இருக்கும் போது வெளியே செல்ல வேண்டாம்; மீண்டும் பலத்த காற்று வீசும்.",
          "மரங்கள் அல்லது மின்கம்பங்களின் கீழ் நிற்காதீர்கள்.",
          "கண்ணாடி ஜன்னல்கள் அல்லது தகரக் கூரைகளின் கீழ் நிற்காதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "ઘરના સૌથી મજબૂત રૂમમાં બારીઓથી દૂર રહો.",
          "મજબૂત ટેબલ નીચે આશરો લો અને ગાદલા કે ધાબળાથી રક્ષણ મેળવો.",
          "વીજળીનું મુખ્ય સ્વીચ અને ગેસ રેગ્યુલેટર બંધ રાખો."
        ],
        "donts": [
          "વાવાઝોડાની આંખ (શાંત સમય) દરમિયાન બહાર ન નીકળો; પવન ફરીથી ઝડપથી ફૂંકાશે.",
          "વૃક્ષો કે થાંભલા નીચે ઊભા ન રહો.",
          "કાચની બારીઓ કે પતરાની છત નીચે ન રહો."
        ]
      },
      "ur": {
        "dos": [
          "مکان کے سب سے مضبوط کمرے میں کھڑکیوں سے دور رہیں۔",
          "مضبوط میز کے نیچے پناہ لیں اور خود کو کمبل یا گدے سے ڈھانپ لیں۔",
          "بجلی کا مین سوئچ اور گیس مکمل بند رکھیں۔"
        ],
        "donts": [
          "طوفان کی آنکھ (پرامن وقفے) میں باہر نہ نکلیں؛ ہوا دوبارہ شدت سے چلے گی۔",
          "درختوں یا بجلی کے کھمبوں کے نیچے ہرگز کھڑے نہ ہوں۔",
          "شیشے کی کھڑکیوں یا ٹین کی چھتوں کے نیچے نہ رہیں۔"
        ]
      }
    },
    "after": {
      "en": {
        "dos": [
          "Drink only boiled or chlorine-treated water.",
          "Cooperate with disaster response teams and trained emergency workers in relief efforts."
        ],
        "donts": [
          "Do not step outside until official 'All Clear' bulletin is issued by district administration.",
          "Never touch downed power lines, damaged electrical poles, or sharp debris.",
          "Do not enter structurally damaged buildings."
        ]
      },
      "bn": {
        "dos": [
          "কেবলমাত্র ফুটানো বা ক্লোরিনযুক্ত বিশুদ্ধ জল পান করুন।",
          "ত্রাণ ও উদ্ধারকাজে দুর্যোগ ব্যবস্থাপনা কর্মী ও স্বেচ্ছাসেবকদের সহযোগিতা করুন।"
        ],
        "donts": [
          "প্রশাসনের আনুষ্ঠানিক 'অল ক্লিয়ার' ঘোষণা না হওয়া পর্যন্ত বাইরে বের হবেন না।",
          "রাস্তায় পড়ে থাকা বিদ্যুতের তার বা ধারালো ভাঙা জিনিসে হাত দেবেন না।",
          "ক্ষতিগ্রস্ত ভবনে প্রবেশ করবেন না।"
        ]
      },
      "te": {
        "dos": [
          "మరిగించిన లేదా క్లోరినేట్ చేసిన నీటిని మాత్రమే తాగండి.",
          "సహాయక చర్యలలో విపత్తు నిర్వహణ బృందాలకు సహకరించండి."
        ],
        "donts": [
          "అధికారులు తుది ప్రకటన చేసే వరకు బయటకు వెళ్లవద్దు.",
          "రోడ్లపై పడి ఉన్న విద్యుత్ తీగలను ముట్టవద్దు.",
          "దెబ్బతిన్న ఇళ్లలోకి ప్రవేశించవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "केवळ उकळलेले किंवा शुद्ध केलेले पाणी प्या.",
          "आपत्ती व्यवस्थापन व मदत पथकांना सहकार्य करा."
        ],
        "donts": [
          "प्रशासनाकडून 'सर्व सुरक्षित' असा इशारा मिळेपर्यंत बाहेर पडू नका.",
          "तुटलेल्या विजेच्या तारांना किंवा खांबांना हात लावू नका.",
          "पडझड झालेल्या इमारतींमध्ये जाऊ नका."
        ]
      },
      "ta": {
        "dos": [
          "காய்ச்சிய அல்லது சுத்திகரிக்கப்பட்ட தண்ணீரை மட்டுமே குடியுங்கள்.",
          "மீட்பு மற்றும் நிவாரணப் பணிகளில் அதிகாரிகளுக்கு ஒத்துழைப்பு அளியுங்கள்."
        ],
        "donts": [
          "அரசு அதிகாரப்பூர்வமாக அறிவிக்கும் வரை வெளியே செல்ல வேண்டாம்.",
          "அறுந்து கிடக்கும் மின்கம்பிகளைத் தொடாதீர்கள்.",
          "சேதமடைந்த கட்டிடங்களுக்குள் செல்லாதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "માત્ર ઉકાળેલું અથવા શુદ્ધ કરેલું પાણી પીવો.",
          "રાહત કાર્યમાં પ્રશાસન અને આપત્તિ દળોને મદદ કરો."
        ],
        "donts": [
          "સત્તાવાર મંજૂરી ન મળે ત્યાં સુધી બહાર ન નીકળો.",
          "તૂટેલા વીજળીના વાયરોને અડશો નહીં.",
          "નુકસાન પામેલા મકાનોમાં પ્રવેશ ન કરો."
        ]
      },
      "ur": {
        "dos": [
          "صرف ابلا ہوا یا کلورین ملا پانی پیئیں۔",
          "امدادی کارروائیوں میں ڈیزاسٹر منیجمنٹ ٹیموں کا ساتھ دیں۔"
        ],
        "donts": [
          "سرکاری طور پر کلیئرنس ملنے تک باہر نہ نکلیں۔",
          "ٹوٹے ہوئے بجلی کے تاروں کو ہاتھ نہ لگائیں۔",
          "تباہ شدہ عمارتوں میں داخل نہ ہوں۔"
        ]
      }
    }
  },
  "earthquake": {
    "before": {
      "en": {
        "dos": [
          "Consult a structural engineer to assess and retrofit house for earthquake resilience.",
          "Fasten tall bookcases, heavy shelves, water heaters, and mirrors securely to wall studs.",
          "Regularly practice 'Drop, Cover, Hold' drills with all family members.",
          "Keep an emergency survival kit ready near designated safe exit routes."
        ],
        "donts": [
          "Do not hang heavy framed pictures, shelves, or ceiling fans directly above beds.",
          "Do not build structures on loose filled soil or flood plains without expert geotechnical assessment."
        ]
      },
      "bn": {
        "dos": [
          "বাড়ি ভূমিকম্প-প্রতিরোধী করতে স্ট্রাকচারাল ইঞ্জিনিয়ারের পরামর্শ নিন।",
          "ভারী আলমারি, বুকশেলফ ও আয়না দেওয়ালে শক্ত করে বেঁধে রাখুন।",
          "পরিবারের সাথে নিয়মিত 'ড্রপ, কভার, হোল্ড' (ঝুঁকে পড়া, মাথা ঢাকা ও শক্ত করে ধরা) অনুশীলন করুন।",
          "জরুরি কিট প্রস্তুত রাখুন এবং নিরাপদ নিকাশ পথ চিহ্নিত করুন।"
        ],
        "donts": [
          "বিছানার ঠিক ওপরে ভারী ছবি, পাখা বা আলমারি ঝোলাবেন না।",
          "নরম বা ভরাট করা জমিতে প্রকৌশলীর পরামর্শ ছাড়া নির্মাণ করবেন না।"
        ]
      },
      "te": {
        "dos": [
          "ఇంటిని భూకంప నిరోధకంగా మార్చడానికి స్ట్రక్చరల్ ఇంజనీర్‌ను సంప్రదించండి.",
          "భారీ అల్మారాలు, అద్దాలు మరియు వస్తువులను గోడలకు గట్టిగా బిగించండి.",
          "కుటుంబ సభ్యులతో క్రమం తప్పకుండా 'డ్రాప్, కవర్, హోల్డ్' మాక్ డ్రిల్స్ చేయండి.",
          "అత్యవసర కిట్‌ను సురక్షితమైన ప్రదేశంలో సిద్ధంగా ఉంచండి."
        ],
        "donts": [
          "మంచం పైన నేరుగా భారీ ఫోటోలు, ఫ్యాన్లు లేదా అల్మారాలు పెట్టవద్దు.",
          "నిపుణుల సలహా లేకుండా మెత్తటి నేలలపై నిర్మాణాలు చేయవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "घर भूकंप-रोधक बनवण्यासाठी स्ट्रक्चरल इंजिनिअरचा सल्ला घ्या.",
          "जड कपाटे, आरसे भिंतींना घट्ट बांधून ठेवा.",
          "कुटुंबातील सदस्यांसह 'झुका, झाका, पकडा' (Drop, Cover, Hold) चा सराव करा.",
          "आपत्कालीन किट तयार ठेवा आणि सुरक्षित बाहेर पडण्याचे मार्ग ठरवून ठेवा."
        ],
        "donts": [
          "पलंगाच्या वर जड चित्रे, पंखे किंवा कपाटे लावू नका.",
          "तज्ज्ञांच्या सल्ल्याशिवाय भराव टाकलेल्या सैल जमिनीवर बांधकाम करू नका."
        ]
      },
      "ta": {
        "dos": [
          "வீட்டை நிலநடுக்கத்தை தாங்கும் வகையில் அமைக்க பொறியாளரின் ஆலோசனையைப் பெறுங்கள்.",
          "கனமான அலமாரிகள், கண்ணாடிகளை சுவரில் உறுதியாகப் பொருத்துங்கள்.",
          "குடும்பத்துடன் 'மண்டியிடு, தலையை மூடு, பிடித்துக்கொள்' (Drop, Cover, Hold) பயிற்சியை மேற்கொள்ளுங்கள்.",
          "அவசரகால பெட்டியை தயார் நிலையில் வையுங்கள்."
        ],
        "donts": [
          "படுக்கைக்கு மேலே கனமான பொருட்கள், மின்விசிறிகளை மாட்டாதீர்கள்.",
          "முறையான ஆய்வின்றி பலவீனமான நிலங்களில் வீடுகளை கட்டாதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "ઘરને ભૂકંપ-પ્રતિરોધક બનાવવા એન્જિનિયરની સલાહ લો.",
          "ભારે કબાટ, અરીસાઓને દીવાલ સાથે મજબૂત રીતે બાંધો.",
          "'નમો, ઢાંકો અને પકડો' (Drop, Cover, Hold) નો નિયમિત અભ્યાસ કરો.",
          "ઇમરજન્સી કીટ તૈયાર રાખો અને બહાર નીકળવાના રસ્તા નક્કી રાખો."
        ],
        "donts": [
          "પલંગની બરાબર ઉપર ભારે સામાન કે પંખા ન લગાવો.",
          "નરમ કે પુરાણવાળી જમીન પર નિષ્ણાત વગર બાંધકામ ન કરો."
        ]
      },
      "ur": {
        "dos": [
          "گھر کو زلزلہ پروف بنانے کے لیے انجینئر سے مشورہ کریں۔",
          "بھاری الماریاں اور شیشے دیواروں کے ساتھ مضبوطی سے باندھیں۔",
          "گھر والوں کے ساتھ 'جھکیں، سر ڈھانپیں، پکڑیں' (Drop, Cover, Hold) کی مشق کریں۔",
          "ہنگامی کٹ محفوظ راستے کے پاس تیار رکھیں۔"
        ],
        "donts": [
          "بستر کے بالکل اوپر بھاری تصاویر یا الماریاں نہ لگائیں۔",
          "ڈھیلی مٹی پر ماہرین کے مشورے کے بغیر تعمیرات نہ کریں۔"
        ]
      }
    },
    "during": {
      "en": {
        "dos": [
          "If indoors: Drop to hands and knees, Cover head and neck under sturdy desk/table, Hold on until shaking stops.",
          "If outdoors: Move to open ground away from buildings, streetlights, trees, and utility power wires.",
          "If driving: Pull over safely away from overpasses, bridges, and electric poles; stay inside vehicle."
        ],
        "donts": [
          "Never use elevators or lifts during an earthquake; always take stairs once tremors stop.",
          "Do not light matches, candles, or lighters (broken gas mains pose extreme fire hazard).",
          "Do not rush for doors or jump from balconies in panic."
        ]
      },
      "bn": {
        "dos": [
          "ঘরের ভেতর থাকলে: মেঝেতে নিচু হন (Drop), শক্ত টেবিলের নিচে মাথা ঢাকুন (Cover) এবং ধরে থাকুন (Hold)।",
          "খোলা জায়গায় থাকলে: বহুতল ভবন, গাছ, বিদ্যুতের খুঁটি ও তার থেকে দূরে খোলা মাঠে যান।",
          "গাড়িতে থাকলে: গাড়ি থামিয়ে ভেতরেই থাকুন, ব্রিজ বা উড়ালপুলের ওপর গাড়ি রাখবেন না।"
        ],
        "donts": [
          "ভূমিকম্পের সময় কখনোই লিফট ব্যবহার করবেন না, সর্বদা সিঁড়ি ব্যবহার করুন।",
          "দিয়াশলাই, মোমবাতি বা লাইটার জ্বালাবেন না (গ্যাস পাইপ ফেটে আগুন লাগার ঝুঁকি থাকে)।",
          "আতঙ্কিত হয়ে বারান্দা থেকে লাফ দেবেন না বা পদপিষ্টের পরিস্থিতি তৈরি করবেন না।"
        ]
      },
      "te": {
        "dos": [
          "ఇంటి లోపల ఉంటే: కిందకి వంగి (Drop), బలమైన టేబుల్ కింద తలను కప్పుకుని (Cover), గట్టిగా పట్టుకోండి (Hold).",
          "బయట ఉంటే: భవనాలు, చెట్లు, విద్యుత్ స్తంభాలకు దూరంగా ఖాళీ స్థలంలో ఉండండి.",
          "డ్రైవింగ్‌లో ఉంటే: వంతెనలు, ఫ్లైఓవర్లకు దూరంగా వాహనాన్ని పక్కకు ఆపి లోపలే ఉండండి."
        ],
        "donts": [
          "భూకంపం సమయంలో ఎట్టి పరిస్థితుల్లోనూ లిఫ్ట్ ఉపయోగించవద్దు; మెట్లను మాత్రమే వాడండి.",
          "అగ్గిపుల్లలు లేదా కొవ్వొత్తులు వెలిగించవద్దు (గ్యాస్ లీకేజీ ప్రమాదం ఉంది).",
          "భయంతో బాల్కనీల నుండి దూకవద్దు లేదా తొక్కిసలాట జరపవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "घरामध्ये असल्यास: जमिनीवर वाका (Drop), भक्कम टेबलाखाली डोके झाका (Cover) आणि घट्ट पकडा (Hold).",
          "घराबाहेर असल्यास: इमारती, झाडे आणि विजेच्या खांबांपासून दूर मोकळ्या मैदानात जा.",
          "गाडी चालवत असल्यास: उड्डाणपुलांपासून दूर गाडी रस्त्याच्या कडेला थांबवा आणि आतच राहा."
        ],
        "donts": [
          "भूकंपाच्या वेळी लिफ्टचा वापर अजिबात करू नका; पायऱ्यांचा वापर करा.",
          "काडेपेटी किंवा मेणबत्ती पेटवू नका (गॅस गळतीमुळे आगीचा मोठा धोका असतो).",
          "घाबरून बाल्कनीतून उड्या मारू नका किंवा धावपळ करू नका."
        ]
      },
      "ta": {
        "dos": [
          "வீட்டிற்குள் இருந்தால்: தரையில் அமர்ந்து (Drop), மேசையின் அடியில் தலையை மூடி (Cover), பிடித்துக்கொள்ளவும் (Hold).",
          "வெளியில் இருந்தால்: கட்டிடங்கள், மின் கம்பங்கள், மரங்களை விட்டு விலகி திறந்தவெளியில் நிற்கவும்.",
          "வாகனம் ஓட்டினால்: பாலங்களை விட்டு தள்ளி சாலையோரம் நிறுத்தி உள்ளேயே இருக்கவும்."
        ],
        "donts": [
          "நிலநடுக்கத்தின் போது மின்தூக்கியை (Lift) பயன்படுத்தாதீர்கள்; படிகளை மட்டுமே பயன்படுத்துங்கள்.",
          "தீக்குச்சிகளையோ மெழுகுவர்த்திகளையோ பற்றவைக்காதீர்கள் (எரிவாயு கசிவு ஆபத்து உள்ளது).",
          "பயத்தில் பால்கனியில் இருந்து குதிக்காதீர்கள் அல்லது நெரிசலை ஏற்படுத்தாதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "ઘરમાં હોવ તો: જમીન પર નમો (Drop), મજબૂત ટેબલ નીચે માથું ઢાંકો (Cover) અને પકડી રાખો (Hold).",
          "ખુલ્લામાં હોવ તો: ઇમારતો, વૃક્ષો અને વીજળીના થાંભલાથી દૂર મેદાનમાં જાઓ.",
          "વાહનમાં હોવ તો: પુલથી દૂર વાહન ઊભું રાખી અંદર જ રહો."
        ],
        "donts": [
          "ભૂકંપ વખતે લિફ્ટનો ઉપયોગ બિલકુલ ન કરવો; સીડીનો જ ઉપયોગ કરો.",
          "માચીસ કે મીણબત્તી ન પ્રગટાવો (ગેસ ગળતરથી આગ લાગી શકે છે).",
          "ગભરાઈને બાલ્કનીમાંથી કૂદશો નહીં."
        ]
      },
      "ur": {
        "dos": [
          "گھر کے اندر: فرش پر جھکیں (Drop)، مضبوط میز کے نیچے سر ڈھانپیں (Cover) اور مضبوطی سے پکڑیں (Hold)۔",
          "کھلی جگہ پر: عمارتوں، درختوں اور بجلی کے کھمبوں سے دور میدان میں جائیں۔",
          "گاڑی چلاتے وقت: گاڑی پلوں سے دور روکیں اور اندر ہی رہیں۔"
        ],
        "donts": [
          "زلزلے کے دوران لفٹ کا استعمال ہرگز نہ کریں، صرف سیڑھیاں استعمال کریں۔",
          "ماچس یا موم بتی نہ جلائیں (گیس لیک ہونے کا شدید خطرہ ہوتا ہے)۔",
          "خوفزدہ ہو کر بالکونی سے نہ کودیں اور نہ ہی بھگدڑ مچائیں۔"
        ]
      }
    },
    "after": {
      "en": {
        "dos": [
          "Be prepared for aftershocks; expect additional tremors.",
          "If trapped in rubble: cover mouth with cloth, do NOT light matches, tap on pipes or blow whistle to alert rescue teams.",
          "Inspect gas connections; if smelling gas leaks, open windows and evacuate immediately."
        ],
        "donts": [
          "Do not re-enter cracked or structurally damaged buildings until certified safe by experts.",
          "In coastal zones, do not head toward beaches; earthquakes can trigger deadly tsunamis.",
          "Do not attempt to drive across damaged bridges or flyovers."
        ]
      },
      "bn": {
        "dos": [
          "পরবর্তী আফটারশকের (Aftershocks) জন্য প্রস্তুত থাকুন।",
          "যদি ধ্বংসস্তূপে আটকে পড়েন: মুখে কাপড় রাখুন, দিয়াশলাই জ্বালাবেন না, পাইপ বা দেওয়ালে টোকা দিন বা বাঁশি বাজান।",
          "গ্যাস লিকের গন্ধ পেলে দ্রুত জানালা খুলে দিন এবং বাইরে চলে যান।"
        ],
        "donts": [
          "বিশেষজ্ঞরা নিরাপদ ঘোষণা না করা পর্যন্ত ফাটল ধরা ভবনে ঢুকবেন না।",
          "উপকূলীয় এলাকায় সমুদ্র সৈকতের দিকে যাবেন না (সুনামি আসতে পারে)।",
          "ক্ষতিগ্রস্ত সেতু বা ফ্লাইওভারে গাড়ি চালাবেন না।"
        ]
      },
      "te": {
        "dos": [
          "తదుపరి భూకంప ప్రకంపనలకు (ఆఫ్టర్‌షాక్స్) సిద్ధంగా ఉండండి.",
          "శిథిలాలలో చిక్కుకుంటే: ముఖానికి గుడ్డ కట్టుకోండి, అగ్గిపుల్లలు వెలిగించవద్దు, పైపులు లేదా గోడలపై కొట్టండి లేదా విజిల్ వేయండి.",
          "గ్యాస్ లీకేజీ వాసన వస్తే కిటికీలు తెరిచి వెంటనే బయటకు రండి."
        ],
        "donts": [
          "నిపుణులు పరిశీలించే వరకు బీటలు వారిన భవనాల్లోకి వెళ్లవద్దు.",
          "తీరప్రాంతాల్లో సముద్ర తీరం వైపు వెళ్లవద్దు (సునామీ వచ్చే ప్రమాదం ఉంది).",
          "దెబ్బతిన్న వంతెనలపై ప్రయాణించవద్దు."
        ]
      },
      "mr": {
        "dos": [
          "मागाहून येणाऱ्या भूकंपाच्या धक्क्यांसाठी (Aftershocks) सज्ज राहा.",
          "ढिगाऱ्याखाली अडकल्यास: तोंडावर रुमाल बांधा, काडेपेटी पेटवू नका, पाईप किंवा भिंतीवर थाप मारा किंवा शिट्टी वाजवा.",
          "गॅस गळतीचा वास येत असल्यास खिडक्या उघडून तत्काळ बाहेर पडा."
        ],
        "donts": [
          "इमारतीचे स्ट्रक्चरल ऑडिट झाल्याशिवाय तडे गेलेल्या घरात जाऊ नका.",
          "समुद्रकिनाऱ्याकडे जाऊ नका (सुनामीचा धोका असू शकतो).",
          "धोकादायक झालेल्या पुलांवरून वाहने चालवू नका."
        ]
      },
      "ta": {
        "dos": [
          "நிலநடுக்கத்திற்குப் பின் ஏற்படும் நில அதிர்வுகளுக்கு (Aftershocks) தயாராக இருங்கள்.",
          "இடிபாடுகளில் சிக்கினால்: வாயை துணியால் மூடுங்கள், தீக்குச்சியை பற்றவைக்காதீர்கள், குழாய்களைத் தட்டி சத்தம் எழுப்புங்கள்.",
          "எரிவாயு கசிவு இருந்தால் ஜன்னல்களைத் திறந்து உடனடியாக வெளியேறுங்கள்."
        ],
        "donts": [
          "பாதுகாப்பானது என்று உறுதிப்படுத்தும் வரை விரிசல் விழுந்த கட்டிடங்களுக்குள் செல்லாதீர்கள்.",
          "கடற்கரைக்கு செல்லாதீர்கள் (சுனாமி வரக்கூடும்).",
          "சேதமடைந்த பாலங்களின் மீது வாகனங்களை ஓட்டாதீர்கள்."
        ]
      },
      "gu": {
        "dos": [
          "આફ્ટરશોક (પછીના ભૂકંપના આંચકા) માટે સાવધાન રહો.",
          "જો કાટમાળમાં ફસાઈ જાઓ: મોં કપડાથી ઢાંકો, માચીસ ન સળગાવો, પાઈપ કે દીવાલ પર અવાજ કરો.",
          "ગેસ લીકેજની ગંધ આવે તો બારીઓ ખોલી તરત બહાર નીકળો."
        ],
        "donts": [
          "તપાસ વગર તિરાડવાળા મકાનોમાં ન જાઓ.",
          "દરિયાકાંઠા તરફ ન જાઓ (સુનામી આવી શકે છે).",
          "નબળા પડેલા પુલ પર વાહન ન ચલાવો."
        ]
      },
      "ur": {
        "dos": [
          "بعد کے زلزلے کے جھٹکوں (Aftershocks) کے لیے ہوشیار رہیں۔",
          "اگر ملبے میں پھنس جائیں: منہ کپڑے سے ڈھانپیں، ماچس نہ جلائیں، پائپ یا دیوار پر دستک دیں یا سیٹی بجائیں۔",
          "گیس لیک کی بو آنے پر کھڑکیاں کھولیں اور فوری باہر نکلیں۔"
        ],
        "donts": [
          "ماہرین کی تصدیق کے بغیر دراڑ والی عمارتوں میں نہ جائیں۔",
          "ساحل سمندر کی طرف مت جائیں (سونامی آ سکتی ہے)۔",
          "تباہ شدہ پلوں پر گاڑی نہ چلائیں۔"
        ]
      }
    }
  }
};

export function getHazardName(hazardId: HazardId, lang: Language, defaultHi: string, defaultEn: string): string {
  const hazardDict = HAZARD_NAMES_I18N[hazardId];
  if (hazardDict && hazardDict[lang]) {
    return hazardDict[lang]!;
  }
  if (lang === 'en') return defaultEn;
  if (hazardDict && hazardDict.hi) return hazardDict.hi;
  return defaultHi;
}

export function getPhaseInstructions(
  hazardId: HazardId,
  phase: PhaseType,
  lang: Language,
  fallback: { dos: string[]; donts: string[] }
): { dos: string[]; donts: string[] } {
  const hazardGroup = REGIONAL_INSTRUCTIONS_I18N[hazardId];
  if (hazardGroup && hazardGroup[phase]) {
    const langInstructions = hazardGroup[phase][lang];
    if (langInstructions && langInstructions.dos && langInstructions.dos.length > 0) {
      return langInstructions;
    }
    // If English is selected, try English
    if (lang === 'en' && hazardGroup[phase].en) {
      return hazardGroup[phase].en!;
    }
  }
  return fallback;
}

export function getUiText(lang: Language): UiTranslations {
  return UI_TRANSLATIONS[lang] || UI_TRANSLATIONS.hi;
}
