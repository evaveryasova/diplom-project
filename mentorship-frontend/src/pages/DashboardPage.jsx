import React, { useEffect, useState } from 'react';
import AdminPanel from './AdminPanel';
import MentorProfile from './MentorProfile.jsx';
import TraineeProfile from './TraineeProfile.jsx';

import { useNavigate } from 'react-router-dom';
import api from '../api';

const DashboardPage = () => {
    const [role, setRole] = useState('');
    const [email, setEmail] = useState('');
    const [message, setMessage] = useState('');
    const navigate = useNavigate();

    useEffect(() => {
        const token = localStorage.getItem('token');

        if (!token) {
            console.warn('Нет токена. Перенаправление на логин.');
            navigate('/login');
            return;
        }
            api.get('/users/me')
                .then(res => {
                    const {roleName, email} = res.data;
                    setRole(roleName);
                    setEmail(email);
                    console.log('Данные пользователя:', res.data);
                })
                .catch(err => {
                    console.error('Ошибка /users/me:', err.response?.data?.message || err.message);
                    setMessage('Ошибка при получении данных пользователя');
                });

            api.get('/test/secure')
                .then(res => {
                    setMessage(res.data.message);
                    console.log('/test/secure OK:', res.data);
                })
                .catch(err => {
                    console.error('Ошибка /test/secure:', err.response?.data?.message || err.message);
                    setMessage('Ошибка доступа. Проверьте авторизацию.');
                });
    }, [navigate]);

    return (
        <div>
            <p>{message}</p>

            {role.toLowerCase() === 'администратор' && (
                <>
                    <AdminPanel />
                </>
            )}

            {role.toLowerCase() === 'наставник' && <MentorProfile />}
            {role.toLowerCase() === 'подопечный' && <TraineeProfile />}
            {role === '' && <p>Загрузка...</p>}
        </div>
    );
}

export default DashboardPage;