import api from './api';

const RESOURCE = '/pessoas';

const pessoaService = {
  listar: (page = 0, size = 10) => {
    return api.get(RESOURCE, { params: { page, size, sort: 'nome,asc' } });
  },

  buscarPorId: (id) => {
    return api.get(`${RESOURCE}/${id}`);
  },

  criar: (pessoa) => {
    return api.post(RESOURCE, pessoa);
  },

  atualizar: (id, pessoa) => {
    return api.put(`${RESOURCE}/${id}`, pessoa);
  },

  excluir: (id) => {
    return api.delete(`${RESOURCE}/${id}`);
  }
};

export default pessoaService;
