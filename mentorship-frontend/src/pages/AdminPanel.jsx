import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';
import UserForm from '../components/UserForm';
import EditUserForm from '../components/EditUserForm.jsx';
import ProgramSection from '../components/ProgramSection.jsx';
import ProfileSection from '../components/ProfileSection';

function AdminPanel() {
    // Состояния приложения
    const [users, setUsers] = useState([]); // Список всех пользователей
    const [roles, setRoles] = useState([]); // Список всех ролей
    const [mentors, setMentors] = useState([]); // Только пользователи с ролью "Наставник"
    const [editingUser, setEditingUser] = useState(null); // Текущий редактируемый пользователь
    const [me, setMe] = useState(null); // Текущий пользователь (я)
    const [loading, setLoading] = useState(true); // Индикатор загрузки
    const [accessDenied, setAccessDenied] = useState(false); // Флаг отказа в доступе
    const [activeTab, setActiveTab] = useState('users'); // Активная вкладка
    const [selectedRole, setSelectedRole] = useState('Все'); // Фильтрация по роли

    const navigate = useNavigate();

    // Инициализация компонента: проверка авторизации и загрузка данных
    useEffect(() => {
        const init = async () => {
            try {
                const { data: currentUser } = await api.get('/users/me');
                if (currentUser.roleName !== 'Администратор') {
                    setAccessDenied(true); // Нет доступа — не администратор
                    return;
                }
                setMe(currentUser);
                await loadData(); // Загрузка пользователей и ролей
            } catch {
                localStorage.removeItem('token'); // Ошибка — сброс авторизации
                navigate('/login');
            } finally {
                setLoading(false);
            }
        };
        init();
    }, [navigate]);

    // Загрузка списка пользователей и ролей
    const loadData = async () => {
        try {
            const [{ data: usersData }, { data: rolesData }] = await Promise.all([
                api.get('/users'),
                api.get('/roles'),
            ]);
            setUsers(usersData);
            setRoles(rolesData);
            setMentors(usersData.filter(user => user.roleName === 'Наставник')); // Фильтруем наставников
        } catch {
            alert('Ошибка при загрузке данных');
        }
    };

    // Выход из системы
    const handleLogout = () => {
        localStorage.removeItem('token');
        navigate('/login');
    };

    // Удаление пользователя
    const handleDelete = async (userId) => {
        if (!window.confirm('Удалить пользователя?')) return;
        try {
            await api.delete(`/users/${userId}`);
            await loadData(); // Обновить список после удаления
        } catch {
            alert('Ошибка при удалении');
        }
    };

    // Изменение роли пользователя
    const handleRoleChange = async (userId, roleName) => {
        const user = users.find(u => u.id === userId);
        // Запрещаем изменять роль администратора
        if (user?.roleName === 'Администратор' || roleName === 'Администратор') {
            alert('Нельзя изменить роль администратора');
            return;
        }
        try {
            await api.put(`/users/${userId}/role`, { name: roleName });
            await loadData(); // Обновить данные после изменения
        } catch {
            alert('Ошибка при изменении роли');
        }
    };

    // Назначение наставника подопечному
    const assignMentor = async (traineeId, mentorId) => {
        try {
            await api.put(`/users/${traineeId}/assign-mentor?mentorId=${mentorId}`);
            await loadData(); // Обновление данных после назначения
        } catch {
            alert('Ошибка при назначении наставника');
        }
    };

    if (loading) return <div className="text-center mt-20 text-blue-500 text-xl">Загрузка...</div>;
    if (accessDenied) return <div className="text-red-600 text-center mt-20 text-lg">Доступ запрещён</div>;

    return (
        <div
            className="w-screen h-screen bg-cover bg-center relative flex flex-col px-6 py-8"
            style={{ backgroundImage: "url('/images/bg.jpg')" }}
        >
            <div className="absolute inset-0 bg-black opacity-60"></div>

            <div className="relative z-10 w-full max-w-7xl mx-auto bg-white/90 rounded-lg shadow-2xl flex flex-1 flex-row h-full overflow-hidden">
                {/* Sidebar */}
                <aside className="w-64 bg-blue-100 bg-opacity-90 p-6 border-r border-blue-200 flex-shrink-0">
                    <h2 className="text-xl font-semibold text-blue-900 mb-6">Админ-панель</h2>
                    <nav className="space-y-3">
                        <button
                            onClick={() => setActiveTab('profile')}
                            className={`block w-full text-left px-4 py-2 rounded ${activeTab === 'profile' ? 'bg-blue-300 text-white' : 'hover:bg-blue-200 text-blue-900'}`}
                        >
                            Профиль
                        </button>
                        <button
                            onClick={() => setActiveTab('users')}
                            className={`block w-full text-left px-4 py-2 rounded ${activeTab === 'users' ? 'bg-blue-300 text-white' : 'hover:bg-blue-200 text-blue-900'}`}
                        >
                            Пользователи
                        </button>
                        <button
                            onClick={() => setActiveTab('programs')}
                            className={`block w-full text-left px-4 py-2 rounded ${activeTab === 'programs' ? 'bg-blue-300 text-white' : 'hover:bg-blue-200 text-blue-900'}`}
                        >
                            Программы обучения
                        </button>
                        <button
                            onClick={handleLogout}
                            className="mt-10 bg-red-500 text-white px-4 py-2 rounded hover:bg-red-600 transition w-full"
                        >
                            Выйти
                        </button>
                    </nav>
                </aside>

                <main className="relative flex-1 overflow-y-auto bg-white p-8">
                    {activeTab === 'profile' && (
                        <div className="w-full max-w-5xl mx-auto">

                            <h2 className="text-2xl font-bold text-blue-800 mb-6">Профиль</h2>
                            <ProfileSection user={me} />
                        </div>
                    )}

                    {activeTab === 'users' && (
                        <div className="w-full max-w-5xl mx-auto">
                            <h2 className="text-2xl font-semibold text-blue-800 mb-4">Управление пользователями</h2>
                            <UserForm onCreate={loadData} />
                            <div className="bg-white shadow rounded-lg p-6 w-full">
                                <div className="flex items-center justify-end mb-4">
                                    <label className="mr-2 text-blue-900 font-medium">Фильтр по роли:</label>
                                    <select
                                        value={selectedRole}
                                        onChange={(e) => setSelectedRole(e.target.value)}
                                        className="border rounded px-4 py-1"
                                    >
                                        <option value="Все">Все</option>
                                        {roles.map((role) => (
                                            <option key={role.id} value={role.name}>
                                                {role.name}
                                            </option>
                                        ))}
                                    </select>
                                </div>
                                <table className="w-full text-sm text-left bg-white shadow rounded-lg">
                                    <thead className="bg-blue-100 text-blue-800">
                                    <tr>
                                        <th className="px-4 py-2">Email</th>
                                        <th className="px-4 py-2">Роль</th>
                                        <th className="px-4 py-2">Изменить роль</th>
                                        <th className="px-4 py-2">Наставник</th>
                                        <th className="px-4 py-2">Действия</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {users
                                        .filter(user => selectedRole === 'Все' || user.roleName === selectedRole)
                                        .map((user) => (
                                        <tr key={user.id} className="border-b hover:bg-blue-50">
                                            <td className="px-4 py-2">{user.email}</td>
                                            <td className="px-4 py-2">{user.roleName}</td>
                                            <td className="px-4 py-2">
                                                {user.roleName === 'Администратор' ? (
                                                    <span className="italic text-gray-400"></span>
                                                ) : (
                                                    <select
                                                        value={user.roleName}
                                                        onChange={(e) => handleRoleChange(user.id, e.target.value)}
                                                        className="border rounded px-6 py-1"
                                                    >
                                                        {roles
                                                            .filter((r) => r.name !== 'Администратор')
                                                            .map((r) => (
                                                                <option key={r.id} value={r.name}>
                                                                    {r.name}
                                                                </option>
                                                            ))}
                                                    </select>
                                                )}
                                            </td>
                                            <td className="px-4 py-2">
                                                {user.roleName === 'Подопечный' && (
                                                    <select
                                                        value={user.mentor_id || ""}
                                                        onChange={(e) => assignMentor(user.id, e.target.value)}
                                                        className="border rounded px-6 py-1"
                                                    >
                                                        <option value="" disabled>
                                                            Назначить наставника
                                                        </option>
                                                        {mentors.map((mentor) => (
                                                            <option key={mentor.id} value={mentor.id}>
                                                                {mentor.fullName}
                                                            </option>
                                                        ))}
                                                    </select>
                                                )}
                                            </td>
                                            <td className="px-4 py-2 space-x-2">
                                                {user.roleName === 'Администратор' ? (
                                                    <span className="italic text-gray-400"></span>
                                                ) : (
                                                <button
                                                    onClick={() => handleDelete(user.id)}
                                                    className="bg-red-500 text-white px-4 py-1 rounded hover:bg-red-600"
                                                >
                                                    Удалить
                                                </button>
                                                    )}
                                            </td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                            {editingUser && (
                                <div className="bg-white shadow rounded-lg p-6 w-full">
                                    <EditUserForm
                                        user={editingUser}
                                        roles={roles}
                                        onCancel={() => setEditingUser(null)}
                                        onSave={() => {
                                            setEditingUser(null);
                                            loadData();
                                        }}
                                    />
                                </div>
                            )}
                        </div>
                    )}

                    {activeTab === 'programs' && (
                        <div>
                            <h2 className="text-2xl font-semibold text-blue-800">Программы обучения</h2>
                            <ProgramSection />
                        </div>
                    )}
                </main>
            </div>
        </div>
    );
}

export default AdminPanel;