import React, { useState } from 'react';
import AuthService from '../services/AuthService';
import { Link, useNavigate } from 'react-router-dom';

const Register = () => {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        username: '',
        email: '',
        password: '',
        confirmPassword: ''
    });
    const [error, setError] = useState('');
    const [success, setSuccess] = useState(false);
    const [loading, setLoading] = useState(false);

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setFormData({ ...formData, [name]: value });
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        setError('');
        setLoading(true);

        if (formData.password !== formData.confirmPassword) {
            setError('Las contraseñas no coinciden');
            setLoading(false);
            return;
        }

        AuthService.register(formData.username, formData.email, formData.password)
            .then(response => {
                if (response.data.success) {
                    setSuccess(true);
                    setTimeout(() => {
                        navigate('/login');
                    }, 2000);
                } else {
                    setError(response.data.message || 'Error al registrarse');
                    setLoading(false);
                }
            })
            .catch(error => {
                setError(error.response?.data?.message || 'Error al registrarse. Por favor, intenta de nuevo.');
                setLoading(false);
            });
    };

    if (success) {
        return (
            <div style={{
                minHeight: '100vh',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                background: 'linear-gradient(135deg, #2c3e50 0%, #34495e 100%)',
                padding: '20px'
            }}>
                <div style={{
                    width: '100%',
                    maxWidth: '500px',
                    backgroundColor: 'rgba(26, 188, 156, 0.2)',
                    border: '1px solid #1abc9c',
                    borderRadius: '12px',
                    padding: '40px',
                    textAlign: 'center',
                    boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)'
                }}>
                    <h2 style={{ color: '#1abc9c', fontSize: '24px', marginBottom: '16px' }}>
                        ✓ ¡Registro exitoso!
                    </h2>
                    <p style={{ color: '#ecf0f1', fontSize: '16px' }}>
                        Tu cuenta ha sido creada. Redirigiendo al login...
                    </p>
                </div>
            </div>
        );
    }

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
            maxWidth: '520px',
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
              Crear Cuenta
            </h1>
      
            <p style={{
              color: '#94a3b8',
              fontSize: '14px',
              textAlign: 'center',
              marginBottom: '30px'
            }}>
              Completa el formulario para registrarte
            </p>
      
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
                  value={formData.username}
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
      
              <div style={{ marginBottom: '20px' }}>
                <label style={{
                  display: 'block',
                  color: '#e2e8f0',
                  fontSize: '14px',
                  fontWeight: '500',
                  marginBottom: '8px'
                }}>
                  Email
                </label>
                <input
                  type="email"
                  name="email"
                  value={formData.email}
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
      
              <div style={{ marginBottom: '20px' }}>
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
                  value={formData.password}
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
      
              <div style={{ marginBottom: '24px' }}>
                <label style={{
                  display: 'block',
                  color: '#e2e8f0',
                  fontSize: '14px',
                  fontWeight: '500',
                  marginBottom: '8px'
                }}>
                  Confirmar Contraseña
                </label>
                <input
                  type="password"
                  name="confirmPassword"
                  value={formData.confirmPassword}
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
                {loading ? 'Registrando...' : 'Registrarse'}
              </button>
      
              <div style={{ textAlign: 'center', marginTop: '24px' }}>
                <p style={{ color: '#94a3b8', fontSize: '14px' }}>
                  ¿Ya tienes cuenta?{' '}
                  <Link to="/login" style={{
                    color: '#6366f1',
                    textDecoration: 'none',
                    fontWeight: '500'
                  }}>
                    Inicia sesión aquí
                  </Link>
                </p>
              </div>
            </form>
          </div>
        </div>
      );
};

export default Register;
