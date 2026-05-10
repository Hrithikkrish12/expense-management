<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core"     prefix="c"   %>
<%@ taglib uri="jakarta.tags.fmt"      prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Expense Manager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<header>
    <div class="header-inner">
        <div class="logo">
            <span class="logo-icon">₹</span>
            <span>ExpenseTracker</span>
        </div>
        <a href="${pageContext.request.contextPath}/expenses?action=new" class="btn btn-primary">
            + Add Expense
        </a>
    </div>
</header>

<main>

    <%-- Flash messages --%>
    <c:if test="${param.flash == 'created'}">
        <div class="alert alert-success">Expense added successfully.</div>
    </c:if>
    <c:if test="${param.flash == 'updated'}">
        <div class="alert alert-success">Expense updated successfully.</div>
    </c:if>
    <c:if test="${param.flash == 'deleted'}">
        <div class="alert alert-warning">Expense deleted.</div>
    </c:if>
    <c:if test="${param.flash == 'notfound'}">
        <div class="alert alert-error">Expense not found.</div>
    </c:if>

    <%-- Summary card --%>
    <div class="summary-bar">
        <div class="summary-card">
            <span class="summary-label">Total Expenses</span>
            <span class="summary-amount">
                <fmt:formatNumber value="${total}" type="currency" currencySymbol="₹" maxFractionDigits="2"/>
            </span>
        </div>
        <div class="summary-card">
            <span class="summary-label">Records Found</span>
            <span class="summary-amount">${expenses.size()}</span>
        </div>
    </div>

    <%-- Filter form --%>
    <section class="filter-section">
        <form method="GET" action="${pageContext.request.contextPath}/expenses" class="filter-form">
            <div class="filter-grid">
                <div class="form-group">
                    <label for="keyword">Search</label>
                    <input type="text" id="keyword" name="keyword"
                           value="${filterKeyword}" placeholder="Title or description...">
                </div>
                <div class="form-group">
                    <label for="categoryId">Category</label>
                    <select id="categoryId" name="categoryId">
                        <option value="">All Categories</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}"
                                <c:if test="${filterCategoryId == cat.id}">selected</c:if>>
                                ${cat.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label for="fromDate">From</label>
                    <input type="date" id="fromDate" name="fromDate" value="${filterFromDate}">
                </div>
                <div class="form-group">
                    <label for="toDate">To</label>
                    <input type="date" id="toDate" name="toDate" value="${filterToDate}">
                </div>
                <div class="filter-actions">
                    <button type="submit" class="btn btn-secondary">Filter</button>
                    <a href="${pageContext.request.contextPath}/expenses" class="btn btn-ghost">Reset</a>
                </div>
            </div>
        </form>
    </section>

    <%-- Expenses table --%>
    <section class="table-section">
        <c:choose>
            <c:when test="${empty expenses}">
                <div class="empty-state">
                    <p>No expenses found. <a href="${pageContext.request.contextPath}/expenses?action=new">Add one?</a></p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Date</th>
                                <th>Title</th>
                                <th>Category</th>
                                <th>Amount</th>
                                <th>Description</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="exp" items="${expenses}" varStatus="loop">
                                <tr>
                                    <td class="td-id">${loop.index + 1}</td>
                                    <td class="td-date">
                                        <fmt:formatDate value="${exp.expenseDate}" pattern="dd MMM yyyy"/>
                                    </td>
                                    <td class="td-title">${exp.title}</td>
                                    <td>
                                        <span class="badge">${exp.categoryName}</span>
                                    </td>
                                    <td class="td-amount">
                                        <fmt:formatNumber value="${exp.amount}" type="currency"
                                                          currencySymbol="₹" maxFractionDigits="2"/>
                                    </td>
                                    <td class="td-desc">
                                        <c:choose>
                                            <c:when test="${not empty exp.description}">
                                                ${exp.description}
                                            </c:when>
                                            <c:otherwise><span class="muted">—</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="td-actions">
                                        <a href="${pageContext.request.contextPath}/expenses?action=edit&id=${exp.id}"
                                           class="btn btn-sm btn-secondary">Edit</a>

                                        <form method="POST"
                                              action="${pageContext.request.contextPath}/expenses"
                                              style="display:inline"
                                              onsubmit="return confirm('Delete this expense?')">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id"     value="${exp.id}">
                                            <button type="submit" class="btn btn-sm btn-danger">Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

</main>

<footer>
    <p>Expense Management System &mdash; Built with Java + JDBC + MySQL</p>
</footer>

</body>
</html>
