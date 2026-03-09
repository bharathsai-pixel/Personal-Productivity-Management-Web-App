(() => {
  if (document.body.dataset.page !== 'habits') return;

  const { LS, getJSON, setJSON } = window.PPM;
  const habitForm = document.getElementById('habitForm');
  const habitName = document.getElementById('habitName');
  const habitHead = document.getElementById('habitHead');
  const habitBody = document.getElementById('habitBody');
  const weeklyProgress = document.getElementById('weeklyProgress');

  let habits = getJSON(LS.habits, []);

  if (!habits.length) {
    habits = [
      { id: crypto.randomUUID(), name: 'Exercise', checks: {} },
      { id: crypto.randomUUID(), name: 'Study', checks: {} },
      { id: crypto.randomUUID(), name: 'Drink Water', checks: {} },
      { id: crypto.randomUUID(), name: 'Read', checks: {} },
    ];
    setJSON(LS.habits, habits);
  }

  function save() {
    setJSON(LS.habits, habits);
  }

  function getWeekDates() {
    const today = new Date();
    const day = today.getDay();
    const mondayOffset = day === 0 ? -6 : 1 - day;
    const monday = new Date(today);
    monday.setDate(today.getDate() + mondayOffset);

    const dates = [];
    for (let i = 0; i < 7; i += 1) {
      const d = new Date(monday);
      d.setDate(monday.getDate() + i);
      dates.push(d);
    }
    return dates;
  }

  function dateKey(date) {
    return date.toISOString().slice(0, 10);
  }

  function calcStreak(checks) {
    let streak = 0;
    const d = new Date();
    for (let i = 0; i < 365; i += 1) {
      const key = dateKey(d);
      if (!checks[key]) break;
      streak += 1;
      d.setDate(d.getDate() - 1);
    }
    return streak;
  }

  function render() {
    const week = getWeekDates();
    habitHead.innerHTML = '';
    habitBody.innerHTML = '';

    const headRow = document.createElement('tr');
    headRow.innerHTML = '<th>Habit</th>' + week.map((d) => `<th>${d.toLocaleDateString(undefined, { weekday: 'short' })}<br>${d.getDate()}</th>`).join('') + '<th>Streak</th><th>Action</th>';
    habitHead.appendChild(headRow);

    let done = 0;
    let total = habits.length * 7;

    habits.forEach((habit) => {
      const row = document.createElement('tr');
      let rowCells = `<td>${habit.name}</td>`;

      week.forEach((d) => {
        const key = dateKey(d);
        const checked = !!habit.checks[key];
        if (checked) done += 1;
        rowCells += `<td><input type="checkbox" data-id="${habit.id}" data-date="${key}" ${checked ? 'checked' : ''}></td>`;
      });

      const streak = calcStreak(habit.checks);
      rowCells += `<td><span class="streak-pill">${streak}d</span></td>`;
      rowCells += `<td><button data-delete="${habit.id}">Delete</button></td>`;
      row.innerHTML = rowCells;
      habitBody.appendChild(row);
    });

    weeklyProgress.textContent = `${total ? Math.round((done / total) * 100) : 0}%`;
  }

  habitForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const name = habitName.value.trim();
    if (!name) return;
    habits.push({ id: crypto.randomUUID(), name, checks: {} });
    habitName.value = '';
    save();
    render();
  });

  habitBody.addEventListener('change', (event) => {
    const target = event.target;
    if (!(target instanceof HTMLInputElement) || target.type !== 'checkbox') return;

    const habit = habits.find((h) => h.id === target.dataset.id);
    if (!habit) return;

    habit.checks[target.dataset.date] = target.checked;
    save();
    render();
  });

  habitBody.addEventListener('click', (event) => {
    const target = event.target;
    if (!(target instanceof HTMLElement) || !target.dataset.delete) return;
    habits = habits.filter((h) => h.id !== target.dataset.delete);
    save();
    render();
  });

  render();
})();
