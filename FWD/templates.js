(() => {
  if (document.body.dataset.page !== 'templates') return;

  const { LS, getJSON, setJSON } = window.PPM;
  const templateList = document.getElementById('templateList');
  const templates = [
    {
      name: 'Habit Tracker Template',
      payload: { type: 'habit', habits: ['Exercise', 'Study', 'Drink Water', 'Read'] },
    },
    {
      name: 'Weekly Planner',
      payload: { type: 'task', tasks: ['Plan week goals', 'Review pending tasks', 'Time-block sessions'] },
    },
    {
      name: 'Daily Routine Planner',
      payload: { type: 'task', tasks: ['Morning routine', 'Deep work', 'Evening reflection'] },
    },
    {
      name: 'Study Planner',
      payload: { type: 'task', tasks: ['Subject 1 revision', 'Practice problems', 'Mock test'] },
    },
    {
      name: 'Goal Tracker',
      payload: { type: 'task', tasks: ['Set weekly targets', 'Measure progress', 'Adjust priorities'] },
    },
  ];

  function applyTemplate(template) {
    const projects = getJSON(LS.projects, []);
    projects.unshift({
      id: crypto.randomUUID(),
      name: template.name,
      editedAt: new Date().toLocaleString(),
      source: 'template',
      payload: template.payload,
    });
    setJSON(LS.projects, projects);

    if (template.payload.type === 'task') {
      const existingTasks = getJSON(LS.tasks, []);
      template.payload.tasks.forEach((t) => {
        existingTasks.push({
          id: crypto.randomUUID(),
          title: t,
          priority: 'Medium',
          dueDate: '',
          completed: false,
          createdAt: new Date().toISOString(),
        });
      });
      setJSON(LS.tasks, existingTasks);
    }

    if (template.payload.type === 'habit') {
      const existingHabits = getJSON(LS.habits, []);
      template.payload.habits.forEach((h) => {
        if (!existingHabits.some((x) => x.name.toLowerCase() === h.toLowerCase())) {
          existingHabits.push({ id: crypto.randomUUID(), name: h, checks: {} });
        }
      });
      setJSON(LS.habits, existingHabits);
    }

    alert(`${template.name} applied and saved as project.`);
  }

  templates.forEach((template) => {
    const card = document.createElement('article');
    card.className = 'template-card';
    card.innerHTML = `<h3>${template.name}</h3><button>Use Template</button>`;
    card.querySelector('button').addEventListener('click', () => applyTemplate(template));
    templateList.appendChild(card);
  });
})();
