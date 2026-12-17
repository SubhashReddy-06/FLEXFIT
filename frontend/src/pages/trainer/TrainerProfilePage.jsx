import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function TrainerProfilePage() {
  const [form, setForm] = useState({ fullName: '', phoneNumber: '', specialization: '', experience: 0, certification: '', bio: '' });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/trainers/profile');
      const d = res.data.data;
      setForm({
        fullName: d.fullName || '',
        phoneNumber: d.phoneNumber || '',
        specialization: d.specialization || '',
        experience: d.experience || 0,
        certification: d.certification || '',
        bio: d.bio || '',
      });
    } catch (err) {
      setError(err.message || 'Failed to load profile');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.put('/trainers/profile', { ...form, experience: Number(form.experience) });
      showToast('Profile updated');
    } catch (err) {
      showToast(err.message || 'Failed to update profile', 'error');
    }
  };

  return (
    <DashboardLayout title="Trainer Profile">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <form onSubmit={handleSave} className="max-w-2xl bg-surface rounded-2xl border border-slate-200/80 p-6 shadow-sm space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-ink mb-1">Full Name</label>
              <input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
            </div>
            <div>
              <label className="block text-sm font-medium text-ink mb-1">Phone Number</label>
              <input value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
            </div>
            <div>
              <label className="block text-sm font-medium text-ink mb-1">Specialization</label>
              <input value={form.specialization} onChange={(e) => setForm({ ...form, specialization: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
            </div>
            <div>
              <label className="block text-sm font-medium text-ink mb-1">Experience (Years)</label>
              <input type="number" min={0} value={form.experience} onChange={(e) => setForm({ ...form, experience: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Certification</label>
            <input value={form.certification} onChange={(e) => setForm({ ...form, certification: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Bio</label>
            <textarea rows={3} value={form.bio} onChange={(e) => setForm({ ...form, bio: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          </div>
          <button type="submit" className="px-5 py-2.5 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700">
            Save Profile
          </button>
        </form>
      )}
    </DashboardLayout>
  );
}
