import React, { useState, useEffect } from 'react';
import UserService from '../services/UserService';
import { useParams, useNavigate } from 'react-router-dom';

const UserForm = () => {
    const { id } = useParams();
    let navigate = useNavigate();

    const [user, setUser] = useState({
        username: '',
        email: '',
        password: '',
        role: 'USER',
        enabled: true
    });
    const [submitted, setSubmitted] = useState(false);

    useEffect(() => {
        if (id) {
            UserService.get(id)
                .then(response => {
                    setUser(response.data);
                })
                .catch(e => {
                    console.log(e);
                });
        }
    }, [id]);

    const handleInputChange = event => {
        const { name, value } = event.target;
        setUser({ ...user, [name]: value });
    };

    const handleCheckboxChange = event => {
        const { name, checked } = event.target;
        setUser({ ...user, [name]: checked });
    };

    const saveUser = () => {
        if (id) {
            UserService.update(id, user)
                .then(() => {
                    setSubmitted(true);
                    navigate("/admin/users");
                })
                .catch(e => {
                    console.log(e);
                });
        } else {
            UserService.create(user)
                .then(() => {
                    setSubmitted(true);
                    navigate("/admin/users");
                })
                .catch(e => {
                    console.log(e);
                });
        }
    };

    return (
        <div className="submit-form container mt-4">
            {submitted ? (
                <div>
                    <h4>¡Usuario guardado correctamente!</h4>
                    <button className="btn btn-success" onClick={() => navigate("/admin/users")}>
                        Volver
                    </button>
                </div>
            ) : (
                <div>
                    <h2>{id ? "Editar Usuario" : "Crear Usuario"}</h2>
                    <div className="form-group mb-3">
                        <label htmlFor="username">Username</label>
                        <input
                            type="text"
                            className="form-control"
                            id="username"
                            required
                            value={user.username}
                            onChange={handleInputChange}
                            name="username"
                            disabled={!!id} // Username usually shouldn't change
                        />
                    </div>

                    <div className="form-group mb-3">
                        <label htmlFor="email">Email</label>
                        <input
                            type="email"
                            className="form-control"
                            id="email"
                            required
                            value={user.email}
                            onChange={handleInputChange}
                            name="email"
                        />
                    </div>

                    <div className="form-group mb-3">
                        <label htmlFor="password">Password</label>
                        <input
                            type="password"
                            className="form-control"
                            id="password"
                            required={!id} // Required only for new users
                            value={user.password || ''}
                            onChange={handleInputChange}
                            name="password"
                            placeholder={id ? "Dejar en blanco para mantener actual" : ""}
                        />
                    </div>

                    <div className="form-group mb-3">
                         <label htmlFor="role">Role</label>
                         <select
                            className="form-control"
                            id="role"
                            value={user.role}
                            onChange={handleInputChange}
                            name="role"
                         >
                            <option value="USER">USER</option>
                            <option value="ADMIN">ADMIN</option>
                         </select>
                    </div>

                    <div className="form-check mb-3">
                        <input
                            type="checkbox"
                            className="form-check-input"
                            id="enabled"
                            checked={user.enabled}
                            onChange={handleCheckboxChange}
                            name="enabled"
                        />
                        <label className="form-check-label" htmlFor="enabled">Activo</label>
                    </div>

                    <button onClick={saveUser} className="btn btn-success">
                        Guardar
                    </button>
                </div>
            )}
        </div>
    );
};

export default UserForm;
