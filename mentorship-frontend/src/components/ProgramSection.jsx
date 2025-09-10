import React, { useState, useEffect } from 'react';
import api from '../api';

function ProgramsSection() {
    const [programs, setPrograms] = useState([]);
    const [newTitle, setNewTitle] = useState('');
    const [newDescription, setNewDescription] = useState('');
    const [editingProgram, setEditingProgram] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchPrograms();
    }, []);

    const fetchPrograms = async () => {
        try {
            const { data } = await api.get('/programs');
            setPrograms(data);
            console.log('Программы', data)
        } catch {
            alert('Ошибка при загрузке программ');
        } finally {
            setLoading(false);
        }
    };

    const handleCreate = async () => {
        if (!newTitle.trim()) {
            alert('Введите название программы');
            return;
        }
        try {
            await api.post('/programs', {
                name: newTitle,
                description: newDescription,
            });
            setNewTitle('');
            setNewDescription('');
            fetchPrograms();
        } catch {
            alert('Ошибка при создании программы');
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Удалить программу?')) return;
        try {
            await api.delete(`/programs/${id}`);
            fetchPrograms();
        } catch {
            alert('Ошибка при удалении');
        }
    };

    const handleEditSave = async () => {
        if (!editingProgram.title.trim()) {
            alert('Введите название');
            return;
        }
        try {
            await api.put(`/programs/${editingProgram.id}`, {
                name: editingProgram.name,
                description: editingProgram.description,
            });
            setEditingProgram(null);
            fetchPrograms();
        } catch {
            alert('Ошибка при сохранении изменений');
        }
    };

    if (loading) return <div className="text-blue-600">Загрузка программ...</div>;

    return (
        <div className="bg-white  rounded-lg p-6 w-full">
            <div className="bg-white shadow p-4 rounded border border-blue-100">
                <h3 className="text-lg font-medium mb-2 text-blue-700">Добавить программу</h3>
                <input
                    type="text"
                    value={newTitle}
                    onChange={(e) => setNewTitle(e.target.value)}
                    placeholder="Название"
                    className="w-full mb-2 border rounded px-3 py-1"
                />
                <textarea
                    value={newDescription}
                    onChange={(e) => setNewDescription(e.target.value)}
                    placeholder="Описание"
                    className="w-full mb-2 border rounded px-3 py-1"
                />
                <button
                    onClick={handleCreate}
                    className="bg-blue-500 text-white px-4 py-2 rounded hover:bg-blue-600"
                >
                    Добавить
                </button>
            </div>

            {/* Список программ */}
            <div className="space-y-4">
                {programs.map((program) => (
                    <div key={program.id} className="border rounded p-4 shadow bg-white">
                        {editingProgram?.id === program.id ? (
                            <>
                                <input
                                    type="text"
                                    value={editingProgram.name}
                                    onChange={(e) =>
                                        setEditingProgram({ ...editingProgram, name: e.target.value })
                                    }
                                    className="w-full mb-2 border rounded px-3 py-1"
                                />
                                <textarea
                                    value={editingProgram.description}
                                    onChange={(e) =>
                                        setEditingProgram({ ...editingProgram, description: e.target.value })
                                    }
                                    className="w-full mb-2 border rounded px-3 py-1"
                                />
                                <div className="space-x-2">
                                    <button
                                        onClick={handleEditSave}
                                        className="bg-green-500 text-white px-4 py-1 rounded hover:bg-green-600"
                                    >
                                        Сохранить
                                    </button>
                                    <button
                                        onClick={() => setEditingProgram(null)}
                                        className="bg-gray-300 px-4 py-1 rounded hover:bg-gray-400"
                                    >
                                        Отмена
                                    </button>
                                </div>
                            </>
                        ) : (
                            <>
                                <h4 className="text-lg font-semibold text-blue-900">{program.name}</h4>
                                <p className="text-gray-700 mb-2">{program.description}</p>
                                <div className="space-x-2">
                                    <button
                                        onClick={() => setEditingProgram(program)}
                                        className="bg-yellow-400 text-white px-4 py-1 rounded hover:bg-yellow-500"
                                    >
                                        Редактировать
                                    </button>
                                    <button
                                        onClick={() => handleDelete(program.id)}
                                        className="bg-red-500 text-white px-4 py-1 rounded hover:bg-red-600"
                                    >
                                        Удалить
                                    </button>
                                </div>
                            </>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
}

export default ProgramsSection;