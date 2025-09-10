import React, { useState } from 'react';
import api from '../api';

function EditUserForm({ user, roles, onCancel, onSave }) {
    const [form, setForm] = useState({
        fullName: user.fullName || '',
        email: user.email || '',
        roleName: user.roleName || '',
    });

    const handleChange = (e) => {
        const { name, value } = e.target;
        setForm(prev => ({ ...prev, [name]: value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            await api.put(`/users/${user.id}`, form);
            alert('Пользователь обновлён');
            onSave();
        } catch (err) {
            alert('Ошибка при обновлении пользователя');
        }
    };

    return (
        <form onSubmit={handleSubmit} style={{ marginTop: '20px', border: '1px solid #ccc', padding: '10px' }}>
            <h3>Редактировать пользователя</h3>
            <label>
                Имя:
                <input type="text" name="fullName" value={form.fullName} onChange={handleChange} required />
            </label>
            <br />
            <label>
                Email:
                <input type="email" name="email" value={form.email} onChange={handleChange} required />
            </label>
            <br />
            <label>
                Роль:
                <select name="roleName" value={form.roleName} onChange={handleChange}>
                    {roles.map(role => (
                        <option key={role.id} value={role.name}>{role.name}</option>
                    ))}
                </select>
            </label>
            <br />
            <button type="submit">Сохранить</button>
            <button type="button" onClick={onCancel} style={{ marginLeft: '10px' }}>Отмена</button>
        </form>
    );
}

export default EditUserForm;