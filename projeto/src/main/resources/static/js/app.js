/**
 * Gestão de Projetos — cliente API + interface
 */
const API_BASE = '/api/v1';

const LABELS = {
    perfil: {
        ADMINISTRADOR: 'Administrador',
        GERENTE: 'Gerente',
        COLABORADOR: 'Colaborador'
    },
    status: {
        PLANEJADO: 'Planejado',
        EM_ANDAMENTO: 'Em andamento',
        CONCLUIDO: 'Concluído',
        CANCELADO: 'Cancelado'
    }
};

async function apiRequest(path, options = {}) {
    const response = await fetch(`${API_BASE}${path}`, {
        headers: { 'Content-Type': 'application/json', ...options.headers },
        ...options
    });
    if (!response.ok) {
        const err = await response.json().catch(() => ({}));
        const msg = err.message || err.erro || err.detail || response.statusText;
        throw new Error(Array.isArray(msg) ? msg.join(', ') : msg);
    }
    if (response.status === 204) return null;
    return response.json();
}

const api = {
    usuarios: {
        listar: () => apiRequest('/usuarios'),
        buscar: (id) => apiRequest(`/usuarios/${id}`),
        criar: (body) => apiRequest('/usuarios', { method: 'POST', body: JSON.stringify(body) }),
        atualizar: (id, body) => apiRequest(`/usuarios/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
        remover: (id) => apiRequest(`/usuarios/${id}`, { method: 'DELETE' })
    },
    projetos: {
        listar: () => apiRequest('/projetos'),
        buscar: (id) => apiRequest(`/projetos/${id}`),
        criar: (body) => apiRequest('/projetos', { method: 'POST', body: JSON.stringify(body) }),
        atualizar: (id, body) => apiRequest(`/projetos/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
        alterarStatus: (id, status) => apiRequest(`/projetos/${id}/status?status=${status}`, { method: 'PATCH' }),
        remover: (id) => apiRequest(`/projetos/${id}`, { method: 'DELETE' })
    },
    equipes: {
        listar: () => apiRequest('/equipes'),
        buscar: (id) => apiRequest(`/equipes/${id}`),
        criar: (body) => apiRequest('/equipes', { method: 'POST', body: JSON.stringify(body) }),
        adicionarMembro: (equipeId, usuarioId) =>
            apiRequest(`/equipes/${equipeId}/membros/${usuarioId}`, { method: 'POST' }),
        vincularProjeto: (equipeId, projetoId) =>
            apiRequest(`/equipes/${equipeId}/projetos/${projetoId}`, { method: 'POST' }),
        remover: (id) => apiRequest(`/equipes/${id}`, { method: 'DELETE' })
    }
};

/* --- Utilitários UI --- */
function $(sel) { return document.querySelector(sel); }
function $$(sel) { return document.querySelectorAll(sel); }

function formatCpf(cpf) {
    if (!cpf) return '';
    const n = cpf.replace(/\D/g, '');
    if (n.length !== 11) return cpf;
    return `${n.slice(0, 3)}.${n.slice(3, 6)}.${n.slice(6, 9)}-${n.slice(9)}`;
}

function formatDate(iso) {
    if (!iso) return '—';
    const [y, m, d] = iso.split('T')[0].split('-');
    return `${d}/${m}/${y}`;
}

function badgeStatus(status) {
    const label = LABELS.status[status] || status;
    const cls = (status || '').toLowerCase().replace('_', '_');
    return `<span class="badge badge-${cls}">${label}</span>`;
}

function badgePerfil(perfil) {
    const label = LABELS.perfil[perfil] || perfil;
    const cls = (perfil || '').toLowerCase();
    return `<span class="badge badge-${cls}">${label}</span>`;
}

function toast(message, type = 'success') {
    const el = document.createElement('div');
    el.className = `toast toast-${type}`;
    el.textContent = message;
    $('#toast-container').appendChild(el);
    setTimeout(() => el.remove(), 4000);
}

function openModal(title, bodyHtml, footerHtml) {
    $('#modal-title').textContent = title;
    $('#modal-body').innerHTML = bodyHtml;
    $('#modal-footer').innerHTML = footerHtml || '';
    $('#modal-overlay').classList.remove('hidden');
    $('#modal-overlay').setAttribute('aria-hidden', 'false');
}

function closeModal() {
    $('#modal-overlay').classList.add('hidden');
    $('#modal-overlay').setAttribute('aria-hidden', 'true');
}

/* --- Navegação --- */
const PAGE_META = {
    dashboard: { title: 'Dashboard', subtitle: 'Visão geral do sistema' },
    usuarios: { title: 'Usuários', subtitle: 'Cadastro e perfis de acesso' },
    projetos: { title: 'Projetos', subtitle: 'Gestão de projetos e status' },
    equipes: { title: 'Equipes', subtitle: 'Times e vínculos com projetos' }
};

function navigate(page) {
    $$('.nav-item').forEach((n) => n.classList.toggle('active', n.dataset.page === page));
    $$('.page').forEach((p) => p.classList.toggle('active', p.id === `page-${page}`));
    const meta = PAGE_META[page];
    $('#page-title').textContent = meta.title;
    $('#page-subtitle').textContent = meta.subtitle;
    loadPage(page);
}

async function loadPage(page) {
    try {
        if (page === 'dashboard') await renderDashboard();
        if (page === 'usuarios') await renderUsuarios();
        if (page === 'projetos') await renderProjetos();
        if (page === 'equipes') await renderEquipes();
    } catch (e) {
        toast(e.message, 'error');
    }
}

async function refreshAll() {
    const active = $('.nav-item.active')?.dataset.page || 'dashboard';
    await loadPage(active);
    toast('Dados atualizados');
}

/* --- Dashboard --- */
async function renderDashboard() {
    const [usuarios, projetos, equipes] = await Promise.all([
        api.usuarios.listar(),
        api.projetos.listar(),
        api.equipes.listar()
    ]);

    const gerentes = usuarios.filter((u) => u.perfil === 'GERENTE').length;
    const emAndamento = projetos.filter((p) => p.status === 'EM_ANDAMENTO').length;

    $('#stats-grid').innerHTML = `
        <div class="stat-card"><span class="label">Usuários</span><div class="value">${usuarios.length}</div></div>
        <div class="stat-card accent"><span class="label">Projetos</span><div class="value">${projetos.length}</div></div>
        <div class="stat-card"><span class="label">Em andamento</span><div class="value">${emAndamento}</div></div>
        <div class="stat-card"><span class="label">Equipes</span><div class="value">${equipes.length}</div></div>
        <div class="stat-card"><span class="label">Gerentes</span><div class="value">${gerentes}</div></div>
    `;

    $('#dashboard-projetos').innerHTML = projetos.length
        ? projetos.slice(0, 5).map((p) => `
            <div class="list-item">
                <strong>${p.nome}</strong>
                ${badgeStatus(p.status)}
            </div>`).join('')
        : '<p class="empty-state">Nenhum projeto cadastrado.</p>';

    $('#dashboard-equipes').innerHTML = equipes.length
        ? equipes.slice(0, 5).map((e) => `
            <div class="list-item">
                <strong>${e.nome}</strong>
                <span>${(e.membroNomes || []).length} membros</span>
            </div>`).join('')
        : '<p class="empty-state">Nenhuma equipe cadastrada.</p>';
}

/* --- Usuários --- */
async function renderUsuarios() {
    const usuarios = await api.usuarios.listar();
    const tbody = $('#tbody-usuarios');

    if (!usuarios.length) {
        tbody.innerHTML = `<tr><td colspan="7" class="empty-state">Nenhum usuário cadastrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = usuarios.map((u) => `
        <tr>
            <td><strong>${u.nomeCompleto}</strong></td>
            <td>${formatCpf(u.cpf)}</td>
            <td>${u.email}</td>
            <td>${u.cargo || '—'}</td>
            <td>${badgePerfil(u.perfil)}</td>
            <td>${u.login}</td>
            <td class="actions">
                <button class="btn btn-secondary btn-sm" data-edit-user="${u.id}">Editar</button>
                <button class="btn btn-danger btn-sm" data-del-user="${u.id}">Excluir</button>
            </td>
        </tr>
    `).join('');

    tbody.querySelectorAll('[data-edit-user]').forEach((btn) => {
        btn.addEventListener('click', () => openUsuarioForm(Number(btn.dataset.editUser)));
    });
    tbody.querySelectorAll('[data-del-user]').forEach((btn) => {
        btn.addEventListener('click', () => deleteUsuario(Number(btn.dataset.delUser)));
    });
}

function usuarioFormHtml(u = {}) {
    return `
        <form id="form-usuario" class="form-grid">
            <div class="form-group full">
                <label>Nome completo *</label>
                <input name="nomeCompleto" required value="${u.nomeCompleto || ''}">
            </div>
            <div class="form-group">
                <label>CPF * (somente números)</label>
                <input name="cpf" required maxlength="11" pattern="[0-9]{11}" value="${u.cpf || ''}">
            </div>
            <div class="form-group">
                <label>E-mail *</label>
                <input name="email" type="email" required value="${u.email || ''}">
            </div>
            <div class="form-group">
                <label>Cargo</label>
                <input name="cargo" value="${u.cargo || ''}">
            </div>
            <div class="form-group">
                <label>Login *</label>
                <input name="login" required value="${u.login || ''}">
            </div>
            <div class="form-group">
                <label>Senha ${u.id ? '' : '*'} </label>
                <input name="senha" type="password" ${u.id ? '' : 'required'} placeholder="${u.id ? 'Deixe vazio para manter' : ''}">
            </div>
            <div class="form-group full">
                <label>Perfil *</label>
                <select name="perfil" required>
                    <option value="ADMINISTRADOR" ${u.perfil === 'ADMINISTRADOR' ? 'selected' : ''}>Administrador</option>
                    <option value="GERENTE" ${u.perfil === 'GERENTE' ? 'selected' : ''}>Gerente</option>
                    <option value="COLABORADOR" ${u.perfil === 'COLABORADOR' ? 'selected' : ''}>Colaborador</option>
                </select>
            </div>
        </form>
    `;
}

async function openUsuarioForm(id) {
    let u = {};
    if (id) u = await api.usuarios.buscar(id);

    openModal(
        id ? 'Editar usuário' : 'Novo usuário',
        usuarioFormHtml(u),
        `<button type="button" class="btn btn-secondary" id="modal-cancel">Cancelar</button>
         <button type="button" class="btn btn-primary" id="modal-save">Salvar</button>`
    );

    $('#modal-cancel').onclick = closeModal;
    $('#modal-save').onclick = async () => {
        const form = $('#form-usuario');
        const data = Object.fromEntries(new FormData(form));
        if (id && !data.senha) data.senha = u.senha || 'senha123';
        try {
            if (id) await api.usuarios.atualizar(id, data);
            else await api.usuarios.criar(data);
            closeModal();
            toast('Usuário salvo com sucesso');
            await renderUsuarios();
        } catch (e) {
            toast(e.message, 'error');
        }
    };
}

async function deleteUsuario(id) {
    if (!confirm('Remover este usuário?')) return;
    try {
        await api.usuarios.remover(id);
        toast('Usuário removido');
        await renderUsuarios();
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* --- Projetos --- */
async function renderProjetos() {
    const projetos = await api.projetos.listar();
    const grid = $('#grid-projetos');

    if (!projetos.length) {
        grid.innerHTML = `<div class="empty-state card full"><p>Nenhum projeto cadastrado.</p></div>`;
        return;
    }

    grid.innerHTML = projetos.map((p) => `
        <article class="project-card">
            <h3>${p.nome}</h3>
            <p>${p.descricao || 'Sem descrição'}</p>
            <div class="card-meta">
                <span>${badgeStatus(p.status)}</span>
                <span>Início: ${formatDate(p.dataInicio)}</span>
                <span>Previsão: ${formatDate(p.dataTerminoPrevista)}</span>
                <span>Gerente: ${p.gerenteNome || '—'}</span>
            </div>
            <div class="card-actions">
                <button class="btn btn-secondary btn-sm" data-edit-proj="${p.id}">Editar</button>
                <button class="btn btn-ghost btn-sm" data-status-proj="${p.id}">Status</button>
                <button class="btn btn-danger btn-sm" data-del-proj="${p.id}">Excluir</button>
            </div>
        </article>
    `).join('');

    grid.querySelectorAll('[data-edit-proj]').forEach((b) =>
        b.addEventListener('click', () => openProjetoForm(Number(b.dataset.editProj))));
    grid.querySelectorAll('[data-status-proj]').forEach((b) =>
        b.addEventListener('click', () => openStatusProjeto(Number(b.dataset.statusProj))));
    grid.querySelectorAll('[data-del-proj]').forEach((b) =>
        b.addEventListener('click', () => deleteProjeto(Number(b.dataset.delProj))));
}

async function getGerentesOptions(selectedId) {
    const usuarios = await api.usuarios.listar();
    const gerentes = usuarios.filter((u) => u.perfil === 'GERENTE');
    return gerentes.map((g) =>
        `<option value="${g.id}" ${g.id === selectedId ? 'selected' : ''}>${g.nomeCompleto}</option>`
    ).join('');
}

async function openProjetoForm(id) {
    let p = { status: 'PLANEJADO' };
    if (id) p = await api.projetos.buscar(id);
    const gerentesOpts = await getGerentesOptions(p.gerenteId);

    openModal(
        id ? 'Editar projeto' : 'Novo projeto',
        `
        <form id="form-projeto" class="form-grid">
            <div class="form-group full">
                <label>Nome *</label>
                <input name="nome" required value="${p.nome || ''}">
            </div>
            <div class="form-group full">
                <label>Descrição</label>
                <textarea name="descricao">${p.descricao || ''}</textarea>
            </div>
            <div class="form-group">
                <label>Data início *</label>
                <input name="dataInicio" type="date" required value="${p.dataInicio || ''}">
            </div>
            <div class="form-group">
                <label>Previsão término</label>
                <input name="dataTerminoPrevista" type="date" value="${p.dataTerminoPrevista || ''}">
            </div>
            <div class="form-group">
                <label>Status</label>
                <select name="status">
                    ${Object.keys(LABELS.status).map((s) =>
                        `<option value="${s}" ${p.status === s ? 'selected' : ''}>${LABELS.status[s]}</option>`
                    ).join('')}
                </select>
            </div>
            <div class="form-group">
                <label>Gerente *</label>
                <select name="gerenteId" required>
                    <option value="">Selecione...</option>
                    ${gerentesOpts}
                </select>
            </div>
        </form>`,
        `<button type="button" class="btn btn-secondary" id="modal-cancel">Cancelar</button>
         <button type="button" class="btn btn-primary" id="modal-save">Salvar</button>`
    );

    $('#modal-cancel').onclick = closeModal;
    $('#modal-save').onclick = async () => {
        const data = Object.fromEntries(new FormData($('#form-projeto')));
        data.gerenteId = Number(data.gerenteId);
        try {
            if (id) await api.projetos.atualizar(id, data);
            else await api.projetos.criar(data);
            closeModal();
            toast('Projeto salvo');
            await renderProjetos();
        } catch (e) {
            toast(e.message, 'error');
        }
    };
}

function openStatusProjeto(id) {
    openModal(
        'Alterar status',
        `<form id="form-status" class="form-group">
            <label>Novo status</label>
            <select name="status">
                ${Object.keys(LABELS.status).map((s) =>
                    `<option value="${s}">${LABELS.status[s]}</option>`
                ).join('')}
            </select>
        </form>`,
        `<button type="button" class="btn btn-secondary" id="modal-cancel">Cancelar</button>
         <button type="button" class="btn btn-primary" id="modal-save">Aplicar</button>`
    );
    $('#modal-cancel').onclick = closeModal;
    $('#modal-save').onclick = async () => {
        const status = new FormData($('#form-status')).get('status');
        try {
            await api.projetos.alterarStatus(id, status);
            closeModal();
            toast('Status atualizado');
            await renderProjetos();
        } catch (e) {
            toast(e.message, 'error');
        }
    };
}

async function deleteProjeto(id) {
    if (!confirm('Remover este projeto?')) return;
    try {
        await api.projetos.remover(id);
        toast('Projeto removido');
        await renderProjetos();
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* --- Equipes --- */
async function renderEquipes() {
    const equipes = await api.equipes.listar();
    const grid = $('#grid-equipes');

    if (!equipes.length) {
        grid.innerHTML = `<div class="empty-state card"><p>Nenhuma equipe cadastrada.</p></div>`;
        return;
    }

    grid.innerHTML = equipes.map((e) => `
        <article class="team-card">
            <h3>${e.nome}</h3>
            <p>${e.descricao || 'Sem descrição'}</p>
            <div class="tag-list">
                ${(e.membroNomes || []).map((n) => `<span class="tag">${n}</span>`).join('') || '<span class="tag">Sem membros</span>'}
            </div>
            <div class="card-meta" style="margin-top:0.75rem">
                <span>Projetos: ${(e.projetoNomes || []).join(', ') || 'Nenhum'}</span>
            </div>
            <div class="card-actions">
                <button class="btn btn-secondary btn-sm" data-membro-eq="${e.id}">+ Membro</button>
                <button class="btn btn-ghost btn-sm" data-proj-eq="${e.id}">Vincular projeto</button>
                <button class="btn btn-danger btn-sm" data-del-eq="${e.id}">Excluir</button>
            </div>
        </article>
    `).join('');

    grid.querySelectorAll('[data-membro-eq]').forEach((b) =>
        b.addEventListener('click', () => openAddMembro(Number(b.dataset.membroEq))));
    grid.querySelectorAll('[data-proj-eq]').forEach((b) =>
        b.addEventListener('click', () => openVincularProjeto(Number(b.dataset.projEq))));
    grid.querySelectorAll('[data-del-eq]').forEach((b) =>
        b.addEventListener('click', () => deleteEquipe(Number(b.dataset.delEq))));
}

function openEquipeForm() {
    openModal(
        'Nova equipe',
        `<form id="form-equipe" class="form-grid">
            <div class="form-group full">
                <label>Nome *</label>
                <input name="nome" required>
            </div>
            <div class="form-group full">
                <label>Descrição</label>
                <textarea name="descricao"></textarea>
            </div>
        </form>`,
        `<button type="button" class="btn btn-secondary" id="modal-cancel">Cancelar</button>
         <button type="button" class="btn btn-primary" id="modal-save">Criar</button>`
    );
    $('#modal-cancel').onclick = closeModal;
    $('#modal-save').onclick = async () => {
        const data = Object.fromEntries(new FormData($('#form-equipe')));
        try {
            await api.equipes.criar(data);
            closeModal();
            toast('Equipe criada');
            await renderEquipes();
        } catch (e) {
            toast(e.message, 'error');
        }
    };
}

async function openAddMembro(equipeId) {
    const usuarios = await api.usuarios.listar();
    openModal(
        'Adicionar membro',
        `<form id="form-membro" class="form-group">
            <label>Usuário</label>
            <select name="usuarioId" required>
                <option value="">Selecione...</option>
                ${usuarios.map((u) => `<option value="${u.id}">${u.nomeCompleto} (${LABELS.perfil[u.perfil]})</option>`).join('')}
            </select>
        </form>`,
        `<button type="button" class="btn btn-secondary" id="modal-cancel">Cancelar</button>
         <button type="button" class="btn btn-primary" id="modal-save">Adicionar</button>`
    );
    $('#modal-cancel').onclick = closeModal;
    $('#modal-save').onclick = async () => {
        const usuarioId = Number(new FormData($('#form-membro')).get('usuarioId'));
        try {
            await api.equipes.adicionarMembro(equipeId, usuarioId);
            closeModal();
            toast('Membro adicionado');
            await renderEquipes();
        } catch (e) {
            toast(e.message, 'error');
        }
    };
}

async function openVincularProjeto(equipeId) {
    const projetos = await api.projetos.listar();
    openModal(
        'Vincular ao projeto',
        `<form id="form-vinculo" class="form-group">
            <label>Projeto</label>
            <select name="projetoId" required>
                <option value="">Selecione...</option>
                ${projetos.map((p) => `<option value="${p.id}">${p.nome}</option>`).join('')}
            </select>
        </form>`,
        `<button type="button" class="btn btn-secondary" id="modal-cancel">Cancelar</button>
         <button type="button" class="btn btn-primary" id="modal-save">Vincular</button>`
    );
    $('#modal-cancel').onclick = closeModal;
    $('#modal-save').onclick = async () => {
        const projetoId = Number(new FormData($('#form-vinculo')).get('projetoId'));
        try {
            await api.equipes.vincularProjeto(equipeId, projetoId);
            closeModal();
            toast('Equipe vinculada ao projeto');
            await renderEquipes();
        } catch (e) {
            toast(e.message, 'error');
        }
    };
}

async function deleteEquipe(id) {
    if (!confirm('Remover esta equipe?')) return;
    try {
        await api.equipes.remover(id);
        toast('Equipe removida');
        await renderEquipes();
    } catch (e) {
        toast(e.message, 'error');
    }
}

/* --- Inicialização --- */
document.addEventListener('DOMContentLoaded', () => {
    $$('.nav-item').forEach((btn) => {
        btn.addEventListener('click', () => navigate(btn.dataset.page));
    });

    $('#btn-refresh').addEventListener('click', refreshAll);
    $('#btn-novo-usuario').addEventListener('click', () => openUsuarioForm());
    $('#btn-novo-projeto').addEventListener('click', () => openProjetoForm());
    $('#btn-nova-equipe').addEventListener('click', openEquipeForm);

    $('#modal-close').addEventListener('click', closeModal);
    $('#modal-overlay').addEventListener('click', (e) => {
        if (e.target === $('#modal-overlay')) closeModal();
    });

    navigate('dashboard');
});
