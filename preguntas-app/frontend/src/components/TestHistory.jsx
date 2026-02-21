import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import TestService from '../services/TestService';

const TestHistory = () => {
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const navigate = useNavigate();

    const loadHistory = (p) => {
        setLoading(true);
        TestService.getHistory(p)
            .then(res => {
                setHistory(res.data.results);
                setTotalPages(res.data.totalPages);
                setPage(res.data.currentPage);
            })
            .catch(err => {
                if (err.response?.status === 401) {
                    navigate('/login');
                } else {
                    setError('Error al cargar el historial');
                }
            })
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        loadHistory(0);
    }, []);

    const formatDate = (dateStr) => {
        try {
            const d = new Date(dateStr);
            return d.toLocaleDateString('es-ES', {
                day: '2-digit',
                month: '2-digit',
                year: 'numeric',
                hour: '2-digit',
                minute: '2-digit'
            });
        } catch {
            return dateStr;
        }
    };

    const formatType = (type) => {
        switch (type) {
            case 'VERDADERO_FALSO': return 'V/F';
            case 'SELECCION_UNICA': return 'Única';
            case 'SELECCION_MULTIPLE': return 'Múltiple';
            case 'MIXED': return 'Mixto';
            default: return type || 'Mixto';
        }
    };

    const getScoreColor = (score) => {
        const nota = (score / 10);
        if (nota >= 7) return '#2ecc71';
        if (nota >= 5) return '#f39c12';
        return '#e74c3c';
    };

    return (
        <div style={styles.container}>
            <div style={{ ...styles.card, maxWidth: '700px' }}>
                <div style={styles.headerRow}>
                    <div>
                        <h1 style={styles.title}>Historial de Tests</h1>
                        <p style={styles.subtitle}>Tus resultados anteriores</p>
                    </div>
                    <button onClick={() => navigate('/dashboard')} style={styles.backBtn}>
                        ← Volver
                    </button>
                </div>

                {error && <div style={styles.errorBox}>{error}</div>}

                {loading ? (
                    <p style={{ color: '#bdc3c7', textAlign: 'center', padding: '40px 0' }}>
                        Cargando historial...
                    </p>
                ) : history.length === 0 ? (
                    <div style={styles.emptyState}>
                        <p style={{ color: '#95a5a6', fontSize: '16px', marginBottom: '16px' }}>
                            No has realizado ningún test todavía.
                        </p>
                        <button onClick={() => navigate('/test/config')} style={styles.primaryBtn}>
                            Realizar mi primer test
                        </button>
                    </div>
                ) : (
                    <>
                        <div style={styles.tableWrapper}>
                            <table style={styles.table}>
                                <thead>
                                    <tr>
                                        <th style={styles.th}>Fecha</th>
                                        <th style={styles.th}>Tipo</th>
                                        <th style={styles.th}>Resultado</th>
                                        <th style={styles.th}>Nota</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {history.map(r => (
                                        <tr key={r.id} style={styles.tr}>
                                            <td style={styles.td}>{formatDate(r.fecha)}</td>
                                            <td style={styles.td}>
                                                <span style={styles.typeBadge}>{formatType(r.testType)}</span>
                                            </td>
                                            <td style={styles.td}>
                                                <span style={{ color: '#2ecc71' }}>{r.correctAnswers}</span>
                                                <span style={{ color: '#95a5a6' }}> / {r.totalQuestions}</span>
                                            </td>
                                            <td style={styles.td}>
                                                <span style={{
                                                    fontWeight: '700',
                                                    fontSize: '16px',
                                                    color: getScoreColor(r.score)
                                                }}>
                                                    {Math.round(r.score)}%
                                                </span>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        {/* Pagination */}
                        {totalPages > 1 && (
                            <div style={styles.pagination}>
                                <button
                                    onClick={() => loadHistory(page - 1)}
                                    disabled={page === 0}
                                    style={{
                                        ...styles.pageBtn,
                                        opacity: page === 0 ? 0.4 : 1,
                                        cursor: page === 0 ? 'not-allowed' : 'pointer'
                                    }}
                                >
                                    ← Anterior
                                </button>
                                <span style={{ color: '#95a5a6', fontSize: '13px' }}>
                                    Página {page + 1} de {totalPages}
                                </span>
                                <button
                                    onClick={() => loadHistory(page + 1)}
                                    disabled={page >= totalPages - 1}
                                    style={{
                                        ...styles.pageBtn,
                                        opacity: page >= totalPages - 1 ? 0.4 : 1,
                                        cursor: page >= totalPages - 1 ? 'not-allowed' : 'pointer'
                                    }}
                                >
                                    Siguiente →
                                </button>
                            </div>
                        )}
                    </>
                )}
            </div>
        </div>
    );
};

const styles = {
    container: {
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'flex-start',
        justifyContent: 'center',
        background: 'linear-gradient(135deg, #2c3e50 0%, #34495e 100%)',
        padding: '40px 20px'
    },
    card: {
        width: '100%',
        maxWidth: '600px',
        backgroundColor: 'rgba(52, 73, 94, 0.95)',
        borderRadius: '12px',
        padding: '32px',
        boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
        border: '1px solid rgba(255, 255, 255, 0.1)'
    },
    headerRow: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'flex-start',
        marginBottom: '24px'
    },
    title: {
        color: '#ecf0f1',
        fontSize: '24px',
        fontWeight: '600',
        marginBottom: '4px'
    },
    subtitle: {
        color: '#bdc3c7',
        fontSize: '14px'
    },
    backBtn: {
        padding: '8px 16px',
        backgroundColor: 'rgba(149, 165, 166, 0.2)',
        border: '1px solid rgba(149, 165, 166, 0.4)',
        borderRadius: '6px',
        color: '#bdc3c7',
        fontSize: '13px',
        cursor: 'pointer',
        transition: 'all 0.3s ease'
    },
    errorBox: {
        backgroundColor: 'rgba(231, 76, 60, 0.2)',
        border: '1px solid #e74c3c',
        borderRadius: '6px',
        padding: '12px 16px',
        marginBottom: '16px',
        color: '#e74c3c',
        fontSize: '14px'
    },
    emptyState: {
        textAlign: 'center',
        padding: '40px 0'
    },
    primaryBtn: {
        padding: '12px 24px',
        backgroundColor: '#1abc9c',
        border: 'none',
        borderRadius: '6px',
        color: 'white',
        fontSize: '14px',
        fontWeight: '600',
        cursor: 'pointer',
        transition: 'all 0.3s ease'
    },
    tableWrapper: {
        overflowX: 'auto'
    },
    table: {
        width: '100%',
        borderCollapse: 'collapse'
    },
    th: {
        textAlign: 'left',
        padding: '12px 16px',
        color: '#95a5a6',
        fontSize: '12px',
        fontWeight: '600',
        textTransform: 'uppercase',
        letterSpacing: '0.5px',
        borderBottom: '1px solid rgba(255, 255, 255, 0.1)'
    },
    tr: {
        borderBottom: '1px solid rgba(255, 255, 255, 0.05)',
        transition: 'background-color 0.2s ease'
    },
    td: {
        padding: '14px 16px',
        color: '#ecf0f1',
        fontSize: '14px'
    },
    typeBadge: {
        display: 'inline-block',
        padding: '3px 8px',
        backgroundColor: 'rgba(26, 188, 156, 0.2)',
        color: '#1abc9c',
        fontSize: '11px',
        fontWeight: '600',
        borderRadius: '4px'
    },
    pagination: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginTop: '20px',
        paddingTop: '16px',
        borderTop: '1px solid rgba(255,255,255,0.1)'
    },
    pageBtn: {
        padding: '8px 16px',
        backgroundColor: 'rgba(149, 165, 166, 0.2)',
        border: '1px solid rgba(149, 165, 166, 0.4)',
        borderRadius: '6px',
        color: '#bdc3c7',
        fontSize: '13px',
        transition: 'all 0.3s ease'
    }
};

export default TestHistory;
