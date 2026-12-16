export class ApiError extends Error {
  constructor(problem) {
    super(problem?.detail || problem?.title || 'Erro ao processar requisição.');
    this.title = problem?.title || 'Erro';
    this.detail = problem?.detail || 'Ocorreu um erro inesperado.';
    this.status = problem?.status || 500;
    this.campos = problem?.campos || null;
  }
}

async function request(url, options = {}) {
  const response = await fetch(url, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get('content-type') || '';
  const isJson = contentType.includes('application/json') || contentType.includes('application/problem+json');
  const data = isJson ? await response.json() : null;

  if (!response.ok) {
    throw new ApiError(data || { title: 'Erro na requisição', detail: `HTTP ${response.status}`, status: response.status });
  }

  return data;
}

export function listarClientes() {
  return request('/clientes');
}

export function criarCliente(payload) {
  return request('/clientes', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function atualizarCliente(id, payload) {
  return request(`/clientes/${id}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  });
}

export function excluirCliente(id) {
  return request(`/clientes/${id}`, {
    method: 'DELETE',
  });
}

export function consultarCep(cep) {
  return request(`/enderecos/${encodeURIComponent(cep)}`);
}
