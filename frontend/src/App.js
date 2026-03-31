import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar';
import PessoaList from './pages/PessoaList';
import PessoaForm from './pages/PessoaForm';
import './App.css';

function App() {
  return (
    <Router>
      <Navbar />
      <Routes>
        <Route path="/" element={<Navigate to="/pessoas" replace />} />
        <Route path="/pessoas" element={<PessoaList />} />
        <Route path="/pessoas/novo" element={<PessoaForm />} />
        <Route path="/pessoas/:id/editar" element={<PessoaForm />} />
      </Routes>
    </Router>
  );
}

export default App;
