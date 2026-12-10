import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { apiFetch } from "../services/api";
import Layout from "../components/Layout";
import ExpenseModal from "../components/ExpenseModal";
import AddRoundedIcon from "@mui/icons-material/AddRounded";

export default function Expenses() {
    const { logout } = useAuth();
    const navigate = useNavigate();

    const [expenses, setExpenses] = useState([]);
    const [loading, setLoading] = useState(false);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [expenseToEdit, setExpenseToEdit] = useState(null);
    const [refreshTrigger, setRefreshTrigger] = useState(0);

    useEffect(() => {
        loadExpenses();
    }, [refreshTrigger]);

    async function loadExpenses() {
        setLoading(true);
        try {
            const response = await apiFetch("/api/expenses");
            if (response.status === 401) {
                logout();
                navigate("/login");
                return;
            }
            if (response.ok) {
                const data = await response.json();
                setExpenses(data.content || []);
            }
        } catch (error) {
            console.error("Failed to load expenses:", error);
        } finally {
            setLoading(false);
        }
    }

    async function handleDelete(expenseId) {
        if (!window.confirm("Are you sure you want to delete this expense?")) return;

        try {
            const response = await apiFetch(`/api/expenses/${expenseId}`, {
                method: "DELETE",
            });
            if (response.ok) {
                setRefreshTrigger((prev) => prev + 1);
            }
        } catch (error) {
            alert("Could not delete expense.");
        }
    }

    return (
        <Layout>
            {/* HEADER */}
            <div className="d-flex justify-content-between align-items-start mb-5">
                <div>
                    <h1 className="page-title">All Expenses</h1>
                    <p className="page-subtitle">Every transaction, in one place.</p>
                </div>

                <button
                    className="btn-add-expense"
                    onClick={() => {
                        setExpenseToEdit(null);
                        setIsModalOpen(true);
                    }}
                >
                    <AddRoundedIcon fontSize="small" />
                    <span>Add Expense</span>
                </button>
            </div>

            {/* EXPENSES CARD */}
            <div className="ledger-card">
                <h2 className="font-serif mb-4" style={{ fontSize: "20px", fontWeight: "700" }}>
                    All Expenses
                </h2>

                {loading && <p className="text-muted">Loading expenses...</p>}

                {!loading && expenses.length === 0 ? (
                    <p className="text-muted">No expenses found.</p>
                ) : (
                    <div>
                        {expenses.map((expense) => (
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
                                        onClick={() => {
                                            setExpenseToEdit(expense);
                                            setIsModalOpen(true);
                                        }}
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
                        ))}
                    </div>
                )}
            </div>

            {/* MODAL */}
            <ExpenseModal
                open={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                expenseToEdit={expenseToEdit}
                onExpenseSaved={() => setRefreshTrigger((prev) => prev + 1)}
            />
        </Layout>
    );
}
