import { Dialog, DialogTitle, DialogContent, IconButton } from "@mui/material";
import CloseIcon from "@mui/icons-material/Close";
import ExpenseForm from "./ExpenseForm";

export default function ExpenseModal({ open, onClose, expenseToEdit, onExpenseSaved }) {
    return (
        <Dialog
            open={open}
            onClose={onClose}
            maxWidth="sm"
            fullWidth
            slotProps={{
                paper: {
                    sx: {
                        bgcolor: "#161917 !important",
                        backgroundImage: "none !important",
                        color: "#f0ede6 !important",
                        borderRadius: "18px",
                        border: "1px solid #242926",
                        padding: "12px",
                        boxShadow: "0 24px 48px rgba(0, 0, 0, 0.8)",
                    },
                },
            }}
        >
            <div className="d-flex justify-content-between align-items-center px-2 pt-2">
                <DialogTitle className="p-0 font-serif m-0" style={{ fontSize: "24px", color: "#f0ede6" }}>
                    {expenseToEdit ? "Edit Expense" : "Add Expense"}
                </DialogTitle>
                <IconButton onClick={onClose} style={{ color: "#8c908b" }}>
                    <CloseIcon />
                </IconButton>
            </div>

            <DialogContent className="pt-3 px-2">
                <ExpenseForm
                    expenseToEdit={expenseToEdit}
                    onExpenseAdded={() => {
                        onExpenseSaved();
                        onClose();
                    }}
                    onEditComplete={() => {
                        onExpenseSaved();
                        onClose();
                    }}
                />
            </DialogContent>
        </Dialog>
    );
}
