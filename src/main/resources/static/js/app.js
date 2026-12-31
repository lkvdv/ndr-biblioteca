const API = {
    books: '/api/libros',
    authors: '/api/autores',
    users: '/api/usuarios',
    loans: '/api/prestamos'
};

const state = {
    view: 'catalog',
    books: [],
    authors: [],
    users: [],
    loans: [],
    currentUserId: '',
    bookPage: 0,
    totalBookPages: 0
};

const viewDetails = {
    catalog: ['Catálogo', 'Explora el catálogo y solicita un préstamo.'],
    loans: ['Mis préstamos', 'Consulta tus préstamos, fechas límite y acciones disponibles.']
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

async function loadLoans() {
    if (!state.currentUserId) {
        state.loans = [];
        renderLoans();
        return;
    }

    state.loans = await request(`${API.users}/${state.currentUserId}/prestamos`);
    renderLoans();
}

async function refreshAll() {
    const [authors, users] = await Promise.all([
        request(API.authors),
        request(API.users)
    ]);
    state.authors = authors;
    state.users = users;
    if (!users.some((user) => String(user.id) === state.currentUserId)) {
        state.currentUserId = '';
    }
    renderAccountOptions();
    renderAuthorOptions();
    await Promise.all([loadBooks(), loadLoans()]);
}

function renderAccountOptions() {
    const options = state.users.map((user) =>
        `<option value="${user.id}">${escapeHtml(user.nombre)} — ${escapeHtml(user.email)}</option>`
    ).join('');
    $('#current-user').innerHTML = `<option value="">Selecciona un perfil</option>${options}`;
    $('#current-user').value = state.currentUserId;
}

function renderAuthorOptions() {
    const options = state.authors.map((author) =>
        `<option value="${author.id}">${escapeHtml(author.nombre)} ${escapeHtml(author.apellido)}</option>`
    ).join('');
    $('#book-author-filter').innerHTML = `<option value="">Todos los autores</option>${options}`;
}

function renderBooks() {
    const body = $('#books-body');
    if (!state.books.length) {
        body.innerHTML = '<tr><td class="empty-state" colspan="6">No se encontraron libros.</td></tr>';
    } else {
        body.innerHTML = state.books.map((book) => {
            const available = book.copiasDisponibles > 0;
            const canBorrow = Boolean(state.currentUserId) && available;
            return `
                <tr>
                    <td><strong>${escapeHtml(book.titulo)}</strong></td>
                    <td>${escapeHtml(book.isbn)}</td>
                    <td>${escapeHtml(book.anioPublicacion)}</td>
                    <td><span class="badge ${available ? '' : 'is-overdue'}">${book.copiasDisponibles} de ${book.copiasTotales}</span></td>
                    <td>${escapeHtml((book.autores || []).join(', '))}</td>
                    <td>
                        <button class="table-action" type="button" data-action="borrow-book" data-id="${book.id}"
                                ${canBorrow ? '' : 'disabled'}>
                            ${available ? 'Solicitar préstamo' : 'No disponible'}
                        </button>
                    </td>
                </tr>
            `;
        }).join('');
    }
    $('#books-page-label').textContent = state.totalBookPages
        ? `Página ${state.bookPage + 1} de ${state.totalBookPages}`
        : 'Sin resultados';
    $('#books-prev').disabled = state.bookPage <= 0;
    $('#books-next').disabled = state.bookPage + 1 >= state.totalBookPages;
}

function loanBadge(loan) {
    if (isOverdue(loan)) return '<span class="badge is-overdue">Vencido</span>';
    if (loan.estado === 'DEVUELTO') return '<span class="badge is-returned">Devuelto</span>';
    if (loan.estado === 'CANCELADO') return '<span class="badge is-cancelled">Cancelado</span>';
    return '<span class="badge">Activo</span>';
}

function renderLoans() {
    const body = $('#loans-body');
    if (!state.currentUserId) {
        $('#loans-subtitle').textContent = 'Selecciona un perfil de prueba para ver sus préstamos.';
        body.innerHTML = '<tr><td class="empty-state" colspan="5">Selecciona un perfil en la parte superior.</td></tr>';
        return;
    }

    const user = state.users.find((item) => String(item.id) === state.currentUserId);
    $('#loans-subtitle').textContent = user
        ? `Préstamos del perfil de ${user.nombre}.`
        : 'Préstamos del perfil seleccionado.';
    body.innerHTML = state.loans.length ? state.loans.map((loan) => {
        const actions = loan.estado === 'ACTIVO' ? `
            <button class="table-action" type="button" data-action="return-loan" data-id="${loan.id}">Devolver</button>
            <button class="table-action" type="button" data-action="renew-loan" data-id="${loan.id}">Renovar</button>
        ` : '—';
        return `
            <tr>
                <td><strong>${escapeHtml(loan.tituloLibro)}</strong></td>
                <td>${formatDate(loan.fechaPrestamo)}</td>
                <td>${formatDate(loan.fechaLimite)}</td>
                <td>${loanBadge(loan)}</td>
                <td>${actions}</td>
            </tr>
        `;
    }).join('') : '<tr><td class="empty-state" colspan="5">Todavía no tienes préstamos.</td></tr>';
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

async function createAccount(form) {
    const submitButton = form.querySelector('[type="submit"]');
    setLoading(submitButton, true);
    try {
        const payload = Object.fromEntries(new FormData(form).entries());
        const user = await request(API.users, { method: 'POST', body: JSON.stringify(payload) });
        state.currentUserId = String(user.id);
        form.reset();
        form.hidden = true;
        await refreshAll();
        showFeedback('Cuenta de prueba creada y seleccionada.');
    } catch (error) {
        showFeedback(error.message, true);
    } finally {
        setLoading(submitButton, false);
    }
}

async function performLoanAction(button) {
    const { action, id } = button.dataset;
    if (!state.currentUserId) {
        showFeedback('Selecciona un perfil antes de solicitar o gestionar préstamos.', true);
        return;
    }

    let path;
    let message;
    let body;
    if (action === 'borrow-book') {
        path = `${API.loans}?${new URLSearchParams({ usuarioId: state.currentUserId })}`;
        body = JSON.stringify({ libroId: Number(id) });
        message = 'Préstamo registrado en tu perfil.';
    } else if (action === 'return-loan') {
        path = `${API.loans}/${id}/devolver?${new URLSearchParams({ usuarioId: state.currentUserId })}`;
        message = 'Libro devuelto.';
    } else if (action === 'renew-loan') {
        path = `${API.loans}/${id}/renovar?${new URLSearchParams({ usuarioId: state.currentUserId })}`;
        message = 'Préstamo renovado.';
    } else {
        return;
    }

    button.disabled = true;
    try {
        await request(path, { method: 'POST', ...(body ? { body } : {}) });
        await refreshAll();
        showFeedback(message);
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

    if (event.target.closest('#register-toggle')) {
        $('#user-form').hidden = !$('#user-form').hidden;
        if (!$('#user-form').hidden) $('#user-form').querySelector('input')?.focus();
        return;
    }

    if (event.target.closest('#register-close, #register-cancel')) {
        $('#user-form').hidden = true;
        return;
    }

    const actionButton = event.target.closest('[data-action]');
    if (actionButton) await performLoanAction(actionButton);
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
    } else if (form.id === 'user-form') {
        await createAccount(form);
    }
});

$('#book-search').addEventListener('reset', () => {
    window.setTimeout(() => {
        state.bookPage = 0;
        loadBooks().catch((error) => showFeedback(error.message, true));
    });
});

$('#current-user').addEventListener('change', async (event) => {
    state.currentUserId = event.target.value;
    renderBooks();
    try {
        await loadLoans();
    } catch (error) {
        showFeedback(error.message, true);
    }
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

$('#refresh-button').addEventListener('click', async (event) => {
    const button = event.currentTarget;
    setLoading(button, true, 'Actualizando...');
    try {
        await refreshAll();
        showFeedback('Catálogo y préstamos actualizados.');
    } catch (error) {
        showFeedback(error.message, true);
    } finally {
        setLoading(button, false);
    }
});

showView('catalog');
refreshAll().catch((error) => {
    showFeedback(`No se pudo cargar la biblioteca: ${error.message}`, true);
});
