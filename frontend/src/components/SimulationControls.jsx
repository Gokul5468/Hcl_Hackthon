import React, { useState } from 'react';
import { startSimulation } from '../services/api';

const SimulationControls = ({ stats, onRefresh }) => {
    const [count, setCount] = useState(50);
    const [loading, setLoading] = useState(false);

    const handleSimulate = async () => {
        setLoading(true);
        try {
            await startSimulation(count);
            alert(`Simulation started with ${count} orders!`);
            onRefresh(); // Refresh parent data
        } catch (error) {
            console.error("Simulation failed:", error);
            alert("Failed to start simulation");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="bg-white p-6 rounded-xl shadow-lg mb-8 border border-amber-100">
            <h2 className="text-2xl font-bold text-amber-900 mb-4 flex items-center">
                <span className="mr-2">☕</span> Café Simulation Control
            </h2>

            <div className="flex flex-wrap gap-4 items-end mb-6">
                <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Bulk Orders</label>
                    <input
                        type="number"
                        value={count}
                        onChange={(e) => setCount(e.target.value)}
                        className="w-32 px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition"
                        min="1"
                    />
                </div>
                <button
                    onClick={handleSimulate}
                    disabled={loading}
                    className={`px-6 py-2 rounded-lg font-semibold text-white transition-all shadow-md
                        ${loading ? 'bg-gray-400 cursor-not-allowed' : 'bg-gradient-to-r from-amber-600 to-amber-700 hover:from-amber-700 hover:to-amber-800 hover:shadow-lg transform hover:-translate-y-0.5'}`}
                >
                    {loading ? 'Simulating...' : '🚀 Start Peak Hour'}
                </button>
                <button
                    onClick={onRefresh}
                    className="px-6 py-2 rounded-lg font-semibold text-amber-700 border-2 border-amber-200 hover:bg-amber-50 transition-all ml-auto"
                >
                    🔄 Refresh Data
                </button>
            </div>

            {stats && (
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    <StatCard label="Total Orders" value={stats.totalOrders} icon="📦" color="bg-blue-50 text-blue-700" />
                    <StatCard label="Completed" value={stats.completedOrders} icon="✅" color="bg-green-50 text-green-700" />
                    <StatCard label="Late Orders (>10m)" value={stats.lateOrders} icon="⚠️" color="bg-red-50 text-red-700" />
                    <StatCard label="Avg Wait Time" value={`${stats.averageWaitTimeMinutes ? stats.averageWaitTimeMinutes.toFixed(1) : 0} min`} icon="⏱️" color="bg-purple-50 text-purple-700" />
                </div>
            )}
        </div>
    );
};

const StatCard = ({ label, value, icon, color }) => (
    <div className={`p-4 rounded-lg border ${color} border-opacity-20 flex items-center shadow-sm`}>
        <div className="text-3xl mr-3">{icon}</div>
        <div>
            <div className="text-sm opacity-80 font-medium">{label}</div>
            <div className="text-2xl font-bold">{value}</div>
        </div>
    </div>
);

export default SimulationControls;
