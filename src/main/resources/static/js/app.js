/**
 * The Interactive Medical Symptom Triage Assistant
 * Frontend Client Controller - Patient Chat Interface
 */

let currentSessionUuid = null;
let currentQuestionCount = 0;
const MAX_QUESTIONS = 3;

// DOM Elements
const chatMessages = document.getElementById('chatMessages');
const chatForm = document.getElementById('chatForm');
const messageInput = document.getElementById('messageInput');
const btnSend = document.getElementById('btnSend');
const typingIndicator = document.getElementById('typingIndicator');
const btnNewChat = document.getElementById('btnNewChat');
const btnCompleteEarly = document.getElementById('btnCompleteEarly');
const sessionUuidBadge = document.getElementById('sessionUuidBadge');
const sessionStatusBadge = document.getElementById('sessionStatusBadge');
const questionCounterText = document.getElementById('questionCounterText');
const emergencyBanner = document.getElementById('emergencyBanner');
const emergencyBannerText = document.getElementById('emergencyBannerText');

const patientNameInput = document.getElementById('patientNameInput');
const patientAgeInput = document.getElementById('patientAgeInput');
const patientGenderInput = document.getElementById('patientGenderInput');

const summaryModal = document.getElementById('summaryModal');
const summaryModalBody = document.getElementById('summaryModalBody');
const btnCloseModal = document.getElementById('btnCloseModal');
const btnPrintSummary = document.getElementById('btnPrintSummary');

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
  initializeTriageChat();
  setupEventListeners();
});

/**
 * Initializes or starts a fresh triage intake session with the backend.
 */
async function initializeTriageChat() {
  setLoadingState(true);
  try {
    const name = encodeURIComponent(patientNameInput.value || 'Anonymous Patient');
    const age = patientAgeInput.value || 30;
    const gender = encodeURIComponent(patientGenderInput.value || 'Other');

    const response = await fetch(`/api/chat/session/start?patientName=${name}&age=${age}&gender=${gender}`, {
      method: 'POST'
    });

    if (!response.ok) {
      throw new Error(`Failed to initialize session: ${response.statusText}`);
    }

    const sessionData = await response.json();
    currentSessionUuid = sessionData.sessionUuid;
    currentQuestionCount = sessionData.questionCount || 0;

    // Update UI headers
    sessionUuidBadge.textContent = currentSessionUuid;
    sessionStatusBadge.textContent = 'Intake In Progress';
    sessionStatusBadge.style.color = 'var(--text-main)';
    emergencyBanner.style.display = 'none';

    updateQuestionTracker(currentQuestionCount);

    // Clear messages and render initial welcome message
    chatMessages.innerHTML = '';
    if (sessionData.messages && sessionData.messages.length > 0) {
      sessionData.messages.forEach(msg => {
        appendMessage(msg.sender, msg.content, msg.timestamp, msg.question, msg.questionNumber);
      });
    }

    btnCompleteEarly.style.display = 'none';
    messageInput.disabled = false;
    btnSend.disabled = false;
    messageInput.focus();

  } catch (error) {
    console.error('Initialization error:', error);
    appendSystemNotice('Unable to connect to the triage backend. Please verify that the Spring Boot server is running on port 8080.');
  } finally {
    setLoadingState(false);
  }
}

/**
 * Submits the patient message to the backend REST API.
 */
async function handleSendMessage(e) {
  if (e) e.preventDefault();

  const userText = messageInput.value.trim();
  if (!userText || !currentSessionUuid) return;

  // Append patient bubble immediately
  appendMessage('PATIENT', userText, new Date().toISOString(), false, 0);
  messageInput.value = '';
  btnCompleteEarly.style.display = 'inline-flex';

  // Show typing indicator
  showTyping(true);
  btnSend.disabled = true;

  try {
    const payload = {
      sessionUuid: currentSessionUuid,
      message: userText,
      patientName: patientNameInput.value || 'Anonymous Patient',
      patientAge: parseInt(patientAgeInput.value) || null,
      patientGender: patientGenderInput.value || null
    };

    const response = await fetch('/api/chat/message', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (!response.ok) {
      throw new Error(`Server returned error: ${response.status}`);
    }

    const result = await response.json();

    showTyping(false);

    // Render AI message bubble
    const isEmergency = result.emergencyDetected;
    appendMessage('AI', result.aiMessage, new Date().toISOString(), result.question, result.questionCount, isEmergency);

    // Update Question progress
    currentQuestionCount = result.questionCount || 0;
    updateQuestionTracker(currentQuestionCount);

    if (isEmergency) {
      // Emergency warning signs detected
      emergencyBanner.style.display = 'flex';
      emergencyBannerText.textContent = `CRITICAL ALERT: Emergency red flag detected (${result.emergencyNotice || 'High Risk'}). Seek emergency care immediately!`;
      sessionStatusBadge.textContent = 'Emergency Triggered';
      sessionStatusBadge.style.color = '#dc2626';
      sessionStatusBadge.style.fontWeight = 'bold';
      messageInput.disabled = true;
      btnSend.disabled = true;
      btnCompleteEarly.style.display = 'none';

      if (result.summary) {
        setTimeout(() => displaySummaryModal(result.summary), 1200);
      }
      return;
    }

    if (result.intakeCompleted) {
      sessionStatusBadge.textContent = 'Intake Completed';
      sessionStatusBadge.style.color = 'var(--secondary-color)';
      btnCompleteEarly.textContent = '📋 View Completed Summary';

      if (result.summary) {
        setTimeout(() => displaySummaryModal(result.summary), 1000);
      }
    }

  } catch (error) {
    showTyping(false);
    console.error('Error sending message:', error);
    appendSystemNotice('An error occurred communicating with the AI triage assistant. Please try again or notify staff.');
  } finally {
    btnSend.disabled = false;
    messageInput.focus();
  }
}

/**
 * Manually concludes the intake session early if patient doesn't want to answer more questions.
 */
async function handleCompleteEarly() {
  if (!currentSessionUuid) return;

  setLoadingState(true);
  try {
    const response = await fetch(`/api/chat/session/${currentSessionUuid}/complete`, {
      method: 'POST'
    });

    if (!response.ok) throw new Error('Failed to complete session');

    const result = await response.json();
    appendMessage('AI', result.aiMessage, new Date().toISOString(), false, 0);

    sessionStatusBadge.textContent = 'Intake Completed';
    sessionStatusBadge.style.color = 'var(--secondary-color)';

    if (result.summary) {
      displaySummaryModal(result.summary);
    }

  } catch (error) {
    console.error('Error completing intake:', error);
  } finally {
    setLoadingState(false);
  }
}

/**
 * Appends a chat bubble to the UI.
 */
function appendMessage(sender, text, timestamp, isQuestion, questionNumber, isEmergency = false) {
  const row = document.createElement('div');
  const isAi = (sender === 'AI' || sender === 'SYSTEM');
  row.className = `message-row ${isAi ? 'ai' : 'patient'}`;

  const timeFormatted = formatTime(timestamp);

  let questionPill = '';
  if (isAi && isQuestion && questionNumber > 0) {
    questionPill = `<div class="question-badge">Clarifying Question ${questionNumber} of ${MAX_QUESTIONS}</div>`;
  }

  const avatarChar = isAi ? '🩺' : '👤';

  row.innerHTML = `
    <div class="avatar ${isAi ? 'ai' : 'patient'}">${avatarChar}</div>
    <div class="message-content">
      ${questionPill}
      <div class="bubble ${isEmergency ? 'emergency-bubble' : ''}">
        ${formatMarkdown(text)}
      </div>
      <span class="timestamp">${timeFormatted}</span>
    </div>
  `;

  chatMessages.appendChild(row);
  scrollToBottom();
}

/**
 * Appends a system error or warning notification directly in the chat window.
 */
function appendSystemNotice(text) {
  const notice = document.createElement('div');
  notice.style.padding = '0.75rem 1rem';
  notice.style.margin = '0.5rem auto';
  notice.style.maxWidth = '90%';
  notice.style.backgroundColor = '#fffbeb';
  notice.style.border = '1px solid #fef3c7';
  notice.style.color = '#92400e';
  notice.style.borderRadius = '8px';
  notice.style.fontSize = '0.82rem';
  notice.style.textAlign = 'center';
  notice.innerHTML = `⚠️ ${text}`;
  chatMessages.appendChild(notice);
  scrollToBottom();
}

/**
 * Updates the 3-question progress indicator dots.
 */
function updateQuestionTracker(count) {
  questionCounterText.textContent = `${Math.min(count, MAX_QUESTIONS)} / ${MAX_QUESTIONS}`;

  const dots = [document.getElementById('dot1'), document.getElementById('dot2'), document.getElementById('dot3')];
  dots.forEach((dot, index) => {
    if (dot) {
      dot.className = 'step-dot';
      if (index < count) {
        dot.classList.add('completed');
      } else if (index === count && count < MAX_QUESTIONS) {
        dot.classList.add('active');
      }
    }
  });
}

/**
 * Renders the structured clinical summary inside the patient modal dialog.
 */
function displaySummaryModal(summary) {
  if (!summary) return;

  const priorityClass = `priority-${summary.suggestedPriority || 'STANDARD'}`;

  summaryModalBody.innerHTML = `
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.5rem;">
      <span style="font-size: 0.8rem; color: #64748b; font-family: monospace;">Session: ${summary.sessionUuid || currentSessionUuid}</span>
      <span class="priority-pill ${priorityClass}">Priority: ${summary.suggestedPriority || 'STANDARD'}</span>
    </div>

    <div class="summary-section">
      <div class="summary-label">Reported Chief Complaints & Symptoms</div>
      <div class="summary-val">${escapeHtml(summary.primarySymptoms || 'None stated')}</div>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem;">
      <div class="summary-section">
        <div class="summary-label">Duration</div>
        <div class="summary-val">${escapeHtml(summary.symptomDuration || 'Not stated')}</div>
      </div>
      <div class="summary-section">
        <div class="summary-label">Reported Severity</div>
        <div class="summary-val">${escapeHtml(summary.severityLevel || 'Not rated')}</div>
      </div>
    </div>

    <div class="summary-section">
      <div class="summary-label">Associated Symptoms</div>
      <div class="summary-val">${escapeHtml(summary.associatedSymptoms || 'None reported')}</div>
    </div>

    <div class="summary-section">
      <div class="summary-label">Clarifying Intake Q&A</div>
      <div class="summary-val" style="white-space: pre-line; font-size: 0.85rem;">${escapeHtml(summary.followUpAnswers || 'Standard triage answers recorded.')}</div>
    </div>

    <!-- Recommended Medical Specialist Consultation -->
    <div class="summary-section specialist-box">
      <div class="summary-label" style="color: #047857; font-weight: 800;">👨‍⚕️ Recommended Medical Specialist to Consult</div>
      <div class="specialist-title">
        <span class="specialist-badge">🩺 ${escapeHtml(summary.recommendedSpecialist || 'General Physician (Internal Medicine)')}</span>
      </div>
      <div class="specialist-reason" style="margin-top: 6px; font-size: 0.88rem; color: #064e3b; line-height: 1.45;">
        <strong>Referral Reason:</strong> ${escapeHtml(summary.specialistReason || 'Consultation recommended based on reported clinical symptoms.')}
      </div>
    </div>

    <div class="summary-section" style="border-left: 4px solid #0284c7;">
      <div class="summary-label">Safety & Clinic Guidance</div>
      <div class="summary-val" style="font-size: 0.85rem;">${escapeHtml(summary.safetyGuidance || 'Standard pre-visit instructions.')}</div>
    </div>
  `;

  summaryModal.style.display = 'flex';
}

function showTyping(show) {
  typingIndicator.style.display = show ? 'flex' : 'none';
  if (show) scrollToBottom();
}

function scrollToBottom() {
  chatMessages.scrollTop = chatMessages.scrollHeight;
}

function formatTime(isoString) {
  try {
    const date = isoString ? new Date(isoString) : new Date();
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  } catch (e) {
    return '';
  }
}

function formatMarkdown(text) {
  if (!text) return '';
  // Basic safe markdown parser for bold, italics, linebreaks
  let sanitized = escapeHtml(text);
  sanitized = sanitized.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
  sanitized = sanitized.replace(/\*(.*?)\*/g, '<em>$1</em>');
  sanitized = sanitized.replace(/\n/g, '<br>');
  return sanitized;
}

function escapeHtml(string) {
  if (!string) return '';
  return String(string)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

function setLoadingState(loading) {
  btnSend.disabled = loading;
  if (loading) {
    btnNewChat.style.opacity = '0.5';
  } else {
    btnNewChat.style.opacity = '1';
  }
}

function setupEventListeners() {
  chatForm.addEventListener('submit', handleSendMessage);
  btnNewChat.addEventListener('click', initializeTriageChat);
  btnCompleteEarly.addEventListener('click', handleCompleteEarly);

  btnCloseModal.addEventListener('click', () => {
    summaryModal.style.display = 'none';
  });

  btnPrintSummary.addEventListener('click', () => {
    window.print();
  });

  // Quick symptom suggestion chips
  document.querySelectorAll('.chip').forEach(chip => {
    chip.addEventListener('click', () => {
      const text = chip.getAttribute('data-text');
      if (text) {
        messageInput.value = text;
        messageInput.focus();
      }
    });
  });

  // Close modal on click outside
  window.addEventListener('click', (e) => {
    if (e.target === summaryModal) {
      summaryModal.style.display = 'none';
    }
  });
}
