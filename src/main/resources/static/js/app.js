import {
  ApiError,
  atualizarCliente,
  consultarCep,
  criarCliente,
  excluirCliente,
  listarClientes,
} from './api.js';
import {
  clearFieldErrors,
  createConfirmModal,
  formatarCep,
  initThemeToggle,
  renderCepPreview,
  renderCepSkeleton,
  renderClientes,
  setButtonLoading,
  showFieldError,
  showToast,
} from './ui.js';

const form = document.getElementById('cliente-form');
const formTitle = document.getElementById('form-title');
const formBadge = document.getElementById('form-badge');
const nomeInput = document.getElementById('nome');
const cepInput = document.getElementById('cep');
const submitBtn = document.getElementById('submit-btn');
const submitLabel = submitBtn.querySelector('.btn-label');
const cancelEditBtn = document.getElementById('cancel-edit-btn');
const previewRegion = document.getElementById('cep-preview-region');
const searchInput = document.getElementById('search-input');
const clientsContainer = document.getElementById('clients-container');
const clientsCount = document.getElementById('clients-count');
const themeToggle = document.getElementById('theme-toggle');

const modal = createConfirmModal();

let clientes = [];
let editingId = null;
let cepDebounceTimer = null;

initThemeToggle(themeToggle);

function handleApiError(err) {
  if (err instanceof ApiError) {
    if (err.campos) {
      Object.entries(err.campos).forEach(([campo, mensagem]) => {
        showFieldError(campo, mensagem);
      });
    }
    showToast('error', err.title, err.detail);
  } else {
    showToast('error', 'Erro de comunicação', 'Não foi possível conectar à API.');
  }
}

function resetFormMode() {
  editingId = null;
  form.reset();
  clearFieldErrors();
  renderCepPreview(previewRegion, null);
  formTitle.textContent = 'Novo cliente';
  formBadge.hidden = true;
  cancelEditBtn.hidden = true;
  submitLabel.textContent = 'Salvar cliente';
}

function enterEditMode(cliente) {
  editingId = cliente.id;
  clearFieldErrors();
  nomeInput.value = cliente.nome || '';
  cepInput.value = formatarCep(cliente.endereco?.cep || '');
  renderCepPreview(previewRegion, cliente.endereco || null);
  formTitle.textContent = 'Editar cliente';
  formBadge.hidden = false;
  cancelEditBtn.hidden = false;
  submitLabel.textContent = 'Atualizar cliente';
  nomeInput.focus();
}

function renderFilteredClients() {
  const term = searchInput.value.trim().toLowerCase();
  const filtered = term
    ? clientes.filter((c) => {
        const nome = (c.nome || '').toLowerCase();
        const cidade = (c.endereco?.localidade || '').toLowerCase();
        return nome.includes(term) || cidade.includes(term);
      })
    : clientes;

  renderClientes(clientsContainer, clientsCount, filtered, Boolean(term), {
    onEdit: (id) => {
      const cliente = clientes.find((item) => item.id === id);
      if (cliente) enterEditMode(cliente);
    },
    onDelete: (id) => {
      const cliente = clientes.find((item) => item.id === id);
      if (!cliente) return;
      modal.open(cliente.nome, async () => {
        try {
          await excluirCliente(id);
          if (editingId === id) resetFormMode();
          showToast('success', 'Cliente excluído', `"${cliente.nome}" foi removido.`);
          await carregarClientes();
        } catch (err) {
          handleApiError(err);
          throw err;
        }
      });
    },
    onClearSearch: () => {
      searchInput.value = '';
      renderFilteredClients();
      searchInput.focus();
    },
    onFocusForm: () => {
      nomeInput.focus();
    },
  });
}

async function carregarClientes() {
  try {
    clientes = await listarClientes();
    renderFilteredClients();
  } catch (err) {
    handleApiError(err);
  }
}

cepInput.addEventListener('input', () => {
  const formatted = formatarCep(cepInput.value);
  cepInput.value = formatted;
  clearTimeout(cepDebounceTimer);

  const digits = formatted.replace(/\D/g, '');
  const cepErrorEl = document.getElementById('cep-error');
  cepInput.classList.remove('is-invalid');
  cepErrorEl.textContent = '';
  cepErrorEl.hidden = true;

  if (digits.length < 8) {
    renderCepPreview(previewRegion, null);
    return;
  }

  cepDebounceTimer = setTimeout(async () => {
    renderCepSkeleton(previewRegion);
    try {
      const endereco = await consultarCep(digits);
      renderCepPreview(previewRegion, endereco);
    } catch (err) {
      renderCepPreview(previewRegion, null);
      if (err instanceof ApiError) {
        showFieldError('cep', err.detail);
      } else {
        showFieldError('cep', 'Não foi possível consultar o CEP.');
      }
    }
  }, 400);
});

cancelEditBtn.addEventListener('click', resetFormMode);
searchInput.addEventListener('input', renderFilteredClients);

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearFieldErrors();

  const nome = nomeInput.value.trim();
  const cep = cepInput.value.trim();
  const payload = { nome, cep };

  setButtonLoading(submitBtn, true);
  try {
    if (editingId !== null) {
      await atualizarCliente(editingId, payload);
      showToast('success', 'Cliente atualizado', `"${nome}" foi atualizado com sucesso.`);
    } else {
      await criarCliente(payload);
      showToast('success', 'Cliente cadastrado', `"${nome}" foi salvo com sucesso.`);
    }
    resetFormMode();
    await carregarClientes();
  } catch (err) {
    handleApiError(err);
  } finally {
    setButtonLoading(submitBtn, false);
  }
});

carregarClientes();
