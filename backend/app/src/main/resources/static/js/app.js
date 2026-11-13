// SachetSaarthi Citizen Emergency Assistance Application — Comprehensive Production Engine
(() => {
  'use strict';

  // State
  let currentLanguage = 'hi';
  let conversationId = null;
  let sessionToken = null;
  let allActiveAlerts = [];
  let activeAlert = null;
  let mediaRecorder = null;
  let audioChunks = [];
  let isRecording = false;
  let recordingTimer = null;
  let currentAudio = null;
  let currentAudioObjectUrl = null;

  // DOM Elements
  const onlineBadge = document.getElementById('online-badge');
  const langSelect = document.getElementById('lang-select');
  const alertContainer = document.getElementById('alert-container');
  const chatHistory = document.getElementById('chat-history');
  const textInput = document.getElementById('text-input');
  const sendBtn = document.getElementById('send-btn');
  const micBtn = document.getElementById('mic-btn');
  const micStatus = document.getElementById('mic-status');
  const typingIndicator = document.getElementById('typing-indicator');
  const typingText = document.getElementById('typing-text');
  const notifyToggle = document.getElementById('notify-toggle');
  const highContrastToggle = document.getElementById('high-contrast-toggle');
  const largeTextToggle = document.getElementById('large-text-toggle');
  const srModeToggle = document.getElementById('sr-mode-toggle');

  // Translations for app shell
  const UI_STRINGS = {
    hi: {
      title: 'सचेतसारथी आपातकालीन सहायता',
      online: 'ऑनलाइन',
      offline: 'ऑफलाइन (कैश मोड)',
      typePlaceholder: 'अपना आपातकालीन प्रश्न यहाँ लिखें...',
      send: 'भेजें',
      micDefault: 'बोलने के लिए माइक दबाएं',
      micListening: 'सुन रहे हैं... (अधिकतम 30s) बोलने के बाद पुनः दबाएं',
      micProcessing: 'ऑडियो प्रोसेस हो रहा है...',
      micDenied: 'माइक्रोफ़ोन अनुमति अस्वीकृत। कृपया टेक्स्ट द्वारा प्रश्न पूछें।',
      noAlerts: 'वर्तमान में आपके क्षेत्र के लिए कोई सक्रिय आपातकालीन चेतावनी नहीं है।',
      welcome: 'नमस्ते! मैं सचेतसारथी हूँ — आधिकारिक आपदा चेतावनी सहायता प्रणाली। किसी भी सक्रिय चेतावनी अथवा आपदा सुरक्षा के बारे में प्रश्न पूछें।',
      typing: 'सचेतसारथी सत्यापित उत्तर तैयार कर रहा है...',
      playingAudio: 'ऑडियो चल रहा है...',
      play: 'ऑडियो सुनें',
      stop: 'रोकें',
      readAloud: '🔊 सुनें / Read Aloud',
      notifEnable: '🔔 सूचनाएं (Alerts)',
      notifActive: '🔔 सूचनाएं चालू (Alerts On)',
      notifDenied: '🔕 सूचना अनुमति बंद (Notifications Blocked)'
    },
    en: {
      title: 'SachetSaarthi Emergency Assistance',
      online: 'ONLINE',
      offline: 'OFFLINE (CACHED MODE)',
      typePlaceholder: 'Type your emergency question here...',
      send: 'Send',
      micDefault: 'Press microphone to speak',
      micListening: 'Listening... (max 30s) press again when finished',
      micProcessing: 'Processing voice turn...',
      micDenied: 'Microphone permission denied. Please type your query.',
      noAlerts: 'There are currently no active emergency alerts for your area.',
      welcome: 'Hello! I am SachetSaarthi — official emergency conversational assistance layer. Ask any question regarding active warnings or disaster safety.',
      typing: 'SachetSaarthi is preparing verified advice...',
      playingAudio: 'Playing audio...',
      play: 'Play Spoken Guidance',
      stop: 'Stop',
      readAloud: '🔊 Listen / Read Aloud',
      notifEnable: '🔔 Alerts (Enable)',
      notifActive: '🔔 Alerts Active',
      notifDenied: '🔕 Alerts Blocked'
    },
    mai: {
      title: 'सचेतसारथी आपातकालीन सहायता',
      online: 'ऑनलाइन',
      offline: 'ऑफलाइन (कैश मोड)',
      typePlaceholder: 'अपन आपातकालीन प्रश्न एतय लिखू...',
      send: 'पठाउ',
      micDefault: 'बाजबाक लेल माइक दबाउ',
      micListening: 'सुनि रहल छी... (अधिकतम 30s) बाजलाक बाद पुनः दबाउ',
      micProcessing: 'ऑडियो प्रोसेस भ रहल अछि...',
      micDenied: 'माइक्रोफ़ोन अनुमति नहि भेटल। कृपया लिखि कऽ पुछू।',
      noAlerts: 'वर्तमान मे कोनो सक्रिय आपातकालीन चेतावनी नहि अछि।',
      welcome: 'प्रणाम! हम सचेतसारथी छी — आधिकारिक आपदा चेतावनी सहायता प्रणाली। कोनो सक्रिय चेतावनी अथवा आपदा सुरक्षा केर संबंध मे प्रश्न पुछू।',
      typing: 'सचेतसारथी उत्तर तैयार कऽ रहल अछि...',
      playingAudio: 'ऑडियो चलि रहल अछि...',
      play: 'ऑडियो सुनू',
      stop: 'रोकू',
      readAloud: '🔊 सुनू / Read Aloud',
      notifEnable: '🔔 सूचना (Alerts)',
      notifActive: '🔔 सूचना चालू (Alerts On)',
      notifDenied: '🔕 सूचना बंद (Notifications Blocked)'
    }
  };

  // Initialize Application
  async function init() {
    registerServiceWorker();
    setupNetworkListeners();
    setupAccessibility();
    setupEventListeners();
    setupNotificationToggle();
    await loadActiveAlerts();
    await startOrResumeConversation();
  }

  function registerServiceWorker() {
    if ('serviceWorker' in navigator) {
      navigator.serviceWorker.register('/sw.js').then((reg) => {
        // Service worker registered successfully
      }).catch((err) => {
        console.warn('Service worker registration failed:', err);
      });
    }
  }

  function setupNetworkListeners() {
    const updateNetworkStatus = () => {
      const isOnline = navigator.onLine;
      const s = UI_STRINGS[currentLanguage] || UI_STRINGS.hi;
      onlineBadge.textContent = isOnline ? s.online : s.offline;
      onlineBadge.className = isOnline ? 'badge badge-online' : 'badge badge-offline';
    };
    window.addEventListener('online', updateNetworkStatus);
    window.addEventListener('offline', updateNetworkStatus);
    updateNetworkStatus();
  }

  function setupAccessibility() {
    if (highContrastToggle) {
      highContrastToggle.addEventListener('click', () => {
        const active = document.body.classList.toggle('high-contrast');
        highContrastToggle.setAttribute('aria-pressed', String(active));
      });
    }
    if (largeTextToggle) {
      largeTextToggle.addEventListener('click', () => {
        const active = document.body.classList.toggle('large-text');
        largeTextToggle.setAttribute('aria-pressed', String(active));
      });
    }
    if (srModeToggle) {
      srModeToggle.addEventListener('click', () => {
        const active = document.body.classList.toggle('sr-mode');
        srModeToggle.setAttribute('aria-pressed', String(active));
      });
    }

    // Keyboard shortcuts (WCAG 2.1.1)
    window.addEventListener('keydown', (e) => {
      if (e.key === 'Escape' && textInput) {
        textInput.focus();
      }
    });
  }

  function setupEventListeners() {
    langSelect.addEventListener('change', async (e) => {
      currentLanguage = e.target.value;
      updateUIStrings();
      if (conversationId && sessionToken) {
        try {
          await fetch(`/api/v1/conversations/${conversationId}/language`, {
            method: 'PATCH',
            headers: {
              'Content-Type': 'application/json',
              'X-Conversation-Token': sessionToken
            },
            body: JSON.stringify({ preferredLanguage: currentLanguage })
          });
        } catch (err) {
          console.warn('Language update failed:', err);
        }
      }
    });

    sendBtn.addEventListener('click', sendTextMessage);
    textInput.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') sendTextMessage();
    });

    micBtn.addEventListener('click', toggleRecording);
  }

  function setupNotificationToggle() {
    if (!notifyToggle) return;
    if (!('Notification' in window) || !('serviceWorker' in navigator)) {
      notifyToggle.style.display = 'none';
      return;
    }

    const updateToggleState = () => {
      const s = UI_STRINGS[currentLanguage] || UI_STRINGS.hi;
      if (Notification.permission === 'granted') {
        notifyToggle.setAttribute('aria-pressed', 'true');
        notifyToggle.textContent = s.notifActive;
      } else if (Notification.permission === 'denied') {
        notifyToggle.setAttribute('aria-pressed', 'false');
        notifyToggle.textContent = s.notifDenied;
      } else {
        notifyToggle.setAttribute('aria-pressed', 'false');
        notifyToggle.textContent = s.notifEnable;
      }
    };

    updateToggleState();

    notifyToggle.addEventListener('click', async () => {
      try {
        if (Notification.permission === 'denied') {
          alert('Notifications are blocked in your browser settings. Please enable them to receive emergency warnings.');
          return;
        }

        const perm = await Notification.requestPermission();
        if (perm === 'granted') {
          const reg = await navigator.serviceWorker.ready;
          let sub = await reg.pushManager.getSubscription();
          if (!sub) {
            sub = await reg.pushManager.subscribe({ userVisibleOnly: true });
          }

          let p256dh = 'default-p256dh';
          let auth = 'default-auth';
          if (sub.getKey) {
            const k = sub.getKey('p256dh');
            const a = sub.getKey('auth');
            if (k) p256dh = btoa(String.fromCharCode.apply(null, new Uint8Array(k)));
            if (a) auth = btoa(String.fromCharCode.apply(null, new Uint8Array(a)));
          }

          await fetch('/api/v1/notifications/subscribe', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              endpoint: sub.endpoint,
              p256dhKey: p256dh,
              authSecret: auth,
              preferredLanguage: currentLanguage
            })
          });

          updateToggleState();
        } else {
          updateToggleState();
        }
      } catch (err) {
        console.warn('Push subscription error:', err);
      }
    });
  }

  function updateUIStrings() {
    const s = UI_STRINGS[currentLanguage] || UI_STRINGS.hi;
    textInput.placeholder = s.typePlaceholder;
    sendBtn.textContent = s.send;
    if (!isRecording) micStatus.textContent = s.micDefault;
    if (typingText) typingText.textContent = s.typing;
    if (notifyToggle) {
      if (Notification.permission === 'granted') {
        notifyToggle.textContent = s.notifActive;
      } else if (Notification.permission === 'denied') {
        notifyToggle.textContent = s.notifDenied;
      } else {
        notifyToggle.textContent = s.notifEnable;
      }
    }
  }

  // Active Alerts Retrieval
  async function loadActiveAlerts() {
    try {
      // Query active alerts via primary endpoint (with fallback to /api/v1/alerts/active)
      let resp = await fetch('/api/v1/alerts?status=ACTIVE');
      if (!resp.ok) {
        resp = await fetch('/api/v1/alerts/active');
      }

      if (resp.ok) {
        const data = await resp.json();
        const alerts = Array.isArray(data) ? data : (data.content || []);
        const validAlerts = alerts.filter(a => a.status === 'ACTIVE' && !a.expired);

        if (validAlerts.length > 0) {
          allActiveAlerts = validAlerts;
          activeAlert = validAlerts[0];
          renderAlertBanner(activeAlert, validAlerts);
          return;
        }
      }
    } catch (e) {
      console.warn('Could not fetch active alerts:', e);
    }
    allActiveAlerts = [];
    activeAlert = null;
    renderEmptyAlertBanner();
  }

  function renderAlertBanner(selectedAlert, alertsList) {
    let selectorHtml = '';
    if (alertsList && alertsList.length > 1) {
      selectorHtml = `
        <div class="alert-selector" role="tablist" aria-label="Active emergency warnings">
          ${alertsList.map((a, idx) => `
            <button class="alert-tab ${a.id === selectedAlert.id ? 'active' : ''}"
                    onclick="window.switchActiveAlert('${a.id}')"
                    role="tab"
                    aria-selected="${a.id === selectedAlert.id}">
              🚨 ${escapeHtml(a.event || 'Alert')} #${idx + 1}
            </button>
          `).join('')}
        </div>
      `;
    }

    const areaText = (selectedAlert.areas && selectedAlert.areas.length > 0)
      ? selectedAlert.areas.map(ar => ar.areaDescription).filter(Boolean).join(', ')
      : (selectedAlert.areaDescription || 'प्रभावित क्षेत्र (Designated Warning Zone)');

    const issuedTime = selectedAlert.effectiveTime
      ? new Date(selectedAlert.effectiveTime).toLocaleString()
      : 'Immediate';

    const expiryTime = selectedAlert.expiryTime
      ? new Date(selectedAlert.expiryTime).toLocaleString()
      : 'Until Further Notice';

    alertContainer.innerHTML = `
      <div class="alert-banner" role="region" aria-label="Active emergency alert details">
        ${selectorHtml}
        <div class="alert-header">
          <span class="alert-title">🚨 ${escapeHtml(selectedAlert.event || 'आपातकालीन चेतावनी (Official Warning)')}</span>
          <span class="badge badge-online">${escapeHtml(selectedAlert.severity || 'SEVERE')}</span>
        </div>
        <p style="font-weight: 600; margin-bottom: 6px;">${escapeHtml(selectedAlert.headline || '')}</p>
        <p style="margin-bottom: 8px; color: var(--text-secondary);">${escapeHtml(selectedAlert.instruction || selectedAlert.description || '')}</p>
        <div class="alert-meta">
          <span><strong>क्षेत्र (Area):</strong> ${escapeHtml(areaText)}</span>
          <span><strong>प्रभावी (Issued):</strong> ${escapeHtml(issuedTime)}</span>
          <span><strong>वैधता (Valid Till):</strong> ${escapeHtml(expiryTime)}</span>
          <span><strong>स्रोत (Source):</strong> ${escapeHtml(selectedAlert.sender || 'Official Authority')}</span>
        </div>
      </div>
    `;
  }

  function renderEmptyAlertBanner() {
    alertContainer.innerHTML = `
      <div class="alert-banner" style="border-left-color: #388E3C; background-color: rgba(56, 142, 60, 0.1);">
        <p>ℹ️ ${UI_STRINGS[currentLanguage].noAlerts}</p>
      </div>
    `;
  }

  window.switchActiveAlert = function(alertId) {
    const found = allActiveAlerts.find(a => a.id === alertId);
    if (found) {
      activeAlert = found;
      renderAlertBanner(activeAlert, allActiveAlerts);
    }
  };

  // Conversation Session Management
  async function startOrResumeConversation() {
    const savedConvId = sessionStorage.getItem('ss_conv_id');
    const savedToken = sessionStorage.getItem('ss_conv_token');

    if (savedConvId && savedToken) {
      try {
        const checkResp = await fetch(`/api/v1/conversations/${savedConvId}`, {
          headers: { 'X-Conversation-Token': savedToken }
        });
        if (checkResp.ok) {
          const details = await checkResp.json();
          if (details.status === 'ACTIVE') {
            conversationId = savedConvId;
            sessionToken = savedToken;
            await loadMessageHistory(savedConvId, savedToken);
            return;
          }
        }
      } catch (e) {
        console.warn('Session verification error:', e);
      }
      sessionStorage.removeItem('ss_conv_id');
      sessionStorage.removeItem('ss_conv_token');
    }

    try {
      const resp = await fetch('/api/v1/conversations', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          preferredLanguage: currentLanguage,
          alertId: activeAlert ? activeAlert.id : null
        })
      });
      if (resp.ok) {
        const data = await resp.json();
        conversationId = data.conversationId;
        sessionToken = data.sessionToken;
        sessionStorage.setItem('ss_conv_id', conversationId);
        sessionStorage.setItem('ss_conv_token', sessionToken);
        appendMessage('assistant', UI_STRINGS[currentLanguage].welcome);
      }
    } catch (err) {
      console.warn('Session initialization failed:', err);
      appendMessage('assistant', UI_STRINGS[currentLanguage].welcome);
    }
  }

  async function loadMessageHistory(convId, token) {
    try {
      const resp = await fetch(`/api/v1/conversations/${convId}/messages?size=50`, {
        headers: { 'X-Conversation-Token': token }
      });
      if (resp.ok) {
        const data = await resp.json();
        const messages = Array.isArray(data) ? data : (data.content || []);
        chatHistory.innerHTML = '';
        if (messages.length === 0) {
          appendMessage('assistant', UI_STRINGS[currentLanguage].welcome);
        } else {
          messages.forEach(m => {
            const role = m.role ? m.role.toLowerCase() : (m.answer ? 'assistant' : 'user');
            const text = m.content || m.answer || m.message;
            appendMessage(role, text, m.sources, m.limitations, null);
          });
        }
        return;
      }
    } catch (e) {
      console.warn('Error loading history:', e);
    }
    appendMessage('assistant', UI_STRINGS[currentLanguage].welcome);
  }

  // Text Messaging
  async function sendTextMessage() {
    const text = textInput.value.trim();
    if (!text) return;

    textInput.value = '';
    appendMessage('user', text);
    showTyping(true);

    try {
      const resp = await fetch(`/api/v1/conversations/${conversationId}/messages`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-Conversation-Token': sessionToken
        },
        body: JSON.stringify({
          message: text,
          preferredLanguage: currentLanguage
        })
      });

      showTyping(false);

      if (resp.ok) {
        const data = await resp.json();
        appendMessage('assistant', data.answer, data.sources, data.limitations, null);
      } else if (resp.status === 401 || resp.status === 403) {
        sessionStorage.removeItem('ss_conv_id');
        sessionStorage.removeItem('ss_conv_token');
        await startOrResumeConversation();
        appendMessage('assistant', '⚠️ सत्र समाप्त हो गया था। नया सत्र प्रारंभ किया गया है। कृपया अपना प्रश्न पुनः पूछें।');
      } else {
        appendMessage('assistant', '⚠️ सेवा अस्थायी रूप से अनुपलब्ध है। आपात स्थिति में तुरंत 112 डायल करें।');
      }
    } catch (err) {
      showTyping(false);
      appendMessage('assistant', '⚠️ नेटवर्क त्रुटि। कृपया पुनः प्रयास करें अथवा 112 पर कॉल करें।');
    }
  }

  // Voice Interaction (ASR + Turn Execution)
  async function toggleRecording() {
    if (isRecording) {
      stopRecording();
    } else {
      await startRecording();
    }
  }

  async function startRecording() {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      audioChunks = [];

      let selectedMime = '';
      let fileExt = 'wav';
      if (typeof MediaRecorder !== 'undefined') {
        if (MediaRecorder.isTypeSupported('audio/webm;codecs=opus')) {
          selectedMime = 'audio/webm;codecs=opus';
          fileExt = 'webm';
        } else if (MediaRecorder.isTypeSupported('audio/webm')) {
          selectedMime = 'audio/webm';
          fileExt = 'webm';
        } else if (MediaRecorder.isTypeSupported('audio/ogg;codecs=opus')) {
          selectedMime = 'audio/ogg;codecs=opus';
          fileExt = 'ogg';
        } else if (MediaRecorder.isTypeSupported('audio/wav')) {
          selectedMime = 'audio/wav';
          fileExt = 'wav';
        }
      }

      mediaRecorder = selectedMime
        ? new MediaRecorder(stream, { mimeType: selectedMime })
        : new MediaRecorder(stream);

      mediaRecorder.ondataavailable = (e) => {
        if (e.data && e.data.size > 0) audioChunks.push(e.data);
      };

      mediaRecorder.onstop = async () => {
        clearTimeout(recordingTimer);
        const actualType = mediaRecorder.mimeType || selectedMime || 'audio/webm';
        const audioBlob = new Blob(audioChunks, { type: actualType });
        await sendVoiceMessage(audioBlob, fileExt);
        stream.getTracks().forEach(t => t.stop());
      };

      mediaRecorder.start();
      isRecording = true;
      micBtn.classList.add('recording');
      micStatus.textContent = UI_STRINGS[currentLanguage].micListening;

      // Auto-stop after 30 seconds to prevent resource exhaustion
      recordingTimer = setTimeout(() => {
        if (isRecording) stopRecording();
      }, 30000);

    } catch (err) {
      micStatus.textContent = UI_STRINGS[currentLanguage].micDenied;
    }
  }

  function stopRecording() {
    if (mediaRecorder && isRecording) {
      mediaRecorder.stop();
      isRecording = false;
      micBtn.classList.remove('recording');
      micStatus.textContent = UI_STRINGS[currentLanguage].micProcessing;
    }
  }

  async function sendVoiceMessage(audioBlob, fileExt) {
    appendMessage('user', '🎙️ [ऑडियो प्रश्न भेजा जा रहा है...]');
    showTyping(true);

    const formData = new FormData();
    formData.append('file', audioBlob, `query.${fileExt}`);
    formData.append('language', currentLanguage);
    formData.append('languageHint', currentLanguage);

    try {
      const resp = await fetch(`/api/v1/voice/conversations/${conversationId}/messages`, {
        method: 'POST',
        headers: {
          'X-Conversation-Token': sessionToken
        },
        body: formData
      });

      showTyping(false);
      micStatus.textContent = UI_STRINGS[currentLanguage].micDefault;

      if (resp.ok) {
        const data = await resp.json();
        appendMessage('assistant', data.textResponse, data.sources, data.limitations, data.audioBase64);
        if (data.audioBase64) {
          playAudioFromBase64(data.audioBase64);
        }
      } else {
        appendMessage('assistant', '⚠️ वॉइस प्रोसेसिंग में त्रुटि। कृपया टेक्स्ट का उपयोग करें अथवा 112 डायल करें।');
      }
    } catch (err) {
      showTyping(false);
      micStatus.textContent = UI_STRINGS[currentLanguage].micDefault;
      appendMessage('assistant', '⚠️ वॉइस सेवा अनुपलब्ध है। आपातकाल में 112 डायल करें।');
    }
  }

  // Audio Playback & Text-to-Speech Engine
  function stopCurrentAudio() {
    if (currentAudio) {
      try {
        currentAudio.pause();
        currentAudio.currentTime = 0;
      } catch (e) {}
      currentAudio = null;
    }
    if (currentAudioObjectUrl) {
      URL.revokeObjectURL(currentAudioObjectUrl);
      currentAudioObjectUrl = null;
    }
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
  }

  function playAudioUrl(url, triggerBtn, providerName) {
    stopCurrentAudio();
    currentAudioObjectUrl = url;
    currentAudio = new Audio(url);

    if (triggerBtn) {
      const origText = triggerBtn.innerHTML;
      triggerBtn.innerHTML = `🔊 बज रहा है... <span class="tts-provider-badge">${providerName}</span>`;
      currentAudio.onended = () => {
        triggerBtn.innerHTML = origText;
        stopCurrentAudio();
      };
      currentAudio.onerror = () => {
        triggerBtn.innerHTML = origText;
        stopCurrentAudio();
      };
    }

    currentAudio.play().catch(e => {
      console.warn('Audio playback error:', e);
      if (triggerBtn) triggerBtn.innerHTML = UI_STRINGS[currentLanguage].readAloud;
    });
  }

  function playAudioFromBase64(base64) {
    stopCurrentAudio();
    try {
      currentAudio = new Audio('data:audio/wav;base64,' + base64);
      currentAudio.play().catch(e => console.warn('Base64 playback error:', e));
    } catch (e) {
      console.warn('Audio construction error:', e);
    }
  }

  window.playAudio = function(base64) {
    playAudioFromBase64(base64);
  };

  window.speakText = async function(btn) {
    const bubble = btn.closest('.message');
    if (!bubble) return;
    const p = bubble.querySelector('p');
    if (!p) return;
    const text = p.textContent;

    btn.textContent = '⏳ लोडिंग...';

    try {
      // 1. Attempt server-side neural TTS
      const resp = await fetch('/api/v1/voice/speak', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          text: text,
          language: currentLanguage,
          speed: 1.0
        })
      });

      if (resp.ok) {
        const audioBlob = await resp.blob();
        if (audioBlob && audioBlob.size > 0) {
          const url = URL.createObjectURL(audioBlob);
          playAudioUrl(url, btn, 'Sachet TTS');
          return;
        }
      }

      // 2. Fallback to browser-native Web Speech API
      fallbackToBrowserSpeech(text, btn);

    } catch (e) {
      fallbackToBrowserSpeech(text, btn);
    }
  };

  function fallbackToBrowserSpeech(text, btn) {
    if ('speechSynthesis' in window) {
      stopCurrentAudio();
      const utterance = new SpeechSynthesisUtterance(text);
      if (currentLanguage === 'hi') {
        utterance.lang = 'hi-IN';
      } else if (currentLanguage === 'mai') {
        utterance.lang = 'hi-IN'; // Phonetic closest fallback for Maithili
      } else {
        utterance.lang = 'en-IN';
      }

      const origText = btn.innerHTML;
      btn.innerHTML = `🔊 सुन रहे हैं... <span class="tts-provider-badge">Browser Voice</span>`;
      utterance.onend = () => { btn.innerHTML = origText; };
      utterance.onerror = () => { btn.innerHTML = origText; };

      window.speechSynthesis.speak(utterance);
    } else {
      btn.textContent = UI_STRINGS[currentLanguage].readAloud;
      alert('Audio speech is not supported by your browser.');
    }
  }

  // UI Utilities
  function showTyping(show) {
    if (!typingIndicator) return;
    typingIndicator.style.display = show ? 'flex' : 'none';
    if (show) {
      chatHistory.scrollTop = chatHistory.scrollHeight;
    }
  }

  function appendMessage(role, text, sources, limitations, audioBase64) {
    const msgDiv = document.createElement('div');
    msgDiv.className = `message message-${role}`;

    let html = `<p>${escapeHtml(text)}</p>`;

    if (audioBase64) {
      html += `
        <div class="audio-controls">
          <button class="btn-audio" onclick="window.playAudio('${audioBase64}')" aria-label="Play audio guidance">
            🔊 ${UI_STRINGS[currentLanguage].play}
          </button>
        </div>
      `;
    } else if (role === 'assistant') {
      html += `
        <div>
          <button class="btn-read-aloud" onclick="window.speakText(this)" aria-label="Read advice aloud">
            ${UI_STRINGS[currentLanguage].readAloud}
          </button>
        </div>
      `;
    }

    if (sources && sources.length > 0) {
      const srcList = sources.map(s => escapeHtml(s.documentTitle || s.sourceType || 'Official Guideline')).join(', ');
      html += `<div class="message-sources">📚 <strong>सत्यापित स्रोत (Sources):</strong> ${srcList}</div>`;
    }

    if (limitations && limitations.length > 0) {
      const limText = limitations.map(escapeHtml).join(' | ');
      html += `<div class="message-sources" style="color: #FFB74D;">⚠️ <em>${limText}</em></div>`;
    }

    msgDiv.innerHTML = html;
    chatHistory.appendChild(msgDiv);
    chatHistory.scrollTop = chatHistory.scrollHeight;
  }

  function escapeHtml(str) {
    if (!str) return '';
    return String(str).replace(/[&<>"']/g, (m) => ({
      '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[m]);
  }

  document.addEventListener('DOMContentLoaded', init);
})();
