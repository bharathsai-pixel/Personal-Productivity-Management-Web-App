(() => {
  const page = document.body.dataset.page;
  const navMap = {
    home: 'home',
    tasks: 'tasks',
    habits: 'habits',
    templates: 'templates',
    projects: 'projects',
    settings: 'settings',
  };

  const active = navMap[page];
  document.querySelectorAll('.side-link[data-nav]').forEach((link) => {
    if (link.dataset.nav === active) link.classList.add('active');
  });

  const sidebar = document.getElementById('sidebar');
  const menuBtn = document.getElementById('menuBtn');
  const SIDEBAR_STATE_KEY = 'ppm_sidebar_collapsed';

  function getRecentProjects(limit = 6) {
    return getJSON(LS.projects, []).slice(0, limit);
  }

  function mountSidebarChrome() {
    if (!sidebar) return;

    if (!sidebar.querySelector('.sidebar-logo')) {
      const logo = document.createElement('div');
      logo.className = 'sidebar-logo';
      logo.innerHTML = '<span class=\"logo-mark\">PP</span><span class=\"logo-text\">Personal Productivity<br>Management</span>';
      const firstLink = sidebar.querySelector('.side-link');
      if (firstLink) sidebar.insertBefore(logo, firstLink);
      else sidebar.appendChild(logo);
    }

    let recent = sidebar.querySelector('.sidebar-recent');
    if (!recent) {
      recent = document.createElement('section');
      recent.className = 'sidebar-recent';
      recent.innerHTML = '<h4>Your recent</h4><ul class=\"recent-list\" id=\"recentList\"></ul>';
      sidebar.appendChild(recent);
    }

    const listEl = recent.querySelector('#recentList');
    if (listEl) {
      const projects = getRecentProjects();
      listEl.innerHTML = '';
      if (!projects.length) {
        listEl.innerHTML = '<li>No projects yet</li>';
      } else {
        projects.forEach((project) => {
          const li = document.createElement('li');
          li.textContent = project.name || 'Untitled Project';
          li.title = project.name || 'Untitled Project';
          listEl.appendChild(li);
        });
      }
    }
  }

  function applySidebarState() {
    if (!sidebar) return;
    const isCollapsed = localStorage.getItem(SIDEBAR_STATE_KEY) === '1';
    if (window.innerWidth > 1080) {
      sidebar.classList.toggle('collapsed', isCollapsed);
      document.documentElement.style.setProperty('--sidebar-w', isCollapsed ? '92px' : '255px');
    }
  }

  if (sidebar && menuBtn) {
    menuBtn.addEventListener('click', () => {
      if (window.innerWidth <= 1080) return;
      sidebar.classList.toggle('collapsed');
      const collapsed = sidebar.classList.contains('collapsed');
      document.documentElement.style.setProperty('--sidebar-w', collapsed ? '92px' : '255px');
      localStorage.setItem(SIDEBAR_STATE_KEY, collapsed ? '1' : '0');
    });
  }

  const LS = {
    profile: 'ppm_profile_name',
    theme: 'ppm_theme',
    tasks: 'ppm_tasks',
    habits: 'ppm_habits',
    projects: 'ppm_projects',
    activeProject: 'ppm_active_project',
  };

  function getJSON(key, fallback) {
    try {
      return JSON.parse(localStorage.getItem(key) || JSON.stringify(fallback));
    } catch {
      return fallback;
    }
  }

  function setJSON(key, value) {
    localStorage.setItem(key, JSON.stringify(value));
  }

  window.PPM = { LS, getJSON, setJSON };
  mountSidebarChrome();
  applySidebarState();

  const profile = localStorage.getItem(LS.profile) || 'PP';
  const initials = profile.trim().split(' ').map((v) => v[0]).join('').slice(0, 2).toUpperCase() || 'PP';
  document.querySelectorAll('#profileBadge').forEach((el) => { el.textContent = initials; });

  const savedTheme = localStorage.getItem(LS.theme) || 'dark';
  if (savedTheme === 'light') document.body.classList.add('light');

  if (page === 'home') {
    const tasks = getJSON(LS.tasks, []);
    const habits = getJSON(LS.habits, []);
    const today = new Date().toISOString().slice(0, 10);

    const todayTasks = tasks.filter((t) => t.dueDate === today).length;
    const completed = tasks.filter((t) => t.completed).length;

    let habitDone = 0;
    let habitTotal = 0;
    habits.forEach((h) => {
      habitTotal += 1;
      if (h.checks && h.checks[today]) habitDone += 1;
    });

    const habitPercent = habitTotal ? Math.round((habitDone / habitTotal) * 100) : 0;
    const score = Math.min(100, Math.round((completed * 3) + (habitPercent * 0.7)));

    const statToday = document.getElementById('statToday');
    const statDone = document.getElementById('statDone');
    const statHabit = document.getElementById('statHabit');
    const statScore = document.getElementById('statScore');
    if (statToday) statToday.textContent = String(todayTasks);
    if (statDone) statDone.textContent = String(completed);
    if (statHabit) statHabit.textContent = `${habitPercent}%`;
    if (statScore) statScore.textContent = String(score);

    const quotes = [
      'Small progress every day compounds into big results.',
      'Focus on consistency, not intensity.',
      'You do not need more time, you need more clarity.',
      'Plan less perfectly, execute more consistently.',
      'Discipline is the bridge between goals and results.',
    ];
    const q = quotes[new Date().getDate() % quotes.length];
    const quoteEl = document.getElementById('motivationQuote');
    if (quoteEl) quoteEl.textContent = q;

    document.querySelectorAll('.create-action').forEach((btn) => {
      btn.addEventListener('click', () => {
        const name = btn.dataset.create || 'Custom Board';
        const projects = getJSON(LS.projects, []);
        projects.unshift({
          id: crypto.randomUUID(),
          name,
          editedAt: new Date().toLocaleString(),
          source: 'create',
        });
        setJSON(LS.projects, projects);
        if (name === 'Task Manager') {
          window.location.href = 'tasks.html';
          return;
        }
        if (name === 'Habit Tracker') {
          window.location.href = 'habits.html';
          return;
        }
        if (name === 'Weekly Planner') {
          window.location.href = 'templates.html';
          return;
        }
        window.location.href = 'projects.html';
      });
    });
  }

  if (page === 'projects') {
    const grid = document.getElementById('projectGrid');
    const search = document.getElementById('projectSearch');
    const addBtn = document.getElementById('newProjectBtn');
    let projects = getJSON(LS.projects, []);

    function renderProjects(filter = '') {
      const q = filter.trim().toLowerCase();
      const list = projects.filter((p) => (p.name || '').toLowerCase().includes(q));
      grid.innerHTML = '';

      if (!list.length) {
        grid.innerHTML = '<article class="project-card"><h3>No projects yet</h3><p>Create one using the New Project button.</p></article>';
        return;
      }

      list.forEach((project) => {
        const card = document.createElement('article');
        card.className = 'project-card';
        card.innerHTML = `
          <h3>${project.name}</h3>
          <p>Last edited: ${project.editedAt || 'N/A'}</p>
          <div class="project-actions">
            <button data-action="open">Open</button>
            <button data-action="rename">Rename</button>
            <button data-action="delete" class="danger">Delete</button>
          </div>
        `;

        card.addEventListener('click', (event) => {
          const target = event.target;
          if (!(target instanceof HTMLElement) || !target.dataset.action) return;
          const action = target.dataset.action;

          if (action === 'open') {
            localStorage.setItem(LS.activeProject, project.id);
            alert(`Opened project: ${project.name}`);
          }

          if (action === 'rename') {
            const next = prompt('Rename project', project.name);
            if (!next || !next.trim()) return;
            project.name = next.trim();
            project.editedAt = new Date().toLocaleString();
            setJSON(LS.projects, projects);
            renderProjects(search.value);
          }

          if (action === 'delete') {
            if (!confirm(`Delete "${project.name}"?`)) return;
            projects = projects.filter((p) => p.id !== project.id);
            setJSON(LS.projects, projects);
            renderProjects(search.value);
          }
        });

        grid.appendChild(card);
      });

      mountSidebarChrome();
    }

    addBtn.addEventListener('click', () => {
      const name = prompt('Project name', 'Untitled Board');
      if (!name || !name.trim()) return;
      projects.unshift({ id: crypto.randomUUID(), name: name.trim(), editedAt: new Date().toLocaleString(), source: 'manual' });
      setJSON(LS.projects, projects);
      renderProjects(search.value);
    });

    search.addEventListener('input', () => renderProjects(search.value));
    renderProjects();
  }

  if (page === 'settings') {
    const nameInput = document.getElementById('profileName');
    const saveProfileBtn = document.getElementById('saveProfileBtn');
    const darkBtn = document.getElementById('darkThemeBtn');
    const lightBtn = document.getElementById('lightThemeBtn');
    const clearBtn = document.getElementById('clearDataBtn');
    const resetBtn = document.getElementById('resetAppBtn');

    nameInput.value = localStorage.getItem(LS.profile) || '';

    function setTheme(theme) {
      localStorage.setItem(LS.theme, theme);
      document.body.classList.toggle('light', theme === 'light');
      darkBtn.classList.toggle('active', theme === 'dark');
      lightBtn.classList.toggle('active', theme === 'light');
    }

    setTheme(localStorage.getItem(LS.theme) || 'dark');

    saveProfileBtn.addEventListener('click', () => {
      const value = nameInput.value.trim();
      if (!value) return;
      localStorage.setItem(LS.profile, value);
      alert('Profile saved.');
      location.reload();
    });
    darkBtn.addEventListener('click', () => setTheme('dark'));
    lightBtn.addEventListener('click', () => setTheme('light'));

    clearBtn.addEventListener('click', () => {
      if (!confirm('Clear all tasks, habits and projects?')) return;
      localStorage.removeItem(LS.tasks);
      localStorage.removeItem(LS.habits);
      localStorage.removeItem(LS.projects);
      alert('Data cleared.');
    });

    resetBtn.addEventListener('click', () => {
      if (!confirm('Reset app completely?')) return;
      localStorage.clear();
      alert('App reset complete.');
      location.href = 'index.html';
    });
  }

  window.addEventListener('resize', () => {
    if (!sidebar) return;
    if (window.innerWidth <= 1080) {
      sidebar.classList.remove('collapsed');
      document.documentElement.style.setProperty('--sidebar-w', '92px');
    } else {
      applySidebarState();
    }
  });
})();
