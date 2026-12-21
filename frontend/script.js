// Calls go to /api/... on the same host. nginx forwards them to the backend.
const API = '/api/todos';

const input = document.getElementById('todo-input');
const addBtn = document.getElementById('add-btn');
const list = document.getElementById('todo-list');
const statusEl = document.getElementById('status');

async function loadTodos() {
  try {
    const res = await fetch(API);
    const todos = await res.json();
    list.innerHTML = '';
    todos.forEach((todo) => {
      const li = document.createElement('li');
      const span = document.createElement('span');
      span.textContent = todo.text;
      const del = document.createElement('button');
      del.textContent = 'Delete';
      del.addEventListener('click', () => deleteTodo(todo.id));
      li.append(span, del);
      list.appendChild(li);
    });
    statusEl.textContent = '';
  } catch (err) {
    statusEl.textContent = 'Cannot reach the backend.';
  }
}

async function addTodo() {
  const text = input.value.trim();
  if (!text) return;
  try {
    await fetch(API, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text }),
    });
    input.value = '';
    loadTodos();
  } catch (err) {
    statusEl.textContent = 'Cannot reach the backend.';
  }
}

async function deleteTodo(id) {
  try {
    await fetch(`${API}/${id}`, { method: 'DELETE' });
    loadTodos();
  } catch (err) {
    statusEl.textContent = 'Cannot reach the backend.';
  }
}

addBtn.addEventListener('click', addTodo);
input.addEventListener('keydown', (e) => {
  if (e.key === 'Enter') addTodo();
});

loadTodos();
