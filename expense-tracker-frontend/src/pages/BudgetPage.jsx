import { useEffect, useState } from "react";
import Layout from "../components/Layout";
import ExpenseModal from "../components/ExpenseModal";
import AddRoundedIcon from "@mui/icons-material/AddRounded";
import { apiFetch } from "../services/api";

export default function BudgetPage() {
    const [budget, setBudget] = useState(null);
    const [amount, setAmount] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);
    const [isModalOpen, setIsModalOpen] = useState(false);

    useEffect(() => {
        loadBudget();
    }, []);

    async function loadBudget() {
        setLoading(true);
        const today = new Date();
        const year = today.getFullYear();
        const month = today.getMonth() + 1;

        try {
            const response = await apiFetch(`/api/budgets/status?year=${year}&month=${month}`);
            const data = await response.json();
            if (response.ok) {
                setBudget(data);
                if (data.budgetAmount) {
                    setAmount(data.budgetAmount);
                }
            } else {
                setMessage(data.message || "Could not load budget");
            }
        } catch (error) {
            setMessage("Could not connect to server");
        } finally {
            setLoading(false);
        }
    }

    async function handleSubmit(event) {
        event.preventDefault();
        const today = new Date();
        const year = today.getFullYear();
        const month = today.getMonth() + 1;

        try {
            const response = await apiFetch("/api/budgets", {
                method: "POST",
                body: JSON.stringify({
                    amount: Number(amount),
                    year: year,
                    month: month,
                }),
            });

            const data = await response.json();
            if (response.ok) {
                setMessage("Budget set successfully");
                loadBudget();
            } else {
                setMessage(data.message || "Could not set budget");
            }
        } catch (error) {
            setMessage("Could not connect to server");
        }
    }

    // Calculate percentage spent
    const spentPercent = budget && budget.budgetAmount > 0
        ? Math.min(100, Math.round((budget.spentAmount / budget.budgetAmount) * 100))
        : 0;

    return (
        <Layout>
            {/* HEADER */}
            <div className="d-flex justify-content-between align-items-start mb-5">
                <div>
                    <h1 className="page-title">Budget</h1>
                    <p className="page-subtitle">Set limits and track what remains.</p>
                </div>

                <button className="btn-add-expense" onClick={() => setIsModalOpen(true)}>
                    <AddRoundedIcon fontSize="small" />
                    <span>Add Expense</span>
                </button>
            </div>

            {/* MONTHLY BUDGET CARD */}
            <div className="ledger-card" style={{ maxWidth: "520px" }}>
                <h2 className="font-serif mb-4" style={{ fontSize: "19px", fontWeight: "700" }}>
                    Monthly Budget
                </h2>

                {/* Form Input with Save Button */}
                <form onSubmit={handleSubmit} className="d-flex gap-2 mb-4">
                    <input
                        type="number"
                        className="form-control ledger-input"
                        placeholder="Enter budget amount"
                        value={amount}
                        onChange={(e) => setAmount(e.target.value)}
                        required
                    />
                    <button type="submit" className="btn-add-expense px-4">
                        Save
                    </button>
                </form>

                {message && <div className="text-info small mb-3">{message}</div>}

                {/* Progress Bar */}
                <div className="category-progress-track mb-4" style={{ height: "7px" }}>
                    <div
                        className="category-progress-fill"
                        style={{ width: `${spentPercent}%` }}
                    />
                </div>

                {/* Breakdown Rows */}
                {budget && (
                    <div className="d-flex flex-column gap-2" style={{ fontSize: "15px" }}>
                        <div className="d-flex justify-content-between">
                            <span className="text-muted">Budget</span>
                            <span className="font-serif fw-bold">
                                ₹{budget.budgetAmount?.toLocaleString()}
                            </span>
                        </div>

                        <div className="d-flex justify-content-between">
                            <span className="text-muted">Spent</span>
                            <span className="font-serif fw-bold">
                                ₹{budget.spentAmount?.toLocaleString()}
                            </span>
                        </div>

                        <div className="d-flex justify-content-between">
                            <span className="text-muted">Remaining</span>
                            <span className="font-serif fw-bold">
                                ₹{budget.remainingAmount?.toLocaleString()}
                            </span>
                        </div>

                        <div className="d-flex justify-content-between align-items-center mt-2">
                            <span className="text-muted">Status</span>
                            <span
                                className={`badge-budget-status ${
                                    budget.exceeded ? "badge-budget-exceeded" : ""
                                }`}
                            >
                                {budget.exceeded ? "Budget Exceeded" : "Within Budget"}
                            </span>
                        </div>
                    </div>
                )}
            </div>

            {/* ADD EXPENSE MODAL */}
            <ExpenseModal
                open={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                onExpenseSaved={loadBudget}
            />
        </Layout>
    );
}
