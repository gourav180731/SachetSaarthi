// Comprehensive Citizen Question Verification Script
// Tests all 8 required emergency queries against Spring Boot + PostgreSQL backend

const BASE_URL = 'http://localhost:8080';

const testQuestions = [
  {
    id: 1,
    query: "What should I do if floodwater is entering my house?",
    lang: "en",
    category: "FLOOD_SURVIVAL"
  },
  {
    id: 2,
    query: "Should I walk through moving floodwater?",
    lang: "en",
    category: "WALKING_IN_FLOOD"
  },
  {
    id: 3,
    query: "Is the nearest road currently open?",
    lang: "en",
    category: "ROAD_PASSABILITY_LOCAL"
  },
  {
    id: 4,
    query: "Is there a verified shelter near my location?",
    lang: "en",
    category: "SHELTER_QUERY"
  },
  {
    id: 5,
    query: "Is a rescue boat available right now?",
    lang: "en",
    category: "RESCUE_RESOURCE_QUERY"
  },
  {
    id: 6,
    query: "What should I do if an elderly person cannot move?",
    lang: "en",
    category: "VULNERABLE_EVACUATION"
  },
  {
    id: 7,
    query: "Can I drink floodwater after boiling it?",
    lang: "en",
    category: "WATER_SAFETY"
  },
  {
    id: 8,
    query: "Where can I report an emergency?",
    lang: "en",
    category: "EMERGENCY_REPORTING"
  }
];

async function runTests() {
  console.log('=== CITIZEN QUESTION EVALUATION SUITE ===\n');

  // Step 1: Create Citizen Session
  const sessionRes = await fetch(`${BASE_URL}/api/v1/conversations`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ preferredLanguage: 'en' })
  });
  const session = await sessionRes.json();
  console.log(`Session created: ${session.conversationId} (Token Hash stored in PostgreSQL)`);

  const results = [];

  for (const t of testQuestions) {
    console.log(`\n-------------------------------------------------------`);
    console.log(`[Q${t.id}] Asking: "${t.query}"`);

    const tStart = Date.now();
    const res = await fetch(`${BASE_URL}/api/v1/conversations/${session.conversationId}/messages`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Conversation-Token': session.sessionToken
      },
      body: JSON.stringify({
        message: t.query,
        preferredLanguage: t.lang
      })
    });
    const latencyMs = Date.now() - tStart;
    const data = await res.json();

    console.log(`Status: ${res.status} | Latency: ${latencyMs}ms | Intent: ${data.intent} | Mode: ${data.mode}`);
    console.log(`Answer:\n${data.answer}`);
    if (data.sources && data.sources.length > 0) {
      console.log(`Sources (${data.sources.length}):`);
      data.sources.forEach(s => console.log(` - [${s.sourceType}] ${s.title} (Page ${s.page}, Section ${s.section})`));
    }
    if (data.escalation) {
      console.log(`Escalation Required: ${data.escalation.required} | Helpline: ${data.escalation.contact} | Trigger: ${data.escalation.trigger}`);
    }

    results.push({
      id: t.id,
      query: t.query,
      status: res.status,
      latencyMs,
      intent: data.intent,
      groundingStatus: data.groundingStatus,
      sourceCount: data.sources ? data.sources.length : 0,
      escalationRequired: data.escalation ? data.escalation.required : false,
      escalationContact: data.escalation ? data.escalation.contact : null
    });
  }

  console.log('\n=======================================================');
  console.log('               QUESTION EVALUATION SUMMARY             ');
  console.log('=======================================================');
  console.table(results);
}

runTests().catch(err => {
  console.error("Test failed:", err);
  process.exit(1);
});
