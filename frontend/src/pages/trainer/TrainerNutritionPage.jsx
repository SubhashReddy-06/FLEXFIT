import { useEffect, useState } from 'react';
import { Plus } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function TrainerNutritionPage() {
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState({
    title: '', description: '', dailyCalories: 2200, protein: 160, carbohydrates: 220, fats: 70, memberId: ''
  });
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/nutrition/plans/trainer');
      setPlans(res.data.data || []);
    } catch (err) {
      setError(err.message || 'Failed to load nutrition plans');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/nutrition/plans', {
        ...form,
        dailyCalories: Number(form.dailyCalories),
        protein: Number(form.protein),
        carbohydrates: Number(form.carbohydrates),
        fats: Number(form.fats),
        memberId: Number(form.memberId),
      });
      showToast('Nutrition plan created');
      setModalOpen(false);
      load();
    } catch (err) {
      showToast(err.message || 'Failed to create nutrition plan', 'error');
    }
  };

  const columns = [
    { key: 'title', label: 'Title' },
    { key: 'memberName', label: 'Member' },
    { key: 'dailyCalories', label: 'Calories', render: (r) => `${r.dailyCalories} kcal` },
    { key: 'protein', label: 'Protein', render: (r) => `${r.protein}g` },
    { key: 'carbohydrates', label: 'Carbs', render: (r) => `${r.carbohydrates}g` },
    { key: 'fats', label: 'Fats', render: (r) => `${r.fats}g` },
  ];

  return (
    <DashboardLayout title="Nutrition Plans">
      <div className="flex justify-end mb-5">
        <button
          onClick={() => setModalOpen(true)}
          className="inline-flex items-center gap-2 px-4 py-2 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700"
        >
          <Plus className="w-4 h-4" /> Create Nutrition Plan
        </button>
      </div>

      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={plans} emptyTitle="No nutrition plans created yet" />
      )}

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Create Nutrition Plan">
        <form onSubmit={handleCreate} className="space-y-4">
          <input required placeholder="Plan Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <input type="number" required placeholder="Member User ID" value={form.memberId} onChange={(e) => setForm({ ...form, memberId: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <textarea placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <div className="grid grid-cols-2 gap-3">
            <input type="number" placeholder="Daily Calories" value={form.dailyCalories} onChange={(e) => setForm({ ...form, dailyCalories: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" placeholder="Protein (g)" value={form.protein} onChange={(e) => setForm({ ...form, protein: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" placeholder="Carbs (g)" value={form.carbohydrates} onChange={(e) => setForm({ ...form, carbohydrates: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" placeholder="Fats (g)" value={form.fats} onChange={(e) => setForm({ ...form, fats: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
          </div>
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Create</button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
