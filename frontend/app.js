// App State
let token = localStorage.getItem('refnet_token') || null;
let userRole = localStorage.getItem('refnet_role') || null;
let userName = localStorage.getItem('refnet_name') || null;
let userEmail = localStorage.getItem('refnet_email') || null;
let userProfile = null;
let isRegisterMode = false;

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    if (token) {
        showMainApp();
    } else {
        showAuthScreen();
    }
});

// Toast notification helper
function showNotification(message, type = 'success') {
    const el = document.getElementById('notification');
    el.innerText = message;
    el.className = `notification notification-${type} show`;
    setTimeout(() => {
        el.className = 'notification';
    }, 4000);
}

// Toggle Login / Register View
function toggleAuthMode(registering) {
    isRegisterMode = registering;
    const title = document.getElementById('auth-title');
    const subtitle = document.getElementById('auth-subtitle');
    const nameGroup = document.getElementById('name-group');
    const roleGroup = document.getElementById('role-group');
    const submitBtn = document.getElementById('auth-submit-btn');
    const toggleText = document.getElementById('auth-toggle-text');

    if (registering) {
        title.innerText = "Create Account";
        subtitle.innerText = "Join the referral network today";
        nameGroup.style.display = "block";
        roleGroup.style.display = "block";
        submitBtn.innerText = "Register";
        toggleText.innerHTML = `Already have an account? <span onclick="toggleAuthMode(false)">Login here</span>`;
    } else {
        title.innerText = "Welcome to RefNet";
        subtitle.innerText = "Login to connect with referrals";
        nameGroup.style.display = "none";
        roleGroup.style.display = "none";
        submitBtn.innerText = "Login";
        toggleText.innerHTML = `Don't have an account? <span onclick="toggleAuthMode(true)">Register here</span>`;
    }
}

// Handle login/register request
async function handleAuthSubmit(event) {
    event.preventDefault();
    const email = document.getElementById('auth-email').value;
    const password = document.getElementById('auth-password').value;

    try {
        let response;
        if (isRegisterMode) {
            const name = document.getElementById('reg-name').value;
            const role = document.querySelector('input[name="reg-role"]:checked').value;
            
            response = await fetch('/api/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name, email, password, role })
            });
        } else {
            response = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });
        }

        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || 'Authentication failed');
        }

        // Save session
        token = data.token;
        userRole = data.role;
        userName = data.name;
        userEmail = data.email;

        localStorage.setItem('refnet_token', token);
        localStorage.setItem('refnet_role', userRole);
        localStorage.setItem('refnet_name', userName);
        localStorage.setItem('refnet_email', userEmail);

        showNotification(isRegisterMode ? "Registration successful!" : "Logged in successfully!");
        showMainApp();
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

// Logout
function handleLogout() {
    token = null;
    userRole = null;
    userName = null;
    userEmail = null;
    userProfile = null;
    localStorage.clear();
    showAuthScreen();
}

// Switch UI screen
function showAuthScreen() {
    document.getElementById('auth-screen').style.display = 'block';
    document.getElementById('main-app').style.display = 'none';
    document.getElementById('auth-form').reset();
    toggleAuthMode(false);
}

function showMainApp() {
    document.getElementById('auth-screen').style.display = 'none';
    document.getElementById('main-app').style.display = 'block';
    
    // Set navbar details
    document.getElementById('nav-user-name').innerText = userName;
    document.getElementById('nav-user-email').innerText = userEmail;
    
    const roleBadge = document.getElementById('app-user-role-badge');
    roleBadge.innerText = userRole === 'SEEKER' ? 'Job Seeker' : 'Employee';
    roleBadge.style.background = userRole === 'SEEKER' ? 'rgba(99, 102, 241, 0.15)' : 'rgba(16, 185, 129, 0.15)';
    roleBadge.style.color = userRole === 'SEEKER' ? '#a5b4fc' : '#34d399';

    // Show appropriate dashboard layout
    if (userRole === 'SEEKER') {
        document.getElementById('seeker-dashboard').style.display = 'block';
        document.getElementById('employee-dashboard').style.display = 'none';
        loadSeekerProfile();
        loadSeekerJobs();
    } else {
        document.getElementById('seeker-dashboard').style.display = 'none';
        document.getElementById('employee-dashboard').style.display = 'block';
        loadEmployeeProfile();
        loadEmployeeRequests();
    }
}

// Tab Switching logic
function switchDashboardTab(tabId, btnElement) {
    const parentContainer = btnElement.closest('.content-area');
    
    // Deactivate all tabs in this container
    parentContainer.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    parentContainer.querySelectorAll('.tab-pane').forEach(pane => pane.classList.remove('active'));

    // Activate selected
    btnElement.classList.add('active');
    document.getElementById(tabId).classList.add('active');
}

// API Helper
async function apiCall(endpoint, method = 'GET', body = null, isMultipart = false) {
    const headers = {};
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    if (!isMultipart && body) {
        headers['Content-Type'] = 'application/json';
    }

    const options = {
        method,
        headers,
    };

    if (body) {
        options.body = isMultipart ? body : JSON.stringify(body);
    }

    const response = await fetch(endpoint, options);
    
    if (response.status === 401 || response.status === 403) {
        handleLogout();
        throw new Error('Session expired or access denied.');
    }

    const text = await response.text();
    let data;
    try {
        data = text ? JSON.parse(text) : {};
    } catch (e) {
        data = { message: text };
    }

    if (!response.ok) {
        throw new Error(data.message || 'Operation failed');
    }
    return data;
}

/* ==========================================================================
   SEEKER OPERATIONS
   ========================================================================== */

// Load Seeker Profile
async function loadSeekerProfile() {
    try {
        const profile = await apiCall('/api/seeker/profile');
        userProfile = profile;
        renderSeekerProfile(profile);
    } catch (err) {
        // Profile might not exist yet, show form
        showProfileEditForm();
    }
}

function renderSeekerProfile(profile) {
    document.getElementById('profile-display-section').style.display = 'block';
    document.getElementById('profile-edit-form').style.display = 'none';
    document.getElementById('seeker-profile-fields').style.display = 'block';
    document.getElementById('employee-profile-fields').style.display = 'none';

    document.getElementById('lbl-seeker-linkedin').innerText = profile.linkedInUrl || 'Not Set';
    document.getElementById('lbl-seeker-skills').innerText = profile.skills || 'Not Set';
    document.getElementById('lbl-seeker-bio').innerText = profile.bio || 'Not Set';
    
    const resumeEl = document.getElementById('lbl-seeker-resume');
    if (profile.resumePath) {
        resumeEl.innerHTML = `<a href="#" onclick="downloadFile(event, '${profile.resumePath}')" style="color: var(--primary-color);">Download Resume PDF</a>`;
    } else {
        resumeEl.innerText = 'No resume uploaded';
    }

    const verificationText = document.getElementById('lbl-seeker-college-email');
    const badge = document.getElementById('badge-college-verified');
    
    if (profile.collegeEmail) {
        verificationText.innerText = profile.collegeEmail;
        if (profile.collegeEmailVerified) {
            badge.innerText = "Verified College Email";
            badge.className = "profile-status-badge status-verified";
            document.getElementById('verification-trigger-section').style.display = 'none';
            document.getElementById('otp-entry-section').style.display = 'none';
        } else {
            badge.innerText = "Unverified";
            badge.className = "profile-status-badge status-unverified";
            document.getElementById('verification-trigger-section').style.display = 'block';
        }
    } else {
        verificationText.innerText = 'No college email set';
        badge.innerText = "No Email";
        badge.className = "profile-status-badge status-unverified";
        document.getElementById('verification-trigger-section').style.display = 'none';
    }

    // Always show resume upload for seekers
    document.getElementById('resume-upload-section').style.display = 'block';
}

// Load Seeker Jobs Feed
async function loadSeekerJobs() {
    const feed = document.getElementById('job-feed');
    try {
        const jobs = await apiCall('/api/seeker/jobs');
        if (jobs.length === 0) {
            feed.innerHTML = `<div style="text-align: center; color: var(--text-secondary); padding: 3rem;">No active job postings found. Check back later!</div>`;
            return;
        }

        feed.innerHTML = jobs.map(job => `
            <div class="glass-panel job-card">
                <div class="job-details">
                    <h4>${job.jobTitle}</h4>
                    <div class="job-meta">
                        <span><strong>Company:</strong> ${job.companyName}</span>
                        <span><strong>Req ID:</strong> ${job.jobId}</span>
                        <span><strong>Posted by:</strong> ${job.employeeName}</span>
                    </div>
                    <p style="margin-top: 0.75rem; color: var(--text-secondary); font-size: 0.95rem; line-height: 1.4;">
                        ${job.description}
                    </p>
                </div>
                <div>
                    <button onclick="openReferralModal(${job.id}, '${job.jobTitle}', '${job.companyName}')" class="btn btn-primary" style="white-space: nowrap;">Request Referral</button>
                </div>
            </div>
        `).join('');
    } catch (err) {
        feed.innerHTML = `<div style="text-align: center; color: var(--danger-color); padding: 3rem;">Error loading jobs: ${err.message}</div>`;
    }
}

// Load Seeker Referral Requests
async function loadSeekerRequests() {
    const feed = document.getElementById('seeker-requests-feed');
    try {
        const reqs = await apiCall('/api/seeker/requests');
        if (reqs.length === 0) {
            feed.innerHTML = `<div style="text-align: center; color: var(--text-secondary); padding: 3rem;">You haven't requested any referrals yet.</div>`;
            return;
        }

        feed.innerHTML = reqs.map(req => `
            <div class="glass-panel request-card">
                <div class="job-details">
                    <h4>${req.jobPostTitle}</h4>
                    <div class="job-meta">
                        <span><strong>Company:</strong> ${req.companyName}</span>
                        <span><strong>Referrer:</strong> ${req.employeeName}</span>
                    </div>
                    <p style="margin-top: 0.5rem; font-size: 0.85rem; color: var(--text-secondary); italic;">
                        "My Note: ${req.notes || 'No note provided'}"
                    </p>
                </div>
                <div>
                    <span class="status-pill status-${req.status.toLowerCase()}">${req.status}</span>
                </div>
            </div>
        `).join('');
    } catch (err) {
        feed.innerHTML = `<div style="text-align: center; color: var(--danger-color); padding: 3rem;">Error loading requests: ${err.message}</div>`;
    }
}

// Resume Upload Handler
async function handleResumeUpload() {
    const fileInput = document.getElementById('resume-file-input');
    if (fileInput.files.length === 0) return;

    const file = fileInput.files[0];
    const formData = new FormData();
    formData.append('file', file);

    try {
        showNotification('Uploading resume...');
        const res = await apiCall('/api/seeker/upload-resume', 'POST', formData, true);
        showNotification(res.message || 'Resume uploaded successfully!');
        loadSeekerProfile();
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

// Referral Request Modal
function openReferralModal(jobId, jobTitle, companyName) {
    document.getElementById('modal-job-id').value = jobId;
    document.getElementById('modal-job-title').innerText = `Request Referral for ${jobTitle}`;
    document.getElementById('modal-job-company').innerText = companyName;
    document.getElementById('referral-note').value = '';

    document.getElementById('referral-modal').style.display = 'block';
    document.getElementById('modal-backdrop').style.display = 'block';
}

function closeReferralModal() {
    document.getElementById('referral-modal').style.display = 'none';
    document.getElementById('modal-backdrop').style.display = 'none';
}

async function submitReferralRequest(event) {
    event.preventDefault();
    const jobId = document.getElementById('modal-job-id').value;
    const notes = document.getElementById('referral-note').value;

    try {
        await apiCall(`/api/seeker/request/${jobId}`, 'POST', { notes });
        showNotification('Referral request sent successfully!');
        closeReferralModal();
        loadSeekerRequests();
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

/* ==========================================================================
   EMPLOYEE OPERATIONS
   ========================================================================== */

// Load Employee Profile
async function loadEmployeeProfile() {
    try {
        const profile = await apiCall('/api/employee/profile');
        userProfile = profile;
        renderEmployeeProfile(profile);
    } catch (err) {
        showProfileEditForm();
    }
}

function renderEmployeeProfile(profile) {
    document.getElementById('profile-display-section').style.display = 'block';
    document.getElementById('profile-edit-form').style.display = 'none';
    document.getElementById('seeker-profile-fields').style.display = 'none';
    document.getElementById('employee-profile-fields').style.display = 'block';

    document.getElementById('lbl-employee-company').innerText = profile.companyName || 'Not Set';
    document.getElementById('lbl-employee-linkedin').innerText = profile.companyDomain || 'Not Set';

    const verificationText = document.getElementById('lbl-employee-work-email');
    const badge = document.getElementById('badge-work-verified');
    
    if (profile.workEmail) {
        verificationText.innerText = profile.workEmail;
        if (profile.workEmailVerified) {
            badge.innerText = "Verified Employer Email";
            badge.className = "profile-status-badge status-verified";
            document.getElementById('verification-trigger-section').style.display = 'none';
            document.getElementById('otp-entry-section').style.display = 'none';
        } else {
            badge.innerText = "Unverified";
            badge.className = "profile-status-badge status-unverified";
            document.getElementById('verification-trigger-section').style.display = 'block';
        }
    } else {
        verificationText.innerText = 'No work email set';
        badge.innerText = "No Email";
        badge.className = "profile-status-badge status-unverified";
        document.getElementById('verification-trigger-section').style.display = 'none';
    }

    // Hide resume upload for employees
    document.getElementById('resume-upload-section').style.display = 'none';
}

// Load Employee's Posted Jobs
async function loadEmployeeJobs() {
    const feed = document.getElementById('employee-jobs-feed');
    try {
        const jobs = await apiCall('/api/employee/jobs');
        if (jobs.length === 0) {
            feed.innerHTML = `<div style="text-align: center; color: var(--text-secondary); padding: 3rem;">You haven't posted any jobs yet.</div>`;
            return;
        }

        feed.innerHTML = jobs.map(job => `
            <div class="glass-panel job-card">
                <div class="job-details">
                    <h4>${job.jobTitle}</h4>
                    <div class="job-meta">
                        <span><strong>Req ID:</strong> ${job.jobId}</span>
                        <span><strong>Active:</strong> ${job.active ? 'Yes' : 'No'}</span>
                    </div>
                    <p style="margin-top: 0.5rem; color: var(--text-secondary); font-size: 0.9rem;">
                        ${job.description}
                    </p>
                </div>
                <div>
                    ${job.active ? `<button onclick="deactivateJob(${job.id})" class="btn btn-secondary btn-danger">Deactivate</button>` : `<span class="status-pill status-rejected">Inactive</span>`}
                </div>
            </div>
        `).join('');
    } catch (err) {
        feed.innerHTML = `<div style="text-align: center; color: var(--danger-color); padding: 3rem;">Error loading jobs: ${err.message}</div>`;
    }
}

// Create Job Post
async function handleCreateJob(event) {
    event.preventDefault();
    const title = document.getElementById('job-title').value;
    const reqId = document.getElementById('job-req-id').value;
    const description = document.getElementById('job-desc').value;

    try {
        await apiCall('/api/employee/jobs', 'POST', { jobTitle: title, jobId: reqId, description });
        showNotification('Opportunity published successfully!');
        document.getElementById('job-post-form').reset();
        loadEmployeeJobs();
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

// Deactivate Job
async function deactivateJob(jobId) {
    if (!confirm('Are you sure you want to deactivate this job post?')) return;
    try {
        await apiCall(`/api/employee/jobs/${jobId}`, 'DELETE');
        showNotification('Job post deactivated');
        loadEmployeeJobs();
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

// Load Incoming Referral Requests (For Employee)
async function loadEmployeeRequests() {
    const feed = document.getElementById('employee-incoming-feed');
    try {
        const reqs = await apiCall('/api/employee/requests');
        if (reqs.length === 0) {
            feed.innerHTML = `<div style="text-align: center; color: var(--text-secondary); padding: 3rem;">No incoming referral requests at the moment.</div>`;
            return;
        }

        feed.innerHTML = reqs.map(req => `
            <div class="glass-panel request-card" style="flex-direction: column; align-items: stretch; gap: 1rem;">
                <div style="display:flex; justify-content: space-between; align-items: flex-start;">
                    <div>
                        <h4 style="color:#a5b4fc;">Candidate: ${req.seekerName}</h4>
                        <div class="job-meta">
                            <span><strong>Target Job:</strong> ${req.jobPostTitle}</span>
                        </div>
                    </div>
                    <div>
                        <span class="status-pill status-${req.status.toLowerCase()}">${req.status}</span>
                    </div>
                </div>
                
                <div style="background: rgba(0,0,0,0.15); padding: 0.75rem 1rem; border-radius: 8px; border-left: 3px solid var(--primary-color);">
                    <p style="font-size:0.9rem; font-style: italic; color: var(--text-primary);">
                        "${req.notes || 'No request notes provided'}"
                    </p>
                </div>
                
                <div style="display:flex; justify-content: space-between; align-items: center; margin-top: 0.5rem; flex-wrap: wrap; gap: 1rem;">
                    <div>
                        ${req.seekerResumePath ? `<a href="#" onclick="downloadFile(event, '${req.seekerResumePath}')" class="btn btn-secondary" style="font-size:0.8rem; padding: 0.4rem 0.8rem;">📄 View Resume PDF</a>` : `<span style="color:var(--text-secondary); font-size:0.8rem;">No resume uploaded</span>`}
                    </div>
                    
                    ${req.status === 'PENDING' ? `
                        <div style="display:flex; gap: 0.5rem;">
                            <button onclick="updateRequestStatus(${req.id}, 'ACCEPTED')" class="btn btn-primary" style="font-size:0.8rem; padding: 0.4rem 0.8rem; background: var(--accent-color);">Refer Candidate</button>
                            <button onclick="updateRequestStatus(${req.id}, 'REJECTED')" class="btn btn-secondary btn-danger" style="font-size:0.8rem; padding: 0.4rem 0.8rem;">Decline</button>
                        </div>
                    ` : ''}
                </div>
            </div>
        `).join('');
    } catch (err) {
        feed.innerHTML = `<div style="text-align: center; color: var(--danger-color); padding: 3rem;">Error loading requests: ${err.message}</div>`;
    }
}

// Accept / Reject request
async function updateRequestStatus(reqId, status) {
    try {
        await apiCall(`/api/employee/requests/${reqId}?status=${status}`, 'PATCH');
        showNotification(`Request status updated to ${status}`);
        loadEmployeeRequests();
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

/* ==========================================================================
   PROFILE ACTIONS (PROFILE EDIT & EMAIL OTP)
   ========================================================================== */

function showProfileEditForm() {
    document.getElementById('profile-display-section').style.display = 'none';
    document.getElementById('profile-edit-form').style.display = 'block';

    if (userRole === 'SEEKER') {
        document.getElementById('seeker-inputs').style.display = 'block';
        document.getElementById('employee-inputs').style.display = 'none';
        
        // Fill details if exists
        document.getElementById('edit-seeker-linkedin').value = userProfile?.linkedInUrl || '';
        document.getElementById('edit-seeker-skills').value = userProfile?.skills || '';
        document.getElementById('edit-seeker-bio').value = userProfile?.bio || '';
        document.getElementById('edit-seeker-college-email').value = userProfile?.collegeEmail || '';
    } else {
        document.getElementById('seeker-inputs').style.display = 'none';
        document.getElementById('employee-inputs').style.display = 'block';

        // Fill details
        document.getElementById('edit-employee-company').value = userProfile?.companyName || '';
        document.getElementById('edit-employee-work-email').value = userProfile?.workEmail || '';
    }
}

function cancelProfileEdit() {
    document.getElementById('profile-edit-form').style.display = 'none';
    if (userProfile) {
        document.getElementById('profile-display-section').style.display = 'block';
    }
}

// Save Profile handler
async function handleProfileSave(event) {
    event.preventDefault();
    try {
        if (userRole === 'SEEKER') {
            const linkedInUrl = document.getElementById('edit-seeker-linkedin').value;
            const skills = document.getElementById('edit-seeker-skills').value;
            const bio = document.getElementById('edit-seeker-bio').value;
            const collegeEmail = document.getElementById('edit-seeker-college-email').value || null;

            userProfile = await apiCall('/api/seeker/profile', 'POST', { linkedInUrl, skills, bio, collegeEmail });
            showNotification('Profile updated successfully!');
            renderSeekerProfile(userProfile);
        } else {
            const companyName = document.getElementById('edit-employee-company').value;
            const workEmail = document.getElementById('edit-employee-work-email').value;
            
            // Extract domain automatically from email
            const companyDomain = workEmail.includes('@') ? workEmail.split('@')[1] : '';

            if (!workEmail || !companyName || !companyDomain) {
                throw new Error('All fields are required.');
            }

            userProfile = await apiCall('/api/employee/profile', 'POST', { workEmail, companyName, companyDomain });
            showNotification('Profile updated successfully!');
            renderEmployeeProfile(userProfile);
        }
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

// Request OTP verification email
async function requestOtp() {
    try {
        const endpoint = userRole === 'SEEKER' ? '/api/auth/verify-college-email' : '/api/auth/verify-work-email';
        const emailVal = userRole === 'SEEKER' ? userProfile.collegeEmail : userProfile.workEmail;
        
        showNotification('Sending OTP...');
        const res = await apiCall(endpoint, 'POST', { email: emailVal });
        showNotification(res.message || 'OTP sent successfully!');
        
        document.getElementById('otp-entry-section').style.display = 'block';
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

// Submit OTP verification
async function submitOtp() {
    const otp = document.getElementById('otp-code').value;
    if (!otp) {
        showNotification('Please enter the OTP code', 'error');
        return;
    }

    try {
        const endpoint = userRole === 'SEEKER' ? '/api/auth/verify-college-email' : '/api/auth/verify-work-email';
        const emailVal = userRole === 'SEEKER' ? userProfile.collegeEmail : userProfile.workEmail;

        showNotification('Verifying code...');
        const res = await apiCall(endpoint, 'POST', { email: emailVal, otp: otp });
        showNotification(res.message || 'Email verified successfully!');
        
        // Refresh profile details
        if (userRole === 'SEEKER') {
            loadSeekerProfile();
        } else {
            loadEmployeeProfile();
        }
    } catch (err) {
        showNotification(err.message, 'error');
    }
}

// Download file securely with JWT token
async function downloadFile(event, path) {
    event.preventDefault();
    try {
        showNotification('Downloading file...');
        const response = await fetch(`/api/files/${path}`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        
        if (!response.ok) {
            throw new Error('Failed to download file or session expired.');
        }
        
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = path;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        a.remove();
    } catch (err) {
        showNotification(err.message, 'error');
    }
}
