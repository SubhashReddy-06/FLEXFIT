import { useEffect, useState } from 'react';
import { Plus } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function FeedbackPage() {
  const [feedbacks, setFeedbacks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState({ targetUserId: '', rating: 5, comments: '' });
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/feedback/my');
      setFeedbacks(res.data.data || []);
    } catch (err) {
      setError(err.message || 'Failed to load feedback');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/feedback', {
        targetUserId: Number(form.targetUserId),
        rating: Number(form.rating),
        comments: form.comments,
      });
      showToast('Feedback submitted!');
      setModalOpen(false);
      setForm({ targetUserId: '', rating: 5, comments: '' });
      load();
    } catch (err) {
      showToast(err.message || 'Failed to submit feedback', 'error');
    }
  };

  const columns = [
    { key: 'trainerName', label: 'Trainer' },
    { key: 'memberName', label: 'Member' },
    { key: 'rating', label: 'Rating', render: (r) => `${r.rating} / 5` },
    { key: 'comments', label: 'Comments' },
  ];

  return (
    <DashboardLayout title="Feedback">
      <div className="flex justify-end mb-5">
        <button
          onClick={() => setModalOpen(true)}
          className="inline-flex items-center gap-2 px-4 py-2 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700"
        >
          <Plus className="w-4 h-4" /> Submit Feedback
        </button>
      </div>

      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={feedbacks} emptyTitle="No feedback yet" />
      )}

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Submit Feedback">
        <form onSubmit={handleSubmit} className="space-y-4">
          <input type="number" required placeholder="Target User ID (Trainer or Member)" value={form.targetUserId} onChange={(e) => setForm({ ...form, targetUserId: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <input type="number" min={1} max={5} required placeholder="Rating (1-5)" value={form.rating} onChange={(e) => setForm({ ...form, rating: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <textarea required placeholder="Comments" value={form.comments} onChange={(e) => setForm({ ...form, comments: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Submit</button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
