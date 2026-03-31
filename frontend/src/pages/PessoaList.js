import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import pessoaService from '../services/pessoaService';

function PessoaList() {
  const [pessoas, setPessoas] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  const carregar = async (pagina) => {
    setLoading(true);
    try {
      const response = await pessoaService.listar(pagina, 10);
      setPessoas(response.data.content);
      setTotalPages(response.data.totalPages);
      setPage(response.data.number);
    } catch (error) {
      console.error('Erro ao carregar pessoas:', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    carregar(0);
  }, []);

  const handleExcluir = async (id, nome) => {
    if (window.confirm(`Deseja realmente excluir "${nome}"?`)) {
      try {
        await pessoaService.excluir(id);
        carregar(page);
      } catch (error) {
        alert('Erro ao excluir pessoa.');
      }
    }
  };

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h2 style={styles.title}>Cadastro de Pessoas</h2>
        <button style={styles.btnNew} onClick={() => navigate('/pessoas/novo')}>
          + Nova Pessoa
        </button>
      </div>

      {loading ? (
        <p>Carregando...</p>
      ) : pessoas.length === 0 ? (
        <p style={styles.empty}>Nenhuma pessoa cadastrada.</p>
      ) : (
        <>
          <table style={styles.table}>
            <thead>
              <tr>
                <th style={styles.th}>ID</th>
                <th style={styles.th}>Nome</th>
                <th style={styles.th}>CPF</th>
                <th style={styles.th}>Data Nascimento</th>
                <th style={styles.th}>Funcionario</th>
                <th style={styles.th}>Atribuicao</th>
                <th style={styles.th}>Acoes</th>
              </tr>
            </thead>
            <tbody>
              {pessoas.map((pessoa) => (
                <tr key={pessoa.id} style={styles.tr}>
                  <td style={styles.td}>{pessoa.id}</td>
                  <td style={styles.td}>{pessoa.nome}</td>
                  <td style={styles.td}>{pessoa.cpf || '-'}</td>
                  <td style={styles.td}>{pessoa.dataNascimento || '-'}</td>
                  <td style={styles.td}>{pessoa.funcionario ? 'Sim' : 'Nao'}</td>
                  <td style={styles.td}>{pessoa.atribuicao || '-'}</td>
                  <td style={styles.td}>
                    <Link to={`/pessoas/${pessoa.id}/editar`} style={styles.btnEdit}>Editar</Link>
                    {' '}
                    <button
                      style={styles.btnDelete}
                      onClick={() => handleExcluir(pessoa.id, pessoa.nome)}
                    >
                      Excluir
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          <div style={styles.pagination}>
            <button
              style={styles.btnPage}
              disabled={page === 0}
              onClick={() => carregar(page - 1)}
            >
              Anterior
            </button>
            <span style={styles.pageInfo}>
              Pagina {page + 1} de {totalPages}
            </span>
            <button
              style={styles.btnPage}
              disabled={page >= totalPages - 1}
              onClick={() => carregar(page + 1)}
            >
              Proxima
            </button>
          </div>
        </>
      )}
    </div>
  );
}

const styles = {
  container: {
    maxWidth: '960px',
    margin: '24px auto',
    padding: '0 16px'
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '16px'
  },
  title: {
    margin: 0
  },
  btnNew: {
    backgroundColor: '#1976d2',
    color: '#fff',
    border: 'none',
    padding: '10px 20px',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px'
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse',
    backgroundColor: '#fff',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  th: {
    textAlign: 'left',
    padding: '12px',
    backgroundColor: '#f5f5f5',
    borderBottom: '2px solid #ddd',
    fontSize: '14px'
  },
  tr: {
    borderBottom: '1px solid #eee'
  },
  td: {
    padding: '10px 12px',
    fontSize: '14px'
  },
  btnEdit: {
    color: '#1976d2',
    textDecoration: 'none',
    fontWeight: 'bold',
    marginRight: '8px'
  },
  btnDelete: {
    backgroundColor: '#d32f2f',
    color: '#fff',
    border: 'none',
    padding: '4px 12px',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '13px'
  },
  pagination: {
    display: 'flex',
    justifyContent: 'center',
    alignItems: 'center',
    gap: '16px',
    marginTop: '16px'
  },
  btnPage: {
    padding: '6px 16px',
    cursor: 'pointer'
  },
  pageInfo: {
    fontSize: '14px'
  },
  empty: {
    textAlign: 'center',
    color: '#666',
    marginTop: '40px'
  }
};

export default PessoaList;
