import React, { useEffect, useState } from 'react';
import api from '../api';

const ProfileSection = ({ user: initialUser }) => {
    const [user, setUser] = useState(initialUser || null);
    const [loading, setLoading] = useState(true);
    const [file, setFile] = useState(null);
    const [previewUrl, setPreviewUrl] = useState(null);
    const [editMode, setEditMode] = useState(false);
    const [mentor, setMentor] = useState(null);
    const [fullName, setFullName] = useState('');
    const [saving, setSaving] = useState(false);
    const [email, setEmail] = useState('');

    useEffect(() => {
        if (!initialUser) {
            fetchUser();
        } else {
            setUser(initialUser);
            setFullName(initialUser.fullName || '');
            setEmail(initialUser.email || '');
            if (initialUser?.id) {
                fetchPhoto(initialUser.id);
            }
            setLoading(false);
        }
    }, []);

    const fetchUser = async () => {
        try {
            const { data } = await api.get('/users/me');
            setUser(data);
            setFullName(data.fullName || '');
            setEmail(data.email || '');
            if (data?.id) {
                await fetchPhoto(data.id);
            }
            if (data?.mentor_id) {
                await fetchMentor(data.mentor_id);
            }
        } catch (err) {
            console.error('Ошибка загрузки профиля:', err);
        } finally {
            setLoading(false);
        }
    };

    const fetchPhoto = async (userId) => {
        try {
            const response = await api.get(`/users/${userId}/photo`, {
                responseType: 'blob',
            });
            const imageUrl = URL.createObjectURL(response.data);
            setPreviewUrl(imageUrl);
        } catch (err) {
            console.warn('Фото не найдено или не загрузилось:', err);
        }
    };

    const fetchMentor = async (mentorId) => {
        try {
            const res = await api.get(`/users/${mentorId}`);
            setMentor(res.data);
        } catch (err) {
            console.error('Ошибка загрузки наставника:', err);
        }
    };

    const handleFileChange = (e) => {
        const selectedFile = e.target.files[0];
        if (selectedFile) {
            setFile(selectedFile);
            setPreviewUrl(URL.createObjectURL(selectedFile));
        }
    };

    const handleSave = async () => {
        if (!user) return;

        setSaving(true);

        try {
            await api.put(`/users/${user.id}`, {
                fullName,
                email,
            });
            if (file) {
                const formData = new FormData();
                formData.append('file', file);

                await api.post(`/users/${user.id}/photo`, formData, {
                    headers: { 'Content-Type': 'multipart/form-data' },
                });
            }

            alert('Профиль обновлён');
            setEditMode(false);
            setFile(null);
            await fetchUser();
        } catch (err) {
            console.error('Ошибка при обновлении профиля:', err);
            alert('Ошибка обновления данных');
        } finally {
            setSaving(false);
        }
    };

    if (loading) return <div className="text-blue-600">Загрузка профиля...</div>;
    if (!user) return <div>Ошибка загрузки данных</div>;

    return (
        <div className="bg-white shadow rounded-lg p-6 w-full max-w-[640px]">

            <div className="flex items-center space-x-6 mb-6">
                {previewUrl ? (
                    <img
                        src={previewUrl}
                        alt="Аватар"
                        className="w-32 h-32 rounded-lg object-cover border border-gray-300"
                    />
                ) : (
                    <div className="w-32 h-32 rounded-lg bg-gray-200 flex items-center justify-center text-gray-500">
                        Нет фото
                    </div>
                )}

                <div className="space-y-1">
                    <div className="text-lg font-semibold text-gray-800">
                        {user.fullName || 'Имя не указано'}
                    </div>
                    <div className="text-gray-600">{user.email}</div>
                    <div className="text-sm text-gray-500">{user.roleName}</div>
                    {user.roleName === 'Подопечный' && user.mentorFullName && (
                        <div className="mb-4">
                            <div className="text-base font-medium text-gray-800">Ваш Наставник:</div>
                            <div className="text-sm text-gray-500">{user.mentorFullName}</div>
                        </div>
                    )}
                </div>
            </div>

            <button
                onClick={() => setEditMode(!editMode)}
                className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded mb-4"
            >
                {editMode ? 'Скрыть редактирование' : 'Редактировать профиль'}
            </button>

            {editMode && (
                <div className="mt-4 border-t pt-4">
                    <h3 className="text-lg font-semibold mb-2">Редактирование</h3>

                    <div className="mb-4">
                        <label className="block text-sm font-medium text-gray-700">Полное имя</label>
                        <input
                            type="text"
                            value={fullName}
                            onChange={(e) => setFullName(e.target.value)}
                            className="mt-1 block w-full border rounded px-3 py-2"
                        />
                    </div>
                    <div className="mb-4">
                        <label className="block text-sm font-medium text-gray-700">Email</label>
                        <input
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            className="mt-1 block w-full border rounded px-3 py-2"
                        />
                    </div>
                    <div className="mb-4">
                        <label className="block text-sm font-medium text-gray-700">Фото</label>
                        <input
                            type="file"
                            onChange={handleFileChange}
                            accept="image/*"
                            className="mt-1 block"
                        />
                        {file && (
                            <div className="text-sm text-gray-600 mt-1">
                                Выбран файл: <em>{file.name}</em>
                            </div>
                        )}
                    </div>

                    <div className="flex space-x-4">
                        <button
                            onClick={handleSave}
                            disabled={saving}
                            className="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded"
                        >
                            {saving ? 'Сохранение...' : 'Сохранить изменения'}
                        </button>
                        <button
                            onClick={() => setEditMode(false)}
                            className="bg-gray-300 hover:bg-gray-400 text-black px-4 py-2 rounded"
                        >
                            Отмена
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
};

export default ProfileSection;