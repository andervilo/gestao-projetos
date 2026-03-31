import React from 'react';
import { Link } from 'react-router-dom';

function Navbar() {
  return (
    <nav style={styles.nav}>
      <div style={styles.brand}>
        <Link to="/" style={styles.brandLink}>Gestao de Projetos</Link>
      </div>
      <ul style={styles.links}>
        <li><Link to="/pessoas" style={styles.link}>Pessoas</Link></li>
      </ul>
    </nav>
  );
}

const styles = {
  nav: {
    backgroundColor: '#1976d2',
    padding: '0 24px',
    display: 'flex',
    alignItems: 'center',
    height: '56px',
    boxShadow: '0 2px 4px rgba(0,0,0,0.1)'
  },
  brand: {
    marginRight: '32px'
  },
  brandLink: {
    color: '#fff',
    textDecoration: 'none',
    fontSize: '20px',
    fontWeight: 'bold'
  },
  links: {
    listStyle: 'none',
    display: 'flex',
    gap: '16px',
    margin: 0,
    padding: 0
  },
  link: {
    color: '#fff',
    textDecoration: 'none',
    fontSize: '16px'
  }
};

export default Navbar;
