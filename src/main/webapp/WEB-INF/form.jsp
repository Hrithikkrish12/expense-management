<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt"  prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${expense.id == 0 ? 'Add Expense' : 'Edit Expense'} — ExpenseTracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<header>
    <div class="header-inner">
        <div class="logo">
            <span class="logo-icon">₹</span>
            <span>ExpenseTracker</span>
        </div>
        <a href="${pageContext.request.contextPath}/expenses" class="btn btn-ghost">← Back to List</a>
    </div>
</header>

<main>
    <section class="form-section">
        <h2 class="form-title">
            ${expense.id == 0 ? 'Add New Expense' : 'Edit Expense'}
        </h2>

        <form method="POST" action="${pageContext.request.contextPath}/expenses" class="expense-form" novalidate>

            <%-- Hidden fields for action routing --%>
            <c:choose>
                <c:when test="${expense.id == 0}">
                    <input type="hidden" name="action" value="create">
                </c:when>
                <c:otherwise>
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="id"     value="${expense.id}">
                </c:otherwise>
            </c:choose>

            <div class="form-grid">

                <div class="form-group form-group--full">
                    <label for="title">Title <span class="required">*</span></label>
                    <input type="text" id="title" name="title"
                           value="${expense.title}" required maxlength="255"
                           placeholder="e.g. Monthly AWS bill">
                </div>

                <div class="form-group">
                    <label for="amount">Amount (₹) <span class="required">*</span></label>
                    <input type="number" id="amount" name="amount"
                           value="${expense.amount}" required min="0.01" step="0.01"
                           placeholder="0.00">
                </div>

                <div class="form-group">
                    <label for="categoryId">Category <span class="required">*</span></label>
                    <select id="categoryId" name="categoryId" required>
                        <option value="">Select category...</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}"
                                <c:if test="${expense.categoryId == cat.id}">selected</c:if>>
                                ${cat.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="expenseDate">Date <span class="required">*</span></label>
                    <input type="date" id="expenseDate" name="expenseDate"
                           value="<fmt:formatDate value='${expense.expenseDate}' pattern='yyyy-MM-dd'/>"
                           required>
                </div>

                <div class="form-group form-group--full">
                    <label for="description">Description</label>
                    <textarea id="description" name="description" rows="3"
                              placeholder="Optional notes...">${expense.description}</textarea>
                </div>

            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    ${expense.id == 0 ? 'Add Expense' : 'Save Changes'}
                </button>
                <a href="${pageContext.request.contextPath}/expenses" class="btn btn-ghost">Cancel</a>
            </div>

        </form>
    </section>
</main>

<footer>
    <p>Expense Management System &mdash; Built with Java + JDBC + MySQL</p>
</footer>

<script>
    // Default date to today if empty (new form)
    const dateInput = document.getElementById('expenseDate');
    if (!dateInput.value) {
        dateInput.value = new Date().toISOString().split('T')[0];
    }
</script>

</body>
</html>
