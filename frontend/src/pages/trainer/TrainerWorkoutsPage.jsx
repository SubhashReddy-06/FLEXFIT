import { useEffect, useState } from 'react';
import { Plus, Trash2, UserPlus, Dumbbell } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function TrainerWorkoutsPage() {
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [planModal, setPlanModal] = useState(false);
  const [exerciseModal, setExerciseModal] = useState(null);
  const [assignModal, setAssignModal] = useState(null);

  const [planForm, setPlanForm] = useState({ title: '', description: '', difficulty: 'INTERMEDIATE', duration: 45 });
  const [exForm, setExForm] = useState({ name: '', muscleGroup: '', sets: 3, repetitions: 12, duration: 45 });
  const [assignMemberId, setAssignMemberId] = useState('');

  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/workouts?page=0&size=50');
      setPlans(res.data.data?.content || []);
    } catch (err) {
      setError(err.message || 'Failed to load workout plans');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleCreatePlan = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/workouts', { ...planForm, duration: Number(planForm.duration) });
      showToast('Workout plan created');
      setPlanModal(false);
      setPlanForm({ title: '', description: '', difficulty: 'INTERMEDIATE', duration: 45 });
      load();
    } catch (err) {
      showToast(err.message || 'Failed to create plan', 'error');
    }
  };

  const handleDeletePlan = async (id) => {
    try {
      await axiosClient.delete(`/workouts/${id}`);
      showToast('Workout plan deleted');
      load();
    } catch (err) {
      showToast(err.message || 'Cannot delete plan', 'error');
    }
  };

  const handleAddExercise = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post(`/exercises/plan/${exerciseModal}`, {
        ...exForm,
        sets: Number(exForm.sets),
        repetitions: Number(exForm.repetitions),
        duration: Number(exForm.duration),
      });
      showToast('Exercise added to plan');
      setExerciseModal(null);
      load();
    } catch (err) {
      showToast(err.message || 'Failed to add exercise', 'error');
    }
  };

  const handleAssign = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/workouts/assign', {
        memberId: Number(assignMemberId),
        workoutPlanId: assignModal,
      });
      showToast('Workout assigned to member');
      setAssignModal(null);
      setAssignMemberId('');
    } catch (err) {
      showToast(err.message || 'Failed to assign workout', 'error');
    }
  };

  const columns = [
    { key: 'title', label: 'Title' },
    { key: 'difficulty', label: 'Difficulty', render: (r) => <StatusBadge status={r.difficulty} /> },
    { key: 'duration', label: 'Duration', render: (r) => `${r.duration} min` },
    { key: 'exercises', label: 'Exercises', render: (r) => r.exercises?.length || 0 },
    {
      key: 'actions',
      label: 'Actions',
      render: (r) => (
        <div className="flex items-center gap-2">
          <button
            onClick={() => setExerciseModal(r.id)}
            className="inline-flex items-center gap-1 px-2.5 py-1 text-xs font-medium rounded-lg border border-slate-200 hover:bg-slate-50"
          >
            <Dumbbell className="w-3.5 h-3.5" /> Add Exercise
          </button>
          <button
            onClick={() => setAssignModal(r.id)}
            className="inline-flex items-center gap-1 px-2.5 py-1 text-xs font-medium rounded-lg border border-blue-200 text-secondary hover:bg-blue-50"
          >
            <UserPlus className="w-3.5 h-3.5" /> Assign
          </button>
          <button
            onClick={() => handleDeletePlan(r.id)}
            className="p-1.5 text-red-500 hover:bg-red-50 rounded-lg"
            title="Delete"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      ),
    },
  ];

  return (
    <DashboardLayout title="Workout Plans">
      <div className="flex justify-end mb-5">
        <button
          onClick={() => setPlanModal(true)}
          className="inline-flex items-center gap-2 px-4 py-2 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700"
        >
          <Plus className="w-4 h-4" /> Create Workout Plan
        </button>
      </div>

      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={plans} emptyTitle="No workout plans yet" />
      )}

      <Modal isOpen={planModal} onClose={() => setPlanModal(false)} title="Create Workout Plan">
        <form onSubmit={handleCreatePlan} className="space-y-4">
          <input
            required
            placeholder="Plan Title"
            value={planForm.title}
            onChange={(e) => setPlanForm({ ...planForm, title: e.target.value })}
            className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
          />
          <textarea
            placeholder="Description"
            value={planForm.description}
            onChange={(e) => setPlanForm({ ...planForm, description: e.target.value })}
            className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
          />
          <div className="grid grid-cols-2 gap-3">
            <select
              value={planForm.difficulty}
              onChange={(e) => setPlanForm({ ...planForm, difficulty: e.target.value })}
              className="px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            >
              <option value="BEGINNER">BEGINNER</option>
              <option value="INTERMEDIATE">INTERMEDIATE</option>
              <option value="ADVANCED">ADVANCED</option>
            </select>
            <input
              type="number"
              min={1}
              required
              placeholder="Duration (min)"
              value={planForm.duration}
              onChange={(e) => setPlanForm({ ...planForm, duration: e.target.value })}
              className="px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
            />
          </div>
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setPlanModal(false)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Create</button>
          </div>
        </form>
      </Modal>

      <Modal isOpen={!!exerciseModal} onClose={() => setExerciseModal(null)} title="Add Exercise">
        <form onSubmit={handleAddExercise} className="space-y-4">
          <input
            required
            placeholder="Exercise Name"
            value={exForm.name}
            onChange={(e) => setExForm({ ...exForm, name: e.target.value })}
            className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
          />
          <input
            placeholder="Muscle Group (e.g., Chest, Legs)"
            value={exForm.muscleGroup}
            onChange={(e) => setExForm({ ...exForm, muscleGroup: e.target.value })}
            className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
          />
          <div className="grid grid-cols-3 gap-2">
            <input type="number" min={1} placeholder="Sets" value={exForm.sets} onChange={(e) => setExForm({ ...exForm, sets: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" min={1} placeholder="Reps" value={exForm.repetitions} onChange={(e) => setExForm({ ...exForm, repetitions: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" min={1} placeholder="Sec" value={exForm.duration} onChange={(e) => setExForm({ ...exForm, duration: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
          </div>
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setExerciseModal(null)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Add</button>
          </div>
        </form>
      </Modal>

      <Modal isOpen={!!assignModal} onClose={() => setAssignModal(null)} title="Assign Workout to Member">
        <form onSubmit={handleAssign} className="space-y-4">
          <input
            type="number"
            required
            placeholder="Member User ID (e.g., 5)"
            value={assignMemberId}
            onChange={(e) => setAssignMemberId(e.target.value)}
            className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl"
          />
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setAssignModal(null)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Assign</button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
