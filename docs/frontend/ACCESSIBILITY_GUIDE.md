# SachetSaarthi — Accessibility & Inclusive Emergency Experience Guide

## 1. Executive Vision

In disaster management, accessibility is not merely a design feature—it is an essential life-safety requirement. SachetSaarthi is engineered to conform with **WCAG 2.1 Level AA** standards and follows inclusive design guidelines for diverse Indian citizen populations, including elderly citizens, persons with visual, auditory, or motor impairments, and citizens with low literacy or limited technical familiarity.

---

## 2. WCAG 2.1 Level AA Conformance Matrix

| WCAG Principle | Criterion | Conformance Level | SachetSaarthi Implementation |
|---|---|---|---|
| **1. Perceivable** | 1.1.1 Non-text Content | Level A | All iconography includes `aria-hidden="true"` with accompanying descriptive text or `aria-label`. |
| | 1.3.1 Info & Relationships | Level A | Semantic HTML5 structure (`<header role="banner">`, `<main id="main-content">`, `<aside>`, `<footer role="contentinfo">`). |
| | 1.3.3 Sensory Characteristics | Level A | Emergency instructions never rely solely on color or spatial location (e.g. avoided "click the red button on the right"). |
| | 1.4.3 Contrast (Minimum) | Level AA | Normal text contrast ratio > 4.5:1. High-Contrast mode offers 7:1+ contrast (Yellow/White on `#000000`). |
| | 1.4.4 Resize Text | Level AA | Layout supports 200% text enlargement without horizontal scrolling or truncation. `user-scalable=no` is forbidden. |
| **2. Operable** | 2.1.1 Keyboard Accessible | Level A | Full keyboard operation via `Tab`, `Shift+Tab`, `Enter`, `Space`, and `Escape`. |
| | 2.1.2 No Keyboard Trap | Level A | Citizens can freely navigate into and out of all input elements without focus locks. |
| | 2.4.1 Bypass Blocks | Level A | Dedicated `<a href="#main-content" class="skip-link">` allows immediate jump past navigation controls. |
| | 2.4.7 Focus Visible | Level AA | High-visibility focus indicators (`:focus-visible`) styled with 3px solid `#FFD54F` outlines. |
| | 2.5.5 Target Size | AAA / Best Practice | All touch targets (microphone button, send button, toggles) are >= 48x48 CSS pixels. |
| **3. Understandable** | 3.1.2 Language of Parts | Level AA | UI language dynamically declared (`lang="hi"`, `lang="en"`, `lang="mai"`). |
| | 3.2.4 Consistent ID | Level AA | National Helplines (`112`, `1070`, `1078`) and microphone trigger controls appear consistently in fixed locations. |
| **4. Robust** | 4.1.2 Name, Role, Value | Level A | Standard ARIA labels (`aria-label`, `aria-pressed`, `role="log"`) on dynamic controls. |
| | 4.1.3 Status Messages | Level AA | Dynamic emergency alert banner uses `role="alert" aria-live="assertive"`; conversation history uses `aria-live="polite"`. |

---

## 3. Assistive Modes for Vulnerable Citizens

### 3.1 High-Contrast Mode
Activated via the top accessibility bar or `body.high-contrast`. Renders deep black backgrounds (`#000000`) with high-contrast text (`#FFFFFF` and `#FFFF00`) and distinct border boundaries.

### 3.2 Large-Text Scaling Mode
Activated via `body.large-text`. Immediately elevates the base font size to 20px, scaling all conversational bubbles, emergency alerts, and helpline buttons proportionally.

### 3.3 Screen Reader Mode & ARIA Live Regions
Emergency alerts are broadcast assertively using `aria-live="assertive"`, interrupting non-critical audio output to announce urgent official warnings. Dynamic responses stream into `role="log" aria-live="polite"`.

### 3.4 Low-Literacy Voice Assistance
For citizens who struggle with written script:
- Primary interface is a large microphone button (`🎙️`) with clear visual feedback.
- Every message bubble provides a dedicated one-touch **"🔊 सुनें / Read Aloud"** button that speaks the response aloud using the integrated SachetSaarthi TTS engine or local browser speech synthesis.

### 3.5 Reduced Motion (`prefers-reduced-motion`)
Citizens sensitive to flashing or rapid movements have animations suppressed via `@media (prefers-reduced-motion: reduce)`, converting pulsating recording indicators into solid high-contrast borders.
