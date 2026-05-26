/* ═══════════════════════════════════════════════════════════
   DevFlow — Frontend Application Logic
   Handles: RBAC, API calls, rendering, modals, toasts
   ═══════════════════════════════════════════════════════════ */

// ─────────────────────────────────────────────
// STATE
// ─────────────────────────────────────────────
let currentRole = null;
let currentUser = null;
let selectedProject = null;   // The project currently open in pipeline view
let selectedStageId = null;   // Stage targeted for update/delete

// ─────────────────────────────────────────────
// RBAC — Role Based Access Control
// Each role has a set of allowed actions.
// Buttons are shown/hidden based on this map.
// ─────────────────────────────────────────────
const PERMISSIONS = {
  ADMIN: {
    createProject:  true,
    deleteProject:  true,
    addStage:       true,
    updateStatus:   true,
    approveStage:   true,
    deleteStage:    true,
  },
  BUILDER: {
    createProject:  false,
    deleteProject:  false,
    addStage:       true,
    updateStatus:   true,
    approveStage:   false,
    deleteStage:    false,
  },
  TESTER: {
    createProject:  false,
    deleteProject:  false,
    addStage:       false,
    updateStatus:   true,
    approveStage:   false,
    deleteStage:    false,
  },
  QA: {
    createProject:  false,
    deleteProject:  false,
    addStage:       false,
    updateStatus:   false,
    approveStage:   true,
    deleteStage:    false,
  },
  VIEWER: {
    createProject:  false,
    deleteProject:  false,
    addStage:       false,
    updateStatus:   false,
    approveStage:   false,
    deleteStage:    false,
  },
};

/** Returns true if the current user has permission for a given action */
function can(action) {
  return !!PERMISSIONS[currentRole]?.[action];
}

// ─────────────────────────────────────────────
// API HELPERS
// All API calls go through these functions.
// Base URL is empty → same origin (Spring Boot serves both frontend & API)
// ─────────────────────────────────────────────
const API = '';

async function apiFetch(url, options = {}) {
  try {
    const res = await fetch(API + url, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    });

    if (!res.ok) {
      // Try to extract error message from response body
      const text = await res.text().catch(() => '');
      throw new Error(text || `HTTP ${res.status}`);
    }

    // Some responses are plain text (e.g. delete success messages)
    const contentType = res.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
      return await res.json();
    }
    return await res.text();

  } catch (err) {
    console.error('API Error:', err);
    throw err;
  }
}

// Project API calls
const ProjectAPI = {
  getAll:    ()      => apiFetch('/api/projects'),
  getById:   (id)    => apiFetch(`/api/projects/${id}`),
  create:    (data)  => apiFetch('/api/projects', { method: 'POST', body: JSON.stringify(data) }),
  delete:    (id)    => apiFetch(`/api/projects/${id}`, { method: 'DELETE' }),
};

// Stage API calls
const StageAPI = {
  getAll:         ()             => apiFetch('/api/stages'),
  getByProject:   (projectId)    => apiFetch(`/api/stages/project/${projectId}`),
  add:            (projectId, d) => apiFetch(`/api/stages/project/${projectId}`, { method: 'POST', body: JSON.stringify(d) }),
  updateStatus:   (id, status)   => apiFetch(`/api/stages/${id}/status?newStatus=${status}`, { method: 'PUT' }),
  approve:        (id, approved) => apiFetch(`/api/stages/${id}/approve?approved=${approved}`, { method: 'PUT' }),
  delete:         (id)           => apiFetch(`/api/stages/${id}`, { method: 'DELETE' }),
};

// ─────────────────────────────────────────────
// ROLE SELECTION
// ─────────────────────────────────────────────
function selectRole(role) {
  const nameInput = document.getElementById('user-name');
  const name = nameInput.value.trim();

  if (!name) {
    nameInput.focus();
    nameInput.style.borderColor = 'var(--failed)';
    nameInput.style.boxShadow = '0 0 0 3px rgba(239,68,68,0.2)';
    nameInput.placeholder = 'Please enter your name first!';
    setTimeout(() => {
      nameInput.style.borderColor = '';
      nameInput.style.boxShadow = '';
      nameInput.placeholder = 'e.g. Deivanai';
    }, 2000);
    return;
  }

  currentRole = role;
  currentUser = name;

  // Update header
  document.getElementById('header-name').textContent = name;
  document.getElementById('header-avatar').textContent = name.charAt(0).toUpperCase();

  const roleBadge = document.getElementById('header-role-badge');
  roleBadge.textContent = role;
  roleBadge.className = 'role-badge-small';
  if (role === 'ADMIN')     roleBadge.classList.add('admin-badge');
  if (role === 'BUILDER')   roleBadge.classList.add('builder-badge');
  if (role === 'TESTER')    roleBadge.classList.add('tester-badge');
  if (role === 'QA')        roleBadge.classList.add('qa-badge');
  if (role === 'VIEWER')    roleBadge.classList.add('viewer-badge');

  // Greeting
  const hour = new Date().getHours();
  const greeting = hour < 12 ? 'Good morning' : hour < 18 ? 'Good afternoon' : 'Good evening';
  document.getElementById('dashboard-greeting').textContent = `${greeting}, ${name} 👋`;

  // Apply RBAC: show/hide create project button
  const createBtn = document.getElementById('create-project-btn');
  createBtn.style.display = can('createProject') ? 'inline-flex' : 'none';

  // Switch screens
  document.getElementById('role-screen').style.display = 'none';
  document.getElementById('app-screen').classList.remove('hidden');

  // Load dashboard
  loadDashboard();
}

function logout() {
  currentRole = null;
  currentUser = null;
  selectedProject = null;
  document.getElementById('role-screen').style.display = '';
  document.getElementById('app-screen').classList.add('hidden');
  document.getElementById('user-name').value = '';
  showDashboard();
}

// ─────────────────────────────────────────────
// DASHBOARD — Load & Render Projects
// ─────────────────────────────────────────────
async function loadDashboard() {
  const grid = document.getElementById('projects-grid');
  grid.innerHTML = '<p style="color:var(--text-muted);padding:16px">Loading projects...</p>';

  try {
    const projects = await ProjectAPI.getAll();

    if (!projects || projects.length === 0) {
      grid.innerHTML = `
        <div class="empty-state" style="grid-column:1/-1">
          <div class="empty-icon">🚀</div>
          <p>No projects yet. ${can('createProject') ? 'Click "+ New Project" to create one!' : 'Ask an admin to create a project.'}</p>
        </div>`;
      return;
    }

    // For each project, also fetch its stage count
    const stageCountPromises = projects.map(p =>
      StageAPI.getByProject(p.id).then(s => s.length).catch(() => 0)
    );
    const stageCounts = await Promise.all(stageCountPromises);

    grid.innerHTML = projects.map((p, i) => renderProjectCard(p, stageCounts[i])).join('');

  } catch (err) {
    grid.innerHTML = `<div class="empty-state" style="grid-column:1/-1">
      <div class="empty-icon">⚠️</div>
      <p>Failed to load projects. Is the backend running?<br><small style="color:var(--failed)">${err.message}</small></p>
    </div>`;
  }
}

function renderProjectCard(project, stageCount = 0) {
  const initial = project.projectName.charAt(0).toUpperCase();
  const date = project.createdAt
    ? new Date(project.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })
    : '—';

  return `
    <div class="project-card" onclick="openProject(${project.id})">
      <div class="project-card-header">
        <div class="project-initial">${initial}</div>
        <span class="project-stage-count">${stageCount} stage${stageCount !== 1 ? 's' : ''}</span>
      </div>
      <div class="project-name">${escapeHtml(project.projectName)}</div>
      <div class="project-owner">👤 ${escapeHtml(project.owner)}</div>
      <div class="project-created">
        📅 Created ${date}
        <span class="project-open-arrow">→</span>
      </div>
    </div>`;
}

// ─────────────────────────────────────────────
// PIPELINE VIEW — Open a Project
// ─────────────────────────────────────────────
async function openProject(projectId) {
  try {
    selectedProject = await ProjectAPI.getById(projectId);

    document.getElementById('pipeline-title').textContent = selectedProject.projectName;
    document.getElementById('pipeline-owner').textContent = `👤 Owner: ${selectedProject.owner}`;

    // RBAC: show/hide pipeline action buttons
    document.getElementById('delete-project-btn').style.display = can('deleteProject') ? 'inline-flex' : 'none';
    document.getElementById('add-stage-btn').style.display      = can('addStage')       ? 'inline-flex' : 'none';

    // Show back button
    document.getElementById('back-btn').classList.remove('hidden');

    // Switch views
    document.getElementById('dashboard-view').classList.add('hidden');
    document.getElementById('pipeline-view').classList.remove('hidden');

    // Load stages
    await loadStages();

  } catch (err) {
    showToast('Failed to open project: ' + err.message, 'error');
  }
}

function showDashboard() {
  document.getElementById('pipeline-view').classList.add('hidden');
  document.getElementById('dashboard-view').classList.remove('hidden');
  document.getElementById('back-btn').classList.add('hidden');
  selectedProject = null;
  loadDashboard();
}

// ─────────────────────────────────────────────
// LOAD STAGES for selected project
// ─────────────────────────────────────────────
async function loadStages() {
  const pipeline = document.getElementById('stages-pipeline');
  const emptyState = document.getElementById('pipeline-empty');

  pipeline.innerHTML = '<p style="color:var(--text-muted);padding:16px">Loading stages...</p>';
  emptyState.classList.add('hidden');

  try {
    const stages = await StageAPI.getByProject(selectedProject.id);

    if (!stages || stages.length === 0) {
      pipeline.innerHTML = '';
      emptyState.classList.remove('hidden');
      return;
    }

    emptyState.classList.add('hidden');
    pipeline.innerHTML = stages.map((s, i) => renderStageCard(s, i + 1)).join('');

  } catch (err) {
    pipeline.innerHTML = `<div class="empty-state">
      <div class="empty-icon">⚠️</div>
      <p>Failed to load stages.<br><small style="color:var(--failed)">${err.message}</small></p>
    </div>`;
  }
}

function renderStageCard(stage, index) {
  const statusIcons = {
    PENDING:     '⏳',
    IN_PROGRESS: '🔄',
    SUCCESS:     '✅',
    FAILED:      '❌',
    APPROVED:    '🏆',
  };

  const icon = statusIcons[stage.status] || '⏳';
  const ts = stage.timestamp
    ? new Date(stage.timestamp).toLocaleString('en-IN', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' })
    : '—';

  const approvedTag = stage.approved
    ? `<span class="approved-tag">✔ Approved</span>`
    : '';

  // Build action buttons based on RBAC
  let actions = '';

  if (can('updateStatus')) {
    actions += `<button class="btn-warn" onclick="openUpdateStatus(${stage.id}, event)">🔄 Status</button>`;
  }

  if (can('approveStage') && !stage.approved) {
    actions += `<button class="btn-success" onclick="approveStage(${stage.id}, true)">✅ Approve</button>`;
  }

  if (can('approveStage') && stage.approved) {
    actions += `<button class="btn-secondary" onclick="approveStage(${stage.id}, false)" style="font-size:0.78rem">↩ Reject</button>`;
  }

  if (can('deleteStage')) {
    actions += `<button class="btn-icon" title="Delete Stage" onclick="confirmDeleteStage(${stage.id}, event)">🗑</button>`;
  }

  if (!can('updateStatus') && !can('approveStage') && !can('deleteStage')) {
    actions = `<span class="rbac-notice">👁 View only</span>`;
  }

  return `
    <div class="stage-card" data-status="${stage.status}" data-id="${stage.id}">
      <div class="stage-number">${index}</div>
      <div class="stage-info">
        <div class="stage-name">${escapeHtml(stage.stageName)}</div>
        <div class="stage-meta">
          <span class="status-badge ${stage.status}">${icon} ${stage.status.replace('_', ' ')}</span>
          ${approvedTag}
          <span class="stage-timestamp">🕐 ${ts}</span>
        </div>
      </div>
      <div class="stage-actions">${actions}</div>
    </div>`;
}

// ─────────────────────────────────────────────
// PROJECT ACTIONS
// ─────────────────────────────────────────────
async function createProject() {
  const name  = document.getElementById('new-project-name').value.trim();
  const owner = document.getElementById('new-project-owner').value.trim();

  if (!name || !owner) {
    showToast('Please fill in all fields', 'error');
    return;
  }

  try {
    await ProjectAPI.create({ projectName: name, owner });
    closeModal('create-project-modal');
    document.getElementById('new-project-name').value = '';
    document.getElementById('new-project-owner').value = '';
    showToast(`Project "${name}" created! 🚀`, 'success');
    loadDashboard();
  } catch (err) {
    showToast('Failed to create project: ' + err.message, 'error');
  }
}

function confirmDeleteProject() {
  document.getElementById('confirm-message').textContent =
    `Delete "${selectedProject.projectName}"? This will also delete all its deployment stages. This cannot be undone.`;
  const btn = document.getElementById('confirm-action-btn');
  btn.onclick = deleteProject;
  openModal('confirm-modal');
}

async function deleteProject() {
  try {
    await ProjectAPI.delete(selectedProject.id);
    closeModal('confirm-modal');
    showToast(`Project deleted successfully`, 'success');
    showDashboard();
  } catch (err) {
    showToast('Failed to delete: ' + err.message, 'error');
  }
}

// ─────────────────────────────────────────────
// STAGE ACTIONS
// ─────────────────────────────────────────────
async function addStage() {
  const name = document.getElementById('new-stage-name').value.trim();
  if (!name) {
    showToast('Please enter a stage name', 'error');
    return;
  }

  try {
    await StageAPI.add(selectedProject.id, { stageName: name });
    closeModal('add-stage-modal');
    document.getElementById('new-stage-name').value = '';
    showToast(`Stage "${name}" added! ➕`, 'success');
    loadStages();
  } catch (err) {
    showToast('Failed to add stage: ' + err.message, 'error');
  }
}

function openUpdateStatus(stageId, event) {
  event.stopPropagation();
  selectedStageId = stageId;
  document.getElementById('update-stage-id').value = stageId;
  openModal('update-status-modal');
}

async function selectStatus(newStatus) {
  try {
    await StageAPI.updateStatus(selectedStageId, newStatus);
    closeModal('update-status-modal');
    showToast(`Status updated to ${newStatus} ✅`, 'success');
    loadStages();
  } catch (err) {
    showToast('Failed to update status: ' + err.message, 'error');
  }
}

async function approveStage(stageId, approved) {
  try {
    await StageAPI.approve(stageId, approved);
    const msg = approved ? '✅ Stage approved!' : '↩ Stage rejected and reset to PENDING';
    showToast(msg, approved ? 'success' : 'info');
    loadStages();
  } catch (err) {
    showToast('Failed: ' + err.message, 'error');
  }
}

function confirmDeleteStage(stageId, event) {
  event.stopPropagation();
  selectedStageId = stageId;
  document.getElementById('confirm-message').textContent =
    'Delete this deployment stage? This action cannot be undone.';
  const btn = document.getElementById('confirm-action-btn');
  btn.onclick = deleteStage;
  openModal('confirm-modal');
}

async function deleteStage() {
  try {
    await StageAPI.delete(selectedStageId);
    closeModal('confirm-modal');
    showToast('Stage deleted', 'success');
    loadStages();
  } catch (err) {
    showToast('Failed to delete stage: ' + err.message, 'error');
  }
}

// ─────────────────────────────────────────────
// MODAL HELPERS
// ─────────────────────────────────────────────
function openModal(id) {
  document.getElementById(id).classList.remove('hidden');
}

function closeModal(id) {
  document.getElementById(id).classList.add('hidden');
}

// Close modal when clicking the overlay (outside the modal box)
document.querySelectorAll('.modal-overlay').forEach(overlay => {
  overlay.addEventListener('click', function(e) {
    if (e.target === this) {
      this.classList.add('hidden');
    }
  });
});

// Close modals on Escape key
document.addEventListener('keydown', (e) => {
  if (e.key === 'Escape') {
    document.querySelectorAll('.modal-overlay:not(.hidden)').forEach(m => m.classList.add('hidden'));
  }
});

// ─────────────────────────────────────────────
// TOAST NOTIFICATIONS
// ─────────────────────────────────────────────
function showToast(message, type = 'info') {
  const icons = { success: '✅', error: '❌', info: 'ℹ️' };
  const container = document.getElementById('toast-container');

  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.innerHTML = `<span class="toast-icon">${icons[type]}</span> ${escapeHtml(message)}`;
  container.appendChild(toast);

  // Auto-remove after 3.5 seconds
  setTimeout(() => {
    toast.classList.add('fade-out');
    setTimeout(() => toast.remove(), 300);
  }, 3500);
}

// ─────────────────────────────────────────────
// UTILITY
// ─────────────────────────────────────────────

/** Escapes HTML to prevent XSS injection */
function escapeHtml(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

// ─────────────────────────────────────────────
// ENTER KEY — submit modals on Enter
// ─────────────────────────────────────────────
document.getElementById('new-project-name').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('new-project-owner').focus();
});
document.getElementById('new-project-owner').addEventListener('keydown', e => {
  if (e.key === 'Enter') createProject();
});
document.getElementById('new-stage-name').addEventListener('keydown', e => {
  if (e.key === 'Enter') addStage();
});
document.getElementById('user-name').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('btn-admin').focus();
});
