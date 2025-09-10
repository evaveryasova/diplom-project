import React, { useState } from 'react';
import api from "../api";
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthProvider';

function LoginPage() {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const { login } = useAuth();
    const navigate = useNavigate();

    const handleLogin = async (e) => {
        e.preventDefault();

        try {
            const response = await api.post('/auth/login', { email, password });
            const token = response.data.token;
            console.log("Успешный логин, токен:", token);

            login(token); // сохранение токена через контекст
            navigate('/dashboard'); // переход на панель
        } catch (err) {
            console.error("Ошибка логина:", err);
            setError('Неверный логин или пароль');
        }
    };

    return (
        <div
            className="w-screen h-screen bg-cover bg-center flex items-center justify-center"
            style={{ backgroundImage: "url('/images/LoginPageBackground.jpg')" }}
        >
            <div className="absolute inset-0 bg-black opacity-50"></div>

            <div className="relative z-10 bg-white bg-opacity-90 rounded-lg shadow-xl p-8 w-full max-w-md animate-fade-in">
                <h2 className="text-2xl font-bold mb-6 text-center text-gray-800">Вход</h2>
                <form onSubmit={handleLogin} className="space-y-4">
                    <div>
                        <label className="block text-sm font-medium text-gray-700">Email</label>
                        <input
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="example@example.com"
                            className="w-full px-4 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                            required
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium text-gray-700">Пароль</label>
                        <input
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            placeholder="••••••••"
                            className="w-full px-4 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                            required
                        />
                    </div>

                    {error && <p className="text-red-600 text-sm text-center">{error}</p>}

                    <button
                        type="submit"
                        className="w-full bg-blue-600 text-white py-2 rounded-md hover:bg-blue-700 transition"
                    >
                        Войти
                    </button>
                </form>
                <p className="text-center text-sm text-gray-400 mt-6">
                    © {new Date().getFullYear()} Mentorship Platform. Все права защищены.
                </p>
            </div>
        </div>
    );
}

export default LoginPage;