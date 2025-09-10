import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';
import ProfileSection from "../components/ProfileSection.jsx";

function MentorDashboard() {
    // Основные состояния
    const [user, setUser] = useState(null); // Текущий пользователь
    const [mentees, setMentees] = useState([]); // Список подопечных
    const [programs, setPrograms] = useState([]); // Программы, доступные наставнику
    const [meetings, setMeetings] = useState([]); // Встречи наставника
    const [tasks, setTasks] = useState([]); // Задачи, назначенные наставником
    const [loading, setLoading] = useState(true); // Загрузка
    const [accessDenied, setAccessDenied] = useState(false); // Доступ запрещён
    const [activeTab, setActiveTab] = useState('Профиль'); // Активная вкладка
    const [meetingFilter, setMeetingFilter] = useState('all'); // Фильтр встреч
    const [selectedTraineeId, setSelectedTraineeId] = useState(''); // ID выбранного подопечного
    const [showCreateTask, setShowCreateTask] = useState(false); // Форма создания задачи
    const [submissions, setSubmissions] = useState([]); // Отправленные задания
    const [selectedChatUserId, setSelectedChatUserId] = useState(null); // Пользователь в чате
    const [messageInput, setMessageInput] = useState(''); // Ввод сообщения
    const [messages, setMessages] = useState([]); // Сообщения в чате
    const [menteesPhotos, setMenteesPhotos] = useState({}); // Фото подопечных
    const [assignments, setAssignments] = useState([]); // Назначения программ
    const [selectedPrograms, setSelectedPrograms] = useState({}); // Выбранные программы по подопечным

    const [showCreateMeeting, setShowCreateMeeting] = useState(false); // Форма встречи
    const [newMeeting, setNewMeeting] = useState({
        traineeId: '',
        topic: '',
        scheduledAt: '',
        notes: '',
    });

    const navigate = useNavigate();

    const [taskForm, setTaskForm] = useState({
        programId: '',
        title: '',
        description: '',
        deadline: '',
        traineeId: ''
    });

    // Первичная загрузка данных
    useEffect(() => {
        const fetchData = async () => {
            try {
                const res = await api.get('/users/me');
                const currentUser = res.data;

                // Проверка роли пользователя
                if (currentUser.roleName !== 'Наставник') {
                    setAccessDenied(true);
                    return;
                }

                setUser(currentUser);

                // Параллельная загрузка данных
                const [usersRes, programsRes, meetingsRes, tasksRes, submissionsRes, assignmentsRes] = await Promise.all([
                    api.get('/users'),
                    api.get(`/assignments/mentor/${currentUser.id}/programs`),
                    api.get(`/meetings/mentor/${currentUser.id}`),
                    api.get('/tasks'),
                    api.get('/submissions'),
                    api.get('/assignments')
                ]);

                setPrograms(programsRes.data);
                setAssignments(assignmentsRes.data);

                // Установка выбранных программ для подопечных
                const selected = {};
                assignmentsRes.data.forEach(a => {
                    if (a.mentorId === currentUser.id) {
                        selected[a.traineeId] = String(a.programId);
                    }
                });
                setSelectedPrograms(selected);

                setMentees(usersRes.data.filter(u => u.mentor_id === currentUser.id));
                setMeetings(meetingsRes.data);

                // Фильтрация задач наставника
                const mentorTasks = tasksRes.data.filter(task => task.mentor?.id === currentUser.id);
                setTasks(mentorTasks);

                // Фильтрация отправок, относящихся к задачам наставника
                const mentorTaskIds = new Set(mentorTasks.map(task => task.id));
                const filteredSubmissions = submissionsRes.data.filter(sub =>
                    mentorTaskIds.has(sub.task?.id)
                );

                setSubmissions(filteredSubmissions);
            } catch (err) {
                console.error('Ошибка при загрузке:', err);
                setUser(null);
            } finally {
                setLoading(false);
            }
        };

        fetchData();
    }, []);

    // Загрузка фотографий подопечных при изменении списка
    useEffect(() => {
        if (mentees.length) {
            mentees.forEach(m => {
                if (!menteesPhotos[m.id]) {
                    fetchMenteePhoto(m.id);
                }
            });
        }
    }, [mentees]);

    // Получение фотографии подопечного
    const fetchMenteePhoto = async (userId) => {
        try {
            const response = await api.get(`/users/${userId}/photo`, {
                responseType: 'blob',
            });
            const url = URL.createObjectURL(response.data);
            setMenteesPhotos(prev => ({ ...prev, [userId]: url }));
        } catch (err) {
            console.warn(`Фото для подопечного ${userId} не найдено:`, err);
        }
    };

    // Выход из аккаунта
    const handleLogout = () => {
        localStorage.removeItem('token');
        navigate('/login');
    };

    // Загрузка чата с выбранным пользователем
    const loadMessages = async (userId) => {
        try {
            const res = await api.get('/messages/conversation', {
                params: {
                    user1Id: user.id,
                    user2Id: userId
                }
            });
            setMessages(res.data);
            setSelectedChatUserId(userId);
        } catch (err) {
            console.error("Ошибка при загрузке сообщений:", err);
        }
    };

    // Отправка сообщения в чат
    const handleSendMessage = async () => {
        if (!messageInput.trim()) return;

        try {
            const res = await api.post('/messages', {
                senderId: user.id,
                receiverId: selectedChatUserId,
                content: messageInput
            });
            setMessages(prev => [...prev, res.data]);
            setMessageInput('');
        } catch (err) {
            console.error('Ошибка при отправке сообщения:', err);
        }
    };

    // Создание новой встречи
    const handleCreateMeeting = async (e) => {
        e.preventDefault();
        try {
            const response = await api.post('/meetings', {
                mentorId: user.id,
                ...newMeeting
            });

            setMeetings(prev => [...prev, response.data]);
            setNewMeeting({ traineeId: '', topic: '', scheduledAt: '', notes: '' });
            setShowCreateMeeting(false);
            alert('Встреча успешно создана');
        } catch (error) {
            console.error('Ошибка при создании встречи:', error);
            alert('Не удалось создать встречу');
        }
    };

    // Создание новой задачи
    const handleCreateTask = async (e) => {
        e.preventDefault();
        try {
            const res = await api.post('/tasks', {
                title: taskForm.title,
                description: taskForm.description,
                deadline: taskForm.deadline,
                program: { id: taskForm.programId },
                trainee: { id: taskForm.traineeId },
                mentor_id: user.id
            });
            setTasks(prev => [...prev, res.data]);
            setTaskForm({ programId: '', title: '', description: '', deadline: '', traineeId: '' });
            alert('Задача создана');
            setShowCreateTask(false);
        } catch (err) {
            console.error(err);
            alert('Ошибка при создании задачи');
        }
    };

    // Назначение программы подопечному
    const handleAssignProgram = async (traineeId) => {
        const programId = selectedPrograms[traineeId];
        if (!programId) return;

        try {
            await api.post('/assignments', {
                mentorId: user.id,
                traineeId,
                programId,
            });
            alert('Программа успешно назначена!');
        } catch (error) {
            console.error('Ошибка при назначении программы:', error);
            alert('Ошибка при назначении программы.');
        }
    };

    // Обработка изменения выбранной программы
    const handleProgramChange = (traineeId, newProgramId) => {
        setSelectedPrograms(prev => ({
            ...prev,
            [traineeId]: newProgramId
        }));
    };

    // Получение программ по traineeId
    const getProgramsForTrainee = (traineeId) => {
        return assignments
            .filter(a => a.traineeId === traineeId)
            .map(a => programs.find(p => p.id === a.programId))
            .filter(Boolean);
    };

    // Фильтрация встреч по дате и подопечному
    const now = new Date();
    const filteredMeetings = meetings
        .filter(m => !selectedTraineeId || String(m.traineeId) === selectedTraineeId)
        .filter(m => {
            const date = new Date(m.scheduledAt);
            return meetingFilter === 'upcoming' ? date > now :
                meetingFilter === 'past' ? date < now : true;
        });

    if (loading) return <div className="text-center text-xl p-4">Загрузка профиля...</div>;
    if (accessDenied) return <div className="text-red-500 text-xl p-4">Доступ запрещён.</div>;
    if (!user) return <div className="text-xl p-4">Профиль не найден.</div>;

    return (
        <div
            className="w-screen h-screen bg-cover bg-center relative flex flex-col px-6 py-8"
            style={{ backgroundImage: "url('/images/bg.jpg')" }}
        >
            <div className="absolute inset-0 bg-black opacity-60" />
            <div className="relative z-10 w-full max-w-7xl mx-auto bg-white/90 rounded-lg shadow-2xl flex h-full overflow-hidden">

                {/* Sidebar */}
                <aside className="w-64 bg-white shadow-md p-4 border-r">
                    <h2 className="text-2xl font-bold mb-6">Навигация</h2>
                    <nav className="flex flex-col space-y-2">
                        {['Профиль', 'Подопечные', 'Встречи', 'Программы', 'Задачи', 'Сообщения'].map(tab => (
                            <button
                                key={tab}
                                className={`text-left px-3 py-2 rounded hover:bg-blue-100 ${
                                    activeTab === tab ? 'bg-blue-200 font-semibold' : ''
                                }`}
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

                    {activeTab === 'Подопечные' && (
                        <div>
                            <h2 className="text-xl font-bold mb-2">Ваши подопечные</h2>
                            {mentees.length ? (
                                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                                    {mentees.map(m => (
                                        <div key={m.id} className="bg-white p-4 rounded-xl shadow hover:shadow-lg transition-shadow flex flex-col items-center text-center">
                                            <div className="w-24 h-24 mb-4">
                                                {menteesPhotos[m.id] ? (
                                                    <img
                                                        src={menteesPhotos[m.id]}
                                                        alt={m.fullName}
                                                        className="w-full h-full object-cover rounded-full border"
                                                    />
                                                ) : (
                                                    <div className="w-full h-full rounded-full bg-gray-200 flex items-center justify-center text-gray-500 text-xl font-bold border">
                                                        {m.fullName?.[0]}
                                                    </div>
                                                )}
                                            </div>
                                            <h3 className="text-lg font-semibold text-blue-800">{m.fullName}</h3>
                                            <p className="text-gray-600">{m.email}</p>

                                            {/* Select для назначения программ */}
                                            <div className="mt-4 w-full">
                                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                                    Назначенные программы:
                                                </label>
                                                <select
                                                    value={selectedPrograms[m.id] || ''}
                                                    onChange={(e) => handleProgramChange(m.id, e.target.value)}
                                                    className="w-full border rounded-lg px-3 py-2"
                                                >
                                                    <option value="">Выберите программу</option>
                                                    {programs.map(p => (
                                                        <option key={p.id} value={String(p.id)}>
                                                            {p.name}
                                                        </option>
                                                    ))}
                                                </select>
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            ) : (
                                <p>У вас пока нет подопечных.</p>
                            )}
                        </div>
                    )}

                    {activeTab === 'Программы' && (
                        <div>
                            <h2 className="text-xl font-bold mb-2">Программы</h2>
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
                        ) : <p className="text-gray-500">Нет программ.</p>
                    }
                        </div>
                    )}

                    {activeTab === 'Встречи' && (
                        <div>
                            <h2 className="text-xl font-bold mb-2">Встречи</h2>
                            <div className="flex items-center gap-6 mb-4">
                                <label>Подопечный:</label>
                                <select
                                    value={selectedTraineeId}
                                    onChange={e => setSelectedTraineeId(e.target.value)}
                                    className="border rounded  py-1 w-30"
                                >
                                    <option value="">Все</option>
                                    {mentees.map(m => (
                                        <option key={m.id} value={m.id}>{m.fullName}</option>
                                    ))}
                                </select>
                                <label>Фильтр:</label>
                                <select
                                    value={meetingFilter}
                                    onChange={e => setMeetingFilter(e.target.value)}
                                    className="border rounded py-1 w-30"
                                >
                                    <option value="all">Все</option>
                                    <option value="upcoming">Будущие</option>
                                    <option value="past">Прошедшие</option>
                                </select>
                                <button aria-label="Назначить встречу"
                                    onClick={() => setShowCreateMeeting(true)}
                                    className="ml-auto bg-blue-600 text-white px-4 py-2 rounded"
                                >
                                    Назначить встречу
                                </button>
                            </div>

                            {filteredMeetings.length ? (
                                <table className="w-full border text-sm">
                                    <thead className="bg-gray-100">
                                    <tr>
                                        <th className="p-2 border">Тема</th>
                                        <th className="p-2 border">Дата</th>
                                        <th className="p-2 border">Подопечный</th>
                                        <th className="p-2 border">Заметки</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {filteredMeetings.map(m => {
                                        const trainee = mentees.find(t => t.id === m.traineeId);
                                        return (
                                            <tr key={m.id}>
                                                <td className="p-2 border">{m.topic}</td>
                                                <td className="p-2 border">{new Date(m.scheduledAt).toLocaleString('ru-RU')}</td>
                                                <td className="p-2 border">{trainee?.fullName || '—'}</td>
                                                <td className="p-2 border">{m.notes || '—'}</td>
                                            </tr>
                                        );
                                    })}
                                    </tbody>
                                </table>
                            ) : <p className="text-gray-600">Нет встреч.</p>}
                        </div>
                    )}

                    {activeTab === 'Задачи' && (
                        <div>
                            <h2 className="text-xl font-bold mb-2">Задачи</h2>
                            {tasks.length === 0 ? (
                                <p>Задач пока нет.</p>
                            ) : (
                                <ul className="space-y-2">
                                    {tasks.map(task => {
                                        const traineeId = task.trainee?.id || task.traineeId;

                                        const submission = submissions.find(sub =>
                                            sub.task?.id === task.id && sub.trainee?.id === traineeId
                                        );

                                        const statusMap = {
                                            PENDING: 'Выполняется',
                                            APPROVED: 'Выполнено',
                                            REJECTED: 'Не выполнено'
                                        };

                                        const statusColorMap = {
                                            PENDING: 'bg-yellow-500',
                                            APPROVED: 'bg-green-500',
                                            REJECTED: 'bg-red-500'
                                        };

                                        const statusKey = submission?.status;
                                        const statusText = statusMap[statusKey] || 'Не начато';
                                        const statusColor = statusColorMap[statusKey] || 'bg-gray-400';
                                        console.log('Task:', task.id, 'Trainee:', task.traineeId);
                                        console.log('Matched submission:', submission);
                                        return (
                                            <li key={task.id} className="border p-4 rounded shadow">
                                                <h3 className="font-semibold text-lg">{task.title}</h3>
                                                <p className="text-gray-700">{task.description}</p>
                                                <p>
                                                    <span className="font-medium">Дедлайн:</span>{' '}
                                                    {new Date(task.deadline).toLocaleDateString('ru-RU')}
                                                </p>
                                                <p>
                                                    <span className="font-medium">Для:</span>{' '}
                                                    {task.trainee?.fullName || task.traineeId || 'Не указано'}
                                                </p>
                                                <p>
                                                    <span className="font-medium">Программа:</span>{' '}
                                                    {task.program?.name || `ID: ${task.program?.id || task.programId}`}
                                                </p>
                                                <p>
                                                    <span className="font-medium">Статус:</span>{' '}
                                                    <span className={`text-white px-2 py-1 rounded ${statusColor}`}>
                  {statusText}
                </span>
                                                </p>
                                            </li>
                                        );
                                    })}
                                </ul>
                            )}
                            <div className="flex justify-between items-center mb-4 mt-4">
                                <button
                                    onClick={() => setShowCreateTask(true)}
                                    className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
                                >
                                    Создать задачу
                                </button>
                            </div>
                        </div>
                    )}
                    {activeTab === 'Сообщения' && (
                        <div className="flex h-full">
                            <div className="w-1/3 border-r pr-4">
                                <h2 className="text-lg font-bold mb-4">Чаты</h2>
                                <ul className="space-y-2">
                                    {mentees.map(m => (
                                        <li key={m.id}>
                                            <button
                                                onClick={() => loadMessages(m.id)}
                                                className={`w-full text-left px-3 py-2 rounded ${selectedChatUserId === m.id ? 'bg-blue-100' : 'hover:bg-gray-100'}`}
                                            >
                                                {m.fullName}
                                            </button>
                                        </li>
                                    ))}
                                </ul>
                            </div>

                            <div className="flex-1 flex flex-col ml-4">
                                <div className="flex-1 overflow-y-auto border rounded p-4 bg-gray-50">
                                    {selectedChatUserId ? (
                                        messages.length ? (
                                            messages.map((msg, idx) => (
                                                <div
                                                    key={idx}
                                                    className={`mb-2 p-2 rounded max-w-[70%] ${
                                                        msg.senderId === user.id
                                                            ? 'bg-blue-100 ml-auto text-right'
                                                            : 'bg-gray-200'
                                                    }`}
                                                >
                                                    <div>{msg.content}</div>
                                                    <div className="text-xs text-gray-600">
                                                        {new Date(msg.createdAt).toLocaleString('ru-RU')}
                                                    </div>
                                                </div>
                                            ))
                                        ) : (
                                            <p className="text-gray-500">Сообщений пока нет.</p>
                                        )
                                    ) : (
                                        <p className="text-gray-400">Выберите подопечного, чтобы начать чат.</p>
                                    )}
                                </div>

                                <form
                                    onSubmit={async (e) => {
                                        e.preventDefault();
                                        if (!messageInput.trim() || !selectedChatUserId) return;

                                        try {
                                            const res = await api.post('/messages', {
                                                senderId: user.id,
                                                receiverId: selectedChatUserId,
                                                content: messageInput
                                            });
                                            setMessages(prev => [...prev, res.data]);
                                            setMessageInput('');
                                        } catch (err) {
                                            console.error('Ошибка при отправке сообщения:', err);
                                        }
                                    }}
                                    className="flex mt-2"
                                >
                                    <input
                                        type="text"
                                        className="flex-1 border px-3 py-2 rounded-l"
                                        placeholder="Введите сообщение..."
                                        value={messageInput}
                                        onChange={(e) => setMessageInput(e.target.value)}
                                        disabled={!selectedChatUserId}
                                    />
                                    <button
                                        type="submit"
                                        className="bg-blue-500 text-white px-4 py-2 rounded-r disabled:opacity-50"
                                        disabled={!selectedChatUserId}
                                    >
                                        Отправить
                                    </button>
                                </form>
                            </div>
                        </div>
                    )}

                    {showCreateMeeting && (
                        <div className="fixed inset-0 flex items-center justify-center bg-black bg-opacity-50 z-50">
                            <div className="bg-white p-6 rounded-lg shadow-lg max-w-lg w-full">
                                <div className="flex justify-between items-center mb-4">
                                    <h2 className="text-xl font-bold">Создать встречу</h2>
                                    <button onClick={() => setShowCreateMeeting(false)}>✕</button>
                                </div>
                                <form onSubmit={handleCreateMeeting} className="space-y-4">
                                    <div>
                                        <label>Подопечный:</label>
                                        <select
                                            required
                                            value={newMeeting.traineeId}
                                            onChange={e => setNewMeeting({ ...newMeeting, traineeId: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        >
                                            <option value="">Выберите</option>
                                            {mentees.map(m => (
                                                <option key={m.id} value={m.id}>{m.fullName}</option>
                                            ))}
                                        </select>
                                    </div>
                                    <div>
                                        <label>Тема:</label>
                                        <input
                                            required
                                            value={newMeeting.topic}
                                            onChange={e => setNewMeeting({ ...newMeeting, topic: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        />
                                    </div>
                                    <div>
                                        <label>Дата и время:</label>
                                        <input
                                            type="datetime-local"
                                            required
                                            value={newMeeting.scheduledAt}
                                            onChange={e => setNewMeeting({ ...newMeeting, scheduledAt: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        />
                                    </div>
                                    <div>
                                        <label>Заметки:</label>
                                        <textarea
                                            value={newMeeting.notes}
                                            onChange={e => setNewMeeting({ ...newMeeting, notes: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        />
                                    </div>
                                    <div className="flex justify-end space-x-4">
                                        <button
                                            type="button"
                                            onClick={() => setShowCreateMeeting(false)}
                                            className="bg-gray-300 px-4 py-2 rounded hover:bg-gray-400"
                                        >
                                            Отмена
                                        </button>
                                        <button
                                            type="submit"
                                            className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
                                        >
                                            Создать
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    )}
                    {showCreateTask && (
                        <div className="fixed inset-0 flex items-center justify-center bg-black bg-opacity-50 z-50">
                            <div className="bg-white p-6 rounded-lg shadow-lg max-w-lg w-full">
                                <h3 className="text-xl font-bold mb-4">Создать задачу</h3>
                                <form onSubmit={handleCreateTask} className="space-y-4">
                                    <div>
                                        <label className="block mb-1">Название:</label>
                                        <input
                                            required
                                            value={taskForm.title}
                                            onChange={e => setTaskForm({ ...taskForm, title: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        />
                                    </div>
                                    <div>
                                        <label className="block mb-1">Описание:</label>
                                        <textarea
                                            required
                                            value={taskForm.description}
                                            onChange={e => setTaskForm({ ...taskForm, description: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        />
                                    </div>
                                    <div>
                                        <label className="block mb-1">Дедлайн:</label>
                                        <input
                                            type="date"
                                            required
                                            value={taskForm.deadline}
                                            onChange={e => setTaskForm({ ...taskForm, deadline: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        />
                                    </div>
                                    <div>
                                        <label className="block mb-1">Программа:</label>
                                        <select
                                            required
                                            value={taskForm.programId}
                                            onChange={e => setTaskForm({ ...taskForm, programId: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        >
                                            <option value="">Выберите</option>
                                            {programs.map(p => (
                                                <option key={p.id} value={p.id}>{p.name}</option>
                                            ))}
                                        </select>
                                    </div>
                                    <div>
                                        <label className="block mb-1">Подопечный:</label>
                                        <select
                                            required
                                            value={taskForm.traineeId}
                                            onChange={e => setTaskForm({ ...taskForm, traineeId: e.target.value })}
                                            className="w-full border px-3 py-2 rounded"
                                        >
                                            <option value="">Выберите</option>
                                            {mentees.map(m => (
                                                <option key={m.id} value={m.id}>{m.fullName}</option>
                                            ))}
                                        </select>
                                    </div>
                                    <div className="flex justify-end space-x-4">
                                        <button
                                            type="button"
                                            onClick={() => setShowCreateTask(false)}
                                            className="bg-gray-300 px-4 py-2 rounded hover:bg-gray-400"
                                        >
                                            Отмена
                                        </button>
                                        <button
                                            type="submit"
                                            className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
                                        >
                                            Создать
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    )}
                </main>
            </div>
        </div>
    );
}

export default MentorDashboard;