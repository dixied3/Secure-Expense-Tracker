import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { apiFetch } from "../services/api";
import Layout from "../components/Layout";
import ExpenseModal from "../components/ExpenseModal";
import AddRoundedIcon from "@mui/icons-material/AddRounded";

export default function Dashboard() {
    const { logout } = useAuth();
    const navigate = useNavigate();

    // Data States
    const [expenses, setExpenses] = useState([]);
    const [summary, setSummary] = useState({ totalSpent: 0, expenseCount: 0 });
    const [monthlySummary, setMonthlySummary] = useState({ totalSpent: 0, expenseCount: 0, month: "", year: "" });
    const [budget, setBudget] = useState(null);
    const [categorySummary, setCategorySummary] = useState([]);

    // UI States
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [expenseToEdit, setExpenseToEdit] = useState(null);
    const [refreshTrigger, setRefreshTrigger] = useState(0);

    useEffect(() => {
        loadAllDashboardData();
    }, [refreshTrigger]);

    async function loadAllDashboardData() {
        const today = new Date();
        const year = today.getFullYear();
        const month = today.getMonth() + 1;

        try {
            // 1. Load Expenses
            const expRes = await apiFetch("/api/expenses");
            if (expRes.status === 401) {
                logout();
                navigate("/login");
                return;
            }
            if (expRes.ok) {
                const data = await expRes.json();
                setExpenses(data.content || []);
            }

            // 2. Load Total Summary
            const sumRes = await apiFetch("/api/expenses/summary");
            if (sumRes.ok) {
                setSummary(await sumRes.json());
            }

            // 3. Load Monthly Summary
            const monthRes = await apiFetch(`/api/expenses/summary/monthly?year=${year}&month=${month}`);
            if (monthRes.ok) {
                setMonthlySummary(await monthRes.json());
            }

            // 4. Load Budget Status
            const budgetRes = await apiFetch(`/api/budgets/status?year=${year}&month=${month}`);
            if (budgetRes.ok) {
                setBudget(await budgetRes.json());
            }

            // 5. Load Category Summary
            const catRes = await apiFetch(`/api/expenses/summary/monthly/categories?year=${year}&month=${month}`);
            if (catRes.ok) {
                setCategorySummary(await catRes.json());
            }
        } catch (error) {
            console.error("Dashboard fetch error:", error);
        }
    }

    async function handleDelete(expenseId) {
        if (!window.confirm("Are you sure you want to delete this expense?")) return;

        try {
            const res = await apiFetch(`/api/expenses/${expenseId}`, { method: "DELETE" });
            if (res.ok) {
                setRefreshTrigger((prev) => prev + 1);
            }
        } catch (err) {
            alert("Could not delete expense");
        }
    }

    function openAddModal() {
        setExpenseToEdit(null);
        setIsModalOpen(true);
    }

    function openEditModal(expense) {
        setExpenseToEdit(expense);
        setIsModalOpen(true);
    }

    // Calculate maximum category spending for relative progress bars
    const maxCategorySpend = Math.max(...categorySummary.map((c) => c.totalSpent), 1);

    return (
        <Layout>
            {/* PAGE HEADER */}
            <div className="d-flex justify-content-between align-items-start mb-5">
                <div>
                    <h1 className="page-title">Welcome back</h1>
                    <p className="page-subtitle">Here's where your money went this month.</p>
                </div>

                <button className="btn-add-expense" onClick={openAddModal}>
                    <AddRoundedIcon fontSize="small" />
                    <span>Add Expense</span>
                </button>
            </div>

            {/* TOP 3 SUMMARY CARDS */}
            <div className="row g-4 mb-4">
                {/* 1. Total Spent */}
                <div className="col-12 col-md-4">
                    <div className="ledger-card h-100">
                        <div className="stat-label">TOTAL SPENT</div>
                        <div className="stat-value">₹{summary.totalSpent?.toLocaleString() || "0"}</div>
                        <p className="stat-subtext">{summary.expenseCount || 0} expenses</p>
                    </div>
                </div>

                {/* 2. This Month */}
                <div className="col-12 col-md-4">
                    <div className="ledger-card h-100">
                        <div className="stat-label">THIS MONTH</div>
                        <div className="stat-value">₹{monthlySummary.totalSpent?.toLocaleString() || "0"}</div>
                        <p className="stat-subtext">
                            {monthlySummary.month}/{monthlySummary.year} · {monthlySummary.expenseCount || 0} expenses
                        </p>
                    </div>
                </div>

                {/* 3. Budget Remaining */}
                <div className="col-12 col-md-4">
                    <div className="ledger-card h-100">
                        <div className="stat-label">BUDGET REMAINING</div>
                        <div className="stat-value">
                            ₹{budget ? budget.remainingAmount?.toLocaleString() : "0"}
                        </div>
                        {budget && (
                            <span
                                className={`badge-budget-status ${
                                    budget.exceeded ? "badge-budget-exceeded" : ""
                                }`}
                            >
                                {budget.exceeded ? "Budget Exceeded" : "Within Budget"}
                            </span>
                        )}
                    </div>
                </div>
            </div>

            {/* BOTTOM SECTION: RECENT EXPENSES & CATEGORY BREAKDOWN */}
            <div className="row g-4">
                {/* Recent Expenses (Left Column) */}
                <div className="col-12 col-lg-7">
                    <div className="ledger-card h-100">
                        <h2 className="font-serif mb-4" style={{ fontSize: "22px", fontWeight: "700" }}>
                            Recent Expenses
                        </h2>

                        {expenses.length === 0 ? (
                            <p className="text-muted">No expenses recorded yet.</p>
                        ) : (
                            expenses.slice(0, 5).map((expense) => (
                                <div key={expense.id} className="expense-item-row">
                                    <div className="d-flex align-items-center">
                                        <div className="expense-indicator" />
                                        <div>
                                            <div className="expense-title">{expense.title}</div>
                                            <div className="expense-meta">
                                                {expense.categoryName || "General"} · {expense.expenseDate}
                                                {expense.description ? ` · ${expense.description}` : ""}
                                            </div>
                                        </div>
                                    </div>

                                    <div className="d-flex align-items-center">
                                        <div className="expense-amount">₹{expense.amount}</div>
                                        <button
                                            className="btn-pill-edit"
                                            onClick={() => openEditModal(expense)}
                                        >
                                            Edit
                                        </button>
                                        <button
                                            className="btn-pill-delete"
                                            onClick={() => handleDelete(expense.id)}
                                        >
                                            Delete
                                        </button>
                                    </div>
                                </div>
                            ))
                        )}
                    </div>
                </div>

                {/* Spending by Category (Right Column) */}
                <div className="col-12 col-lg-5">
                    <div className="ledger-card h-100">
                        <h2 className="font-serif mb-4" style={{ fontSize: "22px", fontWeight: "700" }}>
                            Spending by Category
                        </h2>

                        {categorySummary.length === 0 ? (
                            <p className="text-muted">No category data available this month.</p>
                        ) : (
                            <div className="d-flex flex-column gap-3">
                                {categorySummary.map((cat) => {
                                    const percent = Math.min(
                                        100,
                                        Math.round((cat.totalSpent / maxCategorySpend) * 100)
                                    );
                                    return (
                                        <div key={cat.categoryId}>
                                            <div className="d-flex justify-content-between align-items-center">
                                                <span style={{ fontSize: "14px", fontWeight: "500" }}>
                                                    {cat.categoryName}
                                                </span>
                                                <span className="font-serif" style={{ fontWeight: "700" }}>
                                                    ₹{cat.totalSpent}
                                                </span>
                                            </div>
                                            <div className="category-progress-track">
                                                <div
                                                    className="category-progress-fill"
                                                    style={{ width: `${percent}%` }}
                                                />
                                            </div>
                                        </div>
                                    );
                                })}
                            </div>
                        )}
                    </div>
                </div>
            </div>

            {/* ADD / EDIT EXPENSE MODAL */}
            <ExpenseModal
                open={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                expenseToEdit={expenseToEdit}
                onExpenseSaved={() => setRefreshTrigger((prev) => prev + 1)}
            />
        </Layout>
    );
}
