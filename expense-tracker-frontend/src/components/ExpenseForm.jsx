import { useEffect, useState } from "react";
import { apiFetch } from "../services/api";

export default function ExpenseForm({ onExpenseAdded, expenseToEdit, onEditComplete }) {
    const [formData, setFormData] = useState({
        title: "",
        description: "",
        amount: "",
        expenseDate: "",
        categoryId: "",
    });

    const [categories, setCategories] = useState([]);
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        loadCategories();
    }, []);

    useEffect(() => {
        if (expenseToEdit) {
            setFormData({
                title: expenseToEdit.title,
                description: expenseToEdit.description || "",
                amount: expenseToEdit.amount,
                expenseDate: expenseToEdit.expenseDate,
                categoryId: expenseToEdit.categoryId,
            });
        } else {
            setFormData({
                title: "",
                description: "",
                amount: "",
                expenseDate: new Date().toISOString().split("T")[0],
                categoryId: "",
            });
        }
    }, [expenseToEdit]);

    async function loadCategories() {
        try {
            const response = await apiFetch("/api/categories");
            const data = await response.json();
            if (response.ok) {
                setCategories(data);
            } else {
                setMessage(data.message || "Could not load categories");
            }
        } catch (error) {
            setMessage("Could not load categories. Please try again.");
        }
    }

    function handleChange(event) {
        const { name, value } = event.target;
        setFormData({
            ...formData,
            [name]: value,
        });
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setLoading(true);

        try {
            const requestBody = {
                ...formData,
                amount: Number(formData.amount),
                categoryId: Number(formData.categoryId),
            };

            let response;
            if (expenseToEdit) {
                response = await apiFetch(`/api/expenses/${expenseToEdit.id}`, {
                    method: "PUT",
                    body: JSON.stringify(requestBody),
                });
            } else {
                response = await apiFetch("/api/expenses", {
                    method: "POST",
                    body: JSON.stringify(requestBody),
                });
            }

            const data = await response.json();

            if (response.ok) {
                setMessage(expenseToEdit ? "Expense updated successfully" : "Expense added successfully");
                setFormData({
                    title: "",
                    description: "",
                    amount: "",
                    expenseDate: "",
                    categoryId: "",
                });

                if (expenseToEdit) {
                    onEditComplete();
                } else {
                    onExpenseAdded();
                }
            } else {
                setMessage(data.message || "Could not save expense");
            }
        } catch (error) {
            setMessage("Could not connect to server");
        } finally {
            setLoading(false);
        }
    }

    return (
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
            <div>
                <label className="form-label text-muted small mb-1">Title</label>
                <input
                    type="text"
                    name="title"
                    className="form-control ledger-input"
                    placeholder="e.g. Lunch"
                    value={formData.title}
                    onChange={handleChange}
                    required
                />
            </div>

            <div>
                <label className="form-label text-muted small mb-1">Description / Notes</label>
                <input
                    type="text"
                    name="description"
                    className="form-control ledger-input"
                    placeholder="e.g. Team lunch"
                    value={formData.description}
                    onChange={handleChange}
                />
            </div>

            <div className="row g-2">
                <div className="col-6">
                    <label className="form-label text-muted small mb-1">Amount (₹)</label>
                    <input
                        type="number"
                        name="amount"
                        className="form-control ledger-input"
                        placeholder="0.00"
                        value={formData.amount}
                        onChange={handleChange}
                        required
                    />
                </div>

                <div className="col-6">
                    <label className="form-label text-muted small mb-1">Date</label>
                    <input
                        type="date"
                        name="expenseDate"
                        className="form-control ledger-input"
                        value={formData.expenseDate}
                        onChange={handleChange}
                        required
                    />
                </div>
            </div>

            <div>
                <label className="form-label text-muted small mb-1">Category</label>
                <select
                    name="categoryId"
                    className="form-select ledger-select"
                    value={formData.categoryId}
                    onChange={handleChange}
                    required
                >
                    <option value="">Select Category</option>
                    {categories.map((category) => (
                        <option key={category.id} value={category.id}>
                            {category.name}
                        </option>
                    ))}
                </select>
            </div>

            {message && <div className="text-info small">{message}</div>}

            <div className="d-flex justify-content-end mt-2">
                <button
                    type="submit"
                    className="btn-add-expense w-100 justify-content-center"
                    disabled={loading}
                >
                    {loading ? "Saving..." : expenseToEdit ? "Update Expense" : "Save Expense"}
                </button>
            </div>
        </form>
    );
}
