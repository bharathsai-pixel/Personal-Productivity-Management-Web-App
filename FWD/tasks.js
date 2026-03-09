(() => {
  if (document.body.dataset.page !== 'tasks') return;

  const { LS, getJSON, setJSON } = window.PPM;
  const form = document.getElementById('taskForm');
  const taskTitle = document.getElementById('taskTitle');
  const taskPriority = document.getElementById('taskPriority');
  const taskDue = document.getElementById('taskDue');
  const taskList = document.getElementById('taskList');
  const filterButtons = document.querySelectorAll('[data-filter]');
  const taskSearch = document.getElementById('taskSearch');

  let tasks = getJSON(LS.tasks, []);
  let filter = 'all';
  let dragId = null;

  function save() {
    setJSON(LS.tasks, tasks);
  }

  function filteredTasks() {
    const q = taskSearch.value.trim().toLowerCase();
    return tasks.filter((task) => {
      if (filter === 'completed' && !task.completed) return false;
      if (filter === 'pending' && task.completed) return false;
      if (q && !task.title.toLowerCase().includes(q)) return false;
      return true;
    });
  }

  function render() {
    const list = filteredTasks();
    taskList.innerHTML = '';

    if (!list.length) {
      taskList.innerHTML = '<li class="task-item">No tasks found.</li>';
      return;
    }

    list.forEach((task) => {
      const li = document.createElement('li');
      li.className = `task-item ${task.completed ? 'completed' : ''}`;
      li.draggable = true;
      li.dataset.id = task.id;
      const priorityClass = task.priority.toLowerCase();

      li.innerHTML = `
        <div class="task-top">
          <div>
            <strong class="task-title">${task.title}</strong>
            <div class="task-meta">
              <span class="badge ${priorityClass}">${task.priority}</span>
              <span>Due: ${task.dueDate || 'No date'}</span>
            </div>
          </div>
          <input type="checkbox" ${task.completed ? 'checked' : ''} data-action="toggle" />
        </div>
        <div class="task-actions">
          <button data-action="edit">Edit</button>
          <button data-action="delete" class="danger">Delete</button>
        </div>
      `;

      li.addEventListener('dragstart', () => { dragId = task.id; });
      li.addEventListener('dragover', (e) => { e.preventDefault(); });
      li.addEventListener('drop', () => {
        const targetId = task.id;
        if (!dragId || dragId === targetId) return;

        const from = tasks.findIndex((t) => t.id === dragId);
        const to = tasks.findIndex((t) => t.id === targetId);
        if (from < 0 || to < 0) return;

        const [moved] = tasks.splice(from, 1);
        tasks.splice(to, 0, moved);
        save();
        render();
      });

      li.addEventListener('click', (event) => {
        const target = event.target;
        if (!(target instanceof HTMLElement) || !target.dataset.action) return;
        const action = target.dataset.action;

        if (action === 'toggle') {
          task.completed = !task.completed;
          save();
          render();
        }

        if (action === 'edit') {
          const next = prompt('Edit task title', task.title);
          if (!next || !next.trim()) return;
          task.title = next.trim();
          save();
          render();
        }

        if (action === 'delete') {
          tasks = tasks.filter((t) => t.id !== task.id);
          save();
          render();
        }
      });

      taskList.appendChild(li);
    });
  }

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    const title = taskTitle.value.trim();
    if (!title) return;

    tasks.unshift({
      id: crypto.randomUUID(),
      title,
      priority: taskPriority.value,
      dueDate: taskDue.value,
      completed: false,
      createdAt: new Date().toISOString(),
    });

    taskTitle.value = '';
    taskDue.value = '';
    save();
    render();
  });

  filterButtons.forEach((button) => {
    button.addEventListener('click', () => {
      filter = button.dataset.filter;
      filterButtons.forEach((b) => b.classList.toggle('active', b === button));
      render();
    });
  });

  taskSearch.addEventListener('input', render);

  render();
})();
