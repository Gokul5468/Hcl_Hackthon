import React, { useState, useEffect } from 'react';
import { getSimulationStats, getOrders } from './services/api';
import SimulationControls from './components/SimulationControls';
import BaristaStatus from './components/BaristaStatus';
import StatusBoard from './components/StatusBoard';
import OrderForm from './components/OrderForm';
import CompletedOrdersTable from './components/CompletedOrdersTable';
import SimulationPage from './components/SimulationPage';
import axios from 'axios';

function App() {
  const [stats, setStats] = useState(null);
  const [orders, setOrders] = useState([]);
  const [baristas, setBaristas] = useState([]);
  const [view, setView] = useState('dashboard'); // 'dashboard' or 'simulation'

  const [error, setError] = useState(null);

  const fetchData = async () => {
    try {
      setError(null);
      // Get holistic stats including baristas
      const statsRes = await getSimulationStats();
      if (statsRes.data) {
        setStats(statsRes.data);
        setBaristas(statsRes.data.baristaStats || []);
      }

      // Fetch actual orders list
      const ordersRes = await getOrders();
      if (Array.isArray(ordersRes.data)) {
        setOrders(ordersRes.data);
      } else {
        console.error("Orders is not an array:", ordersRes.data);
        setOrders([]);
        setError("API returned non-array for orders");
      }
    } catch (err) {
      console.error("Error fetching data:", err);
      setError(err.message);
    }
  };

  useEffect(() => {
    fetchData();
    const interval = setInterval(fetchData, 2000);
    return () => clearInterval(interval);
  }, []);

  if (error) {
    return (
      <div className="p-10 text-red-600">
        <h1 className="text-2xl font-bold">Application Error</h1>
        <pre>{error}</pre>
        <button onClick={fetchData} className="mt-4 px-4 py-2 bg-red-100 rounded">Retry</button>
        <div className="mt-4">
          <p className="text-sm text-gray-500">Ensure backend is running on port 8070.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 text-gray-800 font-sans">
      <header className="bg-gradient-to-r from-amber-800 to-amber-900 text-white p-6 shadow-lg sticky top-0 z-50">
        <div className="max-w-7xl mx-auto flex justify-between items-center">
          <h1 className="text-3xl font-extrabold flex items-center">
            <span className="text-4xl mr-3">☕</span> Bean & Brew Smart Queue
          </h1>
          <nav className="flex gap-4">
            <button
              onClick={() => setView('dashboard')}
              className={`px-4 py-2 rounded-lg font-medium transition-colors ${view === 'dashboard' ? 'bg-white text-amber-900 shadow' : 'text-white hover:bg-white/10'}`}
            >
              Live Dashboard
            </button>
            <button
              onClick={() => setView('analytics')}
              className={`px-4 py-2 rounded-lg font-medium transition-colors ${view === 'analytics' ? 'bg-white text-amber-900 shadow' : 'text-white hover:bg-white/10'}`}
            >
              Order Analytics
            </button>
            <button
              onClick={() => setView('simulation')}
              className={`px-4 py-2 rounded-lg font-medium transition-colors ${view === 'simulation' ? 'bg-white text-amber-900 shadow' : 'text-white hover:bg-white/10'}`}
            >
              Simulation & Reports
            </button>
          </nav>
        </div>
      </header>

      <main className="max-w-7xl mx-auto p-6">
        {view === 'simulation' ? (
          <React.Suspense fallback={<div>Loading...</div>}>
            <SimulationPage />
          </React.Suspense>
        ) : view === 'analytics' ? (
          <CompletedOrdersTable orders={orders} />
        ) : (
          <>
            <SimulationControls stats={stats} onRefresh={fetchData} />

            <BaristaStatus baristas={baristas} />

            <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
              <div className="lg:col-span-1">
                <OrderForm onOrderPlaced={fetchData} />

                <div className="mt-6 bg-blue-50 p-4 rounded-xl border border-blue-100 text-sm text-blue-800">
                  <h3 className="font-bold mb-2">📌 System Rules</h3>
                  <ul className="space-y-1 list-disc pl-4">
                    <li><strong>Wait &gt; 8m:</strong> Manager Violation ⚠️</li>
                    <li><strong>Wait &gt; 10m:</strong> Emergency Boost (+50)</li>
                    <li><strong>VIP:</strong> Loyalty Bonus (+10)</li>
                    <li><strong>Priority:</strong> 40% Wait + 25% Complexity</li>
                  </ul>
                </div>
              </div>

              <div className="lg:col-span-3">
                <StatusBoard orders={orders} />
              </div>
            </div>
          </>
        )}
      </main>
    </div>
  );
}


export default App;
