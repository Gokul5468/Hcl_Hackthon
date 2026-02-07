import React from 'react';

const BaristaStatus = ({ baristas }) => {
    if (!baristas) return null;

    return (
        <div className="mb-8">
            <h2 className="text-xl font-bold text-gray-800 mb-4 flex items-center">
                <span className="mr-2">👨‍🍳</span> Barista Team Status
            </h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                {baristas.map((barista) => (
                    <div
                        key={barista.id}
                        className={`relative overflow-hidden p-6 rounded-xl shadow-md border-l-4 transition-all hover:shadow-xl
                            ${barista.status === 'BUSY'
                                ? 'bg-white border-amber-500'
                                : 'bg-white border-green-500'}`}
                    >
                        <div className="flex justify-between items-start mb-4">
                            <div>
                                <h3 className="text-lg font-bold text-gray-800">{barista.name}</h3>
                                <span className={`inline-block px-2 py-1 rounded-full text-xs font-bold mt-1
                                    ${barista.status === 'BUSY'
                                        ? 'bg-amber-100 text-amber-800 animate-pulse'
                                        : 'bg-green-100 text-green-800'}`}>
                                    {barista.status}
                                </span>
                            </div>
                            <div className="text-4xl opacity-20">
                                {barista.status === 'BUSY' ? '☕' : '😌'}
                            </div>
                        </div>

                        <div className="border-t border-gray-100 pt-4">
                            <div className="flex justify-between items-center text-sm">
                                <span className="text-gray-500">Orders Completed</span>
                                <span className="text-2xl font-bold text-gray-700">{barista.totalOrdersCompleted}</span>
                            </div>
                            <div className="w-full bg-gray-100 rounded-full h-1.5 mt-2">
                                <div
                                    className="bg-amber-500 h-1.5 rounded-full transition-all duration-1000"
                                    style={{ width: `${Math.min(barista.totalOrdersCompleted * 2, 100)}%` }}
                                ></div>
                            </div>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default BaristaStatus;
