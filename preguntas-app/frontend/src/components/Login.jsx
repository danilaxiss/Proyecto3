import React, { useState } from 'react';
import AuthService from '../services/AuthService';
import { Link, useSearchParams } from 'react-router-dom';

const Login = () => {
    const [searchParams] = useSearchParams();
    const urlError = searchParams.get('error');
    const [credentials, setCredentials] = useState({
        username: '',
        password: ''
    });
    const [error, setError] = useState(urlError || '');
    const [success, setSuccess] = useState('');
    const [loading, setLoading] = useState(false);

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setCredentials({ ...credentials, [name]: value });
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        setError('');
        setSuccess('');
        setLoading(true);

        // Enviar login directamente al backend como form POST
        // para que la cookie de sesión se establezca en el navegador
        const form = document.createElement('form');
        form.method = 'POST';
        form.action = 'http://localhost:8083/api/auth/login-redirect';
        
        const usernameInput = document.createElement('input');
        usernameInput.type = 'hidden';
        usernameInput.name = 'username';
        usernameInput.value = credentials.username;
        form.appendChild(usernameInput);
        
        const passwordInput = document.createElement('input');
        passwordInput.type = 'hidden';
        passwordInput.name = 'password';
        passwordInput.value = credentials.password;
        form.appendChild(passwordInput);
        
        document.body.appendChild(form);
        form.submit();
    };

    return (
        <div style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          background: 'linear-gradient(135deg, #0f172a 0%, #1e293b 100%)',
          padding: '20px'
        }}>
          <div style={{
            width: '100%',
            maxWidth: '450px',
            backgroundColor: 'rgba(30, 41, 59, 0.95)',
            borderRadius: '12px',
            padding: '40px',
            boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
            border: '1px solid rgba(255, 255, 255, 0.12)'
          }}>
            <h1 style={{
              color: '#e2e8f0',
              fontSize: '32px',
              fontWeight: '600',
              textAlign: 'center',
              marginBottom: '8px',
              letterSpacing: '0.5px'
            }}>
              Quiz
            </h1>
      
            <p style={{
              color: '#94a3b8',
              fontSize: '14px',
              textAlign: 'center',
              marginBottom: '30px'
            }}>
              Inicia sesión para continuar
            </p>
      
            {success && (
              <div style={{
                backgroundColor: 'rgba(34, 197, 94, 0.18)',
                border: '1px solid #22c55e',
                borderRadius: '6px',
                padding: '12px 16px',
                marginBottom: '20px',
                color: '#22c55e',
                fontSize: '14px'
              }}>
                ✓ {success}
              </div>
            )}
      
            {error && (
              <div style={{
                backgroundColor: 'rgba(239, 68, 68, 0.18)',
                border: '1px solid #ef4444',
                borderRadius: '6px',
                padding: '12px 16px',
                marginBottom: '20px',
                color: '#ef4444',
                fontSize: '14px'
              }}>
                {error}
              </div>
            )}
      
            <form onSubmit={handleSubmit}>
              <div style={{ marginBottom: '20px' }}>
                <label style={{
                  display: 'block',
                  color: '#e2e8f0',
                  fontSize: '14px',
                  fontWeight: '500',
                  marginBottom: '8px'
                }}>
                  Usuario
                </label>
                <input
                  type="text"
                  name="username"
                  value={credentials.username}
                  onChange={handleInputChange}
                  required
                  disabled={loading}
                  style={{
                    width: '100%',
                    padding: '12px 16px',
                    backgroundColor: 'rgba(15, 23, 42, 0.75)',
                    border: '2px solid #6366f1',
                    borderRadius: '6px',
                    color: '#e2e8f0',
                    fontSize: '14px',
                    outline: 'none',
                    transition: 'all 0.3s ease',
                    boxSizing: 'border-box'
                  }}
                />
              </div>
      
              <div style={{ marginBottom: '24px' }}>
                <label style={{
                  display: 'block',
                  color: '#e2e8f0',
                  fontSize: '14px',
                  fontWeight: '500',
                  marginBottom: '8px'
                }}>
                  Contraseña
                </label>
                <input
                  type="password"
                  name="password"
                  value={credentials.password}
                  onChange={handleInputChange}
                  required
                  disabled={loading}
                  style={{
                    width: '100%',
                    padding: '12px 16px',
                    backgroundColor: 'rgba(15, 23, 42, 0.75)',
                    border: '2px solid rgba(148, 163, 184, 0.45)',
                    borderRadius: '6px',
                    color: '#e2e8f0',
                    fontSize: '14px',
                    outline: 'none',
                    transition: 'all 0.3s ease',
                    boxSizing: 'border-box'
                  }}
                />
              </div>
      
              <button
                type="submit"
                disabled={loading}
                style={{
                  width: '100%',
                  padding: '14px',
                  backgroundColor: '#6366f1',
                  border: 'none',
                  borderRadius: '6px',
                  color: 'white',
                  fontSize: '16px',
                  fontWeight: '600',
                  cursor: loading ? 'not-allowed' : 'pointer',
                  transition: 'all 0.3s ease',
                  opacity: loading ? 0.7 : 1,
                  boxSizing: 'border-box'
                }}
                onMouseEnter={(e) => {
                  if (!loading) e.target.style.backgroundColor = '#4f46e5';
                }}
                onMouseLeave={(e) => {
                  if (!loading) e.target.style.backgroundColor = '#6366f1';
                }}
              >
                {loading ? 'Iniciando sesión...' : 'Iniciar Sesión'}
              </button>
      
              <div style={{ textAlign: 'center', marginTop: '24px' }}>
                <p style={{ color: '#94a3b8', fontSize: '14px' }}>
                  ¿No tienes cuenta?{' '}
                  <Link to="/register" style={{
                    color: '#6366f1',
                    textDecoration: 'none',
                    fontWeight: '500'
                  }}>
                    Regístrate aquí
                  </Link>
                </p>
              </div>
            </form>
          </div>
        </div>
      );
};

export default Login;
