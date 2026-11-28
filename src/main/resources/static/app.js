const HISTORY_ACTIONS = [
    'USER_REGISTERED', 'ADMIN_ACTION', 'SUBSCRIPTION_CREATED', 'SUBSCRIPTION_RENEWED',
    'SUBSCRIPTION_CANCELLED', 'SUBSCRIPTION_EXPIRED', 'PAYMENT_SUCCESS', 'PAYMENT_FAILED',
    'SESSION_CREATED', 'SESSION_CANCELLED', 'BOOKING_CONFIRMED', 'BOOKING_CANCELLED',
    'ATTENDANCE_MARKED', 'CHECK_IN', 'CHECK_OUT', 'ACCESS_DENIED', 'WORK_CHECK_IN', 'WORK_CHECK_OUT'
];

const ROLE_LIST = ['VISITOR', 'MEMBER', 'RECEPTIONIST', 'MANAGER'];
const PAYMENT_METHODS = ['CASH', 'CARD', 'BANK_TRANSFER'];

const BADGE_CLASS = {
    ACTIVE: 'green', PAID: 'green', CONFIRMED: 'green', PRESENT: 'green', COMPLETED: 'green',
    PENDING: 'amber', LATE: 'amber',
    SCHEDULED: 'blue', MEMBER: 'blue', COACH: 'blue', RECEPTIONIST: 'amber', MANAGER: 'green',
    EXPIRED: 'gray', CANCELLED: 'red', FAILED: 'red', ABSENT: 'red', REFUNDED: 'gray', VISITOR: 'gray'
};

const VIEW_META = {
    manager: ['Administration', 'Gérez les sports, salles, formules, utilisateurs, coachs et séances.'],
    reception: ['Réception', 'Accueil des membres, abonnements et réservations.'],
    reports: ['Rapports', 'Paiements, abonnements et heures du personnel.'],
    staff: ['Personnel', 'Pointage du temps de travail des coachs.']
};

const state = {
    sports: [],
    rooms: [],
    plans: [],
    users: [],
    coaches: [],
    sessions: [],
    members: []
};

let currentView = 'manager';
let toastTimer = null;

const viewEl = document.getElementById('view');
const pageTitle = document.getElementById('page-title');
const pageSubtitle = document.getElementById('page-subtitle');
const toastEl = document.getElementById('toast');

const moneyFormatter = new Intl.NumberFormat('fr-FR', {
    style: 'currency',
    currency: 'MAD',
    maximumFractionDigits: 2
});

async function api(path, options = {}) {
    const config = {
        headers: { 'Content-Type': 'application/json' },
        ...options
    };
    if (options.body && typeof options.body !== 'string') {
        config.body = JSON.stringify(options.body);
    }
    const response = await fetch(path, config);
    if (!response.ok) {
        let message = `${response.status} ${response.statusText}`;
        try {
            const data = await response.json();
            message = data.message || data.error || message;
        } catch (ignored) {
        }
        throw new Error(message);
    }
    if (response.status === 204) {
        return null;
    }
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

function toast(message, type = 'ok') {
    toastEl.textContent = message;
    toastEl.className = `toast show${type === 'error' ? ' error' : ''}`;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
        toastEl.className = 'toast';
    }, 3400);
}

function esc(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function fmtDateTime(value) {
    if (!value) {
        return '—';
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return esc(value);
    }
    return date.toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
}

function fmtDate(value) {
    if (!value) {
        return '—';
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return esc(value);
    }
    return date.toLocaleDateString('fr-FR');
}

function fmtMoney(value) {
    return moneyFormatter.format(Number(value ?? 0));
}

function badge(value) {
    const key = String(value ?? '');
    return `<span class="badge ${BADGE_CLASS[key] || 'gray'}">${esc(key)}</span>`;
}

function inactiveBadge() {
    return '<span class="badge red">INACTIF</span>';
}

function metric(label, value) {
    return `<div class="metric"><div class="label">${esc(label)}</div><div class="value">${esc(value)}</div></div>`;
}

function empty(message) {
    return `<div class="empty">${esc(message)}</div>`;
}

function fillSelect(id, items, labelFn, placeholder) {
    const select = document.getElementById(id);
    if (!select) {
        return;
    }
    const previous = select.value;
    const options = items.map(item => `<option value="${item.id}">${esc(labelFn(item))}</option>`).join('');
    select.innerHTML = (placeholder ? `<option value="">${esc(placeholder)}</option>` : '') + options;
    if (previous && Array.from(select.options).some(option => option.value === previous)) {
        select.value = previous;
    }
}

function renderKv(map, formatter = value => value) {
    const entries = Object.entries(map || {});
    if (!entries.length) {
        return '';
    }
    return entries.map(([key, value]) =>
        `<div class="kv"><span>${esc(key)}</span><strong>${esc(formatter(value))}</strong></div>`
    ).join('');
}

async function fetchSports() {
    state.sports = await api('/api/manager/sports');
}

async function fetchRooms() {
    state.rooms = await api('/api/manager/rooms');
}

async function fetchPlans() {
    state.plans = await api('/api/manager/plans');
}

async function fetchUsers() {
    state.users = await api('/api/manager/users');
}

async function fetchCoaches() {
    state.coaches = await api('/api/manager/coaches');
}

async function fetchSessions() {
    state.sessions = await api('/api/manager/sessions');
}

async function fetchMembers() {
    state.members = await api('/api/reception/members');
}

async function fetchReceptionPlans() {
    state.plans = await api('/api/reception/plans');
}

async function fetchReceptionSessions() {
    state.sessions = await api('/api/reception/sessions');
}

function navigate(name) {
    currentView = name;
    document.querySelectorAll('.nav-item').forEach(button => {
        button.classList.toggle('active', button.dataset.view === name);
    });
    const meta = VIEW_META[name];
    pageTitle.textContent = meta[0];
    pageSubtitle.textContent = meta[1];
    renderCurrent();
}

async function renderCurrent() {
    try {
        if (currentView === 'manager') {
            await renderManager();
        } else if (currentView === 'reception') {
            await renderReception();
        } else if (currentView === 'reports') {
            await renderReports();
        } else {
            await renderStaff();
        }
    } catch (error) {
        toast(error.message, 'error');
    }
}

function managerSkeleton() {
    return `
        <div class="grid two">
            <section class="card">
                <div class="card-head"><h2>Sports</h2><span class="hint">Disciplines proposées</span></div>
                <form data-form="sport" class="form inline">
                    <input name="name" placeholder="Nom du sport" required>
                    <input name="description" placeholder="Description">
                    <button class="btn primary">Ajouter</button>
                </form>
                <div id="sports-table" class="table-wrap"></div>
            </section>
            <section class="card">
                <div class="card-head"><h2>Salles</h2><span class="hint">Espaces et capacités</span></div>
                <form data-form="room" class="form inline">
                    <input name="name" placeholder="Nom de la salle" required>
                    <input name="type" placeholder="Type">
                    <input name="capacity" type="number" min="1" placeholder="Capacité" required>
                    <button class="btn primary">Ajouter</button>
                </form>
                <div id="rooms-table" class="table-wrap"></div>
            </section>
        </div>

        <section class="card">
            <div class="card-head"><h2>Formules d'abonnement</h2><span class="hint">Prix et sports inclus</span></div>
            <form data-form="plan" class="form grid-form">
                <label>Nom<input name="name" required></label>
                <label>Description<input name="description"></label>
                <label>Prix (MAD)<input name="price" type="number" min="0" step="0.01" required></label>
                <label>Durée (mois)<input name="durationMonths" type="number" min="1" required></label>
                <div class="checkbox-group" id="plan-sports"></div>
                <button class="btn primary">Ajouter la formule</button>
            </form>
            <div id="plans-table" class="table-wrap"></div>
        </section>

        <div class="grid two">
            <section class="card">
                <div class="card-head"><h2>Utilisateurs</h2><span class="hint">Comptes et rôles</span></div>
                <form data-form="user" class="form grid-form">
                    <label>Prénom<input name="firstName" required></label>
                    <label>Nom<input name="lastName" required></label>
                    <label>Email<input name="email" type="email" required></label>
                    <label>Mot de passe<input name="password" type="password" minlength="4" required></label>
                    <label>Téléphone<input name="phone"></label>
                    <div class="checkbox-group">
                        ${ROLE_LIST.map(role => `<label><input type="checkbox" name="roles" value="${role}"> ${role}</label>`).join('')}
                    </div>
                    <button class="btn primary">Créer</button>
                </form>
                <div id="users-table" class="table-wrap"></div>
            </section>

            <section class="card">
                <div class="card-head"><h2>Profils coach</h2><span class="hint">Spécialités et certifications</span></div>
                <form data-form="coach" class="form grid-form">
                    <label>Utilisateur<select name="userId" id="coach-user" required></select></label>
                    <label>Bio<input name="bio"></label>
                    <label>Certification<input name="certification"></label>
                    <div class="checkbox-group" id="coach-sports"></div>
                    <button class="btn primary">Créer le profil</button>
                </form>
                <div id="coaches-table" class="table-wrap"></div>
            </section>
        </div>

        <section class="card">
            <div class="card-head"><h2>Séances</h2><span class="hint">Planification par sport, salle et coach</span></div>
            <form data-form="session" class="form grid-form">
                <label>Sport<select name="sportId" id="session-sport" required></select></label>
                <label>Salle<select name="roomId" id="session-room" required></select></label>
                <label>Coach<select name="coachId" id="session-coach"></select></label>
                <label>Début<input name="startTime" type="datetime-local" required></label>
                <label>Fin<input name="endTime" type="datetime-local" required></label>
                <label>Capacité<input name="capacity" type="number" min="1" required></label>
                <button class="btn primary">Créer la séance</button>
            </form>
            <div id="sessions-table" class="table-wrap"></div>
        </section>

        <section class="card">
            <div class="card-head">
                <h2>Journal d'audit</h2>
                <div class="form inline">
                    <select id="audit-action">
                        <option value="">Toutes les actions</option>
                        ${HISTORY_ACTIONS.map(action => `<option value="${action}">${action}</option>`).join('')}
                    </select>
                    <input id="audit-user" type="number" placeholder="ID utilisateur">
                    <button class="btn ghost" id="audit-refresh" type="button">Filtrer</button>
                </div>
            </div>
            <div id="audit-table" class="table-wrap"></div>
        </section>
    `;
}

async function renderManager() {
    viewEl.innerHTML = managerSkeleton();
    await Promise.all([
        fetchSports(), fetchRooms(), fetchPlans(), fetchUsers(), fetchCoaches(), fetchSessions()
    ]);
    renderSportsTable();
    renderRoomsTable();
    renderPlansTable();
    renderUsersTable();
    renderCoachesTable();
    renderSessionsTable();
    fillManagerSelects();
    document.getElementById('audit-refresh').addEventListener('click', loadAuditLogs);
    await loadAuditLogs();
}

function fillManagerSelects() {
    fillSelect('coach-user', state.users, user => `${user.firstName} ${user.lastName} (${user.email})`);
    fillSelect('session-sport', state.sports, sport => sport.name);
    fillSelect('session-room', state.rooms, room => `${room.name} (${room.capacity} places)`);
    fillSelect('session-coach', state.coaches, coach => coach.fullName, 'Aucun coach');

    const planSports = document.getElementById('plan-sports');
    if (planSports) {
        planSports.innerHTML = state.sports.map(sport =>
            `<label><input type="checkbox" name="sportIds" value="${sport.id}"> ${esc(sport.name)}</label>`
        ).join('');
    }
    const coachSports = document.getElementById('coach-sports');
    if (coachSports) {
        coachSports.innerHTML = state.sports.map(sport =>
            `<label><input type="checkbox" name="sportIds" value="${sport.id}"> ${esc(sport.name)}</label>`
        ).join('');
    }
}

function renderSportsTable() {
    const target = document.getElementById('sports-table');
    if (!target) {
        return;
    }
    target.innerHTML = state.sports.length ? `
        <table>
            <thead><tr><th>ID</th><th>Nom</th><th>Description</th><th>Statut</th><th></th></tr></thead>
            <tbody>
                ${state.sports.map(sport => `
                    <tr>
                        <td>${sport.id}</td>
                        <td><strong>${esc(sport.name)}</strong></td>
                        <td>${esc(sport.description || '—')}</td>
                        <td>${sport.active ? badge('ACTIVE') : inactiveBadge()}</td>
                        <td><button class="btn small danger" data-action="deactivate-sport" data-id="${sport.id}">Désactiver</button></td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucun sport enregistré');
}

function renderRoomsTable() {
    const target = document.getElementById('rooms-table');
    if (!target) {
        return;
    }
    target.innerHTML = state.rooms.length ? `
        <table>
            <thead><tr><th>ID</th><th>Nom</th><th>Type</th><th>Capacité</th><th>Statut</th><th></th></tr></thead>
            <tbody>
                ${state.rooms.map(room => `
                    <tr>
                        <td>${room.id}</td>
                        <td><strong>${esc(room.name)}</strong></td>
                        <td>${esc(room.type || '—')}</td>
                        <td>${room.capacity}</td>
                        <td>${room.active ? badge('ACTIVE') : inactiveBadge()}</td>
                        <td><button class="btn small danger" data-action="deactivate-room" data-id="${room.id}">Désactiver</button></td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucune salle enregistrée');
}

function renderPlansTable() {
    const target = document.getElementById('plans-table');
    if (!target) {
        return;
    }
    target.innerHTML = state.plans.length ? `
        <table>
            <thead><tr><th>ID</th><th>Nom</th><th>Prix</th><th>Durée</th><th>Sports inclus</th><th>Statut</th><th></th></tr></thead>
            <tbody>
                ${state.plans.map(plan => `
                    <tr>
                        <td>${plan.id}</td>
                        <td><strong>${esc(plan.name)}</strong></td>
                        <td>${fmtMoney(plan.price)}</td>
                        <td>${plan.durationMonths} mois</td>
                        <td>${plan.includedSports.map(sport => `<span class="chip">${esc(sport.name)}</span>`).join('') || '—'}</td>
                        <td>${plan.active ? badge('ACTIVE') : inactiveBadge()}</td>
                        <td><button class="btn small danger" data-action="deactivate-plan" data-id="${plan.id}">Désactiver</button></td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucune formule enregistrée');
}

function renderUsersTable() {
    const target = document.getElementById('users-table');
    if (!target) {
        return;
    }
    target.innerHTML = state.users.length ? `
        <table>
            <thead><tr><th>ID</th><th>Utilisateur</th><th>Rôles</th><th>Coach</th><th></th></tr></thead>
            <tbody>
                ${state.users.map(user => `
                    <tr>
                        <td>${user.id}</td>
                        <td><strong>${esc(user.firstName)} ${esc(user.lastName)}</strong><br><span class="hint">${esc(user.email)}</span></td>
                        <td>${user.roles.map(role => badge(role)).join(' ')}</td>
                        <td>${user.coach ? badge('COACH') : '—'}</td>
                        <td><button class="btn small ghost" data-action="edit-roles" data-id="${user.id}">Rôles</button></td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucun utilisateur');
}

function renderCoachesTable() {
    const target = document.getElementById('coaches-table');
    if (!target) {
        return;
    }
    target.innerHTML = state.coaches.length ? `
        <table>
            <thead><tr><th>ID</th><th>Coach</th><th>Spécialités</th><th>Certification</th></tr></thead>
            <tbody>
                ${state.coaches.map(coach => `
                    <tr>
                        <td>${coach.id}</td>
                        <td><strong>${esc(coach.fullName)}</strong></td>
                        <td>${coach.specialties.map(sport => `<span class="chip">${esc(sport.name)}</span>`).join('') || '—'}</td>
                        <td>${esc(coach.certification || '—')}</td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucun profil coach');
}

function renderSessionsTable() {
    const target = document.getElementById('sessions-table');
    if (!target) {
        return;
    }
    target.innerHTML = state.sessions.length ? `
        <table>
            <thead><tr><th>ID</th><th>Sport</th><th>Salle</th><th>Coach</th><th>Début</th><th>Fin</th><th>Places</th><th>Statut</th><th></th></tr></thead>
            <tbody>
                ${state.sessions.map(session => `
                    <tr>
                        <td>${session.id}</td>
                        <td><strong>${esc(session.sportName)}</strong></td>
                        <td>${esc(session.roomName)}</td>
                        <td>${esc(session.coachName || '—')}</td>
                        <td>${fmtDateTime(session.startTime)}</td>
                        <td>${fmtDateTime(session.endTime)}</td>
                        <td>${session.availablePlaces}/${session.capacity}</td>
                        <td>${badge(session.status)}</td>
                        <td class="actions">
                            ${session.status === 'SCHEDULED' ? `
                                <button class="btn small danger" data-action="cancel-session" data-id="${session.id}">Annuler</button>
                                <button class="btn small ghost" data-action="complete-session" data-id="${session.id}">Clôturer</button>
                            ` : ''}
                        </td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucune séance planifiée');
}

async function loadAuditLogs() {
    const target = document.getElementById('audit-table');
    if (!target) {
        return;
    }
    const params = new URLSearchParams();
    const action = document.getElementById('audit-action')?.value;
    const userId = document.getElementById('audit-user')?.value;
    if (action) {
        params.set('action', action);
    }
    if (userId) {
        params.set('userId', userId);
    }
    const logs = await api('/api/manager/audit-logs' + (params.toString() ? `?${params}` : ''));
    target.innerHTML = logs.length ? `
        <table>
            <thead><tr><th>ID</th><th>Date</th><th>Action</th><th>Utilisateur</th><th>Description</th><th>Entité</th></tr></thead>
            <tbody>
                ${logs.map(log => `
                    <tr>
                        <td>${log.id}</td>
                        <td>${fmtDateTime(log.createdAt)}</td>
                        <td>${badge(log.action)}</td>
                        <td>${esc(log.user || 'système')}</td>
                        <td>${esc(log.description || '—')}</td>
                        <td>${esc(log.entityType || '—')}${log.entityId ? ` #${log.entityId}` : ''}</td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucun événement dans le journal');
}

function receptionSkeleton() {
    return `
        <section class="card">
            <div class="card-head"><h2>Membres</h2><span class="hint">Accueil et présence</span></div>
            <div id="members-table" class="table-wrap"></div>
        </section>

        <div class="grid two">
            <section class="card">
                <div class="card-head"><h2>Enregistrer un visiteur</h2></div>
                <form data-form="visitor" class="form grid-form">
                    <label>Prénom<input name="firstName" required></label>
                    <label>Nom<input name="lastName" required></label>
                    <label>Email<input name="email" type="email" required></label>
                    <label>Mot de passe<input name="password" type="password" minlength="4" required></label>
                    <label>Téléphone<input name="phone"></label>
                    <button class="btn primary">Enregistrer</button>
                </form>
            </section>

            <section class="card">
                <div class="card-head"><h2>Créer un abonnement</h2></div>
                <form data-form="subscription" class="form grid-form">
                    <label>Membre<select name="userId" id="sub-member" required></select></label>
                    <label>Formule<select name="planId" id="sub-plan" required></select></label>
                    <label>Paiement<select name="method">${PAYMENT_METHODS.map(method => `<option value="${method}">${method}</option>`).join('')}</select></label>
                    <label>Référence<input name="reference"></label>
                    <button class="btn primary">Créer l'abonnement</button>
                </form>
            </section>
        </div>

        <div class="grid two">
            <section class="card">
                <div class="card-head"><h2>Réserver pour un membre</h2></div>
                <form data-form="booking" class="form grid-form">
                    <label>Membre<select name="userId" id="book-member" required></select></label>
                    <label>Séance<select name="sessionId" id="book-session" required></select></label>
                    <button class="btn primary">Réserver</button>
                </form>
            </section>

            <section class="card">
                <div class="card-head"><h2>Présences en cours</h2></div>
                <div id="open-checkins" class="table-wrap"></div>
            </section>
        </div>

        <section class="card">
            <div class="card-head"><h2>Détails membre</h2></div>
            <div class="form inline">
                <select id="detail-member"></select>
                <button class="btn ghost" id="detail-sub-btn" type="button">Abonnements</button>
                <button class="btn ghost" id="detail-book-btn" type="button">Réservations</button>
            </div>
            <div id="member-details"></div>
        </section>
    `;
}

async function renderReception() {
    viewEl.innerHTML = receptionSkeleton();
    await Promise.all([fetchMembers(), fetchReceptionPlans(), fetchReceptionSessions()]);
    renderMembersTable();
    fillSelect('sub-member', state.members, member => `${member.firstName} ${member.lastName} (${member.email})`);
    fillSelect('book-member', state.members, member => `${member.firstName} ${member.lastName} (${member.email})`);
    fillSelect('detail-member', state.members, member => `${member.firstName} ${member.lastName}`);
    fillSelect('sub-plan', state.plans, plan => `${plan.name} — ${fmtMoney(plan.price)} (${plan.durationMonths} mois)`);
    fillSelect('book-session', state.sessions, session =>
        `${session.sportName} — ${fmtDateTime(session.startTime)} — ${session.availablePlaces} place(s)`);

    document.getElementById('detail-sub-btn').addEventListener('click', async () => {
        try {
            await showMemberSubscriptions(document.getElementById('detail-member').value);
        } catch (error) {
            toast(error.message, 'error');
        }
    });
    document.getElementById('detail-book-btn').addEventListener('click', async () => {
        try {
            await showMemberBookings(document.getElementById('detail-member').value);
        } catch (error) {
            toast(error.message, 'error');
        }
    });
    await loadOpenCheckIns();
}

function renderMembersTable() {
    const target = document.getElementById('members-table');
    if (!target) {
        return;
    }
    target.innerHTML = state.members.length ? `
        <table>
            <thead><tr><th>ID</th><th>Membre</th><th>Rôles</th><th>Actions</th></tr></thead>
            <tbody>
                ${state.members.map(member => `
                    <tr>
                        <td>${member.id}</td>
                        <td><strong>${esc(member.firstName)} ${esc(member.lastName)}</strong><br><span class="hint">${esc(member.email)}</span></td>
                        <td>${member.roles.map(role => badge(role)).join(' ')}</td>
                        <td class="actions">
                            <button class="btn small primary" data-action="check-in" data-id="${member.id}">Check-in</button>
                            <button class="btn small ghost" data-action="check-out" data-id="${member.id}">Check-out</button>
                            <button class="btn small ghost" data-action="member-subscriptions" data-id="${member.id}">Abonnements</button>
                            <button class="btn small ghost" data-action="member-bookings" data-id="${member.id}">Réservations</button>
                        </td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucun membre');
}

async function loadOpenCheckIns() {
    const target = document.getElementById('open-checkins');
    if (!target) {
        return;
    }
    const list = await api('/api/reception/check-ins/open');
    target.innerHTML = list.length ? `
        <table>
            <thead><tr><th>ID</th><th>Membre</th><th>Entrée</th><th>Durée</th><th></th></tr></thead>
            <tbody>
                ${list.map(entry => `
                    <tr>
                        <td>${entry.id}</td>
                        <td><strong>${esc(entry.userName)}</strong></td>
                        <td>${fmtDateTime(entry.checkInTime)}</td>
                        <td>${entry.durationMinutes} min</td>
                        <td><button class="btn small danger" data-action="check-out" data-id="${entry.userId}">Check-out</button></td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucune présence en cours');
}

async function showMemberSubscriptions(userId) {
    if (!userId) {
        toast('Sélectionnez un membre', 'error');
        return;
    }
    const select = document.getElementById('detail-member');
    if (select) {
        select.value = userId;
    }
    const details = document.getElementById('member-details');
    if (!details) {
        return;
    }
    const subscriptions = await api(`/api/reception/members/${userId}/subscriptions`);
    details.innerHTML = subscriptions.length ? `
        <div class="table-wrap">
            <table>
                <thead><tr><th>ID</th><th>Formule</th><th>Début</th><th>Fin</th><th>Statut</th><th>Payé</th></tr></thead>
                <tbody>
                    ${subscriptions.map(subscription => `
                        <tr>
                            <td>${subscription.id}</td>
                            <td>${esc(subscription.planName)}</td>
                            <td>${fmtDate(subscription.startDate)}</td>
                            <td>${fmtDate(subscription.endDate)}</td>
                            <td>${badge(subscription.status)}</td>
                            <td>${fmtMoney(subscription.totalPaid)}</td>
                        </tr>`).join('')}
                </tbody>
            </table>
        </div>` : empty('Aucun abonnement pour ce membre');
}

async function showMemberBookings(userId) {
    if (!userId) {
        toast('Sélectionnez un membre', 'error');
        return;
    }
    const select = document.getElementById('detail-member');
    if (select) {
        select.value = userId;
    }
    const details = document.getElementById('member-details');
    if (!details) {
        return;
    }
    const bookings = await api(`/api/reception/members/${userId}/bookings`);
    details.innerHTML = bookings.length ? `
        <div class="table-wrap">
            <table>
                <thead><tr><th>ID</th><th>Sport</th><th>Début</th><th>Statut</th><th>Créée le</th></tr></thead>
                <tbody>
                    ${bookings.map(booking => `
                        <tr>
                            <td>${booking.id}</td>
                            <td>${esc(booking.sportName)}</td>
                            <td>${fmtDateTime(booking.startTime)}</td>
                            <td>${badge(booking.status)}</td>
                            <td>${fmtDateTime(booking.createdAt)}</td>
                        </tr>`).join('')}
                </tbody>
            </table>
        </div>` : empty('Aucune réservation pour ce membre');
}

async function renderReports() {
    viewEl.innerHTML = `
        <section class="card">
            <div class="card-head"><h2>Période des rapports</h2><span class="hint">Laissez vide pour la période par défaut</span></div>
            <div class="form inline">
                <label>Du<input type="datetime-local" id="report-from"></label>
                <label>Au<input type="datetime-local" id="report-to"></label>
                <button class="btn primary" id="report-load" type="button">Générer les rapports</button>
            </div>
        </section>
        <div id="reports-content"></div>
    `;
    document.getElementById('report-load').addEventListener('click', () => loadReports());
    await loadReports();
}

async function loadReports() {
    const content = document.getElementById('reports-content');
    if (!content) {
        return;
    }
    const params = new URLSearchParams();
    const from = document.getElementById('report-from')?.value;
    const to = document.getElementById('report-to')?.value;
    if (from) {
        params.set('from', from);
    }
    if (to) {
        params.set('to', to);
    }
    const query = params.toString() ? `?${params}` : '';

    const [payments, subscriptions, staff] = await Promise.all([
        api(`/api/reports/payments${query}`),
        api('/api/reports/subscriptions'),
        api(`/api/reports/staff-hours${query}`)
    ]);

    content.innerHTML = `
        <section class="card">
            <div class="card-head"><h2>Rapport des paiements</h2></div>
            <div class="summary-grid">
                ${metric('Total encaissé', fmtMoney(payments.totalPaid))}
                ${metric('Paiements réussis', payments.paidCount)}
                ${metric('Période', `${fmtDateTime(payments.from)} → ${fmtDateTime(payments.to)}`)}
            </div>
            <div class="split">
                <div><h3>Par moyen de paiement</h3>${renderKv(payments.byMethod, fmtMoney) || empty('Aucune donnée')}</div>
                <div><h3>Par statut</h3>${renderKv(payments.byStatus) || empty('Aucune donnée')}</div>
            </div>
            <div class="table-wrap">${paymentsTable(payments.payments)}</div>
        </section>

        <section class="card">
            <div class="card-head"><h2>Rapport des abonnements</h2></div>
            <div class="summary-grid">
                ${metric('Abonnements', subscriptions.total)}
                ${metric('Actifs', subscriptions.active)}
                ${metric('En attente', subscriptions.pending)}
                ${metric('Expirés', subscriptions.expired)}
                ${metric('Annulés', subscriptions.cancelled)}
                ${metric('Revenus', fmtMoney(subscriptions.revenue))}
            </div>
            <div class="table-wrap">${subscriptionsTable(subscriptions.recent)}</div>
        </section>

        <section class="card">
            <div class="card-head"><h2>Heures du personnel</h2></div>
            <div class="summary-grid">
                ${metric('Heures totales', `${staff.totalHours} h`)}
                ${metric('Shifts', staff.totalShifts)}
                ${metric('Période', `${fmtDateTime(staff.from)} → ${fmtDateTime(staff.to)}`)}
            </div>
            <div class="table-wrap">${staffHoursTable(staff.rows)}</div>
        </section>
    `;
}

function paymentsTable(payments) {
    if (!payments || !payments.length) {
        return empty('Aucun paiement sur la période');
    }
    return `
        <table>
            <thead><tr><th>ID</th><th>Membre</th><th>Formule</th><th>Montant</th><th>Moyen</th><th>Statut</th><th>Date</th><th>Référence</th></tr></thead>
            <tbody>
                ${payments.map(payment => `
                    <tr>
                        <td>${payment.id}</td>
                        <td>${esc(payment.member)}</td>
                        <td>${esc(payment.plan)}</td>
                        <td><strong>${fmtMoney(payment.amount)}</strong></td>
                        <td>${esc(payment.method)}</td>
                        <td>${badge(payment.status)}</td>
                        <td>${fmtDateTime(payment.paymentDate)}</td>
                        <td>${esc(payment.reference || '—')}</td>
                    </tr>`).join('')}
            </tbody>
        </table>`;
}

function subscriptionsTable(subscriptions) {
    if (!subscriptions || !subscriptions.length) {
        return empty('Aucun abonnement');
    }
    return `
        <table>
            <thead><tr><th>ID</th><th>Membre</th><th>Formule</th><th>Début</th><th>Fin</th><th>Statut</th><th>Payé</th></tr></thead>
            <tbody>
                ${subscriptions.map(subscription => `
                    <tr>
                        <td>${subscription.id}</td>
                        <td>${esc(subscription.member)}</td>
                        <td>${esc(subscription.plan)}</td>
                        <td>${fmtDate(subscription.startDate)}</td>
                        <td>${fmtDate(subscription.endDate)}</td>
                        <td>${badge(subscription.status)}</td>
                        <td>${fmtMoney(subscription.totalPaid)}</td>
                    </tr>`).join('')}
            </tbody>
        </table>`;
}

function staffHoursTable(rows) {
    if (!rows || !rows.length) {
        return empty('Aucune heure enregistrée sur la période');
    }
    return `
        <table>
            <thead><tr><th>Coach</th><th>Heures</th><th>Shifts</th></tr></thead>
            <tbody>
                ${rows.map(row => `
                    <tr>
                        <td><strong>${esc(row.coachName)}</strong></td>
                        <td>${row.totalHours} h</td>
                        <td>${row.shifts}</td>
                    </tr>`).join('')}
            </tbody>
        </table>`;
}

async function renderStaff() {
    viewEl.innerHTML = `
        <section class="card">
            <div class="card-head"><h2>Pointage coach</h2><span class="hint">Check-in / check-out du temps de travail</span></div>
            <form data-form="work-checkin" class="form inline">
                <label>Coach<select name="coachId" id="work-coach" required></select></label>
                <button class="btn primary">Check-in</button>
            </form>
        </section>

        <section class="card">
            <div class="card-head"><h2>Shifts en cours</h2></div>
            <div id="open-shifts" class="table-wrap"></div>
        </section>

        <section class="card">
            <div class="card-head">
                <h2>Historique de pointage</h2>
                <div class="form inline">
                    <select id="work-filter-coach"></select>
                    <input type="datetime-local" id="work-from">
                    <input type="datetime-local" id="work-to">
                    <button class="btn ghost" id="work-filter" type="button">Filtrer</button>
                </div>
            </div>
            <div id="work-table" class="table-wrap"></div>
        </section>

        <section class="card">
            <div class="card-head"><h2>Heures travaillées</h2></div>
            <div id="work-report"></div>
        </section>
    `;

    await fetchCoaches();
    fillSelect('work-coach', state.coaches, coach => coach.fullName);
    fillSelect('work-filter-coach', state.coaches, coach => coach.fullName, 'Tous les coachs');

    document.getElementById('work-filter').addEventListener('click', async () => {
        try {
            const coachId = document.getElementById('work-filter-coach').value;
            const from = document.getElementById('work-from').value;
            const to = document.getElementById('work-to').value;
            await loadWorkList(coachId || null, from || null, to || null);
            await loadWorkReport(from || null, to || null);
        } catch (error) {
            toast(error.message, 'error');
        }
    });

    await Promise.all([loadWorkList(null, null, null), loadOpenShifts(), loadWorkReport(null, null)]);
}

async function loadWorkList(coachId, from, to) {
    const target = document.getElementById('work-table');
    if (!target) {
        return;
    }
    const params = new URLSearchParams();
    if (coachId) {
        params.set('coachId', coachId);
    }
    if (from) {
        params.set('from', from);
    }
    if (to) {
        params.set('to', to);
    }
    const records = await api('/api/staff/work' + (params.toString() ? `?${params}` : ''));
    target.innerHTML = records.length ? `
        <table>
            <thead><tr><th>ID</th><th>Coach</th><th>Entrée</th><th>Sortie</th><th>Heures</th><th>Statut</th></tr></thead>
            <tbody>
                ${records.map(record => `
                    <tr>
                        <td>${record.id}</td>
                        <td><strong>${esc(record.coachName)}</strong></td>
                        <td>${fmtDateTime(record.checkInTime)}</td>
                        <td>${record.checkOutTime ? fmtDateTime(record.checkOutTime) : '—'}</td>
                        <td>${record.hours} h</td>
                        <td>${record.open ? badge('PENDING') : badge('COMPLETED')}</td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucun pointage enregistré');
}

async function loadOpenShifts() {
    const target = document.getElementById('open-shifts');
    if (!target) {
        return;
    }
    const records = await api('/api/staff/work/open');
    target.innerHTML = records.length ? `
        <table>
            <thead><tr><th>ID</th><th>Coach</th><th>Entrée</th><th>Durée</th><th></th></tr></thead>
            <tbody>
                ${records.map(record => `
                    <tr>
                        <td>${record.id}</td>
                        <td><strong>${esc(record.coachName)}</strong></td>
                        <td>${fmtDateTime(record.checkInTime)}</td>
                        <td>${record.hours} h</td>
                        <td><button class="btn small danger" data-action="checkout-shift" data-id="${record.id}">Clôturer</button></td>
                    </tr>`).join('')}
            </tbody>
        </table>` : empty('Aucun shift en cours');
}

async function loadWorkReport(from, to) {
    const target = document.getElementById('work-report');
    if (!target) {
        return;
    }
    const params = new URLSearchParams();
    if (from) {
        params.set('from', from);
    }
    if (to) {
        params.set('to', to);
    }
    const report = await api('/api/staff/work/report' + (params.toString() ? `?${params}` : ''));
    target.innerHTML = `
        <div class="summary-grid">
            ${metric('Heures totales', `${report.totalHours} h`)}
            ${metric('Shifts', report.totalShifts)}
            ${metric('Période', `${fmtDateTime(report.from)} → ${fmtDateTime(report.to)}`)}
        </div>
        <div class="table-wrap">${staffHoursTable(report.rows)}</div>
    `;
}

async function handleSubmit(event) {
    const form = event.target.closest('form[data-form]');
    if (!form) {
        return;
    }
    event.preventDefault();
    const type = form.dataset.form;
    const data = new FormData(form);

    try {
        if (type === 'sport') {
            await api('/api/manager/sports', {
                method: 'POST',
                body: {
                    name: data.get('name'),
                    description: data.get('description')
                }
            });
            toast('Sport ajouté');
        } else if (type === 'room') {
            await api('/api/manager/rooms', {
                method: 'POST',
                body: {
                    name: data.get('name'),
                    type: data.get('type'),
                    capacity: Number(data.get('capacity'))
                }
            });
            toast('Salle ajoutée');
        } else if (type === 'plan') {
            const sportIds = Array.from(form.querySelectorAll('input[name="sportIds"]:checked'))
                .map(input => Number(input.value));
            await api('/api/manager/plans', {
                method: 'POST',
                body: {
                    name: data.get('name'),
                    description: data.get('description'),
                    price: Number(data.get('price')),
                    durationMonths: Number(data.get('durationMonths')),
                    sportIds
                }
            });
            toast('Formule ajoutée');
        } else if (type === 'user') {
            const roles = Array.from(form.querySelectorAll('input[name="roles"]:checked'))
                .map(input => input.value);
            await api('/api/manager/users', {
                method: 'POST',
                body: {
                    firstName: data.get('firstName'),
                    lastName: data.get('lastName'),
                    email: data.get('email'),
                    password: data.get('password'),
                    phone: data.get('phone'),
                    roles
                }
            });
            toast('Utilisateur créé');
        } else if (type === 'coach') {
            const sportIds = Array.from(form.querySelectorAll('input[name="sportIds"]:checked'))
                .map(input => Number(input.value));
            const userId = data.get('userId');
            await api(`/api/manager/users/${userId}/coach-profile`, {
                method: 'POST',
                body: {
                    bio: data.get('bio'),
                    certification: data.get('certification'),
                    sportIds
                }
            });
            toast('Profil coach créé');
        } else if (type === 'session') {
            await api('/api/manager/sessions', {
                method: 'POST',
                body: {
                    sportId: Number(data.get('sportId')),
                    roomId: Number(data.get('roomId')),
                    coachId: data.get('coachId') ? Number(data.get('coachId')) : null,
                    startTime: data.get('startTime'),
                    endTime: data.get('endTime'),
                    capacity: Number(data.get('capacity'))
                }
            });
            toast('Séance créée');
        } else if (type === 'visitor') {
            await api('/api/reception/visitors', {
                method: 'POST',
                body: {
                    firstName: data.get('firstName'),
                    lastName: data.get('lastName'),
                    email: data.get('email'),
                    password: data.get('password'),
                    phone: data.get('phone')
                }
            });
            toast('Visiteur enregistré');
        } else if (type === 'subscription') {
            await api('/api/reception/subscriptions', {
                method: 'POST',
                body: {
                    userId: Number(data.get('userId')),
                    planId: Number(data.get('planId')),
                    method: data.get('method'),
                    reference: data.get('reference')
                }
            });
            toast('Abonnement créé');
        } else if (type === 'booking') {
            await api('/api/reception/bookings', {
                method: 'POST',
                body: {
                    userId: Number(data.get('userId')),
                    sessionId: Number(data.get('sessionId'))
                }
            });
            toast('Réservation confirmée');
        } else if (type === 'work-checkin') {
            await api('/api/staff/work/check-in', {
                method: 'POST',
                body: {
                    coachId: Number(data.get('coachId'))
                }
            });
            toast('Check-in enregistré');
        }
        await renderCurrent();
    } catch (error) {
        toast(error.message, 'error');
    }
}

async function handleAction(event) {
    const button = event.target.closest('[data-action]');
    if (!button) {
        return;
    }
    const action = button.dataset.action;
    const id = button.dataset.id;

    try {
        if (action === 'deactivate-sport') {
            await api(`/api/manager/sports/${id}`, { method: 'DELETE' });
            toast('Sport désactivé');
        } else if (action === 'deactivate-room') {
            await api(`/api/manager/rooms/${id}`, { method: 'DELETE' });
            toast('Salle désactivée');
        } else if (action === 'deactivate-plan') {
            await api(`/api/manager/plans/${id}`, { method: 'DELETE' });
            toast('Formule désactivée');
        } else if (action === 'edit-roles') {
            const user = state.users.find(item => String(item.id) === String(id));
            if (!user) {
                return;
            }
            const input = prompt(
                `Rôles de ${user.firstName} ${user.lastName} (séparés par des virgules)`,
                user.roles.join(',')
            );
            if (input === null) {
                return;
            }
            const roles = input.split(',').map(role => role.trim().toUpperCase()).filter(Boolean);
            await api(`/api/manager/users/${id}/roles`, { method: 'PUT', body: roles });
            toast('Rôles mis à jour');
        } else if (action === 'cancel-session') {
            await api(`/api/manager/sessions/${id}/cancel`, { method: 'POST' });
            toast('Séance annulée');
        } else if (action === 'complete-session') {
            await api(`/api/manager/sessions/${id}/complete`, { method: 'POST' });
            toast('Séance clôturée');
        } else if (action === 'check-in') {
            await api(`/api/reception/members/${id}/check-in`, { method: 'POST' });
            toast('Check-in effectué');
        } else if (action === 'check-out') {
            await api(`/api/reception/members/${id}/check-out`, { method: 'POST' });
            toast('Check-out effectué');
        } else if (action === 'checkout-shift') {
            await api(`/api/staff/work/${id}/check-out`, { method: 'POST' });
            toast('Shift clôturé');
        } else if (action === 'member-subscriptions') {
            await showMemberSubscriptions(id);
            return;
        } else if (action === 'member-bookings') {
            await showMemberBookings(id);
            return;
        }
        await renderCurrent();
    } catch (error) {
        toast(error.message, 'error');
    }
}

document.querySelectorAll('.nav-item').forEach(button => {
    button.addEventListener('click', () => navigate(button.dataset.view));
});
document.getElementById('refresh').addEventListener('click', () => renderCurrent());
viewEl.addEventListener('submit', handleSubmit);
viewEl.addEventListener('click', handleAction);

navigate('manager');
