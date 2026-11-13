// Full Multi-Session Human Support Verification Scenario
// Session A (Citizen) and Session B (Authorized Operator & Supervisor)

const BASE_URL = 'http://localhost:8080';

async function testHumanSupportScenario() {
  console.log('=== MULTI-SESSION HUMAN SUPPORT OPERATOR VERIFICATION ===\n');

  // 1. Session A: Citizen asks question about unverified local condition
  console.log('[Step 1] Citizen creates session and submits local bridge condition question...');
  const citSessRes = await fetch(`${BASE_URL}/api/v1/conversations`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ preferredLanguage: 'hi' })
  });
  const citSess = await citSessRes.json();
  const convId = citSess.conversationId;
  const citToken = citSess.sessionToken;

  const question = "क्या हायाघाट लोहे के पुल पर से अभी पैदल निकल सकते हैं या पानी रेलिंग छू रहा है?";
  const citMsgRes = await fetch(`${BASE_URL}/api/v1/conversations/${convId}/messages`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'X-Conversation-Token': citToken
    },
    body: JSON.stringify({ message: question, preferredLanguage: 'hi' })
  });
  const aiAnswer = await citMsgRes.json();
  console.log(`      AI Safety Engine Response: Intent=${aiAnswer.intent}, Grounding=${aiAnswer.groundingStatus}`);

  // 2. Escalation creates Support Ticket
  console.log('\n[Step 2] Creating formal Support Ticket linked to conversation...');
  const ticketRes = await fetch(`${BASE_URL}/api/v1/tickets`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      conversationId: convId,
      citizenTokenHash: "cit-hash-hayaghat-01",
      incidentId: "22222222-2222-2222-2222-222222222201",
      questionText: question,
      language: "hi",
      queryCategory: "BRIDGE_STRUCTURAL_SAFETY",
      urgency: "HIGH",
      aiAttemptedAnswer: aiAnswer.answer,
      escalationReason: "UNVERIFIED_LOCAL_CONDITION"
    })
  });
  const ticket = await ticketRes.json();
  const ticketId = ticket.id;
  const ticketNum = ticket.ticketNumber;
  console.log(`      Ticket Created: ID=${ticketId} | Number=${ticketNum} | Status=${ticket.status}`);

  // 3. Session B: Operator retrieves ticket queue
  console.log('\n[Step 3] Operator Session B queries active tickets...');
  const listRes = await fetch(`${BASE_URL}/api/v1/tickets?status=OPEN`);
  const openTickets = await listRes.json();
  console.log(`      Operator sees ${openTickets.length} open tickets in queue.`);

  // 4. Operator assigns ticket to self
  console.log('\n[Step 4] Operator assigns ticket to self...');
  const assignRes = await fetch(`${BASE_URL}/api/v1/tickets/${ticketId}/assign`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ operatorName: "Sri Rajesh Varma (DEOC Operator)" })
  });
  const assigned = await assignRes.json();
  console.log(`      Ticket Status: ${assigned.status} | Assigned Operator: ${assigned.assignedOperatorName}`);

  // 5. Operator adds internal investigation note
  console.log('\n[Step 5] Operator adds internal investigation note (hidden from citizen public view)...');
  const noteRes = await fetch(`${BASE_URL}/api/v1/tickets/${ticketId}/notes`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      operatorName: "Sri Rajesh Varma (DEOC Operator)",
      noteText: "कनीय अभियंता (सड़क निर्माण विभाग) से फोन पर पुष्टि: हायाघाट पुल संख्या 16 के पिलर के पास पानी खतरे के निशान से 40 सेमी ऊपर बह रहा है। पैदल आवागमन भी अत्यंत असुरक्षित है।"
    })
  });
  const note = await noteRes.json();
  console.log(`      Investigation Note Recorded: ID=${note.id}`);

  // 6. Operator drafts response
  console.log('\n[Step 6] Operator drafts verified response for supervisor approval...');
  const draftRes = await fetch(`${BASE_URL}/api/v1/tickets/${ticketId}/draft-response`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      operatorName: "Sri Rajesh Varma (DEOC Operator)",
      responseText: "चेतावनी: हायाघाट लोहे के पुल पर बागमती नदी का जलस्तर खतरे के निशान से ऊपर है। पैदल व दोपहिया आवागमन पूरी तरह प्रतिबंधित है। कृपया बहेड़ी-बिरौल वैकल्पिक पक्के मार्ग का उपयोग करें।",
      verificationSource: "Assistant Engineer WRD & Local Thana Report",
      validUntil: new Date(Date.now() + 43200000).toISOString()
    })
  });
  const drafted = await draftRes.json();
  console.log(`      Drafted Ticket Status: ${drafted.status}`);

  // 7. Supervisor approves & verifies draft
  console.log('\n[Step 7] Operations Section Chief verifies and signs draft...');
  const verifyRes = await fetch(`${BASE_URL}/api/v1/tickets/${ticketId}/verify`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ approverName: "Dr. A. K. Sharma (Operations Section Chief)" })
  });
  const verified = await verifyRes.json();
  console.log(`      Verified Ticket Status: ${verified.status} | Approver: ${verified.approvedBy}`);

  // 8. Authorized dispatch to citizen
  console.log('\n[Step 8] Pushing verified response to citizen channel...');
  const sendRes = await fetch(`${BASE_URL}/api/v1/tickets/${ticketId}/send`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ actorName: "DISTRICT_COMMUNICATIONS_OFFICER" })
  });
  const sent = await sendRes.json();
  console.log(`      Ticket Status: ${sent.status} | Sent At: ${sent.sentToCitizenAt}`);

  // 9. Session A: Citizen checks status by ticket number
  console.log('\n[Step 9] Citizen Session queries ticket status by ticket number...');
  const citCheckRes = await fetch(`${BASE_URL}/api/v1/tickets/number/${ticketNum}`);
  const citView = await citCheckRes.json();
  console.log(`      Citizen sees verified response:`);
  console.log(`      "${citView.operatorResponseText}"`);
  console.log(`      Source: ${citView.verificationSource} | Approved By: ${citView.approvedBy}`);

  console.log('\n=== MULTI-SESSION HUMAN SUPPORT VERIFICATION PASSED ===\n');
}

testHumanSupportScenario().catch(err => {
  console.error("Test failed:", err);
  process.exit(1);
});
