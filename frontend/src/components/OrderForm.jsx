import React, { useState } from 'react';
import { createOrder } from '../services/api';

const OrderForm = ({ onOrderPlaced }) => {
    const [name, setName] = useState('');
    const [type, setType] = useState('Espresso');
    const [isLoyalty, setIsLoyalty] = useState(false);
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        try {
            await createOrder({
                customerName: name,
                type,
                isLoyaltyMember: isLoyalty
            });
            setName('');
            setIsLoyalty(false);
            onOrderPlaced();
        } catch (error) {
            console.error("Error placing order:", error);
            alert("Failed to place order");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
            <h2 className="text-xl font-bold text-gray-800 mb-4">📝 New Order</h2>
            <form onSubmit={handleSubmit} className="space-y-4">
                <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Customer Name</label>
                    <input
                        type="text"
                        value={name}
                        onChange={(e) => setName(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none"
                        required
                        placeholder="e.g. John Doe"
                    />
                </div>

                <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Drink Type</label>
                    <select
                        value={type}
                        onChange={(e) => setType(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none"
                    >
                        <option value="Cold Brew">Cold Brew (1 min)</option>
                        <option value="Espresso">Espresso (2 min)</option>
                        <option value="Americano">Americano (2 min)</option>
                        <option value="Cappuccino">Cappuccino (4 min)</option>
                        <option value="Latte">Latte (4 min)</option>
                        <option value="Specialty">Specialty (6 min)</option>
                    </select>
                </div>

                <div className="flex items-center">
                    <input
                        type="checkbox"
                        id="loyalty"
                        checked={isLoyalty}
                        onChange={(e) => setIsLoyalty(e.target.checked)}
                        className="w-4 h-4 text-amber-600 border-gray-300 rounded focus:ring-amber-500"
                    />
                    <label htmlFor="loyalty" className="ml-2 text-sm text-gray-700 font-medium">✨ Loyalty Member</label>
                </div>

                <button
                    type="submit"
                    disabled={loading}
                    className="w-full bg-amber-600 text-white py-2 rounded-lg font-bold hover:bg-amber-700 transition transform hover:-translate-y-0.5 shadow-md disabled:opacity-50"
                >
                    {loading ? 'Placing...' : 'Place Order'}
                </button>
            </form>
        </div>
    );
};

export default OrderForm;
