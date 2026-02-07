import React, { useState } from 'react';
import { runBatchSimulation, getBatchReport } from '../services/api';

const SimulationPage = () => {
    const [simulating, setSimulating] = useState(false);
    const [batchResults, setBatchResults] = useState(null);
    const [expandedCase, setExpandedCase] = useState(null);

    const runBatch = async () => {
        setSimulating(true);
        setBatchResults(null);
        setExpandedCase(null);
        try {
            await runBatchSimulation();
            // Fetch results immediately as backend waits for batch completion
            const res = await getBatchReport();
            setBatchResults(res.data);
            setSimulating(false);
        } catch (error) {
            console.error("Batch Simulation error", error);
            setSimulating(false);
        }
    };

    const toggleExpand = (index) => {
        if (expandedCase === index) {
            setExpandedCase(null);
        } else {
            setExpandedCase(index);
        }
    };

    return (
        <div className="max-w-7xl mx-auto p-4 font-sans text-gray-800">
            {/* Header Area */}
            <div className="flex items-center justify-between mb-8">
                <div className="flex items-center gap-3">
                    <div className="p-3 bg-gradient-to-br from-purple-600 to-blue-600 rounded-lg shadow-lg">
                        <span className="text-2xl">📊</span>
                    </div>
                    <div>
                        <h1 className="text-3xl font-extrabold text-gray-800 tracking-tight">Peak Load Simulation Suite</h1>
                        <div className="flex items-center gap-2 mt-1">
                            <span className="bg-purple-100 text-purple-800 text-xs font-bold px-2 py-0.5 rounded">Batch Mode</span>
                            <span className="text-gray-500 text-sm">Validating 10 Scenarios (200-300 Orders Each)</span>
                        </div>
                    </div>
                </div>

                <div className="flex items-center gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-200">
                    <button
                        onClick={runBatch}
                        disabled={simulating}
                        className={`text-white bg-gray-800 hover:bg-gray-900 font-medium rounded text-sm px-6 py-3 transition-colors shadow-md transform hover:scale-105
                            ${simulating ? 'opacity-70 cursor-wait' : ''}`}
                    >
                        {simulating ? 'Running 10 Test Cases...' : '▶ Run 10-Case Suite'}
                    </button>
                </div>
            </div>

            {batchResults && (
                <div className="animate-fade-in-up space-y-6">

                    {/* Master Table */}
                    <div className="bg-white rounded-xl shadow-xl border border-gray-200 overflow-hidden">
                        <div className="bg-[#4a3b32] text-white px-6 py-4 grid grid-cols-12 gap-4 text-xs font-bold uppercase tracking-wider items-center">
                            <div className="col-span-3">Test Case</div>
                            <div className="col-span-2 text-center">Avg Wait</div>
                            <div className="col-span-2 text-center">Max Wait</div>
                            <div className="col-span-2 text-center">Staff Load (B1/B2/B3)</div>
                            <div className="col-span-2 text-center">Complaints (&gt;8m)</div>
                            <div className="col-span-1 text-right">Action</div>
                        </div>

                        {batchResults.map((result, idx) => (
                            <React.Fragment key={idx}>
                                {/* Master Row */}
                                <div
                                    onClick={() => toggleExpand(idx)}
                                    className={`px-6 py-4 grid grid-cols-12 gap-4 items-center border-b border-gray-100 cursor-pointer transition-colors
                                        ${expandedCase === idx ? 'bg-blue-50' : 'hover:bg-gray-50'}`}
                                >
                                    <div className="col-span-3 font-medium text-gray-900">
                                        {result.testCaseId}
                                    </div>
                                    <div className={`col-span-2 text-center font-bold ${parseFloat(result.averageWaitTime) > 5 ? 'text-amber-600' : 'text-green-600'}`}>
                                        {result.averageWaitTime}
                                    </div>
                                    <div className="col-span-2 text-center text-gray-600">
                                        {result.maxWaitTime}
                                    </div>
                                    <div className="col-span-2 text-center font-mono text-xs text-gray-500">
                                        {result.staffLoad}
                                    </div>
                                    <div className="col-span-2 text-center">
                                        {result.managerViolations > 0 ? (
                                            <span className="bg-red-100 text-red-700 px-2 py-1 rounded text-xs font-bold">
                                                {result.managerViolations} ⚠️
                                            </span>
                                        ) : (
                                            <span className="text-gray-400 text-xs">-</span>
                                        )}
                                    </div>
                                    <div className="col-span-1 text-right text-gray-400">
                                        {expandedCase === idx ? '▼' : '▶'}
                                    </div>
                                </div>

                                {/* Detailed Expansion Row */}
                                {expandedCase === idx && (
                                    <div className="col-span-12 bg-gray-50 p-4 border-b border-gray-200 shadow-inner">
                                        <div className="bg-white rounded-lg border border-gray-300 overflow-hidden max-h-[400px] overflow-y-auto">
                                            <table className="w-full text-sm text-left">
                                                <thead className="text-xs text-gray-500 uppercase bg-gray-100 sticky top-0">
                                                    <tr>
                                                        <th className="px-4 py-2">Time</th>
                                                        <th className="px-4 py-2">Customer</th>
                                                        <th className="px-4 py-2">Drink</th>
                                                        <th className="px-4 py-2 text-right">Wait</th>
                                                        <th className="px-4 py-2 text-center">Priority</th>
                                                        <th className="px-4 py-2">Logic</th>
                                                    </tr>
                                                </thead>
                                                <tbody className="divide-y divide-gray-100">
                                                    {result.executionLog?.map((row, rIdx) => (
                                                        <tr key={rIdx} className="hover:bg-blue-50/30">
                                                            <td className="px-4 py-2 font-mono text-xs text-gray-500">{row.time}</td>
                                                            <td className="px-4 py-2">{row.customer}</td>
                                                            <td className="px-4 py-2 text-xs">{row.drink}</td>
                                                            <td className={`px-4 py-2 text-right font-bold ${row.isLate ? 'text-red-600' : 'text-green-600'}`}>
                                                                {row.wait}
                                                            </td>
                                                            <td className="px-4 py-2 text-center">{row.priority}</td>
                                                            <td className="px-4 py-2 text-xs text-gray-500">{row.reason}</td>
                                                        </tr>
                                                    ))}
                                                </tbody>
                                            </table>
                                        </div>
                                    </div>
                                )}
                            </React.Fragment>
                        ))}
                    </div>
                </div>
            )}
        </div>
    );
};

export default SimulationPage;
