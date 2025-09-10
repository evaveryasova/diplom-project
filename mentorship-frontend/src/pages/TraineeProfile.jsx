import React, { useEffect, useState } from 'react';
import api from '../api';
import { useNavigate } from 'react-router-dom';
import ProfileSection from "../components/ProfileSection.jsx";

function TraineeDashboard() {
    // Состояния пользователя и загрузки
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [accessDenied, setAccessDenied] = useState(false);
    const [activeTab, setActiveTab] = useState('Профиль');

    // Состояния для задач и их фильтрации
    const [tasks, setTasks] = useState([]);
    const [filteredTasks, setFilteredTasks] = useState([]);
    const [statusFilter, setStatusFilter] = useState('');

    // Состояния для встреч и их фильтрации
    const [meetings, setMeetings] = useState([]);
    const [filteredMeetings, setFilteredMeetings] = useState([]);
    const [meetingFilter, setMeetingFilter] = useState('');

    // Состояние для редактирования статуса задачи
    const [editingStatusTaskId, setEditingStatusTaskId] = useState(null);
    const [newStatus, setNewStatus] = useState('PENDING');

    // Состояния отправленных решений и сообщений
    const [submissions, setSubmissions] = useState([]);
    const [messages, setMessages] = useState([]);

    // Наставник и программы
    const [mentor, setMentor] = useState(null);
    const [programs, setPrograms] = useState([]);

    // Ввод сообщения
    const [messageInput, setMessageInput] = useState('');

    const navigate = useNavigate();

    // Загрузка данных при монтировании
    useEffect(() => {
        const fetchData = async () => {
            try {
                // Получаем данные о текущем пользователе
                const res = await api.get('/users/me');

                // Проверка роли
                if (res.data.roleName !== 'Подопечный') {
                    setAccessDenied(true);
                    return;
                }

                setUser(res.data);

                // Параллельная загрузка данных
                const [tasksRes, meetingsRes, submissionsRes, programsRes, mentorRes, messagesRes] = await Promise.all([
                    api.get('/tasks'),
                    api.get(`/meetings/trainee/${res.data.id}`),
                    api.get('/submissions'),
                    api.get(`/assignments/trainee/${res.data.id}/programs`),
                    api.get(`/users/${res.data.mentor_id}`),
                    api.get('/messages/conversation', {
                        params: { user1Id: res.data.id, user2Id: res.data.mentor_id }
                    })
                ]);

                // Фильтрация задач, относящихся к текущему пользователю
                const userTasks = tasksRes.data.filter(t => t.trainee?.id === res.data.id);
                setTasks(userTasks);
                setFilteredTasks(userTasks);

                // Установка прочих данных
                setPrograms(programsRes.data);
                setMentor(mentorRes.data);

                // Отфильтровываем решения, относящиеся к пользователю
                const userSubmissions = submissionsRes.data.filter(s => s.trainee?.id === res.data.id);
                setSubmissions(userSubmissions);

                // Встречи
                setMeetings(meetingsRes.data);
                setFilteredMeetings(meetingsRes.data);

                // Сортировка сообщений по дате
                setMessages(messagesRes.data.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt)));
            } catch (err) {
                console.error('Ошибка при загрузке:', err);
            } finally {
                setLoading(false);
            }
        };

        fetchData();
    }, []);

    // Фильтрация задач по статусу
    useEffect(() => {
        if (!tasks.length) return;

        if (statusFilter === '') {
            setFilteredTasks(tasks);
        } else {
            const filtered = tasks.filter(task => {
                const submission = submissions.find(s => s.task?.id === task.id);
                return submission?.status === statusFilter;
            });
            setFilteredTasks(filtered);
        }
    }, [statusFilter, tasks, submissions]);

    // Фильтрация встреч по времени
    useEffect(() => {
        const now = new Date();

        if (meetingFilter === 'past') {
            setFilteredMeetings(meetings.filter(m => new Date(m.scheduledAt) < now));
        } else if (meetingFilter === 'upcoming') {
            setFilteredMeetings(meetings.filter(m => new Date(m.scheduledAt) >= now));
        } else {
            setFilteredMeetings(meetings);
        }
    }, [meetingFilter, meetings]);

    // Изменение статуса задачи (отправка/обновление submission)
    const handleChangeStatus = async (taskId) => {
        try {
            const existing = submissions.find(s => s.task?.id === taskId);

            if (existing) {
                const res = await api.put(`/submissions/${existing.id}`, {
                    ...existing,
                    status: newStatus
                });
                setSubmissions(prev => prev.map(s => s.id === res.data.id ? res.data : s));
            } else {
                const res = await api.post('/submissions', {
                    taskId,
                    traineeId: user.id,
                    status: newStatus
                });
                setSubmissions(prev => [...prev, res.data]);
            }

            setEditingStatusTaskId(null);
        } catch (err) {
            console.error('Ошибка при изменении статуса:', err);
        }
    };

    // Отправка сообщения наставнику
    const handleSendMessage = async (e) => {
        e.preventDefault();
        if (!messageInput.trim()) return;

        try {
            const res = await api.post('/messages', {
                senderId: user.id,
                receiverId: mentor.id,
                content: messageInput
            });
            setMessages(prev => [...prev, res.data]);
            setMessageInput('');
        } catch (err) {
            console.error('Ошибка при отправке сообщения:', err);
        }
    };

    // Выход из системы
    const handleLogout = () => {
        localStorage.removeItem('token');
        navigate('/login');
    };

    if (loading) return <div className="p-6 text-center">Загрузка...</div>;
    if (accessDenied) return <div className="text-red-500 p-6">Доступ запрещён.</div>;
    if (!user) return <div className="p-6">Пользователь не найден.</div>;

    return (
        <div className="w-screen h-screen bg-cover bg-center relative flex flex-col px-6 py-8"
             style={{ backgroundImage: "url('/images/bg.jpg')" }}>
            <div className="absolute inset-0 bg-black opacity-60" />
            <div className="relative z-10 w-full max-w-7xl mx-auto bg-white/90 rounded-lg shadow-2xl flex h-full overflow-hidden">

                <aside className="w-64 bg-white shadow-md p-4 border-r">
                    <h2 className="text-2xl font-bold mb-6">Навигация</h2>
                    <nav className="flex flex-col space-y-2">
                        {['Профиль', 'Мои задачи', 'Встречи', 'Программы', 'Сообщения'].map(tab => (
                            <button
                                key={tab}
                                className={`text-left px-3 py-2 rounded hover:bg-blue-100 ${activeTab === tab ? 'bg-blue-200 font-semibold' : ''}`}
                                onClick={() => setActiveTab(tab)}
                            >
                                {tab}
                            </button>
                        ))}
                        <button
                            onClick={handleLogout}
                            className="mt-6 bg-red-500 text-white px-4 py-2 rounded hover:bg-red-600"
                        >
                            Выйти
                        </button>
                    </nav>
                </aside>

                <main className="relative flex-1 overflow-y-auto bg-white p-8">
                    {activeTab === 'Профиль' && (
                        <div>
                            <h2 className="text-2xl font-bold text-blue-800 mb-6">Профиль</h2>
                            <ProfileSection user={user}/>
                        </div>
                    )}

                    {activeTab === 'Мои задачи' && (
                        <div className="space-y-4">
                            <h2 className="text-xl font-bold mb-4">Задачи</h2>
                            <div className="mb-4">
                                <label className="font-medium mr-2">Фильтр по статусу:</label>
                                <select
                                    className="border py-1 rounded w-30"
                                    value={statusFilter}
                                    onChange={(e) => setStatusFilter(e.target.value)} // Исправлено
                                >
                                    <option value="">Все</option>
                                    <option value="PENDING">В разработке</option>
                                    <option value="APPROVED">Выполнено</option>
                                    <option value="REJECTED">Не выполнено</option>
                                </select>
                            </div>
                            {filteredTasks.length ? filteredTasks.map(task => {
                                const submission = submissions.find(s => s.task?.id === task.id);
                                const rawStatus = submission?.status;
                                const statusColor = {
                                    PENDING: 'bg-yellow-400',
                                    APPROVED: 'bg-green-500',
                                    REJECTED: 'bg-red-500'
                                }[rawStatus] || 'bg-gray-400';

                                const displayStatus = {
                                    PENDING: 'В разработке',
                                    APPROVED: 'Выполнено',
                                    REJECTED: 'Не выполнено'
                                }[rawStatus] || 'Не начато';

                                return (
                                    <div key={task.id} className="p-4 border rounded shadow">
                                        <h3 className="font-semibold text-lg">{task.title}</h3>
                                        <p>{task.description}</p>
                                        <p>Дедлайн: {new Date(task.deadline).toLocaleDateString('ru-RU')}</p>
                                        <div className="flex items-center space-x-2 mt-2">
                                        <span className={`text-white px-2 py-1 rounded ${statusColor}`}>
                                            {displayStatus}
                                        </span>
                                            <button
                                                className="bg-blue-500 text-white px-2 py-1 rounded text-sm hover:bg-blue-600"
                                                onClick={() => setEditingStatusTaskId(task.id)}
                                            >
                                                Изменить статус
                                            </button>

                                            {editingStatusTaskId === task.id && (
                                                <div className="mt-2 space-x-2">
                                                    <select
                                                        value={newStatus}
                                                        onChange={(e) => setNewStatus(e.target.value)}
                                                        className="border rounded py-1"
                                                    >
                                                        <option value="PENDING">В разработке</option>
                                                        <option value="APPROVED">Выполнено</option>
                                                        <option value="REJECTED">Не выполнено</option>
                                                    </select>
                                                    <button
                                                        onClick={() => handleChangeStatus(task.id)}
                                                        className="bg-green-500 text-white px-3 py-1 rounded hover:bg-green-600"
                                                    >
                                                        Сохранить
                                                    </button>
                                                    <button
                                                        onClick={() => setEditingStatusTaskId(null)}
                                                        className="bg-gray-300 text-black px-3 py-1 rounded hover:bg-gray-400"
                                                    >
                                                        Отмена
                                                    </button>
                                                </div>
                                            )}
                                        </div>
                                    </div>
                                );
                            }) : <p className="text-gray-500">Задачи не найдены.</p>}
                        </div>
                    )}

                    {activeTab === 'Встречи' && (
                        <div>
                            <h2 className="text-xl font-bold mb-4">Встречи</h2>
                            <div className="mb-4">
                                <label className="mr-2 font-medium">Фильтр:</label>
                                <select
                                    value={meetingFilter}
                                    onChange={(e) => setMeetingFilter(e.target.value)}
                                    className="border rounded py-1"
                                >
                                    <option value="">Все</option>
                                    <option value="upcoming">Предстоящие</option>
                                    <option value="past">Прошедшие</option>
                                </select>
                            </div>
                            {filteredMeetings.length ? (
                                <table className="w-full text-sm border">
                                    <thead className="bg-gray-100">
                                    <tr>
                                        <th className="p-2 border">Тема</th>
                                        <th className="p-2 border">Дата</th>
                                        <th className="p-2 border">Заметки</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {filteredMeetings.map(m => (
                                        <tr key={m.id}>
                                            <td className="p-2 border">{m.topic}</td>
                                            <td className="p-2 border">{new Date(m.scheduledAt).toLocaleString('ru-RU')}</td>
                                            <td className="p-2 border">{m.notes || '—'}</td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            ) : <p className="text-gray-500">Встречи не найдены.</p>}
                        </div>
                    )}

                    {activeTab === 'Программы' && (
                        <div>
                            <h2 className="text-xl font-bold mb-4">Программы</h2>
                            {programs.length ? (
                            <table className="min-w-full border shadow text-sm">
                                <thead className="bg-gray-100 font-semibold">
                                <tr>
                                    <th className="p-2 border">Название</th>
                                    <th className="p-2 border">Описание</th>
                                    <th className="p-2 border">Период</th>
                                </tr>
                                </thead>
                                <tbody>
                                {programs.map(p => (
                                    <tr key={p.id}>
                                        <td className="p-2 border">{p.name}</td>
                                        <td className="p-2 border">{p.description}</td>
                                        <td className="p-2 border">
                                            {new Date(p.startDate).toLocaleDateString('ru-RU')} — {new Date(p.endDate).toLocaleDateString('ru-RU')}
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        ) : <p className="text-gray-500">Нет программ.</p>}
                        </div>
                    )}

                    {activeTab === 'Сообщения' && (
                        <div className="flex flex-col h-full">
                            <div className="flex-1 overflow-y-auto border rounded p-4 bg-gray-50">
                                {messages.length ? messages.map((msg, idx) => {
                                    const isCurrentUser = msg.senderId === user.id;
                                    const senderName = isCurrentUser ? 'Вы' : mentor?.fullName || 'Наставник';

                                    return (
                                        <div
                                            key={idx}
                                            className={`mb-4 p-2 rounded max-w-[70%] ${isCurrentUser ? 'bg-blue-100 ml-auto text-right' : 'bg-gray-200'}`}
                                        >
                                            <div className="text-xs font-semibold text-gray-700 mb-1">{senderName}</div>
                                            <div>{msg.content}</div>
                                            <div className="text-xs text-gray-600 mt-1">{new Date(msg.createdAt).toLocaleString('ru-RU')}</div>
                                        </div>
                                    );
                                }) : <p className="text-gray-400">Сообщений пока нет.</p>}
                            </div>
                            <form onSubmit={handleSendMessage} className="flex mt-2">
                                <input
                                    type="text"
                                    className="flex-1 border px-3 py-2 rounded-l"
                                    placeholder="Введите сообщение..."
                                    value={messageInput}
                                    onChange={(e) => setMessageInput(e.target.value)}
                                />
                                <button
                                    type="submit"
                                    className="bg-blue-500 text-white px-4 py-2 rounded-r"
                                >
                                    Отправить
                                </button>
                            </form>
                        </div>
                    )}
                </main>
            </div>
        </div>
    );
}

export default TraineeDashboard;