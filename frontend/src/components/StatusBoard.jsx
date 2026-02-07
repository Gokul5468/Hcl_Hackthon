import React from 'react';

const StatusBoard = ({ orders }) => {
    // Group orders by status
    const pending = orders.filter(o => o.status === 'PENDING').sort((a, b) => b.priorityScore - a.priorityScore);
    const processing = orders.filter(o => o.status === 'PROCESSING');

    // completed orders are usually too many, so we handle them separately or show recent
    const completed = orders.filter(o => o.status === 'COMPLETED').sort((a, b) => new Date(b.finishTime) - new Date(a.finishTime)).slice(0, 10);

    return (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 h-[600px]">
            <Column title="Pending Queue" orders={pending} color="bg-gray-50" icon="⏳" />
            <Column title="In Preparation" orders={processing} color="bg-amber-50" icon="⚙️" />
            <Column title="Ready / Completed (Recent)" orders={completed} color="bg-green-50" icon="✅" />
        </div>
    );
};

const Column = ({ title, orders, color, icon }) => (
    <div className={`rounded-xl ${color} p-4 flex flex-col h-full shadow-inner border border-gray-200`}>
        <h3 className="font-bold text-gray-700 mb-4 flex items-center sticky top-0 bg-inherit z-10 py-2">
            <span className="mr-2">{icon}</span> {title}
            <span className="ml-auto bg-white px-2 py-0.5 rounded-full text-xs border border-gray-300 shadow-sm">{orders.length}</span>
        </h3>
        <div className="flex-1 overflow-y-auto space-y-3 pr-2 scrollbar-thin">
            {orders.length === 0 ? (
                <div className="text-center text-gray-400 mt-10 italic">No orders</div>
            ) : (
                orders.map(order => (
                    <OrderCard key={order.id} order={order} />
                ))
            )}
        </div>
    </div>
);

const OrderCard = ({ order }) => {
    const isLate = order.priorityScore > 80; // Assuming high score means urgent/late
    const isLoyalty = order.loyaltyMember;

    return (
        <div className={`bg-white p-3 rounded-lg shadow-sm border-l-4 transition-all hover:scale-[1.02]
            ${order.status === 'COMPLETED' ? 'border-green-500' : isLate ? 'border-red-500' : 'border-blue-400'}`}>
            <div className="flex justify-between items-start">
                <div className="font-bold text-gray-800 text-sm">#{order.id} {order.customerName}</div>
                {isLoyalty && <span className="text-xs bg-yellow-100 text-yellow-700 px-1 rounded">⭐ VIP</span>}
            </div>
            <div className="flex justify-between items-center mt-2 text-xs text-gray-500">
                <span className="bg-gray-100 px-2 py-1 rounded">{order.type}</span>
                {order.status === 'PENDING' && (
                    <span className={`font-mono font-bold ${isLate ? 'text-red-600' : 'text-blue-600'}`}>
                        Score: {order.priorityScore.toFixed(0)}
                    </span>
                )}
            </div>
        </div>
    );
};

export default StatusBoard;
