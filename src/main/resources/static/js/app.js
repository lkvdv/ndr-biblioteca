const API = {
    books: '/api/libros',
    authors: '/api/autores',
    users: '/api/usuarios',
    loans: '/api/prestamos'
};

const state = {
    view: 'dashboard',
    books: [],
    loanBooks: [],
    authors: [],
    users: [],
    loans: [],
    bookPage: 0,
    totalBookPages: 0,
    totalBooks: 0,
    onlyOverdue: false
};

const viewDetails = {
    dashboard: ['Resumen', 'Una vista rápida de tu biblioteca.'],
    books: ['Libros', 'Busca y administra el catálogo de la biblioteca.'],
    authors: ['Autores', 'Administra los autores registrados.'],
    users: ['Usuarios', 'Consulta y registra usuarios de la biblioteca.'],
    loans: ['Préstamos', 'Registra entregas y gestiona las devoluciones.']
};

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => [...document.querySelectorAll(selector)];

async function request(path, options = {}) {
    const response = await fetch(path, {
        ...options,
        headers: {
            ...(options.body ? { 'Content-Type': 'application/json' } : {}),
            ...options.headers
        }
    });
    const text = await response.text();
    let data = null;

    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = text;
        }
    }

    if (!response.ok) {
        const message = data && typeof data === 'object'
            ? data.mensaje || data.message || data.detail
            : data;
        throw new Error(message || `Error ${response.status}: ${response.statusText}`);
    }

    return data;
}

function showFeedback(message, isError = false) {
    const feedback = $('#feedback');
    feedback.textContent = message;
    feedback.classList.toggle('is-error', isError);
    feedback.hidden = false;
    window.clearTimeout(showFeedback.timeout);
    showFeedback.timeout = window.setTimeout(() => {
        feedback.hidden = true;
    }, 5500);
}

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, (character) => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    })[character]);
}

function formatDate(value) {
    if (!value) return '—';
    return new Date(`${value}T00:00:00`).toLocaleDateString('es');
}

function isOverdue(loan) {
    return loan.estado === 'ACTIVO' && loan.fechaLimite < new Date().toISOString().slice(0, 10);
}

function setLoading(button, loading, text) {
    if (!button) return;
    if (loading) {
        button.dataset.originalText = button.textContent;
        button.textContent = text || 'Guardando...';
        button.disabled = true;
    } else {
        button.textContent = button.dataset.originalText || button.textContent;
        button.disabled = false;
        delete button.dataset.originalText;
    }
}

async function loadBooks() {
    const params = new URLSearchParams({
        page: String(state.bookPage),
        size: '10',
        sort: 'titulo,asc'
    });
    const search = new FormData($('#book-search'));
    const title = String(search.get('titulo') || '').trim();
    const authorId = String(search.get('autorId') || '');
    if (title) params.set('titulo', title);
    if (authorId) params.set('autorId', authorId);

    const page = await request(`${API.books}?${params}`);
    state.books = page.content || [];
    state.totalBookPages = page.totalPages || 0;
    renderBooks();
}

async function refreshAll() {
    const [authors, users, loans, bookPage] = await Promise.all([
        request(API.authors),
        request(API.users),
        request(API.loans),
        request(`${API.books}?page=0&size=1000&sort=titulo,asc`)
    ]);
    state.authors = authors;
    state.users = users;
    state.loans = loans;
    state.loanBooks = (bookPage.content || []).filter((book) => book.copiasDisponibles > 0);
    state.totalBooks = bookPage.totalElements || 0;
    await loadBooks();
    renderAuthors();
    renderUsers();
    renderLoans();
    renderDashboard();
    renderAuthorOptions();
    renderLoanOptions();
}

function renderAuthorOptions() {
    const options = state.authors.map((author) =>
        `<option value="${author.id}">${escapeHtml(author.nombre)} ${escapeHtml(author.apellido)}</option>`
    ).join('');
    $('#book-authors').innerHTML = options || '<option value="" disabled>No hay autores registrados</option>';
    $('#book-author-filter').innerHTML = `<option value="">Todos los autores</option>${options}`;
}

function renderLoanOptions() {
    const users = state.users.map((user) =>
        `<option value="${user.id}">${escapeHtml(user.nombre)} — ${escapeHtml(user.email)}</option>`
    ).join('');
    const books = state.loanBooks.map((book) =>
        `<option value="${book.id}">${escapeHtml(book.titulo)} (${book.copiasDisponibles} disponibles)</option>`
    ).join('');
    $('#loan-users').innerHTML = `<option value="">Selecciona un usuario</option>${users}`;
    $('#loan-books').innerHTML = `<option value="">Selecciona un libro</option>${books}`;
}

function renderBooks() {
    const body = $('#books-body');
    if (!state.books.length) {
        body.innerHTML = '<tr><td class="empty-state" colspan="6">No se encontraron libros.</td></tr>';
    } else {
        body.innerHTML = state.books.map((book) => `
            <tr>
                <td><strong>${escapeHtml(book.titulo)}</strong></td>
                <td>${escapeHtml(book.isbn)}</td>
                <td>${escapeHtml(book.anioPublicacion)}</td>
                <td><span class="badge ${book.copiasDisponibles === 0 ? 'is-overdue' : ''}">${book.copiasDisponibles} de ${book.copiasTotales}</span></td>
                <td>${escapeHtml((book.autores || []).join(', '))}</td>
                <td><button class="table-action is-danger" type="button" data-action="deactivate-book" data-id="${book.id}">Desactivar</button></td>
            </tr>
        `).join('');
    }
    $('#books-page-label').textContent = state.totalBookPages
        ? `Página ${state.bookPage + 1} de ${state.totalBookPages}`
        : 'Sin resultados';
    $('#books-prev').disabled = state.bookPage <= 0;
    $('#books-next').disabled = state.bookPage + 1 >= state.totalBookPages;
}

function renderAuthors() {
    const body = $('#authors-body');
    body.innerHTML = state.authors.length ? state.authors.map((author) => `
        <tr>
            <td><strong>${escapeHtml(author.nombre)} ${escapeHtml(author.apellido)}</strong></td>
            <td>${escapeHtml(author.nacionalidad)}</td>
            <td><button class="table-action is-danger" type="button" data-action="delete-author" data-id="${author.id}">Eliminar</button></td>
        </tr>
    `).join('') : '<tr><td class="empty-state" colspan="3">Todavía no hay autores registrados.</td></tr>';
}

function renderUsers() {
    const body = $('#users-body');
    body.innerHTML = state.users.length ? state.users.map((user) => `
        <tr>
            <td><strong>${escapeHtml(user.nombre)}</strong></td>
            <td>${escapeHtml(user.email)}</td>
            <td>${formatDate(user.fechaRegistro)}</td>
            <td><button class="table-action is-danger" type="button" data-action="deactivate-user" data-id="${user.id}">Desactivar</button></td>
        </tr>
    `).join('') : '<tr><td class="empty-state" colspan="4">Todavía no hay usuarios registrados.</td></tr>';
}

function loanBadge(loan) {
    if (isOverdue(loan)) return '<span class="badge is-overdue">Vencido</span>';
    if (loan.estado === 'DEVUELTO') return '<span class="badge is-returned">Devuelto</span>';
    if (loan.estado === 'CANCELADO') return '<span class="badge is-cancelled">Cancelado</span>';
    return '<span class="badge">Activo</span>';
}

function loanActions(loan) {
    if (loan.estado !== 'ACTIVO') return '—';
    return `
        <button class="table-action" type="button" data-action="return-loan" data-id="${loan.id}">Devolver</button>
        <button class="table-action" type="button" data-action="renew-loan" data-id="${loan.id}">Renovar</button>
        <button class="table-action is-danger" type="button" data-action="cancel-loan" data-id="${loan.id}">Cancelar</button>
    `;
}

function renderLoans() {
    const loans = state.onlyOverdue ? state.loans.filter(isOverdue) : state.loans;
    const body = $('#loans-body');
    body.innerHTML = loans.length ? loans.map((loan) => `
        <tr>
            <td><strong>${escapeHtml(loan.tituloLibro)}</strong></td>
            <td>${escapeHtml(loan.nombreUsuario)}</td>
            <td>${formatDate(loan.fechaPrestamo)}</td>
            <td>${formatDate(loan.fechaLimite)}</td>
            <td>${loanBadge(loan)}</td>
            <td>${loanActions(loan)}</td>
        </tr>
    `).join('') : `<tr><td class="empty-state" colspan="6">${state.onlyOverdue ? 'No hay préstamos vencidos.' : 'Todavía no hay préstamos.'}</td></tr>`;
    $('#show-overdue').textContent = state.onlyOverdue ? 'Ver todos' : 'Ver vencidos';
}

function renderDashboard() {
    const activeLoans = state.loans.filter((loan) => loan.estado === 'ACTIVO');
    $('#stat-books').textContent = String(state.totalBooks);
    $('#stat-users').textContent = String(state.users.length);
    $('#stat-loans').textContent = String(activeLoans.length);
    const overdueCount = activeLoans.filter(isOverdue).length;
    $('#stat-overdue').textContent = `${overdueCount} ${overdueCount === 1 ? 'vencido' : 'vencidos'}`;
    const latest = [...state.loans]
        .sort((first, second) => second.fechaPrestamo.localeCompare(first.fechaPrestamo))
        .slice(0, 5);
    $('#recent-loans-body').innerHTML = latest.length ? latest.map((loan) => `
        <tr>
            <td><strong>${escapeHtml(loan.tituloLibro)}</strong></td>
            <td>${escapeHtml(loan.nombreUsuario)}</td>
            <td>${formatDate(loan.fechaLimite)}</td>
            <td>${loanBadge(loan)}</td>
        </tr>
    `).join('') : '<tr><td class="empty-state" colspan="4">Aún no hay actividad de préstamos.</td></tr>';
}

function showView(view) {
    if (!viewDetails[view]) return;
    state.view = view;
    $$('.view-panel').forEach((panel) => {
        panel.hidden = panel.id !== `view-${view}`;
    });
    $$('.nav-link').forEach((link) => {
        link.classList.toggle('is-active', link.dataset.view === view);
    });
    $('#page-title').textContent = viewDetails[view][0];
    $('#page-subtitle').textContent = viewDetails[view][1];
}

async function submitForm(form, path, successMessage, onSuccess) {
    const submitButton = form.querySelector('[type="submit"]');
    setLoading(submitButton, true);
    try {
        const payload = Object.fromEntries(new FormData(form).entries());
        if (form.id === 'book-form') {
            payload.autoresIds = new FormData(form).getAll('autoresIds').map(Number);
            payload.anioPublicacion = Number(payload.anioPublicacion);
            payload.copiasTotales = Number(payload.copiasTotales);
        }
        if (form.id === 'loan-form') {
            payload.usuarioId = Number(payload.usuarioId);
            payload.libroId = Number(payload.libroId);
        }
        await request(path, { method: 'POST', body: JSON.stringify(payload) });
        form.reset();
        if (onSuccess) onSuccess();
        await refreshAll();
        showFeedback(successMessage);
    } catch (error) {
        showFeedback(error.message, true);
    } finally {
        setLoading(submitButton, false);
    }
}

async function runAction(button) {
    const { action, id } = button.dataset;
    const prompts = {
        'deactivate-book': '¿Desactivar este libro?',
        'delete-author': '¿Eliminar este autor? La operación fallará si tiene libros asociados.',
        'deactivate-user': '¿Desactivar este usuario?'
    };
    if (prompts[action] && !window.confirm(prompts[action])) return;

    const routes = {
        'deactivate-book': [`${API.books}/${id}`, 'DELETE', 'Libro desactivado.'],
        'delete-author': [`${API.authors}/${id}`, 'DELETE', 'Autor eliminado.'],
        'deactivate-user': [`${API.users}/${id}`, 'DELETE', 'Usuario desactivado.'],
        'return-loan': [`${API.loans}/devolver/${id}`, 'POST', 'Préstamo devuelto.'],
        'renew-loan': [`${API.loans}/${id}/renovar`, 'POST', 'Préstamo renovado.'],
        'cancel-loan': [`${API.loans}/${id}/cancelar`, 'POST', 'Préstamo cancelado.']
    };
    const route = routes[action];
    if (!route) return;
    if (action === 'cancel-loan' && !window.confirm('¿Cancelar este préstamo?')) return;

    button.disabled = true;
    try {
        await request(route[0], { method: route[1] });
        await refreshAll();
        showFeedback(route[2]);
    } catch (error) {
        showFeedback(error.message, true);
    } finally {
        button.disabled = false;
    }
}

document.addEventListener('click', async (event) => {
    const viewButton = event.target.closest('[data-view]');
    if (viewButton) {
        showView(viewButton.dataset.view);
        return;
    }

    const toggleButton = event.target.closest('[data-toggle-form]');
    if (toggleButton) {
        const form = document.getElementById(toggleButton.dataset.toggleForm);
        form.hidden = !form.hidden;
        if (!form.hidden) form.querySelector('input, select')?.focus();
        return;
    }

    const closeButton = event.target.closest('[data-close-form]');
    if (closeButton) {
        document.getElementById(closeButton.dataset.closeForm).hidden = true;
        return;
    }

    const actionButton = event.target.closest('[data-action]');
    if (actionButton) await runAction(actionButton);
});

document.addEventListener('submit', async (event) => {
    event.preventDefault();
    const form = event.target;
    if (form.id === 'book-search') {
        state.bookPage = 0;
        try {
            await loadBooks();
        } catch (error) {
            showFeedback(error.message, true);
        }
    } else if (form.id === 'book-form') {
        await submitForm(form, API.books, 'Libro registrado.', () => { form.hidden = true; });
    } else if (form.id === 'author-form') {
        await submitForm(form, API.authors, 'Autor registrado.', () => { form.hidden = true; });
    } else if (form.id === 'user-form') {
        await submitForm(form, API.users, 'Usuario registrado.', () => { form.hidden = true; });
    } else if (form.id === 'loan-form') {
        await submitForm(form, API.loans, 'Préstamo registrado.');
    }
});

$('#book-search').addEventListener('reset', () => {
    window.setTimeout(() => {
        state.bookPage = 0;
        loadBooks().catch((error) => showFeedback(error.message, true));
    });
});

$('#books-prev').addEventListener('click', () => {
    if (state.bookPage <= 0) return;
    state.bookPage -= 1;
    loadBooks().catch((error) => showFeedback(error.message, true));
});

$('#books-next').addEventListener('click', () => {
    if (state.bookPage + 1 >= state.totalBookPages) return;
    state.bookPage += 1;
    loadBooks().catch((error) => showFeedback(error.message, true));
});

$('#show-overdue').addEventListener('click', () => {
    state.onlyOverdue = !state.onlyOverdue;
    renderLoans();
});

$('#refresh-button').addEventListener('click', async (event) => {
    const button = event.currentTarget;
    setLoading(button, true, 'Actualizando...');
    try {
        await refreshAll();
        showFeedback('Información actualizada.');
    } catch (error) {
        showFeedback(error.message, true);
    } finally {
        setLoading(button, false);
    }
});

showView('dashboard');
refreshAll().catch((error) => {
    showFeedback(`No se pudo cargar la biblioteca: ${error.message}`, true);
});
