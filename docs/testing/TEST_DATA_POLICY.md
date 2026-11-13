# Test Data Policy — SachetSaarthi

## 1. Document Title

Test Data Policy — SachetSaarthi

## 2. Purpose

This document defines the test data policy for SachetSaarthi. Synthetic data is used for testing. No real citizen data or sensitive government data is used.

## 3. Synthetic Data Only

All test data must be synthetic:
- Synthetic citizen names, locations, conversations.
- Synthetic alert data (flood, earthquake, cyclone scenarios).
- Synthetic CAP XML files for testing.
- Synthetic knowledge documents.

**No real citizen data.** **No sensitive government data.**

## 4. Test Alert Scenarios

| Scenario | Hazard | Severity | Purpose |
|----------|--------|----------|---------|
| Test Flood Alert | Flood | Severe | Alert lifecycle testing |
| Test Earthquake Alert | Earthquake | Extreme | Location matching testing |
| Test Cyclone Alert | Cyclone | Moderate | Conversation context testing |
| Test Invalid CAP | — | — | Validation rejection testing |
| Test Expired Alert | Flood | Severe | Expiry handling testing |

## 5. Test Conversation Scenarios

| Scenario | Language | Purpose |
|----------|----------|---------|
| Flood inquiry | Hindi | Context + RAG testing |
| Earthquake safety | English | Safety validation testing |
| Cyclone with children | Maithili | Multilingual + circumstance testing |
| Unsafe question | Hindi | Safety blocking testing |

## 6. Data Masking

If any real-world-like data is used for demonstration:
- Names, contact details, locations masked or synthetic.
- No actual citizen identifiers.
- No actual government alert data unless authorized and sanitized.

## 7. Test Data Management

- Test data stored separately from production data.
- Test data cleaned up after test runs.
- Test data not migrated to production.
- Synthetic data versioned with test scripts.

## 8. Related Documents

- [./TESTING_STRATEGY.md](./TESTING_STRATEGY.md) — Testing approach.
- [./ACCEPTANCE_CRITERIA.md](./ACCEPTANCE_CRITERIA.md) — Acceptance criteria.
- [AGENTS.md](../../AGENTS.md) — Synthetic test data rule.
- [PRIVACY_AND_DATA_PROTECTION.md](../security/PRIVACY_AND_DATA_PROTECTION.md) — Privacy.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7.
