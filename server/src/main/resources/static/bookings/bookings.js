'use strict';

const $ = id => document.getElementById(id);
const auth = $('auth-form');
const editor = $('editor');
const bookingForm = $('booking-form');
const confirmation = $('confirmation');
const statuses = { ACTIVE: 'Активно', COMPLETED: 'Завершено', CANCELLED: 'Отменено' };
let actor = null;
let rows = [];
let selectedId = null;
let editingId = null;
let pendingDelete = null;
let registering = false;
let sortKey = 'id';
let sortDirection = -1;

async function request(path, method = 'GET', body) {
  const headers = { Accept: 'application/json' };
  if (method !== 'GET') headers['X-Coworking-Request'] = 'web';
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const response = await fetch('/api' + path, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
    cache: 'no-store'
  });
  const result = await response.json().catch(() => null);
  if (!response.ok) {
    const error = new Error(result?.message || 'Ошибка запроса (' + response.status + ')');
    error.status = response.status;
    throw error;
  }
  return result;
}

function message(text = '', error = false) {
  const notice = $('notice');
  notice.textContent = text;
  notice.hidden = !text;
  notice.classList.toggle('error', error);
}

function showAccount(user) {
  actor = user;
  $('auth').hidden = Boolean(user);
  $('bookings').hidden = !user;
  $('account').hidden = !user;
  $('identity').textContent = user ? user.fullName + ' · ' + (user.role === 'ADMIN' ? 'Администратор' : 'Пользователь') : '';
  if (!user) {
    rows = [];
    selectedId = null;
    renderRows();
  }
}

function handle(error) {
  if (error.status === 401 && actor) {
    if (editor.open) editor.close();
    showAccount(null);
  }
  message(error.message, true);
}

function registrationMode(enabled) {
  registering = enabled;
  $('auth-title').textContent = enabled ? 'Регистрация' : 'Вход';
  $('auth-submit').textContent = enabled ? 'Зарегистрироваться' : 'Войти';
  $('auth-toggle').textContent = enabled ? 'Ко входу' : 'Регистрация';
  $('name-row').hidden = !enabled;
  auth.elements.fullName.disabled = !enabled;
  auth.elements.fullName.required = enabled;
  auth.elements.password.autocomplete = enabled ? 'new-password' : 'current-password';
}

$('auth-toggle').onclick = () => {
  registrationMode(!registering);
  message();
};

auth.onsubmit = async event => {
  event.preventDefault();
  $('auth-submit').disabled = true;
  try {
    const data = Object.fromEntries(new FormData(auth));
    if (registering) {
      await request('/registration', 'POST', data);
      registrationMode(false);
      message('Учётная запись создана. Войдите в систему.');
    } else {
      showAccount(await request('/session', 'POST', data));
      await refresh();
    }
    auth.elements.password.value = '';
  } catch (error) {
    handle(error);
  } finally {
    $('auth-submit').disabled = false;
  }
};

$('logout').onclick = async () => {
  try {
    await request('/session', 'DELETE');
    showAccount(null);
    auth.reset();
    registrationMode(false);
    message();
  } catch (error) {
    handle(error);
  }
};

function renderRows() {
  const sorted = rows.slice().sort((a, b) => {
    const first = a[sortKey];
    const second = b[sortKey];
    return sortDirection * (typeof first === 'number' ? first - second : String(first).localeCompare(String(second), 'ru'));
  });
  $('rows').replaceChildren(...sorted.map(booking => {
    const row = document.createElement('tr');
    const selector = document.createElement('input');
    selector.type = 'radio';
    selector.name = 'selected-booking';
    selector.checked = booking.id === selectedId;
    selector.setAttribute('aria-label', 'Выбрать бронирование №' + booking.id);
    selector.onchange = () => {
      selectedId = booking.id;
      updateActions();
    };
    row.insertCell().append(selector);
    for (const value of [
      booking.id, booking.userName, booking.workspaceName, booking.tariffName,
      formatDate(booking.startTime), booking.hours, statuses[booking.status] || booking.status
    ]) row.insertCell().textContent = value;
    return row;
  }));
  $('empty').hidden = Boolean(rows.length);
  updateActions();
}

function updateActions() {
  $('edit').disabled = selectedId === null;
  $('remove').disabled = selectedId === null;
}

function formatDate(value) {
  if (!value) return '';
  const [day, time] = value.split('T');
  return day.split('-').reverse().join('.') + ' ' + time.slice(0, 5);
}

for (const button of document.querySelectorAll('[data-sort]')) {
  button.onclick = () => {
    sortDirection = sortKey === button.dataset.sort ? -sortDirection : 1;
    sortKey = button.dataset.sort;
    for (const sortButton of document.querySelectorAll('[data-sort]')) {
      sortButton.textContent = sortButton.textContent.replace(/ [↑↓]$/, '');
      sortButton.closest('th').removeAttribute('aria-sort');
    }
    button.closest('th').setAttribute('aria-sort', sortDirection === 1 ? 'ascending' : 'descending');
    button.textContent += sortDirection === 1 ? ' ↑' : ' ↓';
    renderRows();
  };
}

async function refresh(text) {
  rows = await request('/bookings');
  if (!rows.some(booking => booking.id === selectedId)) selectedId = null;
  renderRows();
  message(text);
}

$('refresh').onclick = () => refresh().catch(handle);
$('add').onclick = () => openEditor(null).catch(handle);
$('edit').onclick = () => openEditor(selectedId).catch(handle);
$('cancel').onclick = () => editor.close();

function setOptions(select, values, label, value = item => item.id) {
  select.replaceChildren(...values.map(item => new Option(label(item), value(item))));
}

async function openEditor(id) {
  const [options, booking] = await Promise.all([
    request('/booking-options'),
    id === null ? Promise.resolve(null) : request('/bookings/' + id)
  ]);
  editingId = id;
  bookingForm.reset();
  const field = bookingForm.elements;
  setOptions(field.userId, options.users, user => user.fullName + ' (' + user.username + ')');
  field.userId.disabled = actor.role !== 'ADMIN';
  setOptions(field.workspaceId, options.workspaces, workspace => workspace.name);
  setOptions(field.tariffId, options.tariffs, tariff => tariff.name);
  setOptions(field.status, options.statuses, status => statuses[status] || status, status => status);
  if (booking) {
    for (const key of ['userId', 'workspaceId', 'tariffId', 'status']) field[key].value = booking[key];
  }
  field.startTime.value = (booking ? booking.startTime : options.now)?.slice(0, 16) || '';
  field.hours.value = booking ? booking.hours : 1;
  $('editor-title').textContent = booking ? 'Редактирование бронирования' : 'Новое бронирование';
  $('editor-error').hidden = true;
  editor.showModal();
}

bookingForm.onsubmit = async event => {
  event.preventDefault();
  const save = bookingForm.querySelector('button:not([type])');
  save.disabled = true;
  $('editor-error').hidden = true;
  try {
    const form = Object.fromEntries(new FormData(bookingForm));
    for (const field of ['userId', 'workspaceId', 'tariffId', 'hours']) {
      if (form[field] !== undefined) form[field] = Number(form[field]);
    }
    const isNew = editingId === null;
    const saved = await request(isNew ? '/bookings' : '/bookings/' + editingId, isNew ? 'POST' : 'PUT', form);
    selectedId = saved.id;
    editor.close();
    await refresh('Бронирование сохранено.');
  } catch (error) {
    if (error.status === 404) {
      editor.close();
      await refresh().catch(handle);
      handle(error);
    } else if (error.status === 401 || !editor.open) {
      handle(error);
    } else {
      $('editor-error').textContent = error.message;
      $('editor-error').hidden = false;
    }
  } finally {
    save.disabled = false;
  }
};

$('remove').onclick = () => {
  pendingDelete = selectedId;
  $('delete-question').textContent = 'Удалить бронирование №' + pendingDelete + '?';
  confirmation.returnValue = 'cancel';
  confirmation.showModal();
};

confirmation.onclose = async () => {
  if (confirmation.returnValue !== 'delete') return;
  try {
    await request('/bookings/' + pendingDelete, 'DELETE');
    selectedId = null;
    await refresh('Бронирование удалено.');
  } catch (error) {
    if (error.status === 404) await refresh().catch(handle);
    handle(error);
  }
};

(async () => {
  try {
    showAccount(await request('/session'));
    await refresh();
  } catch (error) {
    showAccount(null);
    if (error.status !== 401) handle(error);
  }
})();
