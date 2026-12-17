import { useEffect, useState } from 'react';
import { UserPlus } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import SearchBar from '../../components/SearchBar';
import StatusBadge from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function AdminUsersPage({ mode = 'members' }) {
  const isTrainers = mode === 'trainers';
  const title = isTrainers ? 'Manage Trainers' : 'Manage Members';

  const [users, setUsers] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState({ fullName: '', email: '', password: '', phoneNumber: '' });
  const { showToast } = useToast();

  const fetchUsers = async () => {
    setLoading(true);
    setError('');
    try {
      const endpoint = isTrainers ? '/admin/trainers?page=0&size=50' : '/admin/members?page=0&size=50';
      const res = await axiosClient.get(endpoint);
      setUsers(res.data.data?.content || []);
    } catch (err) {
      setError(err.message || 'Failed to load users');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, [mode]);

  const toggleStatus = async (user) => {
    try {
      await axiosClient.patch(`/admin/users/${user.id}/status?active=${!user.active}`);
      showToast(`User ${!user.active ? 'activated' : 'deactivated'} successfully`);
      fetchUsers();
    } catch (err) {
      showToast(err.message || 'Failed to update status', 'error');
    }
  };

  const handleCreateTrainer = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/admin/trainers', form);
      showToast('Trainer registered successfully');
      setModalOpen(false);
      setForm({ fullName: '', email: '', password: '', phoneNumber: '' });
      fetchUsers();
    } catch (err) {
      showToast(err.message || 'Failed to register trainer', 'error');
    }
  };

  const filtered = users.filter(
    (u) =>
      u.fullName?.toLowerCase().includes(search.toLowerCase()) ||
      u.email?.toLowerCase().includes(search.toLowerCase())
  );

  const columns = [
    { key: 'fullName', label: 'Full Name' },
    { key: 'email', label: 'Email' },
    { key: 'phoneNumber', label: 'Phone' },
    {
      key: 'active',
      label: 'Status',
      render: (row) => <StatusBadge status={row.active ? 'ACTIVE' : 'INACTIVE'} />,
    },
    {
      key: 'actions',
      label: 'Actions',
      render: (row) => (
        <button
          onClick={() => toggleStatus(row)}
          className={`px-3 py-1 rounded-lg text-xs font-medium border transition-colors ${
            row.active
              ? 'border-red-200 text-red-600 hover:bg-red-50'
              : 'border-green-200 text-green-600 hover:bg-green-50'
          }`}
        >
          {row.active ? 'Deactivate' : 'Activate'}
        </button>
      ),
    },
  ];

  return (
    <DashboardLayout title={title}>
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
        <SearchBar value={search} onChange={setSearch} placeholder={`Search ${mode}...`} />
        {isTrainers && (
          <button
            onClick={() => setModalOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2 bg-secondary hover:bg-blue-700 text-white text-sm font-medium rounded-xl shadow-sm transition-colors"
          >
            <UserPlus className="w-4 h-4" />
            Add Trainer
          </button>
        )}
      </div>

      {loading ? (
        <LoadingSpinner size="lg" />
      ) : error ? (
        <ErrorState message={error} onRetry={fetchUsers} />
      ) : (
        <DataTable columns={columns} data={filtered} emptyTitle={`No ${mode} found`} />
      )}

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Register New Trainer">
        <form onSubmit={handleCreateTrainer} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Full Name</label>
            <input
              required
              value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })}
              className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Email</label>
            <input
              type="email"
              required
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Password</label>
            <input
              type="password"
              required
              minLength={6}
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
              className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">Phone Number</label>
            <input
              value={form.phoneNumber}
              onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })}
              className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={() => setModalOpen(false)}
              className="px-4 py-2 text-sm font-medium text-muted hover:text-ink"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl hover:bg-blue-700"
            >
              Register Trainer
            </button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
