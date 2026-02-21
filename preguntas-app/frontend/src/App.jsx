import React from 'react';
import { Routes, Route, Link, Navigate } from 'react-router-dom';
import "bootstrap/dist/css/bootstrap.min.css";
import Login from './components/Login';
import Register from './components/Register';
import UserList from './components/UserList';
import UserForm from './components/UserForm';
import Dashboard from './components/Dashboard';
import TestConfig from './components/TestConfig';
import TestQuestion from './components/TestQuestion';
import TestResult from './components/TestResult';
import TestHistory from './components/TestHistory';

function App() {
  return (
    <div>
      <Routes>
        {/* Rutas de autenticación */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        
        {/* Dashboard del usuario */}
        <Route path="/dashboard" element={<Dashboard />} />
        
        {/* Rutas de tests */}
        <Route path="/test/config" element={<TestConfig />} />
        <Route path="/test/play" element={<TestQuestion />} />
        <Route path="/test/result" element={<TestResult />} />
        <Route path="/test/history" element={<TestHistory />} />
        
        {/* Rutas de gestión de usuarios (Admin) */}
        <Route path="/admin/*" element={<AdminLayout />} />
        
        {/* Redirigir raíz al dashboard */}
        <Route path="/" element={<Navigate to="/dashboard" />} />
      </Routes>
    </div>
  );
}

// Layout para rutas de administración
function AdminLayout() {
  return (
    <div>
      <nav className="navbar navbar-expand navbar-dark bg-dark">
        <div className="container-fluid">
          <Link to={"/admin/users"} className="navbar-brand">
            Gestión de Usuarios
          </Link>
          <div className="navbar-nav mr-auto">
            <li className="nav-item">
              <Link to={"/admin/users"} className="nav-link">
                Lista de Usuarios
              </Link>
            </li>
            <li className="nav-item">
              <Link to={"/admin/users/new"} className="nav-link">
                Nuevo Usuario
              </Link>
            </li>
          </div>
          <div className="navbar-nav ms-auto">
            <li className="nav-item">
              <Link to={"/dashboard"} className="nav-link">
                ← Dashboard
              </Link>
            </li>
          </div>
        </div>
      </nav>

      <div className="container mt-3">
        <Routes>
          <Route path="users" element={<UserList />} />
          <Route path="users/new" element={<UserForm />} />
          <Route path="users/:id" element={<UserForm />} />
        </Routes>
      </div>
    </div>
  );
}

export default App;
