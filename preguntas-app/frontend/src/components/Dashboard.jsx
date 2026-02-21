import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import AuthService from '../services/AuthService';

const Dashboard = () => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    useEffect(() => {
        AuthService.getCurrentUser()
            .then(res => {
                if (res.data.authenticated) {
                    setUser(res.data.user);
                } else {
                    navigate('/login');
                }
            })
            .catch(() => navigate('/login'))
            .finally(() => setLoading(false));
    }, [navigate]);

    const handleLogout = () => {
        AuthService.logout().then(() => navigate('/login'));
    };

    if (loading) {
        return (
            <div style={styles.container}>
                <div style={styles.card}>
                    <p style={{ color: '#bdc3c7' }}>Cargando...</p>
                </div>
            </div>
        );
    }

    return (
        <div style={styles.container}>
            <div style={styles.card}>
                <div style={styles.header}>
                    <div>
                        <h1 style={styles.title}>PreguntasApp</h1>
                        <p style={styles.subtitle}>
                            Bienvenido, <strong style={{ color: '#1abc9c' }}>{user?.username}</strong>
                        </p>
                    </div>
                    <button onClick={handleLogout} style={styles.logoutBtn}>
                        Cerrar Sesión
                    </button>
                </div>

                <div style={styles.divider}></div>

                <div style={styles.grid}>
                    <div
                        style={styles.actionCard}
                        onClick={() => navigate('/test/config')}
                        onMouseEnter={e => e.currentTarget.style.transform = 'translateY(-4px)'}
                        onMouseLeave={e => e.currentTarget.style.transform = 'translateY(0)'}
                    >
                        <div style={styles.actionIcon}>📝</div>
                        <h3 style={styles.actionTitle}>Realizar Test</h3>
                        <p style={styles.actionDesc}>Configura y responde un test de preguntas</p>
                    </div>

                    <div
                        style={styles.actionCard}
                        onClick={() => navigate('/test/history')}
                        onMouseEnter={e => e.currentTarget.style.transform = 'translateY(-4px)'}
                        onMouseLeave={e => e.currentTarget.style.transform = 'translateY(0)'}
                    >
                        <div style={styles.actionIcon}>📊</div>
                        <h3 style={styles.actionTitle}>Historial</h3>
                        <p style={styles.actionDesc}>Revisa tus resultados anteriores</p>
                    </div>

                    {user?.role === 'ADMIN' && (
                        <div
                            style={styles.actionCard}
                            onClick={() => window.location.href = 'http://localhost:8083/admin'}
                            onMouseEnter={e => e.currentTarget.style.transform = 'translateY(-4px)'}
                            onMouseLeave={e => e.currentTarget.style.transform = 'translateY(0)'}
                        >
                            <div style={styles.actionIcon}>⚙️</div>
                            <h3 style={styles.actionTitle}>Administración</h3>
                            <p style={styles.actionDesc}>Gestionar preguntas y usuarios</p>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

const styles = {
    container: {
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        background: 'linear-gradient(135deg, #2c3e50 0%, #34495e 100%)',
        padding: '20px'
    },
    card: {
        width: '100%',
        maxWidth: '600px',
        backgroundColor: 'rgba(52, 73, 94, 0.95)',
        borderRadius: '12px',
        padding: '40px',
        boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
        border: '1px solid rgba(255, 255, 255, 0.1)'
    },
    header: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'flex-start'
    },
    title: {
        color: '#ecf0f1',
        fontSize: '28px',
        fontWeight: '600',
        marginBottom: '4px'
    },
    subtitle: {
        color: '#bdc3c7',
        fontSize: '14px'
    },
    logoutBtn: {
        padding: '8px 16px',
        backgroundColor: 'rgba(231, 76, 60, 0.3)',
        border: '1px solid #e74c3c',
        borderRadius: '6px',
        color: '#e74c3c',
        fontSize: '13px',
        cursor: 'pointer',
        transition: 'all 0.3s ease'
    },
    divider: {
        height: '1px',
        backgroundColor: 'rgba(255, 255, 255, 0.1)',
        margin: '24px 0'
    },
    grid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))',
        gap: '16px'
    },
    actionCard: {
        backgroundColor: 'rgba(44, 62, 80, 0.6)',
        borderRadius: '10px',
        padding: '24px 16px',
        textAlign: 'center',
        cursor: 'pointer',
        transition: 'all 0.3s ease',
        border: '1px solid rgba(255, 255, 255, 0.08)'
    },
    actionIcon: {
        fontSize: '32px',
        marginBottom: '12px'
    },
    actionTitle: {
        color: '#ecf0f1',
        fontSize: '16px',
        fontWeight: '600',
        marginBottom: '6px'
    },
    actionDesc: {
        color: '#95a5a6',
        fontSize: '12px',
        lineHeight: '1.4'
    }
};

export default Dashboard;
