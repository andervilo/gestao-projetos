import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import pessoaService from '../services/pessoaService';

function PessoaForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdicao = !!id;

  const [form, setForm] = useState({
    nome: '',
    dataNascimento: '',
    cpf: '',
    funcionario: false,
    atribuicao: ''
  });
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (isEdicao) {
      pessoaService.buscarPorId(id).then((response) => {
        const p = response.data;
        setForm({
          nome: p.nome || '',
          dataNascimento: p.dataNascimento || '',
          cpf: p.cpf || '',
          funcionario: p.funcionario || false,
          atribuicao: p.atribuicao || ''
        });
      }).catch(() => {
        alert('Pessoa nao encontrada.');
        navigate('/pessoas');
      });
    }
  }, [id, isEdicao, navigate]);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrors({});
    setLoading(true);

    const payload = {
      ...form,
      dataNascimento: form.dataNascimento || null,
      cpf: form.cpf || null,
      atribuicao: form.atribuicao || null
    };

    try {
      if (isEdicao) {
        await pessoaService.atualizar(id, payload);
      } else {
        await pessoaService.criar(payload);
      }
      navigate('/pessoas');
    } catch (error) {
      if (error.response) {
        const data = error.response.data;
        if (data.fieldErrors) {
          const fieldErrors = {};
          data.fieldErrors.forEach((fe) => {
            fieldErrors[fe.field] = fe.message;
          });
          setErrors(fieldErrors);
        } else if (data.message) {
          setErrors({ general: data.message });
        }
      } else {
        setErrors({ general: 'Erro de conexao com o servidor.' });
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={styles.container}>
      <h2>{isEdicao ? 'Editar Pessoa' : 'Nova Pessoa'}</h2>

      {errors.general && <div style={styles.errorBox}>{errors.general}</div>}

      <form onSubmit={handleSubmit} style={styles.form}>
        <div style={styles.field}>
          <label style={styles.label}>Nome *</label>
          <input
            type="text"
            name="nome"
            value={form.nome}
            onChange={handleChange}
            style={styles.input}
            required
          />
          {errors.nome && <span style={styles.error}>{errors.nome}</span>}
        </div>

        <div style={styles.field}>
          <label style={styles.label}>CPF</label>
          <input
            type="text"
            name="cpf"
            value={form.cpf}
            onChange={handleChange}
            style={styles.input}
            placeholder="000.000.000-00"
          />
          {errors.cpf && <span style={styles.error}>{errors.cpf}</span>}
        </div>

        <div style={styles.field}>
          <label style={styles.label}>Data de Nascimento</label>
          <input
            type="date"
            name="dataNascimento"
            value={form.dataNascimento}
            onChange={handleChange}
            style={styles.input}
          />
        </div>

        <div style={styles.field}>
          <label style={styles.checkboxLabel}>
            <input
              type="checkbox"
              name="funcionario"
              checked={form.funcionario}
              onChange={handleChange}
            />
            {' '}Funcionario
          </label>
        </div>

        <div style={styles.field}>
          <label style={styles.label}>Atribuicao</label>
          <select
            name="atribuicao"
            value={form.atribuicao}
            onChange={handleChange}
            style={styles.input}
          >
            <option value="">Selecione...</option>
            <option value="funcionario">Funcionario</option>
            <option value="gerente">Gerente</option>
          </select>
        </div>

        <div style={styles.actions}>
          <button type="submit" style={styles.btnSave} disabled={loading}>
            {loading ? 'Salvando...' : 'Salvar'}
          </button>
          <button
            type="button"
            style={styles.btnCancel}
            onClick={() => navigate('/pessoas')}
          >
            Cancelar
          </button>
        </div>
      </form>
    </div>
  );
}

const styles = {
  container: {
    maxWidth: '600px',
    margin: '24px auto',
    padding: '0 16px'
  },
  form: {
    backgroundColor: '#fff',
    padding: '24px',
    borderRadius: '4px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  field: {
    marginBottom: '16px'
  },
  label: {
    display: 'block',
    marginBottom: '4px',
    fontWeight: 'bold',
    fontSize: '14px'
  },
  checkboxLabel: {
    fontSize: '14px',
    fontWeight: 'bold'
  },
  input: {
    width: '100%',
    padding: '8px 12px',
    fontSize: '14px',
    border: '1px solid #ccc',
    borderRadius: '4px',
    boxSizing: 'border-box'
  },
  error: {
    color: '#d32f2f',
    fontSize: '12px',
    marginTop: '4px',
    display: 'block'
  },
  errorBox: {
    backgroundColor: '#ffebee',
    color: '#d32f2f',
    padding: '12px',
    borderRadius: '4px',
    marginBottom: '16px'
  },
  actions: {
    display: 'flex',
    gap: '12px',
    marginTop: '24px'
  },
  btnSave: {
    backgroundColor: '#1976d2',
    color: '#fff',
    border: 'none',
    padding: '10px 24px',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px'
  },
  btnCancel: {
    backgroundColor: '#757575',
    color: '#fff',
    border: 'none',
    padding: '10px 24px',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px'
  }
};

export default PessoaForm;
