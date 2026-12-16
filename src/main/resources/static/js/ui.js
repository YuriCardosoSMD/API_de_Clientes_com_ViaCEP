function escapeHtml(text) {
  const div = document.createElement('div');
  div.textContent = text ?? '';
  return div.innerHTML;
}

export function formatarCep(cep) {
  const digits = (cep || '').replace(/\D/g, '').slice(0, 8);
  if (digits.length <= 5) {
    return digits;
  }
  return `${digits.slice(0, 5)}-${digits.slice(5)}`;
}

export function setButtonLoading(button, loading) {
  if (!button) return;
  const spinner = button.querySelector('.btn-spinner');
  button.disabled = loading;
  if (spinner) {
    spinner.hidden = !loading;
  }
}

export function clearFieldErrors() {
  ['nome', 'cep'].forEach((field) => {
    const input = document.getElementById(field);
    const errorEl = document.getElementById(`${field}-error`);
    if (input) input.classList.remove('is-invalid');
    if (errorEl) {
      errorEl.textContent = '';
      errorEl.hidden = true;
    }
  });
}

export function showFieldError(field, message) {
  const input = document.getElementById(field);
  const errorEl = document.getElementById(`${field}-error`);
  if (input) input.classList.add('is-invalid');
  if (errorEl) {
    errorEl.textContent = message;
    errorEl.hidden = false;
  }
}

export function renderCepSkeleton(container) {
  container.innerHTML = `
    <div class="cep-preview-card" aria-label="Carregando endereço">
      <p class="cep-preview-title">Buscando endereço...</p>
      <div class="skeleton-line"></div>
      <div class="skeleton-line"></div>
      <div class="skeleton-line"></div>
    </div>
  `;
}

export function renderCepPreview(container, endereco) {
  if (!endereco) {
    container.innerHTML = '';
    return;
  }

  const logradouro = escapeHtml(endereco.logradouro || 'Logradouro não informado');
  const bairro = escapeHtml(endereco.bairro || 'Bairro não informado');
  const cidadeUf = `${escapeHtml(endereco.localidade || '')}/${escapeHtml(endereco.uf || '')}`;
  const ddd = endereco.ddd ? `DDD ${escapeHtml(endereco.ddd)}` : 'DDD não informado';

  container.innerHTML = `
    <div class="cep-preview-card">
      <p class="cep-preview-title">Endereço encontrado</p>
      <div class="cep-preview-grid">
        <span><strong>Logradouro:</strong> ${logradouro}</span>
        <span><strong>Bairro:</strong> ${bairro}</span>
        <span><strong>Cidade/UF:</strong> ${cidadeUf} &bull; ${ddd}</span>
      </div>
    </div>
  `;
}

export function showToast(type, title, detail = '') {
  const container = document.getElementById('toast-container');
  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.setAttribute('role', 'status');
  toast.innerHTML = `
    <div>
      <p class="toast-title">${escapeHtml(title)}</p>
      ${detail ? `<p class="toast-detail">${escapeHtml(detail)}</p>` : ''}
    </div>
  `;
  container.appendChild(toast);

  setTimeout(() => {
    toast.remove();
  }, 4500);
}

export function renderClientes(container, countEl, clientes, filtroAtivo, handlers) {
  const total = clientes.length;
  countEl.textContent = total === 1 ? '1 cliente encontrado' : `${total} clientes encontrados`;

  if (total === 0) {
    container.innerHTML = `
      <div class="empty-state">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/>
          <circle cx="9" cy="7" r="4"/>
          <line x1="19" y1="8" x2="19" y2="14"/>
          <line x1="22" y1="11" x2="16" y2="11"/>
        </svg>
        <h3>${filtroAtivo ? 'Nenhum cliente corresponde à busca' : 'Nenhum cliente cadastrado ainda'}</h3>
        <p>${filtroAtivo ? 'Tente outro nome ou cidade.' : 'Preencha o formulário ao lado para cadastrar o primeiro cliente.'}</p>
        ${filtroAtivo ? '<button type="button" id="clear-search-btn" class="btn btn-secondary btn-sm">Limpar busca</button>' : '<button type="button" id="focus-nome-btn" class="btn btn-primary btn-sm">Cadastrar cliente</button>'}
      </div>
    `;

    const clearBtn = document.getElementById('clear-search-btn');
    if (clearBtn) clearBtn.addEventListener('click', handlers.onClearSearch);

    const focusBtn = document.getElementById('focus-nome-btn');
    if (focusBtn) focusBtn.addEventListener('click', handlers.onFocusForm);
    return;
  }

  const rowsHtml = clientes.map((c) => {
    const e = c.endereco || {};
    const cidadeUf = `${escapeHtml(e.localidade || '')}/${escapeHtml(e.uf || '')}`;
    const cepFmt = escapeHtml(formatarCep(e.cep || ''));
    const logradouro = escapeHtml(e.logradouro || '—');

    return `
      <tr>
        <td><strong>${escapeHtml(c.nome)}</strong></td>
        <td>${logradouro}</td>
        <td>${cidadeUf}</td>
        <td><code>${cepFmt}</code></td>
        <td>
          <div class="row-actions">
            <button type="button" class="btn btn-secondary btn-sm" data-action="edit" data-id="${c.id}">Editar</button>
            <button type="button" class="btn btn-ghost btn-sm" data-action="delete" data-id="${c.id}">Excluir</button>
          </div>
        </td>
      </tr>
    `;
  }).join('');

  const cardsHtml = clientes.map((c) => {
    const e = c.endereco || {};
    const cidadeUf = `${escapeHtml(e.localidade || '')}/${escapeHtml(e.uf || '')}`;
    const cepFmt = escapeHtml(formatarCep(e.cep || ''));
    const logradouro = escapeHtml(e.logradouro || '—');

    return `
      <article class="client-mobile-card">
        <div class="client-mobile-header">
          <h3 class="client-name">${escapeHtml(c.nome)}</h3>
          <code>${cepFmt}</code>
        </div>
        <p class="client-meta">${logradouro}</p>
        <p class="client-meta">${cidadeUf}</p>
        <div class="row-actions" style="margin-top: 12px;">
          <button type="button" class="btn btn-secondary btn-sm" data-action="edit" data-id="${c.id}">Editar</button>
          <button type="button" class="btn btn-ghost btn-sm" data-action="delete" data-id="${c.id}">Excluir</button>
        </div>
      </article>
    `;
  }).join('');

  container.innerHTML = `
    <div class="table-wrapper">
      <table class="clients-table">
        <thead>
          <tr>
            <th>Nome</th>
            <th>Logradouro</th>
            <th>Cidade/UF</th>
            <th>CEP</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>${rowsHtml}</tbody>
      </table>
    </div>
    <div class="clients-cards">${cardsHtml}</div>
  `;

  container.querySelectorAll('[data-action="edit"]').forEach((btn) => {
    btn.addEventListener('click', () => handlers.onEdit(Number(btn.dataset.id)));
  });

  container.querySelectorAll('[data-action="delete"]').forEach((btn) => {
    btn.addEventListener('click', () => handlers.onDelete(Number(btn.dataset.id)));
  });
}

export function initThemeToggle(button) {
  const saved = localStorage.getItem('theme');
  if (saved === 'light' || saved === 'dark') {
    document.documentElement.setAttribute('data-theme', saved);
  }

  button.addEventListener('click', () => {
    const current = document.documentElement.getAttribute('data-theme');
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    const isDark = current === 'dark' || (!current && prefersDark);
    const next = isDark ? 'light' : 'dark';
    document.documentElement.setAttribute('data-theme', next);
    localStorage.setItem('theme', next);
  });
}

export function createConfirmModal() {
  const modal = document.getElementById('delete-modal');
  const desc = document.getElementById('modal-desc');
  const cancelBtn = document.getElementById('modal-cancel-btn');
  const confirmBtn = document.getElementById('modal-confirm-btn');

  let lastFocused = null;
  let onConfirmCallback = null;

  function close() {
    modal.hidden = true;
    setButtonLoading(confirmBtn, false);
    document.removeEventListener('keydown', handleKeydown);
    if (lastFocused) lastFocused.focus();
  }

  function handleKeydown(e) {
    if (e.key === 'Escape') {
      e.preventDefault();
      close();
      return;
    }
    if (e.key === 'Tab') {
      const focusable = [cancelBtn, confirmBtn].filter((el) => !el.disabled);
      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      if (e.shiftKey && document.activeElement === first) {
        e.preventDefault();
        last.focus();
      } else if (!e.shiftKey && document.activeElement === last) {
        e.preventDefault();
        first.focus();
      }
    }
  }

  cancelBtn.addEventListener('click', close);
  modal.addEventListener('click', (e) => {
    if (e.target === modal) close();
  });

  confirmBtn.addEventListener('click', async () => {
    if (!onConfirmCallback) return;
    setButtonLoading(confirmBtn, true);
    try {
      await onConfirmCallback();
      close();
    } catch {
      setButtonLoading(confirmBtn, false);
    }
  });

  return {
    open(clienteNome, callback) {
      lastFocused = document.activeElement;
      onConfirmCallback = callback;
      desc.textContent = `Tem certeza que deseja excluir o cliente "${clienteNome}"? Esta ação não pode ser desfeita.`;
      modal.hidden = false;
      cancelBtn.focus();
      document.addEventListener('keydown', handleKeydown);
    },
  };
}
