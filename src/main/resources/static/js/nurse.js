/**
 * The Interactive Medical Symptom Triage Assistant
 * Frontend Client Controller - Nurse Triage Dashboard
 */

let activeSessions = [];
let currentSelectedSession = null;

// DOM Elements
const sessionsTableBody = document.getElementById('sessionsTableBody');
const searchInput = document.getElementById('searchInput');
const filterReviewStatus = document.getElementById('filterReviewStatus');
const filterPriority = document.getElementById('filterPriority');
const btnResetFilters = document.getElementById('btnResetFilters');
const btnRefresh = document.getElementById('btnRefresh');

const statTotal = document.getElementById('statTotal');
const statPending = document.getElementById('statPending');
const statReviewed = document.getElementById('statReviewed');
const statEmergency = document.getElementById('statEmergency');

// Modal Elements
const nurseReviewModal = document.getElementById('nurseReviewModal');
const modalPatientTitle = document.getElementById('modalPatientTitle');
const modalSummaryContent = document.getElementById('modalSummaryContent');
const modalTranscriptBox = document.getElementById('modalTranscriptBox');
const modalReviewStatusSelect = document.getElementById('modalReviewStatusSelect');
const modalReviewedByInput = document.getElementById('modalReviewedByInput');
const modalNurseNotesTextarea = document.getElementById('modalNurseNotesTextarea');
const btnSaveNurseReview = document.getElementById('btnSaveNurseReview');
const btnCloseNurseModal = document.getElementById('btnCloseNurseModal');
const btnCloseFooter = document.getElementById('btnCloseFooter');
const btnPrintDossier = document.getElementById('btnPrintDossier');

// Initialize on load
document.addEventListener('DOMContentLoaded', () => {
  loadDashboardData();
  setupEventListeners();
});

/**
 * Loads KPI stats and patient session records from the backend.
 */
async function loadDashboardData() {
  await Promise.all([
    fetchStats(),
    fetchSessions()
  ]);
}

/**
 * Fetches aggregated triage dashboard statistics.
 */
async function fetchStats() {
  try {
    const res = await fetch('/api/nurse/stats');
    if (!res.ok) throw new Error('Failed to load stats');
    const stats = await res.json();

    statTotal.textContent = stats.totalSessions;
    statPending.textContent = stats.pendingReviews;
    statReviewed.textContent = stats.completedReviews;
    statEmergency.textContent = stats.emergencyCount;
  } catch (err) {
    console.error('Error loading stats:', err);
  }
}

/**
 * Fetches filtered triage sessions from the backend API.
 */
async function fetchSessions() {
  try {
    const keyword = encodeURIComponent(searchInput.value.trim());
    const reviewStatus = encodeURIComponent(filterReviewStatus.value);
    const priority = encodeURIComponent(filterPriority.value);

    let url = `/api/nurse/sessions?`;
    if (keyword) url += `keyword=${keyword}&`;
    if (reviewStatus) url += `reviewStatus=${reviewStatus}&`;
    if (priority) url += `priority=${priority}&`;

    const res = await fetch(url);
    if (!res.ok) throw new Error('Failed to fetch sessions');

    activeSessions = await res.json();
    renderSessionsTable(activeSessions);
  } catch (err) {
    console.error('Error fetching sessions:', err);
    sessionsTableBody.innerHTML = `
      <tr>
        <td colspan="7" class="empty-state">
          <div class="empty-icon">⚠️</div>
          <p>Failed to load patient sessions. Verify backend connectivity.</p>
        </td>
      </tr>
    `;
  }
}

/**
 * Renders the patient triage sessions in the dashboard table.
 */
function renderSessionsTable(sessions) {
  if (!sessions || sessions.length === 0) {
    sessionsTableBody.innerHTML = `
      <tr>
        <td colspan="7" class="empty-state">
          <div class="empty-icon">📂</div>
          <p>No patient triage sessions match your filter criteria.</p>
        </td>
      </tr>
    `;
    return;
  }

  sessionsTableBody.innerHTML = sessions.map(session => {
    const summary = session.summary || {};
    const chiefComplaint = summary.primarySymptoms || 'Intake in progress...';
    const reviewStatus = summary.nurseReviewStatus || 'Pending Review';
    const isReviewed = reviewStatus.toLowerCase() === 'reviewed';

    const priority = session.triagePriority || 'STANDARD';
    const priorityBadgeClass = `badge-${priority.toLowerCase()}`;

    const dateFormatted = formatDateTime(session.createdAt);
    const patientDemographics = `${session.patientAge || 'Age N/A'} yrs • ${session.patientGender || 'Unspecified'}`;

    return `
      <tr>
        <td>
          <a href="#" class="session-link" onclick="openSessionDetails('${session.sessionUuid}'); return false;">
            ${session.sessionUuid}
          </a>
          <div style="font-size: 0.72rem; color: #94a3b8; margin-top: 2px;">${dateFormatted}</div>
        </td>
        <td>
          <div class="patient-info-cell">
            <span class="patient-name-text">${escapeHtml(session.patientName || 'Anonymous Patient')}</span>
            <span class="patient-demographics-text">${patientDemographics}</span>
          </div>
        </td>
        <td>
          <div class="symptom-preview-text" title="${escapeHtml(chiefComplaint)}">
            ${escapeHtml(chiefComplaint)}
          </div>
          <div style="font-size: 0.73rem; color: #059669; font-weight: 600; margin-top: 3px;">
            👨‍⚕️ Specialist: ${escapeHtml(summary.recommendedSpecialist || 'General Physician')}
          </div>
        </td>
        <td>
          <span class="badge ${priorityBadgeClass}">
            ${session.emergencyFlag ? '🚨 ' : ''}${priority}
          </span>
        </td>
        <td>
          <span style="font-size: 0.82rem; font-weight: 500;">
            ${session.emergencyFlag ? '<span style="color:#dc2626; font-weight:700;">Emergency Stop</span>' : session.questionCount + ' / 3 Questions'}
          </span>
        </td>
        <td>
          <span class="badge ${isReviewed ? 'badge-reviewed' : 'badge-pending'}">
            ${isReviewed ? '✓ Reviewed' : '⏳ Pending Review'}
          </span>
        </td>
        <td style="text-align: right;">
          <button class="btn btn-primary btn-sm" onclick="openSessionDetails('${session.sessionUuid}')">
            <span>Dossier</span> ➔
          </button>
        </td>
      </tr>
    `;
  }).join('');
}

/**
 * Opens the comprehensive clinical review dossier modal for a specific session.
 */
async function openSessionDetails(sessionUuid) {
  try {
    const res = await fetch(`/api/nurse/sessions/${sessionUuid}`);
    if (!res.ok) throw new Error('Failed to load session details');

    currentSelectedSession = await res.json();
    populateModalData(currentSelectedSession);
    nurseReviewModal.style.display = 'flex';
  } catch (err) {
    console.error('Error loading session details:', err);
    alert('Unable to load session details.');
  }
}

/**
 * Fills modal fields with structured summary, conversation transcript, and nurse inputs.
 */
function populateModalData(session) {
  modalPatientTitle.textContent = `Patient Triage File: ${session.patientName} (${session.sessionUuid})`;

  const summary = session.summary || {};
  const isEmergency = session.emergencyFlag || session.triagePriority === 'EMERGENCY';

  // Render Structured Summary Tab
  modalSummaryContent.innerHTML = `
    ${isEmergency ? `
      <div style="background-color: #fee2e2; border: 1px solid #f87171; color: #dc2626; padding: 0.75rem 1rem; border-radius: 8px; margin-bottom: 1rem; font-weight: 600;">
        🚨 EMERGENCY PROTOCOL TRIGGERED: Life-threatening red flags were identified during patient intake.
      </div>
    ` : ''}

    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.75rem;">
      <span style="font-size: 0.85rem; color: #64748b;">
        Patient: <strong>${escapeHtml(session.patientName)}</strong> • ${session.patientAge || 'N/A'} yrs • ${session.patientGender || 'Unspecified'}
      </span>
      <span class="badge badge-${(session.triagePriority || 'STANDARD').toLowerCase()}">
        Priority: ${session.triagePriority}
      </span>
    </div>

    <div style="display: grid; grid-template-columns: 2fr 1fr; gap: 0.75rem; margin-bottom: 0.75rem;">
      <div class="summary-section">
        <div class="summary-label">Primary Chief Complaints</div>
        <div class="summary-val">${escapeHtml(summary.primarySymptoms || 'None recorded')}</div>
      </div>
      <div class="summary-section">
        <div class="summary-label">Reported Severity</div>
        <div class="summary-val">${escapeHtml(summary.severityLevel || 'Not rated')}</div>
      </div>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; margin-bottom: 0.75rem;">
      <div class="summary-section">
        <div class="summary-label">Symptom Duration</div>
        <div class="summary-val">${escapeHtml(summary.symptomDuration || 'Not specified')}</div>
      </div>
      <div class="summary-section">
        <div class="summary-label">Associated Symptoms</div>
        <div class="summary-val">${escapeHtml(summary.associatedSymptoms || 'None reported')}</div>
      </div>
    </div>

    <div class="summary-section" style="margin-bottom: 0.75rem;">
      <div class="summary-label">Clarifying Intake Q&A Breakdown</div>
      <div class="summary-val" style="white-space: pre-line; font-size: 0.85rem;">
        ${escapeHtml(summary.followUpAnswers || 'No clarifying questions answered.')}
      </div>
    </div>

    <!-- Recommended Specialist Consultation -->
    <div class="summary-section specialist-box" style="margin-bottom: 0.75rem; border: 1.5px solid #10b981; background: #f0fdf4;">
      <div class="summary-label" style="color: #047857; font-weight: 800;">👨‍⚕️ Recommended Medical Specialist Consultation</div>
      <div style="margin: 4px 0;">
        <span class="badge" style="background-color: #059669; color: #ffffff; font-size: 0.9rem; padding: 0.35rem 0.8rem; border-radius: 20px;">
          🩺 ${escapeHtml(summary.recommendedSpecialist || 'General Physician (Internal Medicine)')}
        </span>
      </div>
      <div style="margin-top: 6px; font-size: 0.85rem; color: #064e3b; line-height: 1.45;">
        <strong>Clinical Referral Rationale:</strong> ${escapeHtml(summary.specialistReason || 'Primary clinical evaluation to assess symptoms and coordinate targeted care.')}
      </div>
    </div>

    <div class="summary-section" style="margin-bottom: 0.75rem;">
      <div class="summary-label">Clinical Observations & Missing Items for Exam</div>
      <div class="summary-val" style="font-size: 0.85rem;">${escapeHtml(summary.missingInformation || 'None noted')}</div>
    </div>

    <div class="summary-section" style="border-left: 4px solid #0284c7;">
      <div class="summary-label">Patient Safety Guidance Provided</div>
      <div class="summary-val" style="font-size: 0.85rem;">${escapeHtml(summary.safetyGuidance || 'Standard pre-visit instructions.')}</div>
    </div>
  `;

  // Render Full Transcript Tab
  if (session.messages && session.messages.length > 0) {
    modalTranscriptBox.innerHTML = session.messages.map(msg => {
      const isAi = (msg.sender === 'AI' || msg.sender === 'SYSTEM');
      const timeStr = formatDateTime(msg.timestamp);
      return `
        <div class="transcript-message ${isAi ? 'ai' : 'patient'}">
          <div class="transcript-header">
            <span>${isAi ? '🩺 Assistant (AI)' : '👤 Patient (' + escapeHtml(session.patientName) + ')'}</span>
            <span>${timeStr}</span>
          </div>
          <div style="white-space: pre-line;">${escapeHtml(msg.content)}</div>
        </div>
      `;
    }).join('');
  } else {
    modalTranscriptBox.innerHTML = `<p style="color: #64748b; text-align: center; padding: 2rem;">No messages found for this session.</p>`;
  }

  // Populate Nurse Review Form Fields
  modalReviewStatusSelect.value = summary.nurseReviewStatus || 'Pending Review';
  modalReviewedByInput.value = summary.reviewedBy || 'Nurse Staff, RN';
  modalNurseNotesTextarea.value = summary.nurseNotes || '';
}

/**
 * Saves nurse review status and clinical observations to backend MySQL.
 */
async function handleSaveNurseReview() {
  if (!currentSelectedSession) return;

  const sessionUuid = currentSelectedSession.sessionUuid;
  const payload = {
    reviewStatus: modalReviewStatusSelect.value,
    nurseNotes: modalNurseNotesTextarea.value.trim(),
    reviewedBy: modalReviewedByInput.value.trim() || 'Triage Nurse'
  };

  btnSaveNurseReview.disabled = true;
  btnSaveNurseReview.textContent = 'Saving...';

  try {
    const res = await fetch(`/api/nurse/sessions/${sessionUuid}/review`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (!res.ok) throw new Error('Failed to update review status');

    const updatedSummary = await res.json();
    currentSelectedSession.summary = updatedSummary;

    // Refresh background list & stats
    await loadDashboardData();

    alert('Clinical triage notes and review status saved successfully.');
    nurseReviewModal.style.display = 'none';

  } catch (err) {
    console.error('Error saving review:', err);
    alert('Failed to save review changes.');
  } finally {
    btnSaveNurseReview.disabled = false;
    btnSaveNurseReview.innerHTML = '<span>💾</span> Save Clinical Notes & Status';
  }
}

function setupEventListeners() {
  btnRefresh.addEventListener('click', loadDashboardData);

  // Search input debouncing
  let searchTimeout;
  searchInput.addEventListener('input', () => {
    clearTimeout(searchTimeout);
    searchTimeout = setTimeout(fetchSessions, 300);
  });

  filterReviewStatus.addEventListener('change', fetchSessions);
  filterPriority.addEventListener('change', fetchSessions);

  btnResetFilters.addEventListener('click', () => {
    searchInput.value = '';
    filterReviewStatus.value = '';
    filterPriority.value = '';
    fetchSessions();
  });

  // Modal Close buttons
  btnCloseNurseModal.addEventListener('click', () => {
    nurseReviewModal.style.display = 'none';
  });
  btnCloseFooter.addEventListener('click', () => {
    nurseReviewModal.style.display = 'none';
  });

  // Tabs Switching
  document.querySelectorAll('.modal-tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.modal-tab-btn').forEach(b => b.classList.remove('active'));
      document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));

      btn.classList.add('active');
      const targetId = btn.getAttribute('data-tab');
      document.getElementById(targetId).classList.add('active');
    });
  });

  btnSaveNurseReview.addEventListener('click', handleSaveNurseReview);
  btnPrintDossier.addEventListener('click', () => window.print());

  // Click outside to close modal
  window.addEventListener('click', (e) => {
    if (e.target === nurseReviewModal) {
      nurseReviewModal.style.display = 'none';
    }
  });
}

function formatDateTime(isoString) {
  if (!isoString) return '';
  try {
    const d = new Date(isoString);
    return d.toLocaleDateString([], { month: 'short', day: 'numeric' }) + ' ' +
           d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  } catch (e) {
    return isoString;
  }
}

function escapeHtml(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}
