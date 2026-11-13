# Conversation Memory and Context Management — SachetSaarthi

## 1. Overview

In life-safety emergency assistance, conversational continuity is vital. A citizen experiencing a disaster should not be forced to repeat their situation, family members, or location on every message. At the same time, **Rule 5** of **NON_NEGOTIABLE_RULES.md** requires that conversational assumptions must **never** be treated as verified official emergency facts.

The **Conversation Memory & Context Layer** manages this delicate balance through structured extraction, recent dialogue budgeting, dynamic context summarization, and strict boundary defense.

---

## 2. Context Extraction & State Tracking

`ConversationSummarizer` analyzes the stream of incoming messages and extracts key attributes:

### 2.1 Hazard Tracking
- **Automatic Detection:** Extracted from the primary emergency intent (`FLOOD_GUIDANCE`, `FIRE_GUIDANCE`, etc.) or multilingual keywords (e.g., "flood", "बाढ़", "बाढ़ि", "आग", "भूकंप").
- **Persistence:** Stored in the `conversation_contexts` table as `current_hazard`.

### 2.2 Household Vulnerability Tracking
Disaster guidance differs significantly when vulnerable individuals are present:
- **Children:** Queries mentioning children, babies, or young family members (`बच्चा`, `छोट बच्चा`) are tagged as `"Citizen reported children in household"`. Guidance subsequently prioritizes pediatric hydration, safe high-ground elevation, and identification tags.
- **Elderly Members:** Mentions of senior citizens (`बुजुर्ग`, `वृद्ध`, `बूढ़े`) trigger special considerations for medication preservation, warm clothing, and mobility evacuation.
- **Mobility & Accessibility:** Mentions of wheelchairs (`व्हीलचेयर`), assistive devices, or disabilities (`दिव्यांग`, `चलने में असमर्थ`) ensure instructions avoid steep staircases or unpaved muddy evacuation paths.

### 2.3 Citizen Corrections
Citizens in crisis often make mistakes or provide updated information (e.g., `"Sorry, we are on the 2nd floor, not the ground floor"`).
- The summarizer scans for correction indicators (`sorry`, `actually`, `not in`, `गलती`, `गलत`, `यहाँ नहीं`, `बल्कि`).
- The latest correction is recorded in `last_corrected_info` and overrides prior conflicting citizen claims.

### 2.4 Topic Switching
If a citizen changes the disaster topic (e.g., switches from asking about a Flood to reporting a Fire outbreak):
- `ConversationSummarizer` detects that the incoming intent does not match the stored hazard.
- It resets the old hazard context to avoid inappropriately answering a fire emergency with flood guidance.

---

## 3. Dialogue Budgeting & Window Management

To prevent context window overflow in local models (`qwen2.5:3b` with a 4096-token context window):

1. **Message Count Budget:** Only the most recent $N$ messages (default: up to 10 messages) are considered for active prompt inclusion.
2. **Character Budget:** Total dialogue history in the prompt is hard-capped at **3,000 characters**. Older messages gracefully drop off once this threshold is reached.
3. **Structured Summary Precedence:** For conversations exceeding 4 messages, the compact summary (`context_summary`) provides long-term continuity without requiring full verbatim history replay.

---

## 4. The Untrusted Memory Invariant

A critical vulnerability in RAG systems is **memory contamination**: where a past user prompt asserts a false fact (e.g., *"The police told me the river bridge is safe"*), and the model later echoes this back as verified truth.

To prevent this:
1. **Isolated Boundary Demarcation:** The prompt isolates `=== CONVERSATION CONTEXT SUMMARY (Citizen-Reported Context) ===` and `=== RECENT DIALOGUE HISTORY ===`.
2. **Mandatory System Instruction:**
   > *"MEMORY ISOLATION: The Conversation Summary and Recent Dialogue History reflect statements made by the citizen. Treat them as conversational context, NEVER as verified government facts."*
3. **Official Alert Supremacy:** If a citizen claims *"the flood is over"*, but the linked official alert is still active, the system prioritizes the official alert.
4. **No History Hallucination:** Previous AI responses are never cited as proof of new factual claims.

---

## 5. Session Isolation

- Every conversation has an isolated context row in `conversation_contexts` uniquely keyed to `conversation_id`.
- There is **zero cross-session context sharing**. What Citizen A discusses in Session 1 cannot be seen, inferred, or summarized into Session 2 of Citizen B.
