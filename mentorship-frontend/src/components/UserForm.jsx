import { useState } from 'react';
import api from '../api';

const UserForm = ({ onCreate }) => {
    const [form, setForm] = useState({
        fullName: '',
        email: '',
        password: '',
        roleId: '',
    });

    const handleChange = (e) => {
        const { name, value } = e.target;
        setForm((prev) => ({ ...prev, [name]: value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            await api.post('/users', form);
            alert('Пользователь создан');
            onCreate();
            setForm({ name: '', email: '', password: '', roleName: '' });
        } catch (err) {
            alert('Ошибка при создании пользователя');
            console.error(err);
        }
    };

    return (
        <div className="bg-white p-6 rounded-md shadow-md">
            <h2 className="text-lg font-semibold mb-4 text-gray-800">Добавить нового пользователя</h2>
            <form onSubmit={handleSubmit} className="flex flex-wrap items-center gap-4" autoComplete="off">
                <input
                    name="fullName"
                    value={form.fullName}
                    onChange={handleChange}
                    placeholder="ФИО"
                    className="flex-1 min-w-[200px] px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-400"
                    required
                />
            <input
                name="email"
                value={form.email}
                onChange={handleChange}
                placeholder="Email"
                className="flex-1 min-w-[200px] px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-400"
                required
            />
            <input
                name="password"
                type="password"
                value={form.password}
                onChange={handleChange}
                placeholder="Пароль"
                className="flex-1 min-w-[200px] px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-400"
                required
            />
                <select
                    name="roleId"
                    value={form.roleId}
                    onChange={handleChange}
                    className="flex-1 min-w-[200px] px-4 py-2 border border-gray-300 rounded-md bg-white focus:ring-2 focus:ring-blue-400"
                    required
                >
                    <option value="">Выберите роль</option>
                    <option value="3">Подопечный</option>
                    <option value="2">Наставник</option>
                    <option value="1">Администратор</option>
                </select>
            <button type="submit"
                    className="h-[42px] px-6 bg-blue-500 hover:bg-blue-600 text-white font-medium rounded-md transition"
            >Создать</button>
            </form>
        </div>
    );
};

export default UserForm;