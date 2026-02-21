import React, { useState, useEffect } from 'react';
import UserService from '../services/UserService';
import { Link } from 'react-router-dom';

const UserList = () => {
    const [users, setUsers] = useState([]);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const retrieveUsers = () => {
        UserService.getAll(page, 10)
            .then(response => {
                setUsers(response.data.content);
                setTotalPages(response.data.totalPages);
            })
            .catch(e => {
                console.log(e);
            });
    };

    useEffect(() => {
        retrieveUsers();
    }, [page]);

    const deleteUser = (id) => {
        if(window.confirm("¿Estás seguro de eliminar este usuario?")) {
            UserService.delete(id)
                .then(() => {
                    retrieveUsers();
                })
                .catch(e => {
                    console.log(e);
                });
        }
    };

    return (
        <div className="container mt-4">
            <h2>Gestión de Usuarios</h2>
            <Link to="/admin/users/new" className="btn btn-primary mb-3">Añadir Usuario</Link>
            <table className="table table-striped">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    {users && users.map((user) => (
                        <tr key={user.id}>
                            <td>{user.id}</td>
                            <td>{user.username}</td>
                            <td>{user.email}</td>
                            <td>{user.role}</td>
                            <td>{user.enabled ? "Activo" : "Inactivo"}</td>
                            <td>
                                <Link to={"/admin/users/" + user.id} className="btn btn-warning btn-sm me-2">Editar</Link>
                                <button onClick={() => deleteUser(user.id)} className="btn btn-danger btn-sm">Eliminar</button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>

            <nav>
                <ul className="pagination">
                    <li className={`page-item ${page === 0 ? 'disabled' : ''}`}>
                         <button className="page-link" onClick={() => setPage(page - 1)}>Anterior</button>
                    </li>
                    {/* Simple pagination for now */}
                    <li className="page-item disabled">
                        <span className="page-link">Página {page + 1} de {totalPages}</span>
                    </li>
                    <li className={`page-item ${page === totalPages - 1 ? 'disabled' : ''}`}>
                        <button className="page-link" onClick={() => setPage(page + 1)}>Siguiente</button>
                    </li>
                </ul>
            </nav>
        </div>
    );
};

export default UserList;
