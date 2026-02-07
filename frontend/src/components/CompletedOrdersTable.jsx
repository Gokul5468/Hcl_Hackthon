import React from 'react';

const CompletedOrdersTable = ({ orders }) => {
    const completedOrders = orders
        .filter(o => o.status === 'COMPLETED')
        .sort((a, b) => new Date(b.finishTime) - new Date(a.finishTime));

    return (
        <div className="bg-white rounded-xl shadow-lg border border-gray-100 mt-8 overflow-hidden">
            <div className="p-6 bg-gray-50 border-b border-gray-200">
                <h2 className="text-xl font-bold text-gray-800">📊 Order Analytics (Arrival vs Received)</h2>
            </div>
            <div className="overflow-x-auto max-h-[400px]">
                <table className="w-full text-left text-sm text-gray-600">
                    <thead className="bg-gray-100 text-gray-700 font-bold sticky top-0 z-10">
                        <tr>
                            <th className="px-6 py-3">Order ID</th>
                            <th className="px-6 py-3">Customer</th>
                            <th className="px-6 py-3">Drink</th>
                            <th className="px-6 py-3">Barista</th>
                            <th className="px-6 py-3">Arrival Time</th>
                            <th className="px-6 py-3">Received (Finish) Time</th>
                            <th className="px-6 py-3">Wait Duration</th>
                        </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                        {completedOrders.length === 0 ? (
                            <tr><td colSpan="7" className="px-6 py-8 text-center text-gray-400">No completed orders yet</td></tr>
                        ) : (
                            completedOrders.map((order) => {
                                const arrival = new Date(order.arrivalTime);
                                const finish = new Date(order.finishTime);
                                const waitMinutes = ((finish - arrival) / 60000).toFixed(1);
                                const isLongWait = waitMinutes > 10;

                                return (
                                    <tr key={order.id} className={`hover:bg-gray-50 transition-colors ${isLongWait ? 'bg-red-50' : ''}`}>
                                        <td className="px-6 py-3 font-medium">#{order.id}</td>
                                        <td className="px-6 py-3">{order.customerName}</td>
                                        <td className="px-6 py-3">
                                            <span className="bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full text-xs">
                                                {order.type}
                                            </span>
                                        </td>
                                        <td className="px-6 py-3">Barista {order.baristaId}</td>
                                        <td className="px-6 py-3">{arrival.toLocaleTimeString()}</td>
                                        <td className="px-6 py-3">{finish.toLocaleTimeString()}</td>
                                        <td className={`px-6 py-3 font-bold ${isLongWait ? 'text-red-600' : 'text-green-600'}`}>
                                            {waitMinutes} min
                                        </td>
                                    </tr>
                                );
                            })
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default CompletedOrdersTable;
