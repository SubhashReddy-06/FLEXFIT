import { useEffect, useState } from 'react';
import { Plus } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function AdminMembershipsPage() {
  const [memberships, setMemberships] = useState([]);
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState({ memberId: '', planName: 'Pro Annual', durationMonths: 12, amount: '299.99' });
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [mRes, uRes] = await Promise.all([
        axiosClient.get('/memberships?page=0&size=50'),
        axiosClient.get('/admin/members?page=0&size=100'),
      ]);
      setMemberships(mRes.data.data?.content || []);
      setMembers(uRes.data.data?.content || []);
    } catch (err) {
      setError(err.message || 'Failed to load memberships');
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
      await axiosClient.post('/memberships', {
        ...form,
        memberId: Number(form.memberId),
        durationMonths: Number(form.durationMonths),
        amount: Number(form.amount),
      });
      showToast('Membership created');
      setModalOpen(false);
      load();
    } catch (err) {
      showToast(err.message || 'Failed to create membership', 'error');
    }
  };

  const handleRenew = async (id) => {
    try {
      await axiosClient.patch(`/memberships/${id}/renew?durationMonths=1`);
      showToast('Membership renewed (+1 month)');
      load();
    } catch (err) {
      showToast(err.message || 'Failed to renew', 'error');
    }
  };

  const handleExpire = async (id) => {
    try {
      await axiosClient.patch(`/memberships/${id}/expire`);
      showToast('Membership marked expired');
      load();
    } catch (err) {
      showToast(err.message || 'Failed to expire', 'error');
    }
  };

  const columns = [
    { key: 'memberName', label: 'Member' },
    { key: 'planName', label: 'Plan' },
    { key: 'startDate', label: 'Start' },
    { key: 'endDate', label: 'End' },
    { key: 'amount', label: 'Amount', render: (r) => `$${Number(r.amount).toFixed(2)}` },
    { key: 'status', label: 'Status', render: (r) => <StatusBadge status={r.status} /> },
    {
      key: 'actions',
      label: 'Actions',
      render: (r) => (
        <div className="flex gap-2">
          <button
            onClick={() => handleRenew(r.id)}
            className="px-2.5 py-1 text-xs font-medium rounded-lg border border-green-200 text-green-700 hover:bg-green-50"
          >
            Renew
          </button>
          {r.status === 'ACTIVE' && (
            <button
              onClick={() => handleExpire(r.id)}
              className="px-2.5 py-1 text-xs font-medium rounded-lg border border-red-200 text-red-600 hover:bg-red-50"
            >
              Expire
            </button>
          )}
        </div>
      ),
    },
  ];

  return (
    <DashboardLayout title="Memberships">
      <div className="flex justify-end mb-5">
        <button
          onClick={() => setModalOpen(true)}
          className="inline-flex items-center gap-2 px-4 py-2 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700"
        >
          <Plus className="w-4 h-4" /> Create Membership
        </button>
      </div>

      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={memberships} emptyTitle="No memberships found" />
      )}

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Create Membership">
        <form onSubmit={handleCreate} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Member</label>
            <select
              required
              value={form.memberId}
              onChange={(e) => setForm({ ...form, memberId: e.target.value })}
              className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            >
              <option value="">Select member...</option>
              {members.map((m) => (
                <option key={m.id} value={m.id}>{m.fullName} ({m.email})</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Plan Name</label>
            <input
              required
              value={form.planName}
              onChange={(e) => setForm({ ...form, planName: e.target.value })}
              className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-ink mb-1">Months</label>
              <input
                type="number"
                min={1}
                required
                value={form.durationMonths}
                onChange={(e) => setForm({ ...form, durationMonths: e.target.value })}
                className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-ink mb-1">Amount ($)</label>
              <input
                type="number"
                step="0.01"
                min={0}
                required
                value={form.amount}
                onChange={(e) => setForm({ ...form, amount: e.target.value })}
                className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
              />
            </div>
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Create</button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
