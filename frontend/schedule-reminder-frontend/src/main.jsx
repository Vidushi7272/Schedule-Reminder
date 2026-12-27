import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';
import Login from './components/auth/login.jsx';
import Register from './components/auth/register.jsx';

const API = 'https://schedule-reminder-production-91748ffc.up.railway.app';


async function api(path, opt = {}) {
    const token = sessionStorage.getItem('accessToken');

    const r = await fetch(API + path, {
        ...opt,
        headers: {
            'Content-Type': 'application/json',
            ...(opt.headers || {}),
            ...(token ? { Authorization: `Bearer ${token}` } : {})
        }
    });

    const t = await r.text();

    let d = null;

    try {
        d = t ? JSON.parse(t) : null;
    } catch {
        d = t;
    }

    if (!r.ok) {
        throw new Error(
            d?.message ||
            d?.error ||
            (typeof d === 'string'
                ? d
                : `Request failed (${r.status})`)
        );
    }

    return d;
}

const fmt = v =>
    v
        ? new Date(v).toLocaleString([], {
            dateStyle: 'medium',
            timeStyle: 'short'
        })
        : '—';

const sid = r =>
    r?.subject?.id ?? r?.subjectId;

function allowed(v) {
    if (!v) {
        return ['ONCE', 'HOURLY', 'DAILY', 'WEEKLY'];
    }

    const d = new Date(v) - Date.now();
    const h = 3600000;

    if (d <= h) {
        return ['ONCE'];
    }

    if (d <= 24 * h) {
        return ['ONCE', 'HOURLY'];
    }

    if (d <= 7 * 24 * h) {
        return ['ONCE', 'HOURLY', 'DAILY'];
    }

    return ['ONCE', 'HOURLY', 'DAILY', 'WEEKLY'];
}


/* =========================
   APP
========================= */

function App() {

    const [authPage, setAuthPage] = useState(
        sessionStorage.getItem('accessToken') ? 'app' : 'login'
    );

    const [user, setUser] = useState(() => {
        try {
            return JSON.parse(sessionStorage.getItem('user'));
        } catch {
            return null;
        }
    });

    const handleLoginSuccess = (data) => {
        sessionStorage.setItem('accessToken', data.token);
        sessionStorage.setItem('tokenType', data.tokenType);
        sessionStorage.setItem('user', JSON.stringify({
            id: data.userId,
            name: data.name,
            role: data.role
        }));

        setUser({
            id: data.userId,
            name: data.name,
            role: data.role
        });

        setTab(data.role === 'ADMIN' ? 'admin' : 'dashboard');
        setAuthPage('app');
    };

    const handleLogout = () => {
        sessionStorage.removeItem('accessToken');
        sessionStorage.removeItem('tokenType');
        sessionStorage.removeItem('user');

        setUser(null);
        setAuthPage('login');
    };

    const weekDays = [
        'SUNDAY',
        'MONDAY',
        'TUESDAY',
        'WEDNESDAY',
        'THURSDAY',
        'FRIDAY',
        'SATURDAY'
    ];

    const [tab, setTab] = useState('dashboard');

    const [subjects, setSubjects] = useState([]);
    const [reminders, setReminders] = useState([]);
    const [entries, setEntries] = useState([]);
    const [notification, setNotification] = useState(null);
    useEffect(() => {
        if (authPage === 'app') {
            if (user?.role === 'ADMIN') {
                setSubjects([]);
                setReminders([]);
                setEntries([]);
                setErr('');
                setLoading(false);
                setTab('admin');
            } else {
                load();
                setTab('dashboard');
            }
        }
    }, [authPage, user?.role]);

    const [err, setErr] = useState('');
    const [loading, setLoading] = useState(true);

    // Start on today's day.
    const [timetableDay, setTimetableDay] = useState(
        weekDays[new Date().getDay()]
    );


    const load = async () => {

        if (user?.role === 'ADMIN') {
            setLoading(false);
            setErr('');
            return;
        }

        setLoading(true);
        setErr('');

        try {

            const [s, r, t] = await Promise.all([
                api('/Subject'),
                api('/Reminder'),
                api('/Entry')
            ]);

            const subjectData = s?.data ?? s;
            const reminderData = r?.data ?? r;
            const entryData = t?.data ?? t;

            setSubjects(Array.isArray(subjectData) ? subjectData : []);
            setReminders(Array.isArray(reminderData) ? reminderData : []);
            setEntries(Array.isArray(entryData) ? entryData : []);

        } catch (e) {

            setErr(e.message);

        } finally {

            setLoading(false);

        }
    };

    useEffect(() => {
        if (!reminders.length) return;

        const checkReminders = () => {
            const now = new Date();

            reminders.forEach(reminder => {
                if (
                    !reminder.completed &&
                    reminder.nextReminderTime &&
                    new Date(reminder.nextReminderTime) <= now
                ) {
                    notifyReminder(reminder, (data) => {
                        setNotification(data);
                    });
                }
            });
        };

        checkReminders();

        const interval = setInterval(checkReminders, 30000);

        return () => clearInterval(interval);
    }, [reminders]);

    // User data is loaded after authentication. Admins use the separate admin dashboard.


    if (authPage === 'login') {
        return (
            <Login
                onLoginSuccess={handleLoginSuccess}
                onRegisterClick={() => setAuthPage('register')}
            />
        );
    }

    if (authPage === 'register') {
        return (
            <Register
                onLoginClick={() => setAuthPage('login')}
            />
        );
    }

    return (

        <div className="app">

            <aside>

                <div className="brand">

                    <b>✓</b>

                    <span>
                        Schedule
                        <br />
                        <small>Reminder</small>
                    </span>

                </div>


                {(user?.role === 'ADMIN'
                    ? [['admin', '⚙', 'Admin dashboard']]
                    : [
                        ['dashboard', '⌂', 'Dashboard'],
                        ['timetable', '▦', 'Timetable'],
                        ['subjects', '◈', 'Subjects'],
                        ['reminders', '◷', 'Reminders']
                    ]
                ).map(x => (

                    <button
                        className={
                            tab === x[0]
                                ? 'nav active'
                                : 'nav'
                        }
                        onClick={() =>
                            setTab(x[0])
                        }
                        key={x[0]}
                    >

                        <i>{x[1]}</i>

                        {x[2]}

                    </button>

                ))}


                <div className="sidefoot">

                    <button onClick={load}>
                        ↻ Refresh
                    </button>

                    <button onClick={handleLogout}>
                        Log out
                    </button>

                    <small>
                        Logged in as {user?.name || 'User'}
                    </small>

                    <small className="role-label">
                        {user?.role || 'USER'} ACCOUNT
                    </small>

                    <small>
                        API: localhost:8081
                    </small>

                </div>

            </aside>
            {notification && (
                <div className="app-notification">
                    <div>
                        <strong>🔔 Reminder due</strong>
                        <div>{notification.title}</div>
                        <small>{notification.description}</small>
                    </div>

                    <button onClick={() => setNotification(null)}>
                        ×
                    </button>
                </div>
            )}

            <main className="main">

                <header>

                    <div>

                        <small>
                            {user?.role === 'ADMIN' ? 'ACCOUNT MANAGEMENT' : 'PERSONAL PLANNER'}
                        </small>

                        <h1>
                            {
                                tab === 'dashboard'
                                    ? 'Good evening'
                                    : tab === 'admin'
                                        ? 'Admin dashboard'
                                    : tab[0].toUpperCase() +
                                    tab.slice(1)
                            }
                        </h1>

                    </div>


                    <button onClick={load}>
                        Refresh
                    </button>

                </header>


                {err && (

                    <div className="error">

                        <b>
                            Backend error
                        </b>

                        <span>
                            {err}
                        </span>

                    </div>

                )}


                {user?.role === 'ADMIN' ? (
                    <AdminDashboard currentUser={user} />
                ) : loading ? (

                    <div className="empty">
                        Loading…
                    </div>

                ) : tab === 'dashboard' ? (

                    <Dashboard
                        setTab={setTab}
                        subjects={subjects}
                        reminders={reminders}
                        entries={entries}
                    />

                ) : tab === 'subjects' ? (

                    <Subjects
                        subjects={subjects}
                        reload={load}
                    />

                ) : tab === 'reminders' ? (

                    <Reminders
                        reminders={reminders}
                        subjects={subjects}
                        reload={load}
                    />

                ) : (

                    <Timetable
                        entries={entries}
                        subjects={subjects}
                        reminders={reminders}
                        reload={load}
                        day={timetableDay}
                        setDay={setTimetableDay}
                    />

                )}

            </main>

        </div>
    );
}

function AdminDashboard({ currentUser }) {
    const [users, setUsers] = useState([]);
    const [selectedUser, setSelectedUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [busyId, setBusyId] = useState(null);

    const loadUsers = async () => {
        setLoading(true);
        setError('');
        try {
            const response = await api('/admin/users');
            const list = Array.isArray(response) ? response : response?.data;
            setUsers(Array.isArray(list) ? list : []);
        } catch (e) {
            setError(e.message || 'Could not load registered users.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadUsers();
    }, []);

    const viewUser = async (id) => {
        try {
            const response = await api(`/admin/users/${id}`);
            setSelectedUser(response?.data ?? response);
        } catch (e) {
            setError(e.message || 'Could not load user details.');
        }
    };

    const changeStatus = async (user) => {
        const nextEnabled = !user.enabled;
        const action = nextEnabled ? 'enable' : 'disable';
        if (!window.confirm(`Are you sure you want to ${action} ${user.name}'s account?`)) return;

        setBusyId(user.id);
        setError('');
        try {
            const response = await api(
                `/admin/users/${user.id}/status?enabled=${nextEnabled}`,
                { method: 'PATCH' }
            );
            const updated = response?.data ?? response;
            setUsers(previous => previous.map(item => item.id === user.id ? updated : item));
            setSelectedUser(previous => previous?.id === user.id ? updated : previous);
        } catch (e) {
            setError(e.message || `Could not ${action} this account.`);
        } finally {
            setBusyId(null);
        }
    };

    const adminCount = users.filter(user => user.role === 'ADMIN').length;
    const activeCount = users.filter(user => user.enabled).length;

    return (
        <div className="admin-page">
            <section className="admin-welcome">
                <div>
                    <small>ADMINISTRATION</small>
                    <h2>Welcome, {currentUser?.name || 'Admin'}.</h2>
                    <p>Manage registered accounts and monitor account access.</p>
                </div>
                <span className="admin-mark">⚙</span>
            </section>

            <div className="admin-stats">
                <div className="admin-stat"><small>Total accounts</small><strong>{users.length}</strong></div>
                <div className="admin-stat"><small>Active accounts</small><strong>{activeCount}</strong></div>
                <div className="admin-stat"><small>Administrators</small><strong>{adminCount}</strong></div>
            </div>

            {error && <div className="error"><b>Admin action failed</b><span>{error}</span></div>}

            <section className="panel admin-users-panel">
                <div className="sect">
                    <div><h3>Registered users</h3><small className="admin-subtitle">View account details and manage access.</small></div>
                    <button type="button" onClick={loadUsers}>↻ Refresh</button>
                </div>

                {loading ? <div className="empty">Loading registered users…</div> : users.length === 0 ? (
                    <div className="empty">No registered users found.</div>
                ) : (
                    <div className="admin-table-wrap">
                        <table className="admin-table">
                            <thead><tr><th>User</th><th>Role</th><th>Status</th><th>Actions</th></tr></thead>
                            <tbody>
                                {users.map(user => (
                                    <tr key={user.id}>
                                        <td><strong>{user.name}</strong><small>{user.email}</small></td>
                                        <td><span className={`admin-role ${user.role === 'ADMIN' ? 'is-admin' : ''}`}>{user.role}</span></td>
                                        <td><span className={`admin-status ${user.enabled ? 'enabled' : 'disabled'}`}>{user.enabled ? 'Active' : 'Disabled'}</span></td>
                                        <td>
                                            <div className="admin-actions">
                                                <button type="button" onClick={() => viewUser(user.id)}>View</button>
                                                {user.id !== currentUser?.id && (
                                                    <button type="button" className={user.enabled ? 'danger-action' : 'enable-action'} disabled={busyId === user.id} onClick={() => changeStatus(user)}>
                                                        {busyId === user.id ? 'Saving…' : user.enabled ? 'Disable' : 'Enable'}
                                                    </button>
                                                )}
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </section>

            {selectedUser && (
                <section className="panel admin-detail-panel">
                    <div className="sect"><h3>Account details</h3><button type="button" onClick={() => setSelectedUser(null)}>Close</button></div>
                    <div className="admin-detail-grid">
                        <div><small>Name</small><strong>{selectedUser.name}</strong></div>
                        <div><small>Email</small><strong>{selectedUser.email}</strong></div>
                        <div><small>Role</small><strong>{selectedUser.role}</strong></div>
                        <div><small>Account status</small><strong>{selectedUser.enabled ? 'Active' : 'Disabled'}</strong></div>
                        <div><small>User ID</small><strong>#{selectedUser.id}</strong></div>
                    </div>
                </section>
            )}
        </div>
    );
}

function notifyReminder(reminder, showInApp) {
    const notified = JSON.parse(
        localStorage.getItem("notifiedReminders") || "{}"
    );

    const key = `${reminder.id}-${reminder.nextReminderTime}`;

    // Already notified this exact occurrence
    if (notified[key]) {
        return;
    }

    // IMPORTANT: mark it BEFORE showing anything
    notified[key] = true;

    localStorage.setItem(
        "notifiedReminders",
        JSON.stringify(notified)
    );

    // In-app notification
    showInApp({
        title: reminder.title,
        description:
            reminder.description || "Your reminder is due now."
    });

    // Browser notification
    if (
        "Notification" in window &&
        Notification.permission === "granted"
    ) {
        new Notification(`Reminder: ${reminder.title}`, {
            body: reminder.description || "Your reminder is due now."
        });
    }
}
/* =========================
   DASHBOARD
========================= */

function Dashboard({
                       setTab,
                       subjects,
                       reminders,
                       entries
                   }) {

    const pending =
        reminders.filter(r => !r.completed);

    const done =
        reminders.filter(r => r.completed);

    const up =
        [...pending]
            .sort(
                (a, b) =>
                    new Date(a.deadline) -
                    new Date(b.deadline)
            )
            .slice(0, 5);


    return (

        <div>

            <section className="hero">

                <div>

                    <small>
                        TODAY
                    </small>

                    <h2>
                        Keep your schedule visible.
                    </h2>

                    <p>
                        Subjects, timetable and reminders
                        in one place.
                    </p>

                </div>


                <button
                    className="primary"
                    onClick={() =>
                        setTab('reminders')
                    }
                >
                    + Add reminder
                </button>

            </section>


            <section className="workflow-guide" aria-label="How subjects and reminders work">
                <div className="workflow-guide-heading">
                    <span className="workflow-step-label">QUICK START</span>
                    <h3>Set up your reminders in 2 steps</h3>
                    <p>Every reminder belongs to a subject. Create a subject first, then attach reminders to it.</p>
                </div>
                <div className="workflow-steps">
                    <div className="workflow-step">
                        <span className="workflow-number">1</span>
                        <div>
                            <strong>Create a subject</strong>
                            <small>For example: DAA, DBMS, Gym or Personal.</small>
                            <button type="button" onClick={() => setTab('subjects')}>Go to Subjects →</button>
                        </div>
                    </div>
                    <div className="workflow-step">
                        <span className="workflow-number">2</span>
                        <div>
                            <strong>Add a reminder</strong>
                            <small>Choose the subject, set a deadline and select a repeat option.</small>
                            <button type="button" onClick={() => setTab('reminders')}>Create a reminder →</button>
                        </div>
                    </div>
                </div>
            </section>

            <div className="stats">

                {[
                    ['Subjects', subjects.length],
                    ['Pending', pending.length],
                    ['Completed', done.length],
                    ['Timetable', entries.length]
                ].map(x => (

                    <div key={x[0]}>

                        <small>
                            {x[0]}
                        </small>

                        <b>
                            {x[1]}
                        </b>

                    </div>

                ))}

            </div>


            <section>

                <div className="sect">

                    <h3>
                        Upcoming reminders
                    </h3>

                    <button
                        onClick={() =>
                            setTab('reminders')
                        }
                    >
                        View all →
                    </button>

                </div>


                {up.length ? (

                    <div className="list">

                        {up.map(r => (

                            <div
                                className="row"
                                key={r.id}
                            >

                                <span className="pill">
                                    {r.repeatType || 'ONCE'}
                                </span>

                                <div>

                                    <b>
                                        {r.title}
                                    </b>

                                    <small>
                                        {
                                            subjects.find(
                                                s =>
                                                    String(s.id) ===
                                                    String(sid(r))
                                            )?.title ||
                                            r.subject?.title ||
                                            'No subject'
                                        }
                                    </small>

                                </div>

                                <time>
                                    {fmt(r.deadline)}
                                </time>

                            </div>

                        ))}

                    </div>

                ) : (

                    <div className="empty">
                        No pending reminders.
                    </div>

                )}

            </section>

        </div>
    );
}


/* =========================
   SUBJECTS
========================= */

function Subjects({
                      subjects,
                      reload
                  }) {

    const [f, setF] = useState({
        title: '',
        color: '#7161e8'
    });

    const [msg, setMsg] =
        useState('');


    const add = async e => {

        e.preventDefault();

        try {

            await api('/Subject', {
                method: 'POST',
                body: JSON.stringify(f)
            });

            setF({
                title: '',
                color: '#7161e8'
            });

            setMsg('Added.');

            await reload();

        } catch (e) {

            setMsg(e.message);

        }
    };


    const del = async id => {

        if (!confirm('Delete this subject?')) {
            return;
        }

        try {

            await api(
                '/Subject/' + id,
                {
                    method: 'DELETE'
                }
            );

            await reload();

        } catch (e) {

            setMsg(e.message);

        }
    };


    return (

        <div className="grid2">

            <section className="panel">

                <h3>
                    Add subject
                </h3>

                <form onSubmit={add}>

                    <label>

                        Name

                        <input
                            required
                            maxLength="20"
                            value={f.title}
                            onChange={e =>
                                setF({
                                    ...f,
                                    title:
                                    e.target.value
                                })
                            }
                        />

                    </label>


                    <label>

                        Color

                        <input
                            type="color"
                            value={f.color}
                            onChange={e =>
                                setF({
                                    ...f,
                                    color:
                                    e.target.value
                                })
                            }
                        />

                    </label>


                    <button className="primary">
                        Add subject
                    </button>

                </form>


                {msg && (
                    <small>
                        {msg}
                    </small>
                )}

            </section>


            <section className="panel">

                <h3>
                    Subjects
                </h3>

                <div className="cards">

                    {subjects.map(s => (

                        <div
                            className="subject"
                            style={{
                                borderLeftColor:
                                    s.color ||
                                    '#7161e8'
                            }}
                            key={s.id}
                        >

                            <b>
                                {s.title}
                            </b>

                            <button
                                onClick={() =>
                                    del(s.id)
                                }
                            >
                                Delete
                            </button>

                        </div>

                    ))}

                </div>

            </section>

        </div>
    );
}


/* =========================
   REMINDERS
========================= */

function Reminders({
                       reminders,
                       subjects,
                       reload
                   }) {

    const fresh = () => ({
        title: '',
        description: '',
        deadline: new Date(
            Date.now() + 2 * 3600000
        ).toISOString().slice(0, 16),
        repeatType: 'ONCE',
        subjectId: subjects[0]?.id ?? ''
    });

    const [f, setF] =
        useState(fresh);

    const [edit, setEdit] =
        useState(null);

    const [msg, setMsg] =
        useState('');


    const opts = useMemo(
        () => allowed(f.deadline),
        [f.deadline]
    );


    useEffect(() => {

        if (!opts.includes(f.repeatType)) {

            setF(x => ({
                ...x,
                repeatType: opts[0]
            }));

        }

    }, [opts.join(',')]);


    const save = async e => {

        e.preventDefault();

        try {

            const body = {

                title: f.title,

                description:
                f.description,

                deadline:
                f.deadline,

                repeatType:
                f.repeatType,

                completed:
                    false,

                subject: {
                    id:
                        Number(f.subjectId)
                }

            };


            await api(
                edit
                    ? '/Reminder/' + edit
                    : '/Reminder',
                {
                    method:
                        edit
                            ? 'PUT'
                            : 'POST',
                    body:
                        JSON.stringify(body)
                }
            );


            setMsg(
                edit
                    ? 'Updated.'
                    : 'Created.'
            );

            setEdit(null);

            setF(fresh());

            await reload();

        } catch (e) {

            setMsg(e.message);

        }
    };


    const start = r => {

        setEdit(r.id);

        setF({

            title:
                r.title || '',

            description:
                r.description || '',

            deadline:
                r.deadline?.slice(0, 16) || '',

            repeatType:
                r.repeatType || 'ONCE',

            subjectId:
                sid(r) ||
                subjects[0]?.id ||
                ''

        });

    };


    const del = async id => {

        if (!confirm('Delete this reminder?')) {
            return;
        }

        try {

            await api(
                '/Reminder/' + id,
                {
                    method: 'DELETE'
                }
            );

            await reload();

        } catch (e) {

            setMsg(e.message);

        }
    };


    return (

        <div className="grid2">

            <section className="panel">

                <h3>
                    {
                        edit
                            ? 'Edit reminder'
                            : 'Create reminder'
                    }
                </h3>


                <form onSubmit={save}>

                    <label>

                        Title

                        <input
                            required
                            value={f.title}
                            onChange={e =>
                                setF({
                                    ...f,
                                    title:
                                    e.target.value
                                })
                            }
                        />

                    </label>


                    <label>

                        Description

                        <textarea
                            value={f.description}
                            onChange={e =>
                                setF({
                                    ...f,
                                    description:
                                    e.target.value
                                })
                            }
                        />

                    </label>


                    <label>

                        Subject

                        <select
                            required
                            value={f.subjectId}
                            onChange={e =>
                                setF({
                                    ...f,
                                    subjectId:
                                    e.target.value
                                })
                            }
                        >

                            <option value="">
                                Select subject
                            </option>

                            {subjects.map(s => (

                                <option
                                    key={s.id}
                                    value={s.id}
                                >
                                    {s.title}
                                </option>

                            ))}

                        </select>

                    </label>


                    <label>

                        Deadline

                        <input
                            required
                            type="datetime-local"
                            value={f.deadline}
                            onChange={e =>
                                setF({
                                    ...f,
                                    deadline:
                                    e.target.value
                                })
                            }
                        />

                    </label>


                    <div>

                        <label>
                            Repeat
                        </label>

                        <div className="repeats">

                            {opts.map(o => (

                                <button
                                    type="button"
                                    className={
                                        f.repeatType === o
                                            ? 'repeat active'
                                            : 'repeat'
                                    }
                                    onClick={() =>
                                        setF({
                                            ...f,
                                            repeatType: o
                                        })
                                    }
                                    key={o}
                                >
                                    {o}
                                </button>

                            ))}

                        </div>

                        <small>
                            Frontend suggestion;
                            backend remains the
                            final validator.
                        </small>

                    </div>


                    <button
                        className="primary"
                        disabled={!f.subjectId}
                    >
                        {
                            edit
                                ? 'Save changes'
                                : 'Create reminder'
                        }
                    </button>


                    {edit && (

                        <button
                            type="button"
                            onClick={() => {

                                setEdit(null);
                                setF(fresh());

                            }}
                        >
                            Cancel
                        </button>

                    )}


                    {msg && (
                        <small>
                            {msg}
                        </small>
                    )}

                </form>

            </section>


            <section className="panel">

                <div className="sect">

                    <h3>
                        All reminders
                    </h3>

                    <span>
                        {reminders.length}
                    </span>

                </div>


                <div className="list">

                    {reminders.map(r => (

                        <div
                            className={
                                r.completed
                                    ? 'row done'
                                    : 'row'
                            }
                            key={r.id}
                        >

                            <span className="check">
                                {
                                    r.completed
                                        ? '✓'
                                        : '○'
                                }
                            </span>


                            <div>

                                <b>
                                    {r.title}
                                </b>

                                <small>
                                    {
                                        subjects.find(
                                            s =>
                                                String(s.id) ===
                                                String(sid(r))
                                        )?.title ||
                                        r.subject?.title ||
                                        'No subject'
                                    }

                                    {' · '}

                                    {fmt(r.deadline)}
                                </small>

                                <small>
                                    {r.repeatType || 'ONCE'}
                                    {' · next '}
                                    {fmt(r.nextReminderTime)}
                                </small>

                            </div>


                            <div className="actions">

                                {!r.completed && (

                                    <button
                                        type="button"
                                        onClick={() =>
                                            start(r)
                                        }
                                    >
                                        Edit
                                    </button>

                                )}

                                <button
                                    type="button"
                                    onClick={() =>
                                        del(r.id)
                                    }
                                >
                                    Delete
                                </button>

                            </div>

                        </div>

                    ))}

                </div>

            </section>

        </div>
    );
}


/* =========================
   TIMETABLE
========================= */


function Timetable({
                       entries,
                       subjects,
                       reminders,
                       reload,
                       day,
                       setDay
                   }) {
    const days = [
        'MONDAY', 'TUESDAY', 'WEDNESDAY',
        'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'
    ];

    const [showForm, setShowForm] = useState(false);
    const [edit, setEdit] = useState(null);
    const [msg, setMsg] = useState('');

    const fresh = () => ({
        subjectId: subjects[0]?.id || '',
        day,
        startTime: '',
        endTime: ''
    });

    const [form, setForm] = useState(fresh);

    // Resolve the subject ID from either response format.
    const getSubjectId = (entry) =>
        entry.subjectId ??
        entry.subject?.id ??
        entry.subject?.subjectId ??
        null;

    // Find the matching subject from the loaded subjects list.
    const getSubject = (entry) => {
        const id = getSubjectId(entry);

        return subjects.find(
            s => String(s.id) === String(id)
        ) || entry.subject || null;
    };

    const rows = entries
        .filter(e => String(e.day).toUpperCase() === day)
        .sort((a, b) =>
            String(a.startTime).localeCompare(String(b.startTime))
        );

    const openAdd = () => {
        setEdit(null);
        setForm(fresh());
        setMsg('');
        setShowForm(true);
    };

    const openEdit = (entry) => {
        setEdit(entry.id);

        setForm({
            subjectId: getSubjectId(entry) ?? '',
            day: entry.day,
            startTime: entry.startTime?.slice(0, 5) || '',
            endTime: entry.endTime?.slice(0, 5) || ''
        });

        setMsg('');
        setShowForm(true);
    };

    const save = async (e) => {
        e.preventDefault();

        if (!form.subjectId) {
            setMsg('Please select a subject.');
            return;
        }

        if (!form.startTime || !form.endTime) {
            setMsg('Please enter both start and end time.');
            return;
        }

        if (form.startTime >= form.endTime) {
            setMsg('End time must be after start time.');
            return;
        }

        try {
            const body = {
                day: form.day,
                startTime: form.startTime + ':00',
                endTime: form.endTime + ':00',
                subject: {
                    id: Number(form.subjectId)
                }
            };

            await api(
                edit ? `/Entry/${edit}` : '/Entry',
                {
                    method: edit ? 'PUT' : 'POST',
                    body: JSON.stringify(body)
                }
            );

            setShowForm(false);
            setEdit(null);
            setMsg(edit ? 'Routine updated.' : 'Routine added.');

            await reload();
        } catch (e) {
            setMsg(e.message);
        }
    };

    const deleteOne = async (id) => {
        if (!window.confirm('Delete this routine?')) return;

        try {
            await api(`/Entry/${id}`, {
                method: 'DELETE'
            });

            await reload();
            setMsg('Routine deleted.');
        } catch (e) {
            setMsg(e.message);
        }
    };

    const deleteAll = async () => {
        if (!entries.length) {
            setMsg('There are no routines to delete.');
            return;
        }

        if (!window.confirm('Delete ALL timetable routines?')) return;

        try {
            await api('/Entry/all', {
                method: 'DELETE'
            });

            await reload();
            setMsg('All routines deleted.');
        } catch (e) {
            setMsg(e.message);
        }
    };

    return (
        <div>
            <div className="sect">
                <h3>Timetable</h3>

                <button
                    type="button"
                    onClick={deleteAll}
                    disabled={!entries.length}
                >
                    Delete All
                </button>
            </div>

            <div className="days">
                {days.map(d => (
                    <button
                        type="button"
                        className={d === day ? 'active' : ''}
                        onClick={() => {
                            setDay(d);

                            if (!showForm) {
                                setForm(f => ({
                                    ...f,
                                    day: d
                                }));
                            }
                        }}
                        key={d}
                    >
                        {d.slice(0, 3)}
                    </button>
                ))}
            </div>

            <div className="sect">
                <h3>{day}</h3>

                <button
                    type="button"
                    onClick={openAdd}
                >
                    + Add Routine
                </button>
            </div>

            {showForm && (
                <section className="panel">
                    <h3>{edit ? 'Edit Routine' : 'Add Routine'}</h3>

                    <form onSubmit={save}>
                        <label>
                            Subject

                            <select
                                required
                                value={form.subjectId}
                                onChange={e =>
                                    setForm({
                                        ...form,
                                        subjectId: e.target.value
                                    })
                                }
                            >
                                <option value="">Select subject</option>

                                {subjects.map(s => (
                                    <option key={s.id} value={s.id}>
                                        {s.title}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <label>
                            Day

                            <select
                                value={form.day}
                                onChange={e =>
                                    setForm({
                                        ...form,
                                        day: e.target.value
                                    })
                                }
                            >
                                {days.map(d => (
                                    <option key={d} value={d}>
                                        {d}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <label>
                            Start time

                            <input
                                type="time"
                                required
                                value={form.startTime}
                                onChange={e =>
                                    setForm({
                                        ...form,
                                        startTime: e.target.value
                                    })
                                }
                            />
                        </label>

                        <label>
                            End time

                            <input
                                type="time"
                                required
                                value={form.endTime}
                                onChange={e =>
                                    setForm({
                                        ...form,
                                        endTime: e.target.value
                                    })
                                }
                            />
                        </label>

                        <button type="submit" className="primary">
                            {edit ? 'Save Changes' : 'Add Routine'}
                        </button>

                        <button
                            type="button"
                            onClick={() => {
                                setShowForm(false);
                                setEdit(null);
                                setMsg('');
                            }}
                        >
                            Cancel
                        </button>

                        {msg && <small>{msg}</small>}
                    </form>
                </section>
            )}

            {!rows.length ? (
                <div className="empty">
                    No routines scheduled for {day}.
                </div>
            ) : (
                <div className="timeline">
                    {rows.map(e => {
                        const subject = getSubject(e);
                        const subjectId = getSubjectId(e);

                        const subjectReminders = reminders
                            .filter(r => {
                                const reminderSubjectId =
                                    r.subjectId ??
                                    r.subject?.id ??
                                    null;

                                return (
                                    String(reminderSubjectId) ===
                                    String(subjectId)
                                );
                            })
                            .filter(r => !r.completed)
                            .sort((a, b) =>
                                new Date(a.deadline) -
                                new Date(b.deadline)
                            );

                        return (
                            <div className="time" key={e.id}>
                                <time>
                                    {e.startTime?.slice(0, 5)}

                                    <small>
                                        {e.endTime?.slice(0, 5)}
                                    </small>
                                </time>

                                <div
                                    className="routine-info"
                                    style={{
                                        borderLeftColor:
                                            subject?.color || '#315b43'
                                    }}
                                >
                                    <b>
                                        {subject?.title || 'Unknown Subject'}
                                    </b>

                                    {subjectReminders.length > 0 && (
                                        <div className="subject-reminders">
                                            <strong>Upcoming reminders</strong>

                                            {subjectReminders.map(r => (
                                                <div
                                                    className="subject-reminder"
                                                    key={r.id}
                                                >
                                                    <span>{r.title}</span>

                                                    <small>
                                                        {fmt(r.deadline)}
                                                    </small>
                                                </div>
                                            ))}
                                        </div>
                                    )}

                                    <div className="actions">
                                        <button
                                            type="button"
                                            onClick={() => openEdit(e)}
                                        >
                                            Edit
                                        </button>

                                        <button
                                            type="button"
                                            onClick={() => deleteOne(e.id)}
                                        >
                                            Delete
                                        </button>
                                    </div>
                                </div>
                            </div>
                        );
                    })}
                </div>
            )}

            {msg && !showForm && <p className="error">{msg}</p>}
        </div>
    );
}



createRoot(
    document.getElementById('root')
).render(
    <App />
);
